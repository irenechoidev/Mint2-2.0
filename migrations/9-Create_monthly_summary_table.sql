CREATE TABLE public.monthly_summary (
    id VARCHAR PRIMARY KEY,
    account_id VARCHAR NOT NULL,
    month VARCHAR(7) NOT NULL,
    summary TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL
);