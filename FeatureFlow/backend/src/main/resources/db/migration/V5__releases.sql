create table releases (
 id uuid primary key, environment_id uuid not null references environments, flag_key varchar(80) not null,
 actor uuid not null references accounts, baseline jsonb not null, plan jsonb not null,
 stage int not null default 0, version bigint not null, state text not null default 'ACTIVE',
 breaches int not null default 0, window_start timestamptz not null default now(), due timestamptz not null
);
create unique index single_release on releases(environment_id,flag_key) where state in ('ACTIVE','PAUSED');
create index due_release on releases(due) where state='ACTIVE';
create table measurements (
 release_id uuid references releases, event_id uuid, version bigint not null,
 occurred timestamptz not null default clock_timestamp(), failed boolean not null,
 latency_ms int not null, primary key(release_id,event_id)
);
create index window_data on measurements(release_id,version,occurred);
create table observations (
 release_id uuid references releases, observed_at timestamptz not null, version bigint not null,
 samples bigint not null, error_rate double precision, p95 double precision,
 result text not null, primary key(release_id,observed_at)
);
