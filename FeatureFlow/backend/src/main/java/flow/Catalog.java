package flow;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import tools.jackson.databind.json.JsonMapper;
import static flow.Engine.*;

@RestController
@RequestMapping({"/api/environments/{env}","/api/v1/environments/{env}"})
@Transactional
class Catalog {
    final Flags flags;
    final JdbcTemplate db;
    final JsonMapper json;
    Catalog(Flags flags,JdbcTemplate db,JsonMapper json){this.flags=flags;this.db=db;this.json=json;}

    record Segment(String name,boolean any,List<Condition> conditions){}
    @PostMapping("/segments")
    void create(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Segment group){
        flags.scope(env,jwt,true);
        check(group.name!=null&&!group.name.isBlank()&&group.name.length()<=80&&group.conditions!=null&&
            !group.conditions.isEmpty()&&group.conditions.size()<=16);
        for(var c:group.conditions){check(c!=null);c.validate();}
        db.update("insert into segments values(?,?,?::jsonb,?,?)",env,group.name.strip(),
            json.writeValueAsString(group.conditions),group.any,Tenants.user(jwt));
    }

    @GetMapping("/segments")
    List<Segment> segments(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return db.query("select name,match_any,conditions from segments where environment_id=? order by name", 
            (rs,n)->new Segment(rs.getString(1),rs.getBoolean(2),Arrays.asList(json.readValue(rs.getString(3),Condition[].class))),env);
    }

    @GetMapping("/lifecycle")
    List<Map<String,Object>> lifecycle(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return db.queryForList("""
            with latest as (
             select distinct on (flag_id) flag_id,changed_at,config,version
             from revisions where environment_id=? order by flag_id,version desc
            )
            select f.flag_key,f.created_at,f.owner_id,r.changed_at,r.version,
             current_date-f.created_at::date age_days,
             usage.last_seen,
             coalesce(usage.last_seen,f.created_at)<now()-interval '90 days' inactive,
             exists(select from experiments x where x.environment_id=fenv.id and x.flag_key=f.flag_key
                and not x.cancelled and x.ends<=now()) study_ended,
             r.changed_at<now()-interval '30 days' and r.config->>'enabled'='true' and r.config->>'killed'='false'
                and r.config->'weights'->0->>'points'='10000' long_allocation,
             case when r.config->'metadata'->>'archived'='true' then 'ARCHIVED'
                  when (r.config->'metadata'->>'expires')::date<=current_date then 'EXPIRED'
                  when r.changed_at<now()-interval '90 days' then 'REVIEW_AGE'
                  when r.config->>'enabled'='true' and r.config->>'killed'='false'
                   and r.config->'weights'->0->>'points'='10000' then 'FULL_ALLOCATION'
                  else 'ACTIVE' end status
            from latest r join flags f on r.flag_id=f.id join environments fenv on fenv.id=?
            left join lateral (select max(last_seen) last_seen from evaluation_counts
                where environment_id=fenv.id and flag_key=f.flag_key) usage on true order by r.changed_at
            """,env,env);
    }
}
