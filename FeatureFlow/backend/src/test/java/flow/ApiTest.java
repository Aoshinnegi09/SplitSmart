package flow;

import java.util.*;
import org.testcontainers.DockerClientFactory;
import java.net.*;
import java.net.http.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.containers.GenericContainer;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class ApiTest {
    final HttpClient http=HttpClient.newHttpClient();
    final JsonMapper json=new JsonMapper();
    static void race(java.util.concurrent.Callable<?> job) throws Exception {
        var start=new java.util.concurrent.CyclicBarrier(2);
        try(var pool=java.util.concurrent.Executors.newFixedThreadPool(2)){
            java.util.concurrent.Callable<Object> run=()->{start.await(5,java.util.concurrent.TimeUnit.SECONDS);return job.call();};
            var a=pool.submit(run);
            var b=pool.submit(run);
            a.get(20,java.util.concurrent.TimeUnit.SECONDS);
            b.get(20,java.util.concurrent.TimeUnit.SECONDS);
        }
    }
    String base;
    tools.jackson.databind.JsonNode call(String path,String token,Object data,int status) throws Exception {
        var req=HttpRequest.newBuilder(URI.create(base+path)).timeout(java.time.Duration.ofSeconds(15));
        if(path.startsWith("/api/sdk/"))req.header("X-FeatureFlow-Key",token);
        else if(token!=null)req.header("Authorization","Bearer "+token);
        if(data!=null)req.header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(data)));
        var res=http.send(req.build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(status,res.statusCode(),path);
        return res.body().isEmpty()?null:json.readTree(res.body());
    }

    boolean jdbcPasswordCheck(org.springframework.jdbc.core.JdbcTemplate db){
        return Boolean.TRUE.equals(db.queryForObject("select bool_and(password_hash like '$2%') from accounts",Boolean.class));
    }
    @Test void isolationAndRevocation() throws Exception {
        try(var pg=new PostgreSQLContainer("postgres:17");var redis=new GenericContainer<>("redis:7-alpine").withExposedPorts(6379)){
            pg.start();
            redis.start();
            try(var app=new SpringApplicationBuilder(FeatureFlow.class).run(
                "--server.port=0","--spring.datasource.url="+pg.getJdbcUrl(),"--spring.datasource.username="+pg.getUsername(),
                "--spring.datasource.password="+pg.getPassword(),"--spring.data.redis.port="+redis.getMappedPort(6379))){
                base="http://127.0.0.1:"+((WebServerApplicationContext)app).getWebServer().getPort();
                call("/actuator/health",null,null,200);
                call("/api/workspace",null,null,401);
                var headers=http.send(HttpRequest.newBuilder(URI.create(base+"/api/workspace")).GET().build(),HttpResponse.BodyHandlers.discarding()).headers();
                assertTrue(headers.firstValue("Content-Security-Policy").orElseThrow().contains("frame-ancestors"));
                assertEquals("no-referrer",headers.firstValue("Referrer-Policy").orElseThrow());
                assertTrue(headers.firstValue("Access-Control-Allow-Origin").isEmpty());
                call("/api/auth/register",null,Map.of("email","x".repeat(262145)),413);
                call("/api/v1/workspace",null,null,401);
                var credentials=Map.of("email","a@example.test","password",UUID.randomUUID().toString());
                var a=call("/api/auth/register",null,credentials,200).get("access").asString();
                var login=call("/api/auth/login",null,credentials,200);
                var b=call("/api/auth/register",null,Map.of("email","b@example.test","password",UUID.randomUUID().toString()),200).get("access").asString();
                var name=Map.of("name","Example");
                var org="/api/organizations/"+call("/api/organizations",a,name,200).get("id").asString();
                call(org+"/projects",a,name,200);
                call(org+"/projects",b,name,404);
                var env=call("/api/workspace",a,null,200).get("organizations").get(0).get("environment_id").asString();
                String flags="/api/environments/"+env+"/flags";
                call(flags,b,null,404);
                var config=new EngineTest().flag(Map.of(),10000).config();
                var edit=new Flags.Edit(0,config);
                call(flags+"/new-ui",a,edit,200);
                call(flags+"/new-ui",a,edit,409);
                call("/api/environments/"+env+"/segments",a,new Catalog.Segment("eligible",false,config.rules().getFirst().conditions()),200);
                assertEquals(1,call("/api/environments/"+env+"/segments",a,null,200).size());
                assertEquals("FULL_ALLOCATION",call("/api/environments/"+env+"/lifecycle",a,null,200).get(0).get("status").asString());
                var subject=new Engine.Subject("id",Map.of());
                assertTrue(call(flags+"/new-ui/evaluate",a,subject,200).get("value").asBoolean());
                var proposed=new EngineTest().flag(Map.of(),0).config();
                var dryRun=new Flags.Simulation(proposed,List.of(subject));
                assertEquals(1,call(flags+"/new-ui/simulate",a,dryRun,200).get("changed").asInt());
                assertEquals(1,call(flags+"/new-ui/history",a,null,200).size());
                assertTrue(call(flags+"/new-ui/evaluate",a,subject,200).get("value").asBoolean());
                assertTrue(call(flags+"/new-ui/evaluate",a,subject,200).get("value").asBoolean());
                assertTrue(app.getBean(io.micrometer.core.instrument.MeterRegistry.class).counter("flow.cache.hit").count()>0);
                // Force a miss. Hold the earlier read until after the new revision commits.
                var environmentId=UUID.fromString(env);
                var sql=app.getBean(org.springframework.jdbc.core.JdbcTemplate.class);
                sql.update("update environments set generation=gen_random_uuid() where id=?",environmentId);
                var readStarted=new java.util.concurrent.CountDownLatch(1);
                var written=new java.util.concurrent.CountDownLatch(1);
                try(var pool=java.util.concurrent.Executors.newSingleThreadExecutor()){
                    var oldRead=pool.submit(()->app.getBean(Delivery.class).cached(environmentId,()->{
                        var prior=app.getBean(Flags.class).load(environmentId);
                        readStarted.countDown();
                        try{
                            if(!written.await(10,java.util.concurrent.TimeUnit.SECONDS))throw new AssertionError();
                        }catch(InterruptedException e){Thread.currentThread().interrupt();throw new AssertionError(e);}
                        return prior;
                    }));
                    try{
                        assertTrue(readStarted.await(10,java.util.concurrent.TimeUnit.SECONDS));
                        call(flags+"/new-ui",a,new Flags.Edit(1,proposed),200);
                    }finally{written.countDown();}
                    assertEquals(1,oldRead.get().get("new-ui").version());
                }
                var lifecycle=call("/api/environments/"+env+"/lifecycle",a,null,200).get(0);
                assertFalse(lifecycle.get("last_seen").isNull());
                assertFalse(lifecycle.get("inactive").asBoolean());
                assertEquals(0,lifecycle.get("age_days").asInt());
                assertFalse(call(flags+"/new-ui/evaluate",a,subject,200).get("value").asBoolean());
                app.getBean(Delivery.class).deliver();
                assertEquals(2,call(flags+"/changes",a,null,200).size());
                assertTrue(jdbcPasswordCheck(app.getBean(org.springframework.jdbc.core.JdbcTemplate.class)));
                var subscription=HttpRequest.newBuilder(URI.create(base+"/api/environments/"+env+"/updates"))
                    .header("Authorization","Bearer "+a).header("Accept","text/event-stream")
                    .timeout(java.time.Duration.ofSeconds(10)).build();
                var stream=http.send(subscription,HttpResponse.BodyHandlers.ofLines());
                assertEquals(200,stream.statusCode());
                try(var lines=stream.body()){
                    assertTrue(lines.limit(20).anyMatch(line->line.startsWith("data:")&&line.contains("new-ui")));
                }
                var releases="/api/environments/"+env+"/releases";
                var plan=new Guardrail(List.of(1000,10000),60,10,.05,500,1,Guardrail.Action.ROLLBACK,true);
                var scheduler=app.getBean(Releases.class);
                var due=java.time.Instant.now().plusSeconds(7200).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
                var launch=new Releases.Launch("new-ui",2,plan,due);
                call(releases,a,new Releases.Launch("new-ui",2,plan,java.time.Instant.EPOCH),400);
                var pending=releases+"/"+call(releases,a,launch,200).get("id").asString();
                call(pending+"/ADVANCE",a,Map.of(),400);
                call(pending+"/CANCEL",a,Map.of(),200);
                call(pending+"/RESUME",a,Map.of(),400);
                var release=call(releases,a,launch,200).get("id").asString();
                call(releases,a,launch,409);
                var tx=app.getBean(org.springframework.transaction.support.TransactionTemplate.class);
                tx.executeWithoutResult(status->{
                    scheduler.activate(due);
                    status.setRollbackOnly();
                });
                CrashWorker.interrupt("activate",release,due,pg.getJdbcUrl(),pg.getUsername(),pg.getPassword(),
                    redis.getMappedPort(6379),()->scheduler.activate(due));
                scheduler.activate(due.minusSeconds(1));
                assertEquals(2,call(flags+"/new-ui/history",a,null,200).size());
                race(()->{scheduler.activate(due.plusSeconds(3600));return null;});
                assertEquals(3,call(flags+"/new-ui/history",a,null,200).size());
                var route=releases+"/"+release;
                var jdbc=app.getBean(org.springframework.jdbc.core.JdbcTemplate.class);
                for(int i=0;i<10;i++){
                    var measurement=new Releases.Measurement(UUID.randomUUID(),3,true,50,i<4,i!=0);
                    call(route+"/events",a,measurement,200);
                    if(i==0)race(()->call(route+"/events",a,measurement,200));
                }
                if(Boolean.getBoolean("flow.bench")){
                    var telemetry=new HttpBench(app.getBean(io.micrometer.core.instrument.MeterRegistry.class));
                    telemetry.measure("Telemetry",30,1,()->call(route+"/events",a,new Releases.Measurement(UUID.randomUUID(),3,true,50),200));
                    telemetry.saveTo("telemetry-benchmark.md");
                }
                tx.executeWithoutResult(status->{
                    jdbc.update("update releases set due=now() where id=?",UUID.fromString(release));
                    scheduler.tick();
                    assertEquals("ROLLED_BACK",jdbc.queryForObject("select state from releases where id=?",String.class,UUID.fromString(release)));
                    status.setRollbackOnly();
                });
                CrashWorker.interrupt("rollback",release,due,pg.getJdbcUrl(),pg.getUsername(),pg.getPassword(),
                    redis.getMappedPort(6379),scheduler::tick);
                assertEquals("ACTIVE",jdbc.queryForObject("select state from releases where id=?",String.class,UUID.fromString(release)));
                assertEquals(0,call(route+"/history",a,null,200).size());
                jdbc.update("update releases set due=now() where id=?",UUID.fromString(release));
                race(()->{scheduler.tick();return null;});
                scheduler.tick();
                assertEquals("ROLLED_BACK",jdbc.queryForObject("select state from releases where id=?",String.class,UUID.fromString(release)));
                assertEquals(Boolean.getBoolean("flow.bench")?40:10,call(route+"/history",a,null,200).get(0).get("samples").asInt());
                var window=call(route+"/history",a,null,200).get(0);
                assertEquals(.4,window.get("conversion_rate").asDouble(),.001);
                assertEquals(.1,window.get("sdk_error_rate").asDouble(),.001);
                assertEquals(4,call(flags+"/new-ui/history",a,null,200).size());
                String dash="/api/environments/"+env;
                call(dash+"/overview",b,null,404);
                assertEquals(24,call(dash+"/overview",a,null,200).get("hours").size());
                call(dash+"/hooks",a,new Hooks.Settings(Hooks.Mode.LOCAL),200);
                app.getBean(Hooks.class).send();
                assertEquals("DELIVERED",call(dash+"/hooks",a,null,200).get("deliveries").get(0).get("status").asString());
                call(dash+"/hooks",a,new Hooks.Settings(Hooks.Mode.LOCAL,Set.of(Hooks.Topic.EXPERIMENTS)),200);
                assertEquals("EXPERIMENTS",call(dash+"/hooks",a,null,200).get("topics").asString());
                call(dash+"/feed",b,null,404);
                assertTrue(call(dash+"/feed",a,null,200).toString().contains("SAFETY_ALERT"));
                var experiment=new Engine.Config("test",Engine.Type.BOOLEAN,true,false,"salt",Map.of("on",true,"off",false),
                    "off","off",Map.of(),Map.of(),List.of(),List.of(new Engine.Weight("off",5000),new Engine.Weight("on",5000)),true);
                call(flags+"/trial",a,new Flags.Edit(0,experiment),200);
                String root="/api/environments/"+env;
                var study=call(root+"/experiments",a,new Experiments.Study("trial",1,"Test","Improves conversion","buy",100,24),200);
                assertTrue(call(dash+"/feed",a,null,200).toString().contains("EXPERIMENT_STARTED"));
                assertEquals("EXPERIMENT_STARTED",call(dash+"/hooks",a,null,200).get("deliveries").get(0).get("event").asString());
                var issued=call(root+"/keys",a,new Sdk.Key(Sdk.Kind.SERVER,null),200);
                String secret=issued.get("key").asString();
                var offline=call("/api/sdk/snapshot",secret,Map.of(),200);
                assertEquals(env,offline.get("environment").asString());
                assertFalse(offline.toString().contains("rules"));
                var contextRequest=HttpRequest.newBuilder(URI.create(base+"/api/sdk/snapshot"))
                    .header("X-FeatureFlow-Key",secret).header("X-Flow-Context","true")
                    .POST(HttpRequest.BodyPublishers.noBody()).build();
                var authorized=http.send(contextRequest,HttpResponse.BodyHandlers.ofString());
                assertEquals(200,authorized.statusCode());
                assertTrue(authorized.body().contains("rules"));
                assertFalse(authorized.body().contains("metadata"));
                var browserSnapshot=HttpRequest.newBuilder(contextRequest,(k,v)->true)
                    .header("Origin","https://example.test").build();
                assertEquals(403,http.send(browserSnapshot,HttpResponse.BodyHandlers.discarding()).statusCode());
                var batch=new Sdk.Batch(List.of("trial"),subject,true);
                for(int n=0;n<2;n++){
                    call("/api/sdk/batch",secret,batch,200);
                    call("/api/sdk/convert",secret,new Sdk.Conversion("trial",1,"id","buy"),200);
                }
                var arms=call(root+"/experiments/"+study.get("id").asString(),a,null,200);
                assertEquals(1,arms.get(0).get("exposed").asInt()+arms.get(1).get("exposed").asInt());
                assertEquals(1,arms.get(0).get("converted").asInt()+arms.get(1).get("converted").asInt());
                call(root+"/keys/"+issued.get("id").asString()+"/revoke",a,Map.of(),200);
                call("/api/sdk/batch",secret,batch,401);
                call("/api/sdk/snapshot",secret,Map.of(),401);
                var publicKey=call(root+"/keys",a,new Sdk.Key(Sdk.Kind.PUBLIC,null),200);
                String browserKey=publicKey.get("key").asString();
                call("/api/sdk/batch",browserKey,batch,403);
                call("/api/sdk/snapshot",browserKey,Map.of(),403);
                var read=new Sdk.Batch(List.of("trial"),subject,false);
                assertFalse(call("/api/sdk/batch",browserKey,read,200).get("trial").has("rules"));
                String rotated=call(root+"/keys",a,new Sdk.Key(Sdk.Kind.PUBLIC,UUID.fromString(publicKey.get("id").asString())),200).get("key").asString();
                call("/api/sdk/batch",browserKey,read,401);
                call("/api/sdk/batch",rotated,read,200);
                var other=call("/api/workspace",b,null,200);
                assertTrue(other.get("organizations").isEmpty());
                call(org+"/invite",a,Map.of("account",other.get("account").asString(),"role","VIEWER"),200);
                call(org+"/accept",b,Map.of(),200);
                assertEquals(2,call(org+"/members",a,null,200).size());
                call(org+"/members",b,null,403);
                assertEquals(3,call("/api/v1/workspace",b,null,200).get("organizations").size());
                call(org+"/projects",b,name,403);
                call(flags+"/new-ui",b,edit,403);
                assertEquals(3,call("/api/workspace",b,null,200).get("organizations").size());
                String prod="/api/environments/"+call("/api/workspace",a,null,200).get("organizations").get(1).get("environment_id").asString();
                call(prod+"/reviews/policy",a,new Reviews.Policy(true),200);
                call(prod+"/flags/locked",a,edit,403);
                var proposal=new Reviews.Proposal("locked",0,config,"Initial rollout");
                var request=call(prod+"/reviews",a,proposal,200).get("id").asString();
                var decision=new Reviews.Verdict(true,"Reviewed");
                call(prod+"/reviews/"+request+"/decision",a,decision,403);
                call(prod+"/reviews/"+request+"/decision",b,decision,403);
                var c=call("/api/auth/register",null,Map.of("email","c@example.test","password",UUID.randomUUID().toString()),200).get("access").asString();
                var reviewer=call("/api/workspace",c,null,200).get("account").asString();
                call(org+"/invite",a,Map.of("account",reviewer,"role","RELEASE_MANAGER"),200);
                call(org+"/accept",c,Map.of(),200);
                var stale=call(prod+"/reviews",a,proposal,200).get("id").asString();
                var approve=HttpRequest.newBuilder(URI.create(base+prod+"/reviews/"+request+"/decision"))
                    .header("Authorization","Bearer "+c).header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(decision))).build();
                var statuses=new java.util.concurrent.ConcurrentSkipListSet<Integer>();
                race(()->statuses.add(http.send(approve,HttpResponse.BodyHandlers.discarding()).statusCode()));
                assertEquals(Set.of(200,404),statuses);
                call(prod+"/reviews/"+stale+"/decision",c,decision,404);
                call(prod+"/reviews/"+request+"/decision",c,decision,404);
                var plans=prod+"/releases";
                var planned=new Releases.Launch("locked",1,plan,due);
                call(plans,a,planned,403);
                var planId=call(plans+"/drafts",a,planned,200).get("id").asString();
                var reviewPath=plans+"/"+planId+"/review/";
                var draftToken=call(plans,a,null,200).get(0).get("review_token").asString();
                call(reviewPath+"SCHEDULE",a,Map.of("token",draftToken),400);
                call(reviewPath+"SUBMIT",a,Map.of("token",draftToken),200);
                var reviewToken=call(plans,c,null,200).get(0).get("review_token").asString();
                var verdict=Map.of("token",reviewToken,"comment","Check thresholds");
                call(reviewPath+"APPROVE",a,verdict,403);
                call(reviewPath+"APPROVE",b,verdict,403);
                call(reviewPath+"REJECT",c,verdict,200);
                for(int round=0;round<2;round++){
                    var previous=call(plans,a,null,200).get(0).get("review_token").asString();
                    call(reviewPath+"EDIT",a,Map.of("token",previous,"replacement",new Releases.Launch("locked",1,plan,due.plusSeconds(round))),200);
                    call(reviewPath+"SCHEDULE",a,Map.of("token",previous),409);
                    var token=call(plans,a,null,200).get(0).get("review_token").asString();
                    call(reviewPath+"SUBMIT",a,Map.of("token",token),200);
                    var pendingToken=call(plans,c,null,200).get(0).get("review_token").asString();
                    var approvePlan=HttpRequest.newBuilder(URI.create(base+reviewPath+"APPROVE"))
                        .header("Authorization","Bearer "+c).header("Content-Type","application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(Map.of("token",pendingToken,"comment","Checked rollout")))).build();
                    statuses.clear();
                    race(()->statuses.add(http.send(approvePlan,HttpResponse.BodyHandlers.discarding()).statusCode()));
                    assertEquals(Set.of(200,409),statuses);
                }
                var approvedToken=call(plans,a,null,200).get(0).get("review_token").asString();
                call(reviewPath+"SCHEDULE",a,Map.of("token",approvedToken),200);
                scheduler.activate(due.plusSeconds(2));
                var deployed=plans+"/"+planId;
                call(deployed+"/PAUSE",a,Map.of(),200);
                call(deployed+"/RESUME",a,Map.of(),200);
                call(deployed+"/ROLLBACK",a,Map.of(),200);
                assertEquals(2,jdbc.queryForObject("select count(*) from change_log where event='RELEASE_APPROVED' and actor=?",Integer.class,UUID.fromString(reviewer)));
                race(()->call(prod+"/reviews/emergency",a,new Reviews.Emergency(Set.of("locked"),"Incident"),200));
                assertEquals(4,call(prod+"/flags/locked/history",a,null,200).size());
                assertEquals("EMERGENCY_OVERRIDE",call(prod+"/flags/locked/evaluate",a,subject,200).get("reason").asString());
                var refresh=Map.of("refresh",login.get("refresh").asString());
                var updated=call("/api/auth/refresh",null,refresh,200);
                call("/api/workspace",updated.get("access").asString(),null,200);
                call("/api/auth/refresh",null,refresh,401);
                call("/api/workspace",updated.get("access").asString(),null,401);
                call("/api/workspace",login.get("access").asString(),null,401);
                var write=HttpRequest.newBuilder(URI.create(base+flags+"/concurrent")).header("Authorization","Bearer "+a)
                    .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(edit))).build();
                var first=http.sendAsync(write,HttpResponse.BodyHandlers.discarding());
                var second=http.sendAsync(write,HttpResponse.BodyHandlers.discarding());
                assertEquals(Set.of(200,409),Set.of(first.get().statusCode(),second.get().statusCode()));
                assertEquals(1,call(flags+"/concurrent/history",a,null,200).size());
                var advance=call(releases,a,new Releases.Launch("concurrent",1,plan,null),200).get("id").asString();
                for(int i=0;i<10;i++)call(releases+"/"+advance+"/events",a,new Releases.Measurement(UUID.randomUUID(),2,false,10),200);
                jdbc.update("update releases set due=now() where id=?",UUID.fromString(advance));
                race(()->{scheduler.tick();return null;});
                assertEquals(3,call(flags+"/concurrent/history",a,null,200).size());
                assertEquals(1,call(releases+"/"+advance+"/history",a,null,200).size());
                call(releases+"/"+advance+"/CANCEL",a,Map.of(),200);
                var manualPlan=new Guardrail(List.of(1000,5000,10000),60,10,.05,500,1,Guardrail.Action.PAUSE,false);
                var manualId=call(releases,a,new Releases.Launch("concurrent",3,manualPlan,null),200).get("id").asString();
                var manual=releases+"/"+manualId;
                call(manual+"/ADVANCE",a,Map.of(),400);
                call(manual+"/PAUSE",a,Map.of(),200);
                call(manual+"/PAUSE",a,Map.of(),400);
                call(manual+"/ADVANCE",a,Map.of(),400);
                call(manual+"/RESUME",a,Map.of(),200);
                call(manual+"/RESUME",a,Map.of(),400);
                for(int i=0;i<10;i++)call(manual+"/events",a,new Releases.Measurement(UUID.randomUUID(),4,false,20),200);
                jdbc.update("update releases set due=now() where id=?",UUID.fromString(manualId));
                scheduler.tick();
                assertEquals(4,call(flags+"/concurrent/history",a,null,200).size());
                call(manual+"/ADVANCE",a,Map.of(),200);
                call(manual+"/ADVANCE",a,Map.of(),400);
                call(manual+"/ROLLBACK",a,Map.of(),200);
                call(manual+"/ROLLBACK",a,Map.of(),400);
                assertEquals(6,call(flags+"/concurrent/history",a,null,200).size());
                var delivery=app.getBean(Delivery.class);
                delivery.deliver();
                var replay=jdbc.queryForObject("select max(id) from outbox where processed_at is not null",Long.class);
                CrashWorker.interrupt("outbox",replay.toString(),due,pg.getJdbcUrl(),pg.getUsername(),pg.getPassword(),
                    redis.getMappedPort(6379),delivery::deliver);
                var attempts=jdbc.queryForObject("select attempts from outbox where id=?",Integer.class,replay);
                tx.executeWithoutResult(status->{
                    jdbc.update("update outbox set processed_at=null,retry_at=now() where id=?",replay);
                    delivery.deliver();
                    assertEquals(attempts+1,jdbc.queryForObject("select attempts from outbox where id=?",Integer.class,replay));
                    status.setRollbackOnly();
                });
                assertEquals(attempts,jdbc.queryForObject("select attempts from outbox where id=?",Integer.class,replay));
                jdbc.update("update outbox set processed_at=null,retry_at=now() where id=?",replay);
                race(()->{delivery.deliver();return null;});
                assertEquals(attempts+1,jdbc.queryForObject("select attempts from outbox where id=?",Integer.class,replay));
                assertEquals(1,jdbc.queryForObject("select count(*) from notifications where event_id=?",Integer.class,replay));
                call("/api/auth/logout",a,Map.of(),200);
                call("/api/workspace",a,null,401);
                if(Boolean.getBoolean("flow.browser")){
                    var process=new ProcessBuilder("node","live.mjs",base).directory(new java.io.File("../frontend")).inheritIO().start();
                    if(!process.waitFor(200,java.util.concurrent.TimeUnit.SECONDS)){
                        process.destroy();
                        fail("Browser timeout");
                    }
                    assertEquals(0,process.exitValue());
                }
                var meters=app.getBean(io.micrometer.core.instrument.MeterRegistry.class);
                var bench=new HttpBench(meters);
                HttpBench.Request one=()->call("/api/sdk/batch",rotated,read,200);
                if(Boolean.getBoolean("flow.bench")){
                    bench.measure("Cold",30,1,()->jdbc.update("update environments set generation=gen_random_uuid() where id=?",UUID.fromString(env)),one);
                    bench.measure("Warm",60,1,one);
                    bench.measure("Concurrent",80,4,one);
                    bench.measure("Batch",40,1,()->call("/api/sdk/batch",rotated,new Sdk.Batch(List.of("new-ui","trial"),subject,false),200));
                }
                int rounds=Boolean.getBoolean("flow.bench")?3:1;
                var docker=DockerClientFactory.instance().client();
                for(int round=1;round<=rounds;round++){
                if(rounds>1){
                    bench.measure("Cold "+round,40,1,()->jdbc.update("update environments set generation=gen_random_uuid() where id=?",UUID.fromString(env)),one);
                    bench.measure("Warm "+round,80,1,one);
                    bench.measure("Concurrent "+round,80,4,one);
                }
                docker.pauseContainerCmd(redis.getContainerId()).exec();
                try{
                var failures=bench.value("read.failure");
                var bypass=bench.value("bypass");
                bench.measure("Initial detection "+round,1,1,one);
                int samples=rounds>1?60:2;
                bench.measure("Sustained outage "+round,samples,1,one);
                assertEquals(1,bench.value("read.failure")-failures);
                assertEquals(samples,bench.value("bypass")-bypass);
                var event=jdbc.queryForObject("select max(id) from outbox",Long.class);
                jdbc.update("update outbox set processed_at=null,attempts=0,retry_at=now() where id=?",event);
                app.getBean(Delivery.class).deliver();
                assertTrue(jdbc.queryForObject("select attempts>0 and failure is not null and processed_at is null from outbox where id=?",Boolean.class,event));
                }finally{docker.unpauseContainerCmd(redis.getContainerId()).exec();}
                var before=bench.value("hit");
                for(int i=0;i<40&&bench.value("hit")==before;i++){
                    Thread.sleep(150);
                    one.execute();
                }
                assertTrue(bench.value("hit")>before);
                race(()->{app.getBean(Delivery.class).deliver();return null;});
                if(Boolean.getBoolean("flow.bench")){
                    bench.measure("Redis recovered "+round,60,1,one);
                }
                }
                if(Boolean.getBoolean("flow.bench")){
                    redis.stop();
                    bench.measure("Redis unavailable",3,1,one);
                    bench.save();
                }
            }
        }
    }
}










