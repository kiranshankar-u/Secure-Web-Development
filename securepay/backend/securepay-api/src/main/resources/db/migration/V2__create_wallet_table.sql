create table wallets (
    id UUID primary key,
    user_id UUID REFERENCES users(id) unique not null,
    balance numeric(19,2) not null default 0.0 check (balance >=0 ),
    version bigint not null default 0,
    currency varchar(3) not null default 'EUR',
    wallet_status varchar(20)  not null default 'ACTIVE' check (wallet_status in ('ACTIVE','FROZEN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);