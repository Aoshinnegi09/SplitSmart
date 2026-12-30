package flow;

import java.util.*;
import java.time.Duration;
import java.util.function.Supplier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import io.micrometer.core.instrument.MeterRegistry;

@Service
@EnableScheduling
class Delivery {
    private final JdbcTemplate db;
    @org.springframework.beans.factory.annotation.Value("${flow.cache.ttl-seconds:120}")
    private int ttl=120;
    @org.springframework.beans.factory.annotation.Value("${flow.telemetry.retention-days:0}")
    private int retentionDays;

    @Scheduled(fixedDelay=3600000,initialDelay=60000)
    @Transactional
    public void prune(){
        if(retentionDays<2||retentionDays>36500)return;
        db.update("""
            delete from evaluation_counts where ctid in
            (select ctid from evaluation_counts where hour<now()-?*interval '1 day'
             order by hour limit 1000 for update skip locked)
            """,retentionDays);
        db.update("""
            delete from measurements where ctid in
            (select m.ctid from measurements m join releases r on r.id=m.release_id
             where m.occurred<now()-?*interval '1 day' and r.state in ('COMPLETED','CANCELLED','ROLLED_BACK')
             order by m.occurred limit 1000 for update of m skip locked)
            """,retentionDays);
    }
    private final CacheGate gate=new CacheGate(System::nanoTime);
    private final StringRedisTemplate redis;
    private final JsonMapper json;
    private final MeterRegistry metrics;
    Delivery(JdbcTemplate db,StringRedisTemplate redis,JsonMapper json,MeterRegistry metrics){
        this.db=db;this.redis=redis;this.json=json;this.metrics=metrics;
    }

    Map<String,Engine.Snapshot> cached(UUID env,Supplier<Map<String,Engine.Snapshot>> source){
        UUID generation=db.queryForObject("select generation from environments where id=?",UUID.class,env);
        if(!gate.enter()){
            metrics.counter("flow.cache.bypass").increment();
            return source.get();
        }
        
        String key="flow:config:"+env+":"+generation;
        try{
            String value=redis.opsForValue().get(key);
            gate.success();
            if(value!=null){
                var flags=json.readValue(value,new TypeReference<Map<String,Engine.Snapshot>>(){});
                metrics.counter("flow.cache.hit").increment();
                return flags;
            }
        }catch(DataAccessException|tools.jackson.core.JacksonException e){
            if(e instanceof DataAccessException)gate.failed();
            metrics.counter("flow.cache.read.failure").increment();
            return source.get();
        }
        metrics.counter("flow.cache.miss").increment();
        var flags=source.get();
        try{redis.opsForValue().set(key,json.writeValueAsString(flags),Duration.ofSeconds(Math.clamp(ttl,1,86400)));}
        catch(DataAccessException e){gate.failed();metrics.counter("flow.cache.write.failure").increment();}
        return flags;
    }

    @Scheduled(fixedDelay=2000)
    @Transactional
    public void deliver(){
        var batch=db.queryForList("""
            select o.id,o.environment_id,o.version,f.flag_key,o.attempts from outbox o join flags f on f.id=o.flag_id
            where not dead and processed_at is null and retry_at<=now() order by o.id limit 16
            for update of o skip locked
            """);
        for(var row:batch){
            long id=(Long)row.get("id");
            try{
                redis.convertAndSend("flow:changes:"+row.get("environment_id"),Long.toString(id));
            }catch(DataAccessException e){
                int attempt=(Integer)row.get("attempts")+1;
                db.update("""
                    update outbox set attempts=?,dead=?,retry_at=now()+? * interval '1 second',failure=? where id=?
                    """,attempt,attempt>=8,1<<attempt,e.getClass().getSimpleName(),id);
                continue;
            }
            db.update("""
                insert into notifications(event_id,environment_id,flag_key,version) values(?,?,?,?) on conflict do nothing
                """,id,row.get("environment_id"),row.get("flag_key"),row.get("version"));
            db.update("update outbox set processed_at=now(),attempts=attempts+1,failure=null where id=?",id);
        }
    }
}
