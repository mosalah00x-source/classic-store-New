BEGIN;

ALTER TABLE store.users
    ADD COLUMN must_change_password boolean NOT NULL DEFAULT false,
    ADD COLUMN token_version bigint NOT NULL DEFAULT 0;

COMMIT;
