create table security_events(
 id bigint generated always as identity primary key,
 occurred timestamptz not null default clock_timestamp(),
 correlation uuid not null,
 actor uuid references account,
 action varchar(48) not null,
 status integer not null check(status between 100 and 599)
);
create index security_actor_time on security_events(actor,occurred desc);
create trigger immutable before update or delete or truncate on security_events
 for each statement execute function preserve_history();

create table private_categories(
 id uuid primary key default gen_random_uuid(),
 person uuid not null references account,
 name text not null check(length(trim(name)) between 1 and 50),
 archived boolean not null default false,
 unique(person,id)
);
create unique index unique_category on private_categories(person,lower(name));
alter table personal add column category_id uuid;
alter table personal add foreign key(person,category_id) references private_categories(person,id);
create index timeline_paging on events(team,created desc,id desc);
create index expense_period on events(team,(body->'entry'->>'date')) where kind='EXPENSE';
create index alerts_paging on alerts(person,created desc,id desc);
create index personal_paging on personal(person,created desc,id desc);