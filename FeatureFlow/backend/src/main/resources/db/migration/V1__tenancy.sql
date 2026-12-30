create table accounts (
    id uuid primary key,
    email varchar(254) not null unique check (email = lower(email)),
    password_hash text not null,
    created_at timestamptz not null default now()
);
create table organizations (
    id uuid primary key,
    name varchar(100) not null check (trim(name) <> '')
);
create table memberships (
    organization_id uuid references organizations,
    account_id uuid references accounts,
    role varchar(32) not null,
    primary key (organization_id, account_id)
);
create index memberships_account on memberships(account_id);
create table projects (
    id uuid primary key,
    organization_id uuid not null references organizations,
    name varchar(100) not null,
    unique (organization_id, name)
);
create table environments (
    id uuid primary key,
    project_id uuid not null references projects,
    name varchar(100) not null,
    production boolean not null default false,
    unique (project_id, name)
);
