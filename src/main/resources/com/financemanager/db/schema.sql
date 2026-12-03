-- All *_minor columns hold thousandths of the currency unit (1.000 = 1000)

CREATE TABLE accounts (
    id                    INTEGER PRIMARY KEY,
    name                  TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    initial_balance_minor INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE categories (
    id   INTEGER PRIMARY KEY,
    name TEXT NOT NULL COLLATE NOCASE,
    type TEXT NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
    UNIQUE (name, type)
);

CREATE TABLE transactions (
    id           INTEGER PRIMARY KEY,
    account_id   INTEGER NOT NULL REFERENCES accounts(id)   ON DELETE RESTRICT,
    category_id  INTEGER NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    amount_minor INTEGER NOT NULL CHECK (amount_minor > 0),
    date         TEXT    NOT NULL, -- ISO yyyy-MM-dd
    note         TEXT    NOT NULL DEFAULT ''
);

CREATE TABLE budgets (
    id           INTEGER PRIMARY KEY,
    category_id  INTEGER NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    month        TEXT    NOT NULL, -- yyyy-MM
    amount_minor INTEGER NOT NULL CHECK (amount_minor > 0),
    UNIQUE (category_id, month)
);

CREATE INDEX idx_transactions_date     ON transactions(date);
CREATE INDEX idx_transactions_account  ON transactions(account_id);
CREATE INDEX idx_transactions_category ON transactions(category_id, date);

INSERT INTO categories (name, type) VALUES
    ('Food',          'EXPENSE'),
    ('Transport',     'EXPENSE'),
    ('Bills',         'EXPENSE'),
    ('Shopping',      'EXPENSE'),
    ('Health',        'EXPENSE'),
    ('Entertainment', 'EXPENSE'),
    ('Education',     'EXPENSE'),
    ('Other',         'EXPENSE'),
    ('Salary',        'INCOME'),
    ('Other',         'INCOME');

-- Marks the database as initialised, so this script runs only once
PRAGMA user_version = 1;
