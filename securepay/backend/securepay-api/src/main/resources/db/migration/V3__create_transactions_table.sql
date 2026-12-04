
CREATE TABLE transactions (
                              id UUID PRIMARY KEY,
                              sender_wallet_id UUID REFERENCES wallets(id),
                              receiver_wallet_id UUID REFERENCES wallets(id) NOT NULL,
                              amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
                              currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
                              status VARCHAR(20) NOT NULL
                                  CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED')),
                              transaction_type VARCHAR(20) NOT NULL DEFAULT 'PAYMENT'
                                  CHECK (transaction_type IN ('PAYMENT', 'DEPOSIT')),
                              description VARCHAR(255),
                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              idempotency_key UUID NOT NULL UNIQUE,

                              CONSTRAINT chk_transaction_wallets CHECK (
                                  (
                                      transaction_type = 'PAYMENT'
                                          AND sender_wallet_id IS NOT NULL
                                          AND sender_wallet_id <> receiver_wallet_id
                                      )
                                      OR
                                  (
                                      transaction_type = 'DEPOSIT'
                                          AND sender_wallet_id IS NULL
                                      )
                                  ),

                              CONSTRAINT uq_transactions_sender_idempotency
                                  UNIQUE (sender_wallet_id, idempotency_key)
);
