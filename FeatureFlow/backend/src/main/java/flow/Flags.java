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
@RequestMapping({"/api/environments/{env}/flags","/api/v1/environments/{env}/flags"})
@Transactional
class Flags {
    final JdbcTemplate db;
    final JsonMapper json;
    final Delivery delivery;
    Flags(JdbcTemplate db,JsonMapper json,Delivery delivery){this.delivery=delivery;this.db=db;this.json=json;}
    record Scope(UUID project,String role,boolean production){}
    record Edit(long version,Config config){}
    record Simulation(Config proposed,List<Subject> sample){}
    record Diff(Decision before,Decision after){}

    Scope scope(UUID env,Jwt jwt,boolean write){return scope(env,Tenants.user(jwt),write);}
    @Transactional(noRollbackFor=ResponseStatusException.class)
    Scope scope(UUID env,UUID actor,boolean write){
        var rows=db.query("""
            select p.id,m.role,e.production from environments e join projects p on p.id=e.project_id
            join memberships m on m.organization_id=p.organization_id
            where e.id=? and m.account_id=? and not p.archived for share of m,p
            """,(rs,n)->new Scope(rs.getObject(1,UUID.class),rs.getString(2),rs.getBoolean(3)),env,actor);
        if(rows.isEmpty())throw new ResponseStatusException(NOT_FOUND);
        var scope=rows.getFirst();
        if(write){
            if(scope.role.equals("VIEWER")||scope.production&&scope.role.equals("DEVELOPER"))
                throw new ResponseStatusException(FORBIDDEN);
            db.queryForObject("select id from environments where id=? for update",UUID.class,env);
        }
        return scope;
    }

    Map<String,Snapshot> load(UUID env){
        Map<String,Snapshot> result=new TreeMap<>();
        db.query("""
            select distinct on (r.flag_id) f.flag_key,r.version,r.config from revisions r
            join flags f on f.id=r.flag_id where r.environment_id=? order by r.flag_id,r.version desc
            """,rs->{result.put(rs.getString(1),new Snapshot(rs.getLong(2),json.readValue(rs.getString(3),Config.class)));},env);
        return result;
    }

    @GetMapping("/changes")
    List<Map<String,Object>> changes(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        scope(env,jwt,false);
        return db.queryForList("select event_id,flag_key,version,published_at from notifications where environment_id=? order by event_id desc limit 50",env);
    }

    @GetMapping
    Map<String,Snapshot> list(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        scope(env,jwt,false);
        return load(env);
    }

    @GetMapping("/{key}/history")
    List<Snapshot> history(@PathVariable UUID env,@PathVariable String key,@AuthenticationPrincipal Jwt jwt){
        scope(env,jwt,false);
        return db.query("""
            select version,config from revisions join flags on flags.id=flag_id
            where environment_id=? and flag_key=? order by version desc limit 100
            """,(rs,n)->new Snapshot(rs.getLong(1),json.readValue(rs.getString(2),Config.class)),env,key);
    }

    boolean reviewRequired(UUID env){
        return Boolean.TRUE.equals(db.queryForObject("select review_required from environments where id=?",Boolean.class,env));
    }

    @PostMapping("/{key}")
    Snapshot save(@PathVariable UUID env,@PathVariable String key,@AuthenticationPrincipal Jwt jwt,@RequestBody Edit edit,
        @RequestHeader(value="Idempotency-Key",required=false) UUID requestId){
        var s=scope(env,jwt,true);
        if(reviewRequired(env))throw new ResponseStatusException(FORBIDDEN);
        check(key.matches("[a-z][a-z0-9-]{0,79}")&&edit.config!=null);
        if(edit.config.killed())throw new ResponseStatusException(FORBIDDEN);
        if(requestId!=null){
            var previous=db.queryForList("select flag_key=? and payload=?::jsonb from requests where actor=? and environment_id=? and request_id=?",
                Boolean.class,key,json.writeValueAsString(edit),Tenants.user(jwt),env,requestId);
            if(!previous.isEmpty()){
                if(!previous.getFirst())throw new ResponseStatusException(CONFLICT);
                return new Snapshot(edit.version+1,edit.config);
            }
            db.update("insert into requests values(?,?,?,?,?::jsonb)",Tenants.user(jwt),env,requestId,key,json.writeValueAsString(edit));
        }
        return publish(env,key,edit,Tenants.user(jwt),s);
    }

    Snapshot publish(UUID env,String key,Edit edit,UUID actor,Scope s){
        var all=load(env);
        var old=all.get(key);
        if((old==null?0:old.version())!=edit.version)throw new ResponseStatusException(CONFLICT);
        check(old==null||old.config().type()==edit.config.type());
        var next=new Snapshot(edit.version+1,edit.config);
        all.put(key,next);
        new Engine(s.project.toString(),env.toString(),all);
        db.update("insert into flags(id,project_id,flag_key,owner_id) values(?,?,?,?) on conflict do nothing",
            UUID.randomUUID(),s.project,key,actor);
        var id=db.queryForObject("select id from flags where project_id=? and flag_key=?",UUID.class,s.project,key);
        db.update("insert into revisions(environment_id,flag_id,version,config,actor) values(?,?,?,?::jsonb,?)",
            env,id,next.version(),json.writeValueAsString(edit.config),actor);
        db.update("insert into outbox(environment_id,flag_id,version) values(?,?,?)",env,id,next.version());
        db.update("update environments set generation=gen_random_uuid() where id=?",env);
        db.update("update reviews set state='STALE',decided_at=now() where environment_id=? and flag_key=? and state='PENDING' and base<?",env,key,next.version());
        db.update("insert into change_log(environment_id,actor,event,subject) values(?,?,?,?)",
            env,actor,edit.config.killed()?"EMERGENCY_OVERRIDE":"FLAG_REVISION",key+" v"+next.version());
        return next;
    }

    @PostMapping("/{key}/evaluate")
    Decision evaluate(@PathVariable UUID env,@PathVariable String key,@AuthenticationPrincipal Jwt jwt,@RequestBody Subject user){
        var scope=scope(env,jwt,false);
        var result=new Engine(scope.project.toString(),env.toString(),delivery.cached(env,()->load(env))).evaluate(key,user);
        Dashboard.count(db,env,key,"PLAYGROUND",result);
        return result;
    }

    @PostMapping("/{key}/simulate")
    Map<String,Object> simulate(@PathVariable UUID env,@PathVariable String key,@AuthenticationPrincipal Jwt jwt,@RequestBody Simulation input){
        var scope=scope(env,jwt,false);
        check(input.proposed!=null&&input.sample!=null&&!input.sample.isEmpty()&&input.sample.size()<=500);
        var all=load(env);
        var before=new Engine(scope.project.toString(),env.toString(),all);
        all.put(key,new Snapshot(all.containsKey(key)?all.get(key).version()+1:1,input.proposed));
        var after=new Engine(scope.project.toString(),env.toString(),all);
        var diffs=input.sample.stream().map(u->new Diff(before.evaluate(key,u),after.evaluate(key,u))).toList();
        int changed=(int)diffs.stream().filter(d->!Objects.equals(d.before.value(),d.after.value())).count();
        var impact=after.impact(key);
        return Map.of("sample",diffs,"dependents",impact,"changed",changed,"risk",Risk.assess(scope.production,impact.size(),changed,diffs.size()));
    }
}






