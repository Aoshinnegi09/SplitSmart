alter table hook_settings add column topics text not null default 'ALL';

create function event_topic(kind text) returns text immutable language sql as $$
 select case when kind in ('RELEASE_ROLLED_BACK','RELEASE_PAUSED','EMERGENCY_OVERRIDE','SAFETY_ALERT') then 'SAFETY'
             when kind like 'REVIEW_%' or kind in ('RELEASE_PENDING','RELEASE_APPROVED','RELEASE_REJECTED') then 'REVIEWS'
             when kind like 'RELEASE_%' then 'ROLLOUTS'
             when kind like 'EXPERIMENT_%' then 'EXPERIMENTS'
             else 'CONFIGURATION' end
$$;
create or replace function enqueue_hook() returns trigger language plpgsql as $$
begin
 insert into hook_queue(event_id,mode)
 select new.id,mode from hook_settings where environment_id=new.environment_id and mode<>'OFF'
   and (topics='ALL' or event_topic(new.event)=any(string_to_array(topics,',')));
 return new;
end $$;

create function review_activity() returns trigger language plpgsql as $$
begin
 if tg_op='INSERT' or old.state<>new.state then
    insert into change_log(environment_id,actor,event,subject)
     values(new.environment_id,coalesce(new.reviewer,new.requester),'REVIEW_'||new.state,new.flag_key);
 end if;
 return new;
end $$;
create trigger review_activity after insert or update on reviews for each row execute function review_activity();

create function experiment_activity() returns trigger language plpgsql as $$
begin
 if tg_op='INSERT' or old.cancelled<>new.cancelled then
   insert into change_log(environment_id,event,subject)
   values(new.environment_id,case when new.cancelled then 'EXPERIMENT_CANCELLED' else 'EXPERIMENT_STARTED' end,new.flag_key);
 end if;
 return new;
end $$;
create trigger experiment_activity after insert or update on experiments for each row execute function experiment_activity();

create function safety_activity() returns trigger language plpgsql as $$
begin
 if new.result in ('ALERT','BREACH','PAUSE','ROLLBACK') then
    insert into change_log(environment_id,event,subject)
      select environment_id,'SAFETY_ALERT',flag_key||' · '||new.result from releases where id=new.release_id;
 end if;
 return new;
end $$;
create trigger safety_activity after insert on observations for each row execute function safety_activity();
create index measurement_age on measurements(occurred);

alter table measurements add column converted boolean,add column sdk_healthy boolean;
alter table observations add column conversion_rate float8,add column sdk_error_rate float8;
