package featureflow;

import java.net.URI;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import tools.jackson.databind.json.JsonMapper;

public final class Offline implements AutoCloseable {
    record Weight(int points,Object value){}
    record Flag(long version,String salt,Object fallback,List<Weight> weights,Target target){}
    record Snapshot(int schema,String project,String environment,long revision,Map<String,Flag> flags){}
    private final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor(
        Thread.ofPlatform().daemon(true).factory());
    private final JsonMapper json=new JsonMapper();
    private final HttpClient http;
    private final HttpRequest request;
    private volatile Snapshot current;
    private volatile boolean closed;

    private final long ttl;
    private volatile long refreshed;
    public Offline(URI base,String key,Duration interval){
        this(base,key,interval,Duration.ofMinutes(5));
    }
    public Offline(URI base,String key,Duration interval,Duration maxAge){
        ttl=maxAge.toNanos();
        if(ttl<=0)throw new IllegalArgumentException();
        if(!key.startsWith("SERVER_")||interval.toMillis()<1000||base.getHost()==null||
           !("https".equals(base.getScheme())||("http".equals(base.getScheme())&&
            Set.of("localhost","127.0.0.1").contains(base.getHost()))))throw new IllegalArgumentException();
        request=HttpRequest.newBuilder(base.resolve("/api/sdk/snapshot")).timeout(Duration.ofMillis(1500))
            .header("X-FeatureFlow-Key",key).header("X-Flow-Context","true").POST(HttpRequest.BodyPublishers.noBody()).build();
        http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();
        timer.scheduleWithFixedDelay(this::refresh,interval.toMillis(),interval.toMillis(),TimeUnit.MILLISECONDS);
    }

    private boolean valid(Snapshot s){
        if(s.schema!=1||s.project.isBlank()||s.environment.isBlank()||s.revision<0)return false;
        if(current!=null&&(!current.project.equals(s.project)||!current.environment.equals(s.environment)||
            s.revision<current.revision))return false;
        for(var item:s.flags.entrySet()){
            var f=item.getValue();
            var old=current==null?null:current.flags.get(item.getKey());
            if(!item.getKey().matches("[a-z][a-z0-9-]{0,79}")||f.version<=0||f.version>s.revision||
                old!=null&&old.version>f.version||f.salt==null||f.fallback==null)return false;
            long total=0;
            for(var w:f.weights)if(w.points<0||(total+=w.points)>10000||w.value==null)return false;
        }
        return true;
    }

    public synchronized boolean refresh(){
        for(int i=0;i<2&&!closed;i++){
            try{
                var response=http.send(request,HttpResponse.BodyHandlers.ofByteArray());
                int status=response.statusCode();
                if(status==401||status==403){current=null;return false;}
                if(status>=500)continue;
                if(status!=200)return false;
                var next=json.readValue(response.body(),Snapshot.class);
                if(!valid(next))return false;
                if(current==null||current.revision!=next.revision)current=next;
                refreshed=System.nanoTime();
                return true;
            }catch(InterruptedException e){Thread.currentThread().interrupt();return false;}
            catch(java.io.IOException e){ /* one transport retry */ }
            catch(RuntimeException invalid){return false;}
        }
        return false;
    }

    static int bucket(String... parts){
        try{
            var hash=MessageDigest.getInstance("SHA-256");
            for(var part:parts){
                var bytes=part.getBytes(StandardCharsets.UTF_8);
                hash.update(ByteBuffer.allocate(4).putInt(bytes.length).array());
                hash.update(bytes);
            }
            return (int)(Integer.toUnsignedLong(ByteBuffer.wrap(hash.digest()).getInt())%10000);
        }catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
    }

    public <T> T get(String key,String id,Class<T> type,T fallback){
        return get(key,id,Map.of(),type,fallback);
    }
    public <T> T get(String key,String id,Map<String,String> attributes,Class<T> type,T fallback){
        long last=refreshed;
        var s=current;
        if(System.nanoTime()-last>=ttl||attributes==null||attributes.size()>64||
            attributes.values().stream().anyMatch(v->v==null||v.length()>256))return fallback;
        if(closed||s==null||id==null||id.isBlank()||id.length()>256)return fallback;
        var f=s.flags.get(key);
        if(f==null)return fallback;
        int b=bucket(s.project,s.environment,key,f.salt,id);
        Object value=f.fallback;
        for(var w:f.weights)if((b-=w.points)<0){value=w.value;break;}
        if(f.target!=null){
            var attrs=new HashMap<>(attributes);
            attrs.put("userId",id);
            try{value=f.target.variations().get(Target.resolve(s,key,attrs,new HashMap<>()));}
            catch(RuntimeException invalid){return fallback;}
        }
        if(!type.isInstance(value))return fallback;
        return type.cast(value instanceof Map||value instanceof List?json.convertValue(value,Object.class):value);
    }

    public synchronized void close(){
        closed=true;
        current=null;
        timer.shutdownNow();
        http.close();
    }
}
