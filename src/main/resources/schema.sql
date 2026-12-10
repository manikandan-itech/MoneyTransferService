-- Schema for MoneyTransferService (H2, matches the User, Account and Payment entities)

DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS users;

DROP SEQUENCE IF EXISTS account_seq;
DROP SEQUENCE IF EXISTS payment_seq;

CREATE SEQUENCE account_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE payment_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE users (
    user_id   UUID         NOT NULL,
    user_name VARCHAR(255) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (user_id),
    CONSTRAINT uk_users_user_name UNIQUE (user_name)
);

CREATE TABLE accounts (
    account_id       BIGINT           NOT NULL,
    account_name     VARCHAR(255)     NOT NULL,
    account_number   VARCHAR(255)     NOT NULL,
    account_currency VARCHAR(255)     NOT NULL,
    balance          DOUBLE PRECISION NOT NULL,
    is_active        BOOLEAN          NOT NULL,
    created_at       TIMESTAMP(6),
    updated_at       TIMESTAMP(6),
    user_id          UUID,
    CONSTRAINT pk_accounts PRIMARY KEY (account_id),
    CONSTRAINT uk_accounts_account_number UNIQUE (account_number),
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id) REFERENCES users (user_id)
);

CREATE TABLE payments (
    transaction_id          BIGINT           NOT NULL,
    amount                  DOUBLE PRECISION NOT NULL,
    exchange_rate           DOUBLE PRECISION,
    status                  VARCHAR(255),
    remarks                 VARCHAR(255),
    created_at              TIMESTAMP(6),
    from_account_account_id BIGINT,
    to_account_account_id   BIGINT,
    CONSTRAINT pk_payments PRIMARY KEY (transaction_id),
    CONSTRAINT fk_payments_from_account FOREIGN KEY (from_account_account_id) REFERENCES accounts (account_id),
    CONSTRAINT fk_payments_to_account FOREIGN KEY (to_account_account_id) REFERENCES accounts (account_id)
);