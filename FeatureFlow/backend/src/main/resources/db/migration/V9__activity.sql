create table evaluation_counts (
 environment_id uuid references environments, hour timestamptz, flag_key varchar(80),
 source text, reason text, amount bigint not null, last_seen timestamptz not null,
 primary key(environment_id,hour,flag_key,source,reason)
);
alter table measurements add column synthetic boolean not null default false;
alter table observations add column synthetic boolean not null default false;
create table change_log (
 id bigint generated always as identity primary key, environment_id uuid references environments,
 at_time timestamptz not null default clock_timestamp(), actor uuid, event text not null, subject text not null
);
create index change_log_latest on change_log(environment_id,id desc);
create function release_change() returns trigger language plpgsql as $$
begin
 if tg_op='INSERT' or old.state<>new.state or old.stage<>new.stage then
  insert into change_log(environment_id,actor,event,subject)
   values(new.environment_id,new.actor,'RELEASE_'||new.state,new.flag_key||' · stage '||(new.stage+1));
 end if;
 return new;
end $$;
create trigger release_change after insert or update on releases for each row execute function release_change();
create table hook_settings(environment_id uuid primary key references environments,
 mode text check(mode in ('OFF','LOCAL','HTTPS')), changed_at timestamptz default now());
create table hook_queue(event_id bigint primary key references change_log, mode text not null,
 attempts int not null default 0, due timestamptz default now(), status text default 'QUEUED',
 response int);
create index hook_due on hook_queue(due) where status='QUEUED';
create function enqueue_hook() returns trigger language plpgsql as $$
begin
 insert into hook_queue(event_id,mode) select new.id,mode from hook_settings
 where environment_id=new.environment_id and mode<>'OFF';
 return new;
end $$;
create trigger enqueue_hook after insert on change_log for each row execute function enqueue_hook();
