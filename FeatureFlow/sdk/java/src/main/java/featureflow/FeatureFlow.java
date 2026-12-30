package featureflow;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class FeatureFlow implements AutoCloseable {
    public record Subject(String id,Map<String,String> attributes){}
    private record Saved(long time,JsonNode data){}
    private final Map<String,Saved> cache=Collections.synchronizedMap(new LinkedHashMap<>());
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build();
    private final JsonMapper json=new JsonMapper();
    private final URI base;
    private final String secret;
    private volatile boolean closed,healthy;

    public FeatureFlow(URI base,String key){
        if(!"https".equals(base.getScheme())&&!Set.of("127.0.0.1","localhost").contains(base.getHost()))
            throw new IllegalArgumentException("HTTPS required");
        this.base=base.resolve("/api/sdk/");
        this.secret=Objects.requireNonNull(key);
    }
    public boolean healthy(){return healthy&&!closed;}
    public void close(){closed=true;http.close();cache.clear();}

    private JsonNode send(String path,String body){
        if(closed)return null;
        var request=HttpRequest.newBuilder(base.resolve(path)).timeout(Duration.ofMillis(1500))
            .header("Content-Type","application/json").header("X-FeatureFlow-Key",secret)
            .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        for(int i=0;i<3&&!closed;i++){
            try{
                if(i>0)Thread.sleep(100L<<(i-1));
                var response=http.send(request,HttpResponse.BodyHandlers.ofString());
                if(response.statusCode()/100==2){
                    var value=json.readTree(path.equals("convert")?"true":response.body());
                    healthy=true;
                    return value;
                }
                if(response.statusCode()<500){cache.clear();break;}
            }catch(InterruptedException e){Thread.currentThread().interrupt();break;}
            catch(java.io.IOException|tools.jackson.core.JacksonException e){healthy=false;}
        }
        healthy=false;
        return null;
    }

    public JsonNode batch(List<String> keys,Subject subject,boolean expose){
        var body=json.writeValueAsString(Map.of("keys",keys,"subject",subject,"expose",expose));
        var data=send("batch",body);
        synchronized(cache){
            if(closed)return json.createObjectNode();
            if(data!=null){
                if(cache.size()>=128)cache.remove(cache.keySet().iterator().next());
                cache.put(body,new Saved(System.nanoTime(),data.deepCopy()));
                return data;
            }
            var saved=cache.get(body);
            return saved!=null&&System.nanoTime()-saved.time<60_000_000_000L?saved.data.deepCopy():json.createObjectNode();
        }
    }

    public boolean getBoolean(String key,Subject subject,boolean fallback){
        var n=batch(List.of(key),subject,false).path(key).path("value");
        return n.isBoolean()?n.asBoolean():fallback;
    }
    public String getString(String key,Subject subject,String fallback){
        var n=batch(List.of(key),subject,false).path(key).path("value");
        return n.isString()?n.asString():fallback;
    }
    public double getNumber(String key,Subject subject,double fallback){
        var n=batch(List.of(key),subject,false).path(key).path("value");
        return n.isNumber()?n.asDouble():fallback;
    }
    public boolean convert(String key,long version,String visitor,String metric){
        return send("convert",json.writeValueAsString(Map.of("key",key,"version",version,"visitor",visitor,"metric",metric)))!=null;
    }
}
