create table transfers(event uuid references events, debtor uuid references account, creditor uuid references account, amount bigint not null check(amount>0),check(debtor<>creditor),primary key(event,debtor,creditor));
create table resolutions(source uuid primary key references events, outcome uuid unique references events not null);
create view pending as select e.* from events e where kind='REQUEST' and not exists(select from resolutions where source=e.id);
create function balanced() returns trigger language plpgsql as $$
begin
 if (select sum(delta) from postings where event=new.event)<>0 then raise exception 'Unbalanced event'; end if;
 return null;
end $$;
create constraint trigger balanced_event after insert on postings deferrable initially deferred for each row execute function balanced();