create table sessions (
 id uuid primary key, account_id uuid not null references accounts,
 refresh_hash bytea not null unique, expires_at timestamptz not null
);
create index session_expiry on sessions(expires_at);
alter table projects add column archived boolean not null default false;
alter table memberships add check(role in ('OWNER','ADMIN','DEVELOPER','RELEASE_MANAGER','VIEWER'));
create table invitations (
 organization_id uuid references organizations, account_id uuid references accounts, role text not null,
 expires_at timestamptz not null, primary key(organization_id,account_id)
);

