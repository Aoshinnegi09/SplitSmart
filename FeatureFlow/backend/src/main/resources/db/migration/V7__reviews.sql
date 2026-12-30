alter table environments add column review_required boolean not null default false;
create table reviews (
 id uuid primary key, environment_id uuid not null references environments,flag_key varchar(80) not null,
 base bigint not null, proposed jsonb not null, previous jsonb, requester uuid not null references accounts,
 requested_at timestamptz not null default now(), rationale text not null,
 state text not null default 'PENDING', reviewer uuid references accounts, feedback text, decided_at timestamptz,
 check(requester<>reviewer)
);
create index reviews_env on reviews(environment_id,requested_at desc);
create table emergency_actions (
 id uuid primary key, environment_id uuid not null references environments, actor uuid not null references accounts,
 reason text not null, affected jsonb not null, created_at timestamptz not null default now()
);
