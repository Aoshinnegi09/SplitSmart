package flow;

import java.io.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.*;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.json.JsonMapper;

/** Isolated integration helper. Only its own JVM exits without committing. */
public final class CrashWorker {
    static void interrupt(String action,String target,Instant due,String url,String username,String password,
                          int redisPort,Runnable competitor) throws Exception {
        if(!Boolean.getBoolean("flow.crash"))return;
        var process=new ProcessBuilder(java.nio.file.Path.of(System.getProperty("java.home"),"bin","java").toString(),
            "-Duser.timezone=UTC","-Xmx72m","-XX:ActiveProcessorCount=1","-XX:+UseSerialGC","-cp",System.getProperty("java.class.path"),
            CrashWorker.class.getName(),action,target,due.toString(),Integer.toString(redisPort))
            .redirectErrorStream(true).start();
        try(var output=new DataOutputStream(process.getOutputStream());var reader=process.inputReader()){
            output.writeUTF(url);
            output.writeUTF(username);
            output.writeUTF(password);
            output.flush();
            var diagnostic=new java.util.concurrent.atomic.AtomicReference<>("no marker");
            var ready=CompletableFuture.supplyAsync(()->reader.lines().peek(line->{
                if(line.matches("^WORKER [a-zA-Z0-9.$: ]+$"))diagnostic.set(line);
                if(line.contains("Could not find or load main class"))diagnostic.set("missing main class");
                if(line.contains("Could not reserve enough space"))diagnostic.set("memory");
            }).anyMatch("UNCOMMITTED"::equals));
            if(!ready.get(35,TimeUnit.SECONDS))throw new AssertionError("Worker failed before "+action+" interruption "+diagnostic.get());
            competitor.run();
            output.writeByte(1);
            output.flush();
            if(!process.waitFor(10,TimeUnit.SECONDS)||process.exitValue()!=73)
                throw new AssertionError("Unexpected child exit for "+action);
            System.out.println("Verified worker interruption "+action);
        }finally{
            if(process.isAlive())process.destroyForcibly();
        }
    }

    public static void main(String[] args) throws Exception {
        try{run(args);}
        catch(Throwable failure){
            while(failure.getCause()!=null)failure=failure.getCause();
            int at=Arrays.stream(failure.getStackTrace()).filter(frame->frame.getClassName().startsWith("flow."))
                .mapToInt(StackTraceElement::getLineNumber).findFirst().orElse(0);
            System.out.println("WORKER "+failure.getClass().getName()+" line "+at);
            System.exit(2);
        }
    }
    static void run(String[] args) throws Exception {
        var in=new DataInputStream(System.in);
        var ds=new DriverManagerDataSource(in.readUTF(),in.readUTF(),in.readUTF());
        ds.setDriverClassName("org.postgresql.Driver");
        var db=new JdbcTemplate(ds);
        var tx=new TransactionTemplate(new DataSourceTransactionManager(ds));
        var mapper=new JsonMapper();
        var scheduler=new Releases(new Flags(db,mapper,null),db,mapper);
        tx.executeWithoutResult(status->{
            if(args[0].equals("outbox")){
                var redis=new LettuceConnectionFactory("127.0.0.1",Integer.parseInt(args[3]));
                redis.afterPropertiesSet();
                var worker=new Delivery(db,new StringRedisTemplate(redis),mapper,null);
                var id=Long.valueOf(args[1]);
                db.update("update outbox set processed_at=null,retry_at=now() where id=?",id);
                worker.deliver();
                if(!db.queryForObject("select processed_at is not null from outbox where id=?",Boolean.class,id))
                    throw new AssertionError();
            }else{
                var id=UUID.fromString(args[1]);
                boolean launch=args[0].equals("activate");
                if(launch)scheduler.activate(Instant.parse(args[2]));
                else{
                    db.update("update releases set due=now() where id=?",id);
                    scheduler.tick();
                }
                if(!db.queryForObject("select state from releases where id=?",String.class,id)
                    .equals(launch?"ACTIVE":"ROLLED_BACK"))throw new AssertionError();
            }
            System.out.println("UNCOMMITTED");
            System.out.flush();
            try{
                if(in.read()!=1)throw new AssertionError();
            }catch(IOException e){throw new UncheckedIOException(e);}
            Runtime.getRuntime().halt(73);
        });
    }
}
