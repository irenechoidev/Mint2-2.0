ALTER TABLE public.monthly_summary
    ADD CONSTRAINT monthly_summary_account_id_month_unique UNIQUE (account_id, month);