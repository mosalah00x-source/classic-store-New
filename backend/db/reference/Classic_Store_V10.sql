BEGIN;

ALTER TABLE store.users
    ADD COLUMN must_change_password boolean NOT NULL DEFAULT false,
    ADD COLUMN token_version bigint NOT NULL DEFAULT 0;

COMMENT ON COLUMN store.users.must_change_password IS
    'When true, the administrative account must change its password before using admin operations.';
COMMENT ON COLUMN store.users.token_version IS
    'Monotonic administrative JWT invalidation counter; incremented on password change/reset.';

COMMIT;
