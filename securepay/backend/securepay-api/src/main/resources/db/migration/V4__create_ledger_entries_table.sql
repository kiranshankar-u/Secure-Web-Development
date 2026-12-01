create table ledger_entries (
                              id UUID primary key,
                              transaction_id UUID REFERENCES transactions(id) not null,
                              wallet_id UUID REFERENCES wallets(id) not null,
                              entry_type varchar(10) not null check (entry_type in ('DEBIT','CREDIT')),
                              amount numeric(19,2) not null check (amount > 0 ),
                              balance_after numeric(19,2) not null,
                              currency varchar(3) not null default 'EUR',
                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
)