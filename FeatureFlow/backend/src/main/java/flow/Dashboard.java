package flow;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping({"/api/environments/{env}","/api/v1/environments/{env}"})
@Transactional
class Dashboard {
    final Flags flags;
    final JdbcTemplate db;
    Dashboard(Flags flags,JdbcTemplate db){this.flags=flags;this.db=db;}

    static void count(JdbcTemplate db,UUID env,String key,String source,Engine.Decision d){
        if(d.value()==null)return;
        db.update("""
            insert into evaluation_counts values(?,date_trunc('hour',now()),?,?,?,1,clock_timestamp())
            on conflict(environment_id,hour,flag_key,source,reason) do update
            set amount=evaluation_counts.amount+1,last_seen=clock_timestamp()
            """,env,key,source,d.reason());
    }
    @GetMapping("/overview")
    Map<String,Object> overview(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        var scope=flags.scope(env,jwt,false);
        var data=new LinkedHashMap<String,Object>();
        data.put("flags",flags.load(env));
        data.put("project",scope.project());
        data.put("hours",db.queryForList("""
            with buckets as (select generate_series(date_trunc('hour',now())-interval '23 hours',
                date_trunc('hour',now()),interval '1 hour') as bucket)
            select bucket,coalesce(sum(amount) filter(where source='SDK'),0) sdk,
                coalesce(sum(amount) filter(where source='PLAYGROUND'),0) playground
            from buckets left join evaluation_counts on hour=bucket and environment_id=?
            group by bucket order by bucket
            """,env));
        data.put("traffic",db.queryForList("""
            select flag_key,source,reason,sum(amount) total,max(last_seen) last_seen from evaluation_counts
            where environment_id=? group by flag_key,source,reason order by total desc limit 200
            """,env));
        data.put("activity",db.queryForList("""
            select id,at_time,actor,event,subject from change_log where environment_id=? order by id desc limit 100
            """,env));
        data.put("releases",db.queryForList("""
            select id,flag_key,stage,version,state,due,plan::text from releases
            where environment_id=? order by due desc limit 100
            """,env));
        data.put("windows",db.queryForList("""
            select r.flag_key,o.* from observations o join releases r on r.id=o.release_id
            where r.environment_id=? order by observed_at desc limit 100
            """,env));
        data.put("summary",db.queryForMap("""
            select (select count(*) from reviews where environment_id=? and state='PENDING')+
            (select count(*) from releases where environment_id=? and state='PENDING') pending,
            (select count(*) from experiments x where environment_id=? and not cancelled and ends>now()
             and x.version=(select max(r.version) from revisions r join flags f on f.id=r.flag_id
                where r.environment_id=x.environment_id and f.flag_key=x.flag_key)) studies,
            (select count(*) from outbox where environment_id=? and processed_at is null and not dead) queued,
            (select count(*) from outbox where environment_id=? and dead) dead,
            (select count(*) from releases where environment_id=? and state='ACTIVE') active
            """,env,env,env,env,env,env));
        return data;
    }

    @PostMapping("/releases/{id}/demo-failures")
    Map<String,Integer> simulateFailures(@PathVariable UUID env,@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt){
        var scope=flags.scope(env,jwt,false);
        if(scope.production()||scope.role().equals("VIEWER"))throw new ResponseStatusException(FORBIDDEN);
        var rows=db.queryForList("""
            select version,(plan->>'minimum')::int n from releases
            where environment_id=? and id=? and state='ACTIVE' for update
            """,env,id);
        if(rows.isEmpty())throw new ResponseStatusException(NOT_FOUND);
        int n=(Integer)rows.getFirst().get("n");
        Engine.check(n<=1000);
        if(Boolean.TRUE.equals(db.queryForObject("""
            select exists(select from measurements m join releases r on r.id=m.release_id
            where r.id=? and m.version=r.version and m.occurred>=r.window_start)
            """,Boolean.class,id)))throw new ResponseStatusException(CONFLICT);
        db.update("""
            insert into measurements(release_id,event_id,version,failed,latency_ms,synthetic)
            select ?,gen_random_uuid(),?,true,1500,true from generate_series(1,?)
            """,id,rows.getFirst().get("version"),n);
        db.update("insert into change_log(environment_id,actor,event,subject) values(?,?,'SYNTHETIC_FAILURES',?)",
            env,Tenants.user(jwt),id.toString());
        return Map.of("generated",n);
    }
}
