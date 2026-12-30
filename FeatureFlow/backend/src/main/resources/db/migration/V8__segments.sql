create table segments(
 environment_id uuid references environments, name varchar(80), conditions jsonb not null,
 match_any boolean not null, created_by uuid not null references accounts,
 primary key(environment_id,name)
);
