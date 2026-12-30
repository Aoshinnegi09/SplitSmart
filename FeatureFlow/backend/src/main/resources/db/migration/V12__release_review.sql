alter table releases add column reviewer uuid references accounts,
 add column review_token uuid not null default gen_random_uuid(),
 add column review_comment text,
 add column decision_actor uuid references accounts;

create or replace function release_change() returns trigger language plpgsql as $$
begin
 if tg_op='INSERT' or old.state<>new.state or old.stage<>new.stage or old.review_token<>new.review_token then
  insert into change_log(environment_id,actor,event,subject)
   values(new.environment_id,case when tg_op='UPDATE' and old.review_token<>new.review_token
       then new.decision_actor else new.actor end,'RELEASE_'||new.state,
       new.flag_key||' · stage '||(new.stage+1)||' · '||new.id||' · v'||new.version);
 end if;
 return new;
end $$;
create index evaluation_recency on evaluation_counts(environment_id,flag_key,last_seen desc);
