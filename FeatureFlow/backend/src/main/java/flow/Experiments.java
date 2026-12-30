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
@RequestMapping({"/api/environments/{env}/experiments","/api/v1/environments/{env}/experiments"})
@Transactional
class Experiments {
    final Flags flags;
    final JdbcTemplate db;
    Experiments(Flags flags,JdbcTemplate db){this.flags=flags;this.db=db;}
    record Study(String key,long version,String name,String hypothesis,String metric,int minimum,int hours){}
    record Arm(String variation,int points,long exposed,long converted,Double rate,Double lower,Double upper){}
    static Arm arm(String name,long n,long successes){return arm(name,n,successes,0);}
    static Arm arm(String name,long n,long successes,int points){
        if(n==0)return new Arm(name,points,0,0,null,null,null);
        double p=(double)successes/n,z=1.96,adjustment=z*z/n;
        double midpoint=(p+adjustment/2)/(1+adjustment);
        double radius=z*Math.sqrt((p*(1-p)+adjustment/4)/n)/(1+adjustment);
        return new Arm(name,points,n,successes,p,Math.max(0,midpoint-radius),Math.min(1,midpoint+radius));
    }

    @PostMapping
    Map<String,UUID> start(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt,@RequestBody Study study){
        flags.scope(env,jwt,true);
        check(study.name!=null&&!study.name.isBlank()&&study.name.length()<=100&&study.hypothesis!=null&&
            !study.hypothesis.isBlank()&&study.hypothesis.length()<=2000&&study.metric!=null&&!study.metric.isBlank()&&
            study.metric.length()<=100&&study.minimum>=10&&study.hours>0&&study.hours<=8760&&study.key!=null);
        var s=flags.load(env).get(study.key);
        check(s!=null&&s.version()==study.version&&!s.config().archived()&&s.config().enabled()&&!s.config().killed()&&s.config().experiment());
        UUID id=UUID.randomUUID();
        db.update("""
            insert into experiments(id,environment_id,flag_key,version,name,hypothesis,metric,minimum,ends)
            values(?,?,?,?,?,?,?,?,now()+?*interval '1 hour')
            """,id,env,study.key,study.version,study.name,study.hypothesis,study.metric,study.minimum,study.hours);
        return Map.of("id",id);
    }

    @GetMapping
    List<Map<String,Object>> list(@PathVariable UUID env,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return db.queryForList("""
            select x.*,case when cancelled then 'CANCELLED' when ends<=now() then 'ENDED'
            when version<>(select max(r.version) from revisions r join flags f on f.id=r.flag_id
            where r.environment_id=x.environment_id and f.flag_key=x.flag_key) then 'SUPERSEDED'
            else 'ACTIVE' end status from experiments x where environment_id=? order by started desc limit 100
            """,env);
    }

    @PostMapping("/{id}/cancel")
    void cancel(@PathVariable UUID env,@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,true);
        if(db.update("update experiments set cancelled=true where environment_id=? and id=? and ends>now()",env,id)==0)
            throw new ResponseStatusException(NOT_FOUND);
    }

    @GetMapping("/{id}")
    List<Arm> results(@PathVariable UUID env,@PathVariable UUID id,@AuthenticationPrincipal Jwt jwt){
        flags.scope(env,jwt,false);
        return db.query("""
            select w.item->>'variation' arm,count(e.visitor) n,count(e.converted) conversions,(w.item->>'points')::int
            from experiments x join revisions r on r.environment_id=x.environment_id and r.version=x.version
            join flags f on f.id=r.flag_id and f.flag_key=x.flag_key
            cross join lateral jsonb_array_elements(r.config->'weights') with ordinality w(item,idx)
            left join exposures e on e.experiment_id=x.id and e.variation=w.item->>'variation'
            where x.id=? and x.environment_id=? group by w.idx,w.item order by w.idx
            """,(rs,n)->arm(rs.getString(1),rs.getLong(2),rs.getLong(3),rs.getInt(4)),id,env);
    }
}


