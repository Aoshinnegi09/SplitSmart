package flow;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping({"/api/environments/{env}/hooks","/api/v1/environments/{env}/hooks"})
@Transactional
class Hooks {
    private final Flags flags;
    private final JdbcTemplate db;
    private final JsonMapper json;
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2))
        .followRedirects(HttpClient.Redirect.NEVER).build();
    private final byte[] demoKey=new byte[32];
    private final String destination=System.getenv("FLOW_HOOK_URL");
    private final String environment=System.getenv("FLOW_HOOK_ENVIRONMENT");
    private final String secret=System.getenv("FLOW_HOOK_SECRET");

    Hooks(Flags flags,JdbcTemplate db,JsonMapper json){
        this.flags=flags;this.db=db;this.json=json;
        new SecureRandom().nextBytes(demoKey);
    }

    enum Mode {OFF,LOCAL,HTTPS}
    enum Topic {SAFETY,REVIEWS,ROLLOUTS,EXPERIMENTS,CONFIGURATION}
    record Settings(Mode mode,Set<Topic> topics){
        Settings(Mode mode){this(mode,null);}
    }
    private final String previousSecret=System.getenv("FLOW_HOOK_PREVIOUS_SECRET");

    // Operator-provided literal public IPv4 only. No DNS lookup, redirects or user URLs.
    static boolean allowed(String value){
        if(value==null)return false;
        try{
            URI uri=URI.create(value);
            if(!"https".equals(uri.getScheme())||uri.getHost()==null||uri.getRawUserInfo()!=null||
                uri.getRawQuery()!=null||uri.getFragment()!=null||uri.getPort()!=-1&&uri.getPort()!=443)return false;
            String[] parts=uri.getHost().split("[.]",-1);
            if(parts.length!=4)return false;
            int[] ip=new int[4];
            for(int i=0;i<4;i++){
                if(!parts[i].matches("0|[1-9][0-9]{0,2}"))return false;
                ip[i]=Integer.parseInt(parts[i]);
                if(ip[i]>255)return false;
            }
            int a=ip[0],b=ip[1],c=ip[2];
            return a>0&&a<224&&a!=10&&a!=127&&!(a==100&&b>=64&&b<=127)&&
                !(a==169&&b==254)&&!(a==172&&b>=16&&b<=31)&&
                !(a==192&&(b==0||b==168||b==88&&c==99))&&
                !(a==198&&(b==18||b==19||b==51&&c==100))&&!(a==203&&b==0&&c==113)&&
                !(a==168&&b==63&&c==129&&ip[3]==16);
        }catch(IllegalArgumentException invalid){return false;}
    }
    boolean configured(UUID env){
        return env.toString().equals(environment)&&allowed(destination)&&secret!=null&&secret.length()>=32;
    }
    static byte[] sign(byte[] key,String message){
        try{
            var mac=Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key,"HmacSHA256"));
            return mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        }catch(GeneralSecurityException e){throw new IllegalStateException(e);}
    }
    @GetMapping
    Map<String,Object> history(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        var scope=flags.scope(env,jwt,false);
        var modes=db.queryForList("select mode from hook_settings where environment_id=?",String.class,env);
        var topics=db.queryForList("select topics from hook_settings where environment_id=?",String.class,env);
        return Map.of("topics",topics.isEmpty()?"ALL":topics.getFirst(),"mode",modes.isEmpty()?"OFF":modes.getFirst(),"configured",configured(env),
            "editable",Set.of("ADMIN","OWNER").contains(scope.role()),
            "deliveries",db.queryForList("""
                select q.event_id,q.mode,q.attempts,q.status,q.response,l.event,l.at_time
                from hook_queue q join change_log l on q.event_id=l.id
                where l.environment_id=? order by q.event_id desc limit 50
                """,env));
    }
    @PostMapping
    void configure(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Settings settings){
        var scope=flags.scope(env,jwt,true);
        if(!Set.of("ADMIN","OWNER").contains(scope.role()))throw new ResponseStatusException(FORBIDDEN);
        Engine.check(settings.mode!=null&&(settings.mode!=Mode.HTTPS||configured(env)));
        db.update("""
            insert into hook_settings(environment_id,mode,topics) values(?,?,?) on conflict(environment_id)
            do update set mode=excluded.mode,topics=excluded.topics,changed_at=now()
            """,env,settings.mode.name(),topics(settings));
        db.update("""
            update hook_queue q set status='CANCELLED' from change_log l
            where q.event_id=l.id and l.environment_id=? and q.status='QUEUED' and
             (q.mode<>? or (?<>'ALL' and not (event_topic(l.event)=any(string_to_array(?,',')))))
            """,env,settings.mode.name(),topics(settings),topics(settings));
        db.update("insert into change_log(environment_id,actor,event,subject) values(?,?,'HOOK_MODE',?)",
            env,Tenants.user(jwt),settings.mode.name());
    }

    static String topics(Settings input){
        if(input.topics==null)return "ALL";
        Engine.check(!input.topics.isEmpty()&&input.topics.stream().allMatch(Objects::nonNull));
        return String.join(",",input.topics.stream().map(Enum::name).sorted().toList());
    }

    @Scheduled(fixedDelay=2500)
    public void send(){
        var rows=db.queryForList("""
            select l.id,l.event,l.subject,l.environment_id,q.mode,q.attempts from hook_queue q
            join change_log l on l.id=q.event_id join environments e on e.id=l.environment_id
            join projects p on p.id=e.project_id join hook_settings h on h.environment_id=e.id
            where not p.archived and q.status='QUEUED' and q.due<=now() and h.mode=q.mode
            order by q.due,q.event_id limit 1 for update of q skip locked
            """);
        if(rows.isEmpty())return;
        var row=rows.getFirst();
        var env=(UUID)row.get("environment_id");
        boolean local="LOCAL".equals(row.get("mode"));
        int n=1+(Integer)row.get("attempts"),code=0;
        if(local||configured(env)){
            String body=json.writeValueAsString(Map.of("id",row.get("id"),"environment",env,
                "event",row.get("event"),"subject",row.get("subject")));
            String timestamp=Long.toString(Instant.now().getEpochSecond());
            String payload=timestamp+"."+body;
            byte[] signature=sign(local?demoKey:secret.getBytes(StandardCharsets.UTF_8),payload);
            if(local)code=MessageDigest.isEqual(signature,sign(demoKey,timestamp+"."+body))?204:401;
            else {
                var request=HttpRequest.newBuilder(URI.create(destination)).timeout(Duration.ofSeconds(4))
                    .header("Content-Type","application/json").header("X-Flow-Timestamp",timestamp)
                    .header("X-Flow-Signature",HexFormat.of().formatHex(signature))
                    .POST(HttpRequest.BodyPublishers.ofString(body));
                if(previousSecret!=null&&previousSecret.length()>=32)
                    request.header("X-Flow-Previous-Signature",HexFormat.of().formatHex(sign(previousSecret.getBytes(StandardCharsets.UTF_8),payload)));
                try{code=http.send(request.build(),HttpResponse.BodyHandlers.discarding()).statusCode();}
                catch(java.io.IOException failure){code=0;}
                catch(InterruptedException e){Thread.currentThread().interrupt();return;}
            }
        }
        String state=code>=200&&code<300?"DELIVERED":n>=5?"FAILED":"QUEUED";
        db.update("update hook_queue set attempts=?,status=?,response=?,due=now()+?*interval '1 second' where event_id=?",
            n,state,code,1<<n,row.get("id"));
    }
}
