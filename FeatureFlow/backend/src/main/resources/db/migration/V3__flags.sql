create table flags (
 id uuid primary key, project_id uuid not null references projects,
 flag_key varchar(80) not null, owner_id uuid not null references accounts,
 created_at timestamptz not null default now(), unique(project_id,flag_key)
);
create table revisions (
 environment_id uuid references environments, flag_id uuid references flags,
 version bigint check(version>0), config jsonb not null, actor uuid not null references accounts,
 changed_at timestamptz not null default now(), primary key(environment_id,flag_id,version)
);
create table outbox (
 id bigint generated always as identity primary key, environment_id uuid not null,
 flag_id uuid not null, version bigint not null, created_at timestamptz default now(),
 processed_at timestamptz, foreign key(environment_id,flag_id,version) references revisions
);
create index pending_delivery on outbox(id) where processed_at is null;
