create table users (
id UUID primary key not null,
email varchar(255) unique not null,
password_hash varchar(255) not null,
role varchar(20) not null check (role in ('CUSTOMER','ADMIN')),
account_status varchar(20) not null check (account_status in ('ACTIVE','LOCKED')),
created_at TIMESTAMPTZ not null default current_timestamp,
updated_at TIMESTAMPTZ not null default current_timestamp);