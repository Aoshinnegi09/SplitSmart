package flow;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import static flow.Engine.*;

@RestController
@Transactional
class Sdk {
    private final Flags flags;
    private final JdbcTemplate db;
    private final Delivery delivery;
    Sdk(Flags flags,JdbcTemplate db,Delivery delivery){this.flags=flags;this.db=db;this.delivery=delivery;}
    enum Kind {SERVER,PUBLIC}
    record Key(Kind kind,UUID replace){}
    record Client(UUID project,UUID env,Kind kind){}
    record Target(Map<String,Object> variations,String off,String fallback,Map<String,String> requires,
                  Map<String,String> individuals,List<Rule> rules,List<Weight> weights){}
    record LocalFlag(long version,String salt,Object fallback,List<LocalWeight> weights,Target target){}
    record LocalWeight(int points,Object value){}

    @PostMapping({"/api/sdk/snapshot","/api/v1/sdk/snapshot"})
    Map<String,Object> snapshot(@RequestHeader("X-FeatureFlow-Key") String token,
            @RequestHeader(value="X-Flow-Context",defaultValue="false") boolean context,
            jakarta.servlet.http.HttpServletRequest request){
        if(request.getHeader("Origin")!=null||request.getHeader("Sec-Fetch-Site")!=null)
            throw new ResponseStatusException(FORBIDDEN);
        var client=client(token);
        if(client.kind!=Kind.SERVER)throw new ResponseStatusException(FORBIDDEN);
        var items=new TreeMap<String,LocalFlag>();
        long revision=0;
        for(var entry:flags.load(client.env).entrySet()){
            var snapshot=entry.getValue();
            revision=Math.addExact(revision,snapshot.version());
            var c=snapshot.config();
            boolean off=c.killed()||c.archived()||!c.enabled();
            // Omit decisions that require context or exposure accounting.
            if(!off&&(c.experiment()||!context&&(!c.individuals().isEmpty()||!c.requires().isEmpty()||!c.rules().isEmpty())))continue;
            Target target=null;
            if(context)target=off?new Target(Map.of(c.off(),c.variations().get(c.off())),c.off(),c.off(),Map.of(),Map.of(),List.of(),List.of()):
                new Target(c.variations(),c.off(),c.fallback(),c.requires(),c.individuals(),c.rules(),c.weights());
            var weights=off?List.<LocalWeight>of():c.weights().stream()
                .map(w->new LocalWeight(w.points(),c.variations().get(w.variation()))).toList();
            items.put(entry.getKey(),new LocalFlag(snapshot.version(),c.salt(),
                c.variations().get(off?c.off():c.fallback()),weights,target));
        }
        return Map.of("schema",1,"project",client.project,"environment",client.env,"revision",revision,"flags",items);
    }

    record Batch(List<String> keys,Subject subject,boolean expose){}
    record Value(Object value,long version){}
    record Conversion(String key,long version,String visitor,String metric){}

    @GetMapping({"/api/environments/{env}/keys","/api/v1/environments/{env}/keys"})
    List<Map<String,Object>> list(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return db.queryForList("select id,kind,created_at from sdk_keys where environment_id=? and not revoked",env);
    }

    @PostMapping({"/api/environments/{env}/keys","/api/v1/environments/{env}/keys"})
    Map<String,Object> create(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Key key){
        var scope=flags.scope(env,jwt,true);
        if(!Set.of("OWNER","ADMIN").contains(scope.role()))throw new ResponseStatusException(FORBIDDEN);
        check(key.kind!=null);
        if(key.replace!=null)revoke(env,jwt,key.replace);
        byte[] secret=new byte[32];
        new java.security.SecureRandom().nextBytes(secret);
        String token=key.kind.name()+"_"+Base64.getUrlEncoder().withoutPadding().encodeToString(secret);
        var id=UUID.randomUUID();
        db.update("insert into sdk_keys(id,environment_id,digest,kind) values(?,?,?,?)",id,env,Identity.digest(token),key.kind.name());
        return Map.of("id",id,"key",token);
    }

    @PostMapping({"/api/environments/{env}/keys/{id}/revoke","/api/v1/environments/{env}/keys/{id}/revoke"})
    void revoke(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        var scope=flags.scope(env,jwt,true);
        if(!Set.of("OWNER","ADMIN").contains(scope.role()))throw new ResponseStatusException(FORBIDDEN);
        if(db.update("update sdk_keys set revoked=true where environment_id=? and id=? and not revoked",env,id)==0)
            throw new ResponseStatusException(NOT_FOUND);
    }

    private Client client(String token){
        var clients=db.query("""
            select p.id,e.id,k.kind from sdk_keys k join environments e on k.environment_id=e.id
            join projects p on p.id=e.project_id where k.digest=? and not k.revoked and not p.archived
            """,(rs,n)->new Client(rs.getObject(1,UUID.class),rs.getObject(2,UUID.class),Kind.valueOf(rs.getString(3))),Identity.digest(token));
        if(clients.isEmpty())throw new ResponseStatusException(UNAUTHORIZED);
        return clients.getFirst();
    }

    @PostMapping({"/api/sdk/batch","/api/v1/sdk/batch"})
    Map<String,Value> batch(@RequestHeader("X-FeatureFlow-Key") String token,@RequestBody Batch batch){
        var c=client(token);
        check(batch.keys!=null&&!batch.keys.isEmpty()&&batch.keys.size()<=100&&batch.subject!=null);
        if(c.kind==Kind.PUBLIC&&batch.expose)throw new ResponseStatusException(FORBIDDEN);
        check(batch.keys.stream().noneMatch(Objects::isNull));
        var engine=new Engine(c.project.toString(),c.env.toString(),delivery.cached(c.env,()->flags.load(c.env)));
        Map<String,Value> result=new TreeMap<>();
        for(var key:new TreeSet<>(batch.keys)){
            check(key!=null&&key.matches("[a-z][a-z0-9-]{0,79}"));
            var decision=engine.evaluate(key,batch.subject);
            if(decision.value()==null)continue;
            Dashboard.count(db,c.env,key,"SDK",decision);
            result.put(key,new Value(decision.value(),decision.version()));
            if(batch.expose&&decision.reason().equals("EXPERIMENT_ASSIGNMENT")){
                db.update("""
                    insert into exposures(experiment_id,visitor,variation)
                    select id,?,? from experiments where environment_id=? and flag_key=? and version=?
                    and not cancelled and ends>now() on conflict do nothing
                    """,Identity.digest(c.env+"|"+batch.subject.id()),decision.variation(),c.env,key,decision.version());
            }
        }
        return result;
    }

    @PostMapping({"/api/sdk/convert","/api/v1/sdk/convert"})
    void convert(@RequestHeader("X-FeatureFlow-Key") String token,@RequestBody Conversion event){
        var c=client(token);
        if(c.kind!=Kind.SERVER)throw new ResponseStatusException(FORBIDDEN);
        check(event.visitor!=null&&!event.visitor.isBlank()&&event.visitor.length()<=256);
        int rows=db.update("""
            update exposures e set converted=coalesce(e.converted,now()) from experiments x
            where e.experiment_id=x.id and x.environment_id=? and x.flag_key=? and x.version=?
            and x.metric=? and e.visitor=? and not x.cancelled and x.ends>now()
            and x.version=(select max(r.version) from revisions r join flags f on f.id=r.flag_id
                where r.environment_id=x.environment_id and f.flag_key=x.flag_key)
            """,c.env,event.key,event.version,event.metric,Identity.digest(c.env+"|"+event.visitor));
        if(rows==0)throw new ResponseStatusException(NOT_FOUND);
    }
}

