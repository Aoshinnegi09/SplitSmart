package flow;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;
import static org.springframework.http.HttpStatus.*;
import static flow.Engine.*;

@RestController
@RequestMapping({"/api/environments/{env}/reviews","/api/v1/environments/{env}/reviews"})
@Transactional
class Reviews {
    private final Flags flags;
    private final JdbcTemplate db;
    private final JsonMapper json;
    Reviews(Flags flags,JdbcTemplate db,JsonMapper json){this.flags=flags;this.db=db;this.json=json;}
    record Proposal(String key,long version,Config config,String rationale){}
    record Verdict(boolean approve,String comment){}
    record Emergency(Set<String> keys,String reason){}
    record Policy(boolean required){}
    private void reason(String text){check(text!=null&&!text.isBlank()&&text.length()<=1000);}

    @GetMapping
    Map<String,Object> list(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        var scope=flags.scope(env,jwt,false);
        return Map.of("production",scope.production(),"role",scope.role(),"required",flags.reviewRequired(env),
            "entries",db.queryForList("""
            select id,flag_key,base,proposed::text,previous::text,requester,requested_at,rationale,state,reviewer,feedback,decided_at
            from reviews where environment_id=? order by requested_at desc limit 50
            """,env),"emergencies",db.queryForList("""
            select actor,reason,affected::text,created_at from emergency_actions where environment_id=? order by created_at desc limit 50
            """,env));
    }

    @PostMapping("/policy")
    void policy(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Policy policy){
        var scope=flags.scope(env,jwt,true);
        if(!scope.production()||!scope.role().equals("OWNER"))throw new ResponseStatusException(FORBIDDEN);
        if(policy.required&&Boolean.TRUE.equals(db.queryForObject(
            "select exists(select from releases where environment_id=? and state in ('ACTIVE','PAUSED','SCHEDULED'))",Boolean.class,env)))
            throw new ResponseStatusException(CONFLICT);
        db.update("update environments set review_required=? where id=?",policy.required,env);
    }

    @PostMapping
    Map<String,UUID> propose(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Proposal input){
        var scope=flags.scope(env,jwt,true);
        reason(input.rationale);
        check(input.key!=null&&input.key.matches("[a-z][a-z0-9-]{0,79}")&&input.config!=null);
        var all=flags.load(env);
        var old=all.get(input.key);
        if(input.version!=(old==null?0:old.version()))throw new ResponseStatusException(CONFLICT);
        check(old==null||old.config().type()==input.config.type());
        all.put(input.key,new Snapshot(input.version+1,input.config));
        new Engine(scope.project().toString(),env.toString(),all);
        var id=UUID.randomUUID();
        db.update("""
            insert into reviews(id,environment_id,flag_key,base,proposed,previous,requester,rationale)
            values(?,?,?,?,?::jsonb,?::jsonb,?,?)
            """,id,env,input.key,input.version,json.writeValueAsString(input.config),
            old==null?null:json.writeValueAsString(old.config()),Tenants.user(jwt),input.rationale);
        return Map.of("id",id);
    }

    @PostMapping("/{id}/decision")
    void decide(@PathVariable UUID env,@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt,@RequestBody Verdict verdict){
        var scope=flags.scope(env,jwt,true);
        if(scope.role().equals("DEVELOPER"))throw new ResponseStatusException(FORBIDDEN);
        reason(verdict.comment);
        var rows=db.queryForList("select * from reviews where environment_id=? and id=? and state='PENDING' for update",env,id);
        if(rows.isEmpty())throw new ResponseStatusException(NOT_FOUND);
        var row=rows.getFirst();
        if(Tenants.user(jwt).equals(row.get("requester")))throw new ResponseStatusException(FORBIDDEN);
        if(verdict.approve){
            var edit=new Flags.Edit((Long)row.get("base"),json.readValue(row.get("proposed").toString(),Config.class));
            flags.publish(env,(String)row.get("flag_key"),edit,Tenants.user(jwt),scope);
        }
        db.update("update reviews set state=?,reviewer=?,feedback=?,decided_at=now() where id=?",
            verdict.approve?"APPROVED":"REJECTED",Tenants.user(jwt),verdict.comment,id);
    }

    @PostMapping("/emergency")
    void disable(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Emergency input){
        var scope=flags.scope(env,jwt,true);
        if(scope.role().equals("DEVELOPER"))throw new ResponseStatusException(FORBIDDEN);
        reason(input.reason);
        check(input.keys!=null&&!input.keys.isEmpty()&&input.keys.size()<=50);
        var all=flags.load(env);
        Map<String,Long> versions=new TreeMap<>();
        for(var key:input.keys){
            var old=all.get(key);
            if(old==null)throw new ResponseStatusException(NOT_FOUND);
            var c=old.config();
            if(c.killed())continue;
            var killed=new Config(c.name(),c.type(),c.enabled(),true,c.salt(),c.variations(),c.off(),c.fallback(),
                c.requires(),c.individuals(),c.rules(),c.weights(),c.experiment(),c.metadata());
            flags.publish(env,key,new Flags.Edit(old.version(),killed),Tenants.user(jwt),scope);
            versions.put(key,old.version()+1);
        }
        if(versions.isEmpty())return;
        db.update("insert into emergency_actions(id,environment_id,actor,reason,affected) values(?,?,?,?,?::jsonb)",
            UUID.randomUUID(),env,Tenants.user(jwt),input.reason,json.writeValueAsString(versions));
    }
}

