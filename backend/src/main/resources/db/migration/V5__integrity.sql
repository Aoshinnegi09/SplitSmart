alter table teams drop constraint teams_currency_check;
alter table teams add constraint supported_currency check(currency in ('INR','USD','EUR'));
alter table teams add column description text not null default '';
alter table teams add column icon text not null default 'Users';
create function preserve_history() returns trigger language plpgsql as $$
begin
 raise exception 'Financial history is immutable' using errcode='23514';
end $$;
do $$
declare relation text;
begin
 foreach relation in array array['events','transfers','postings','resolutions','personal'] loop
 execute format('create trigger immutable before update or delete or truncate on %I for each statement execute function preserve_history()',relation);
 end loop;
end $$;
create table budget_alerts(
 budget uuid references personal,
 threshold integer check(threshold in (80,100)),
 primary key(budget,threshold)
);
create index personal_period on personal(person,day,kind);
create index posting_person on postings(person,event);
create index sessions_person on sessions(person);
create index event_type on events(team,kind);
alter table sessions add column family uuid not null default gen_random_uuid();
create table spent_refresh(digest text primary key,family uuid not null,expires timestamptz not null);
create index expired_refresh on spent_refresh(expires);