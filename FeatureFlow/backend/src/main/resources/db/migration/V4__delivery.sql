alter table environments add column generation uuid not null default gen_random_uuid();
alter table outbox add column attempts integer not null default 0,
 add column retry_at timestamptz not null default now(),
 add column failure varchar(100), add column dead boolean not null default false;
create table notifications (
 event_id bigint primary key references outbox, environment_id uuid not null references environments,
 flag_key varchar(80) not null, version bigint not null, published_at timestamptz not null default now()
);
create index notifications_feed on notifications(environment_id,event_id desc);
create table requests (
 actor uuid references accounts, environment_id uuid references environments, request_id uuid,
 flag_key varchar(80) not null, payload jsonb not null, primary key(actor,environment_id,request_id)
);
