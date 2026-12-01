create table transactions (
                         id UUID primary key,
                         sender_wallet_id UUID REFERENCES wallets(id) not null,
                         receiver_wallet_id UUID REFERENCES wallets(id) not null,
                         amount numeric(19,2) not null check (amount > 0 ),
                         currency varchar(3) not null default 'EUR',
                         status varchar(20)  not null check (status in ('PENDING','COMPLETED','FAILED')),
                         description varchar(255),
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         idempotency_key UUID not null unique,
                         CONSTRAINT chk_different_wallets
                             CHECK (sender_wallet_id <> receiver_wallet_id),
                         CONSTRAINT uq_transactions_sender_idempotency
                              UNIQUE (sender_wallet_id, idempotency_key)
);