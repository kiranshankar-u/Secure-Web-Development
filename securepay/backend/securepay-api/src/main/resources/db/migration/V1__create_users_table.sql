CREATE TABLE users (
                       id UUID PRIMARY KEY NOT NULL,
                       email VARCHAR(255) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL
                           CHECK (role IN ('CUSTOMER', 'ADMIN')),
                       account_status VARCHAR(20) NOT NULL
                           CHECK (account_status IN ('ACTIVE', 'LOCKED')),
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);