create table experiments (
 id uuid primary key, environment_id uuid not null references environments,
 flag_key varchar(80) not null, version bigint not null, name varchar(100) not null,
 hypothesis text not null, metric varchar(100) not null, minimum int not null,
 started timestamptz not null default now(), ends timestamptz not null, cancelled boolean default false,
 unique(environment_id,flag_key,version)
);
create table exposures (
 experiment_id uuid references experiments, visitor bytea not null, variation text not null,
 exposed timestamptz not null default now(), converted timestamptz, primary key(experiment_id,visitor)
);
create table sdk_keys (
 id uuid primary key, environment_id uuid not null references environments,
 digest bytea not null unique, kind text not null check(kind in ('SERVER','PUBLIC')),
 created_at timestamptz not null default now(), revoked boolean not null default false
);
