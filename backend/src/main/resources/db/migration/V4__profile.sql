alter table account add column notifications boolean not null default true;
create table recovery(person uuid primary key references account, token text unique not null, expires timestamptz not null);
create table receipts(event uuid primary key references events, mime text not null, image bytea not null check(octet_length(image)<=1048576));
alter table teams add column currency varchar(3) not null default 'INR' check(currency='INR');