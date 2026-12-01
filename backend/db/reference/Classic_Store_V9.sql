BEGIN;

CREATE TABLE store.permissions (
    permission_code varchar(64) PRIMARY KEY,
    description text NOT NULL
);

CREATE TABLE store.role_permissions (
    role store.user_role NOT NULL,
    permission_code varchar(64) NOT NULL REFERENCES store.permissions(permission_code) ON DELETE RESTRICT,
    created_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (role, permission_code),
    CONSTRAINT ck_role_permissions_admin_roles CHECK (role IN ('ADMIN', 'EDITOR'))
);

INSERT INTO store.permissions (permission_code, description) VALUES
    ('PRODUCT_READ', 'Read product catalog data'),
    ('PRODUCT_WRITE', 'Create and update products'),
    ('PRODUCT_PUBLISH', 'Publish and unpublish products'),
    ('PRODUCT_ARCHIVE', 'Archive and restore products'),
    ('CATEGORY_WRITE', 'Create and update categories'),
    ('PRICE_WRITE', 'Change product prices'),
    ('INVENTORY_WRITE', 'Adjust inventory'),
    ('USER_MANAGE', 'Manage users and roles'),
    ('AUDIT_READ', 'Read audit events'),
    ('SETTINGS_WRITE', 'Change store settings');

INSERT INTO store.role_permissions (role, permission_code)
SELECT 'ADMIN'::store.user_role, permission_code
FROM store.permissions;

INSERT INTO store.role_permissions (role, permission_code)
VALUES
    ('EDITOR', 'PRODUCT_READ'),
    ('EDITOR', 'PRODUCT_WRITE'),
    ('EDITOR', 'PRODUCT_PUBLISH'),
    ('EDITOR', 'CATEGORY_WRITE'),
    ('EDITOR', 'PRICE_WRITE'),
    ('EDITOR', 'INVENTORY_WRITE');

CREATE TABLE store.audit_events (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id uuid NULL REFERENCES store.users(id) ON DELETE NO ACTION,
    actor_role store.user_role NULL,
    actor_ip inet NULL,
    action varchar(100) NOT NULL,
    entity_type varchar(100),
    entity_id text,
    occurred_at timestamptz NOT NULL DEFAULT now(),
    correlation_id varchar(128),
    before_data jsonb,
    after_data jsonb,
    metadata jsonb NOT NULL DEFAULT '{}'::jsonb
);

CREATE INDEX ix_audit_events_actor_time
    ON store.audit_events (actor_user_id, occurred_at DESC);
CREATE INDEX ix_audit_events_entity_time
    ON store.audit_events (entity_type, entity_id, occurred_at DESC);
CREATE INDEX ix_audit_events_occurred_at
    ON store.audit_events (occurred_at DESC);
CREATE INDEX ix_role_permissions_permission
    ON store.role_permissions (permission_code);

CREATE FUNCTION store.reject_audit_event_mutation()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'audit_events is append-only: % is prohibited', TG_OP
        USING ERRCODE = '55000';
END;
$$;

CREATE TRIGGER trg_audit_events_no_update
BEFORE UPDATE ON store.audit_events
FOR EACH ROW
EXECUTE FUNCTION store.reject_audit_event_mutation();

CREATE TRIGGER trg_audit_events_no_delete
BEFORE DELETE ON store.audit_events
FOR EACH ROW
EXECUTE FUNCTION store.reject_audit_event_mutation();

CREATE FUNCTION store.reject_audit_events_truncate()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'audit_events is append-only: TRUNCATE is prohibited'
        USING ERRCODE = '55000';
END;
$$;

CREATE TRIGGER trg_audit_events_no_truncate
BEFORE TRUNCATE ON store.audit_events
FOR EACH STATEMENT
EXECUTE FUNCTION store.reject_audit_events_truncate();

COMMENT ON TABLE store.permissions IS 'Permission catalog; permission enforcement is implemented in ADM-2.';
COMMENT ON TABLE store.role_permissions IS 'Role-to-permission mapping for ADMIN and EDITOR; enforcement is implemented in ADM-2.';
COMMENT ON TABLE store.audit_events IS 'Append-only audit event storage; application event integration is implemented in ADM-2.';
COMMENT ON COLUMN store.audit_events.actor_user_id IS 'Nullable actor reference; failed authentication may have no known user. User rows are deactivated, not deleted.';
COMMENT ON COLUMN store.audit_events.actor_ip IS 'Nullable client IP, reserved for login events; application population is implemented in ADM-2.';

COMMIT;
