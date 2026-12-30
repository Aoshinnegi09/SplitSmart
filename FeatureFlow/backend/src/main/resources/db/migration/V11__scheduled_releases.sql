drop index single_release;
create unique index single_release on releases(environment_id,flag_key)
 where state in ('ACTIVE','PAUSED','SCHEDULED');
create index scheduled_launch on releases(due) where state='SCHEDULED';
