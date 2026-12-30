alter table sessions add column family uuid not null default gen_random_uuid();
create unique index active_family on sessions(family);
create table consumed_refresh (
 digest bytea primary key, family uuid not null, expiry timestamptz not null
);
create index consumed_expiry on consumed_refresh(expiry);
