package flow;

import java.util.*;
import java.time.Instant;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import static org.springframework.http.HttpStatus.*;

@RestController
class Updates {
    private final JdbcTemplate db;
    private final Flags flags;
    private final Semaphore slots=new Semaphore(32);
    private final Map<SseEmitter,Subscription> subscriptions=new ConcurrentHashMap<>();
    private record Subscription(UUID env,UUID account,UUID session,Instant expires,Set<Long> recent){}
    Updates(JdbcTemplate db,Flags flags){this.db=db;this.flags=flags;}

    @GetMapping(value={"/api/environments/{env}/updates","/api/v1/environments/{env}/updates"},produces="text/event-stream")
    SseEmitter open(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt) throws IOException {
        flags.scope(env,jwt,false);
        if(!slots.tryAcquire())throw new ResponseStatusException(TOO_MANY_REQUESTS);
        var stream=new SseEmitter(65000L);
        var sub=new Subscription(env,Tenants.user(jwt),UUID.fromString(jwt.getId()),jwt.getExpiresAt(),new HashSet<>());
        subscriptions.put(stream,sub);
        stream.onCompletion(()->remove(stream));
        stream.onTimeout(()->remove(stream));
        stream.onError(error->remove(stream));
        try{stream.send(SseEmitter.event().comment("connected"));}
        catch(IOException|IllegalStateException e){remove(stream);throw e;}
        return stream;
    }

    @GetMapping({"/api/environments/{env}/feed","/api/v1/environments/{env}/feed"})
    List<Map<String,Object>> poll(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return events(env);
    }

    private List<Map<String,Object>> events(UUID env){
        return db.queryForList("""
            select * from (
              (select event_id,flag_key,version,published_at,'FLAG' as kind from notifications
               where environment_id=? order by published_at desc,event_id desc limit 50)
              union all
              (select -id,subject,0,at_time,event from change_log
               where environment_id=? and event_topic(event)<>'CONFIGURATION' order by id desc limit 50)
            ) changes order by published_at desc,event_id desc limit 50
            """,env,env);
    }

    private void remove(SseEmitter stream){
        if(subscriptions.remove(stream)!=null)slots.release();
    }

    @Scheduled(fixedDelay=3000)
    public void broadcast(){
        subscriptions.forEach((stream,sub)->{
            try{
                if(!sub.expires.isAfter(Instant.now())||!Boolean.TRUE.equals(db.queryForObject("""
                    select exists(select from environments e join projects p on e.project_id=p.id
                    join memberships m on m.organization_id=p.organization_id
                    join sessions s on s.account_id=m.account_id
                    where e.id=? and not p.archived and m.account_id=? and s.id=? and s.expires_at>now())
                    """,Boolean.class,sub.env,sub.account,sub.session))){
                    remove(stream);stream.complete();return;
                }
                var events=events(sub.env);
                Set<Long> seen=new HashSet<>();
                for(var row:events.reversed()){
                    long id=(Long)row.get("event_id");
                    seen.add(id);
                    if(sub.recent.add(id))stream.send(SseEmitter.event().id(Long.toString(id)).name(id>0?"flag":"activity").data(row));
                }
                sub.recent.retainAll(seen);
                stream.send(SseEmitter.event().comment("alive"));
            }catch(IOException|IllegalStateException e){remove(stream);}
        });
    }
}
