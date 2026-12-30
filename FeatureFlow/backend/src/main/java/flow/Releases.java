package flow;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.scheduling.annotation.Scheduled;
import tools.jackson.databind.json.JsonMapper;
import static org.springframework.http.HttpStatus.*;
import static flow.Engine.*;

@RestController
@RequestMapping({"/api/environments/{env}/releases","/api/v1/environments/{env}/releases"})
@Transactional
class Releases {
    private final Flags flags;
    private final JdbcTemplate db;
    private final JsonMapper json;
    Releases(Flags flags,JdbcTemplate db,JsonMapper json){this.flags=flags;this.db=db;this.json=json;}
    record Launch(String key,long version,Guardrail plan,java.time.Instant startAt){}
    record Measurement(UUID id,long version,boolean failed,int latencyMs,Boolean converted,Boolean sdkHealthy){
        Measurement(UUID id,long version,boolean failed,int latencyMs){this(id,version,failed,latencyMs,null,null);}
    }
    record Release(UUID id,UUID env,String key,UUID actor,Config baseline,Guardrail plan,int stage,long version,
                   String state,int breaches,boolean due){}
    enum Command {PAUSE,RESUME,ADVANCE,ROLLBACK,CANCEL}

    private Config stage(Config c,int points){
        return new Config(c.name(),c.type(),true,false,c.salt(),c.variations(),c.off(),c.fallback(),c.requires(),
            c.individuals(),c.rules(),List.of(new Weight(c.weights().getFirst().variation(),points)),false,c.metadata());
    }

    @PostMapping
    Map<String,UUID> launch(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Launch launch){
        var scope=flags.scope(env,jwt,true);
        if(flags.reviewRequired(env))throw new ResponseStatusException(FORBIDDEN);
        check(launch.plan!=null&&launch.key!=null);
        launch.plan.validate();
        var old=flags.load(env).get(launch.key);
        if(old==null)throw new ResponseStatusException(NOT_FOUND);
        var c=old.config();
        check(!c.archived()&&!c.killed()&&!c.experiment()&&c.weights().size()==1&&!c.weights().getFirst().variation().equals(c.fallback()));
        var actor=Tenants.user(jwt);
        if(old.version()!=launch.version)throw new ResponseStatusException(CONFLICT);
        if(launch.startAt!=null){
            check(launch.startAt.isAfter(java.time.Instant.now()));
            var id=UUID.randomUUID();
            db.update("""
                insert into releases(id,environment_id,flag_key,actor,baseline,plan,version,due,state)
                values(?,?,?,?,?::jsonb,?::jsonb,?,?,'SCHEDULED')
                """,id,env,launch.key,actor,json.writeValueAsString(c),json.writeValueAsString(launch.plan),
                launch.version,java.sql.Timestamp.from(launch.startAt));
            return Map.of("id",id);
        }
        var next=flags.publish(env,launch.key,new Flags.Edit(launch.version,stage(c,launch.plan.stages().getFirst())),actor,scope);
        var id=UUID.randomUUID();
        db.update("""
            insert into releases(id,environment_id,flag_key,actor,baseline,plan,version,due)
            values(?,?,?,?,?::jsonb,?::jsonb,?,now()+?*interval '1 second')
            """,id,env,launch.key,actor,json.writeValueAsString(c),json.writeValueAsString(launch.plan),next.version(),launch.plan.seconds());
        return Map.of("id",id);
    }

    enum ReviewAction {SUBMIT,APPROVE,REJECT,EDIT,SCHEDULE,CANCEL}
    record ReviewInput(UUID token,String comment,Launch replacement){}

    private Config validateDraft(UUID env,Launch draft){
        check(draft!=null&&draft.key!=null&&draft.plan!=null&&draft.startAt!=null&&draft.startAt.isAfter(java.time.Instant.now()));
        draft.plan.validate();
        var old=flags.load(env).get(draft.key);
        if(old==null||old.version()!=draft.version)throw new ResponseStatusException(CONFLICT);
        var c=old.config();
        check(!c.archived()&&!c.killed()&&!c.experiment()&&c.weights().size()==1&&
            !c.weights().getFirst().variation().equals(c.fallback()));
        return c;
    }

    @PostMapping("/drafts")
    Map<String,UUID> draft(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Launch input){
        flags.scope(env,jwt,true);
        var config=validateDraft(env,input);
        var id=UUID.randomUUID();
        db.update("""
            insert into releases(id,environment_id,flag_key,actor,baseline,plan,version,due,state)
            values(?,?,?,?,?::jsonb,?::jsonb,?,?,'DRAFT')
            """,id,env,input.key,Tenants.user(jwt),json.writeValueAsString(config),json.writeValueAsString(input.plan),
            input.version,java.sql.Timestamp.from(input.startAt));
        return Map.of("id",id);
    }

    @PostMapping("/{id}/review/{action}")
    void review(@PathVariable UUID env,@PathVariable UUID id,@PathVariable ReviewAction action,
            @AuthenticationPrincipal Jwt jwt,@RequestBody ReviewInput input){
        flags.scope(env,jwt,false);
        var r=lock(env,id);
        var scope=flags.scope(env,jwt,true);
        var user=Tenants.user(jwt);
        var row=db.queryForMap("select review_token,due,reviewer from releases where id=?",id);
        if(!row.get("review_token").equals(input.token))throw new ResponseStatusException(CONFLICT);
        check(Set.of("DRAFT","PENDING","APPROVED","REJECTED").contains(r.state));
        boolean deciding=action==ReviewAction.APPROVE||action==ReviewAction.REJECT;
        if(deciding){
            if(user.equals(r.actor)||scope.role().equals("DEVELOPER"))throw new ResponseStatusException(FORBIDDEN);
            check(r.state.equals("PENDING")&&input.comment!=null&&!input.comment.isBlank()&&input.comment.length()<=1000);
        }else if(!user.equals(r.actor)&&!(action==ReviewAction.CANCEL&&Set.of("OWNER","ADMIN").contains(scope.role())))
            throw new ResponseStatusException(FORBIDDEN);
        if(action==ReviewAction.EDIT){
            var draft=input.replacement;
            check(draft!=null&&r.key.equals(draft.key));
            var c=validateDraft(env,draft);
            db.update("""
                update releases set plan=?::jsonb,baseline=?::jsonb,version=?,due=?,state='DRAFT',reviewer=null,
                review_comment=null,review_token=gen_random_uuid(),decision_actor=? where id=?
                """,json.writeValueAsString(draft.plan),json.writeValueAsString(c),draft.version,
                java.sql.Timestamp.from(draft.startAt),user,id);
            return;
        }
        if(action!=ReviewAction.CANCEL&&action!=ReviewAction.REJECT){
            if(flags.load(env).get(r.key).version()!=r.version||
                !((java.sql.Timestamp)row.get("due")).toInstant().isAfter(java.time.Instant.now()))
                throw new ResponseStatusException(CONFLICT);
        }
        String next=switch(action){
            case SUBMIT -> {check(r.state.equals("DRAFT"));yield "PENDING";}
            case APPROVE -> "APPROVED";
            case REJECT -> "REJECTED";
            case SCHEDULE -> {check(r.state.equals("APPROVED")&&row.get("reviewer")!=null);yield "SCHEDULED";}
            case CANCEL -> "CANCELLED";
            default -> throw new ResponseStatusException(BAD_REQUEST);
        };
        db.update("""
            update releases set state=?,review_token=gen_random_uuid(),decision_actor=?,
            reviewer=case when ? then ? else reviewer end,review_comment=case when ? then ? else review_comment end
            where id=?
            """,next,user,deciding,user,deciding,input.comment,id);
    }

    @GetMapping
    List<Map<String,Object>> list(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return db.queryForList("""
            select id,flag_key,stage,version,state,breaches,due,plan::text,review_token,review_comment,actor,reviewer,
                actor=? as mine from releases
            where environment_id=? order by due desc limit 100
            """,Tenants.user(jwt),env);
    }

    @GetMapping("/{id}/history")
    List<Map<String,Object>> history(@PathVariable UUID env,@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return db.queryForList("""
            select o.* from observations o join releases r on o.release_id=r.id
            where r.environment_id=? and r.id=? order by observed_at desc limit 100
            """,env,id);
    }

    @PostMapping("/{id}/events")
    void ingest(@PathVariable UUID env,@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt,@RequestBody Measurement input){
        var scope=flags.scope(env,jwt,false);
        if(scope.role().equals("VIEWER")||scope.production()&&scope.role().equals("DEVELOPER"))throw new ResponseStatusException(FORBIDDEN);
        check(input.id!=null&&input.latencyMs>=0&&input.latencyMs<=600000);
        if(!Boolean.TRUE.equals(db.queryForObject("""
            select exists(select from releases where environment_id=? and id=? and version=? and state='ACTIVE')
            """,Boolean.class,env,id,input.version)))throw new ResponseStatusException(NOT_FOUND);
        db.update("""
            insert into measurements(release_id,event_id,version,failed,latency_ms,converted,sdk_healthy)
            values(?,?,?,?,?,?,?) on conflict do nothing
            """,id,input.id,input.version,input.failed,input.latencyMs,input.converted,input.sdkHealthy);
    }

    private Release lock(UUID env,UUID id){
        var rows=db.query("""
            select *,due<=now() ready from releases where environment_id=? and id=? for update
            """,(rs,n)->new Release(id,env,rs.getString("flag_key"),rs.getObject("actor",UUID.class),
                json.readValue(rs.getString("baseline"),Config.class),json.readValue(rs.getString("plan"),Guardrail.class),
                rs.getInt("stage"),rs.getLong("version"),rs.getString("state"),rs.getInt("breaches"),rs.getBoolean("ready")),env,id);
        if(rows.isEmpty())throw new ResponseStatusException(NOT_FOUND);
        return rows.getFirst();
    }

    @PostMapping("/{id}/{command}")
    void control(@PathVariable UUID env,@PathVariable UUID id,@PathVariable Command command,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        var r=lock(env,id);
        var scope=flags.scope(env,jwt,true);
        boolean active=r.state.equals("ACTIVE");
        check(active||r.state.equals("PAUSED")||r.state.equals("SCHEDULED")&&command==Command.CANCEL);
        if(command==Command.CANCEL){
            db.update("update releases set state='CANCELLED',actor=? where id=?",Tenants.user(jwt),id);
            return;
        }
        if(flags.load(env).get(r.key).version()!=r.version)throw new ResponseStatusException(CONFLICT);
        switch(command){
            case PAUSE -> {check(active);state(id,"PAUSED");}
            case RESUME -> {check(!active);reset(r,r.stage,r.version,0);}
            case ADVANCE -> {
                check(active);
                if(r.due)observe(r,scope,Tenants.user(jwt),true);
                else {
                    check(!r.plan.automatic()&&r.stage+1<r.plan.stages().size()&&Boolean.TRUE.equals(db.queryForObject(
                        "select coalesce((select result='HEALTHY' from observations where release_id=? and version=? and observed_at>=?::timestamptz order by observed_at desc limit 1),false)",
                        Boolean.class,r.id,r.version,java.sql.Timestamp.from(java.time.Instant.now().minusSeconds(r.plan.seconds())))));
                    var config=stage(r.baseline,r.plan.stages().get(r.stage+1));
                    var next=flags.publish(r.env,r.key,new Flags.Edit(r.version,config),Tenants.user(jwt),scope);
                    reset(r,r.stage+1,next.version(),0);
                }
            }
            case ROLLBACK -> rollback(r,scope,Tenants.user(jwt));
            default -> throw new ResponseStatusException(BAD_REQUEST);
        }
    }

    private void state(UUID id,String state){db.update("update releases set state=? where id=?",state,id);}
    private void reset(Release r,int stage,long version,int breaches){
        db.update("""
            update releases set state='ACTIVE',stage=?,version=?,breaches=?,window_start=now(),
            due=now()+?*interval '1 second' where id=?
            """,stage,version,breaches,r.plan.seconds(),r.id);
    }
    private void rollback(Release r,Flags.Scope scope,UUID actor){
        flags.publish(r.env,r.key,new Flags.Edit(r.version,r.baseline),actor,scope);
        state(r.id,"ROLLED_BACK");
    }

    @Scheduled(fixedDelay=2000)
    public void startDue(){activate(java.time.Instant.now());}

    public void activate(java.time.Instant now){
        var rows=db.queryForList("""
            select id,environment_id from releases where state='SCHEDULED' and due<=?
            order by due,id limit 1 for update skip locked
            """,java.sql.Timestamp.from(now));
        if(rows.isEmpty())return;
        var row=rows.getFirst();
        var r=lock((UUID)row.get("environment_id"),(UUID)row.get("id"));
        Flags.Scope scope;
        try{scope=flags.scope(r.env,r.actor,true);}
        catch(ResponseStatusException denied){state(r.id,"CANCELLED");return;}
        var reviewer=db.queryForObject("select reviewer from releases where id=?",UUID.class,r.id);
        if(reviewer!=null){
            try{
                if(reviewer.equals(r.actor)||flags.scope(r.env,reviewer,true).role().equals("DEVELOPER")){
                    state(r.id,"CANCELLED");return;
                }
            }catch(ResponseStatusException denied){state(r.id,"CANCELLED");return;}
        }
        if((flags.reviewRequired(r.env)&&reviewer==null)||flags.load(r.env).get(r.key).version()!=r.version){
            state(r.id,"CANCELLED");
            return;
        }
        var config=stage(r.baseline,r.plan.stages().getFirst());
        var next=flags.publish(r.env,r.key,new Flags.Edit(r.version,config),r.actor,scope);
        reset(r,0,next.version(),0);
    }

    @Scheduled(fixedDelay=5000)
    public void tick(){
        var rows=db.queryForList("""
            select id,environment_id,actor from releases where state='ACTIVE' and due<=now()
            order by due limit 1 for update skip locked
            """);
        if(rows.isEmpty())return;
        var row=rows.getFirst();
        var r=lock((UUID)row.get("environment_id"),(UUID)row.get("id"));
        Flags.Scope scope;
        try{scope=flags.scope(r.env,r.actor,true);}
        catch(ResponseStatusException denied){state(r.id,"PAUSED");return;}
        if(flags.load(r.env).get(r.key).version()!=r.version){state(r.id,"CANCELLED");return;}
        observe(r,scope,r.actor,r.plan.automatic());
    }

    private void observe(Release r,Flags.Scope scope,UUID actor,boolean advance){
        var metrics=db.queryForMap("""
            select count(*) n,avg(m.converted::int)::float8 conversions,avg((not m.sdk_healthy)::int)::float8 sdk_errors,coalesce(bool_or(m.synthetic),false) synthetic,coalesce(avg(m.failed::int),0)::float8 errors,
            coalesce(percentile_cont(0.95) within group(order by latency_ms),0) latency
            from measurements m join releases r on m.release_id=r.id
            where r.id=? and m.version=r.version and m.occurred>=r.window_start and m.occurred<now()
            """,r.id);
        long count=(Long)metrics.get("n");
        double errors=(Double)metrics.get("errors"),p95=(Double)metrics.get("latency");
        var result=r.plan.assess(count,errors,p95,r.breaches);
        db.update("insert into observations values(?,now(),?,?,?,?,?,?,?,?)",r.id,r.version,count,
            count==0?null:errors,count==0?null:p95,result.name(),metrics.get("synthetic"),metrics.get("conversions"),metrics.get("sdk_errors"));
        switch(result){
            case ROLLBACK -> rollback(r,scope,actor);
            case PAUSE -> state(r.id,"PAUSED");
            case HEALTHY -> {
                if(r.stage+1==r.plan.stages().size()){state(r.id,"COMPLETED");return;}
                if(!advance){reset(r,r.stage,r.version,0);return;}
                var config=stage(r.baseline,r.plan.stages().get(r.stage+1));
                var next=flags.publish(r.env,r.key,new Flags.Edit(r.version,config),actor,scope);
                reset(r,r.stage+1,next.version(),0);
            }
            default -> reset(r,r.stage,r.version,result==Guardrail.Outcome.BREACH?r.breaches+1:0);
        }
    }
}




