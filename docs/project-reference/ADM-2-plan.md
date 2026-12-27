# ADM-2 — Admin Authentication, Authorization, Audit and APIs

- **Status:** Phase 1 documentation-only planning is complete; Phase 2 category implementation is in progress under Draft PR #41. Do not mark Ready or merge.
- **Canonical branch:** `docs/project-reference`
- **Backend source inspected:** `BackendApp` at merge commit `ea458eee46d27a721d2866a501e0d5a934363e5f` (2026-12-27).
- **Related plan:** [ADM-1-plan.md](./ADM-1-plan.md), especially §§4–9 and §7.
- **Related register:** [tasks/REGISTER.md](./tasks/REGISTER.md); task statuses remain unchanged by this plan.
- **Predecessor:** V8 and V9 are merged. V9 is immutable; future schema changes must use a new migration (V10 or later).

> This document records the completed documentation-only Phase 1 and the PO-approved category decisions below. It does **not** authorize Phase 2 implementation, code changes, migrations, implementation branches, PR creation, Ready transition or merge. Phase 2 requires the separate explicit instruction: ابدأ المرحلة 2.

## 1. Purpose and boundaries

ADM-2 completes the backend security foundation required for administrative work and then delivers the Admin APIs in a controlled sequence. It builds on the existing customer identity implementation and V9 permission/audit schema; it must not assume that a JWT filter alone is a complete administrative security boundary.

Principles:

- Enforce security in the backend, including service/application methods; the UI is not a security boundary.
- For every `/api/v1/admin/**` request, validate the current account status and current role against the database, not solely claims embedded in an access JWT.
- Apply V9 permission mappings and deny by default.
- Keep successful administrative mutations and their audit event in the same transaction (fail closed if the audit insert fails).
- Login success/failure and rejected-access events are best-effort, written in an independent transaction so the original failure/rollback cannot erase the event.
- Keep the public registration path CUSTOMER-only.
- Preserve V1–V9 exactly. Any new schema requirement is a new migration; never edit a merged migration.
- Local-first. Hosting/release work is outside ADM-2 and remains gated by local completion and acceptance.

## 2. Verified current backend state

### 2.1 Authentication and JWT already exist

The following facts were verified from source on `BackendApp` at commit `1d51a796445d3326be002ff16d65468cfe72ae83`:

| File | Verified implementation |
|---|---|
| `backend/src/main/java/com/classicstore/identity/IdentityController.java` | Existing `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout`, register, password change/reset and `/me` routes. |
| `backend/src/main/java/com/classicstore/identity/IdentityService.java` | Existing credential validation, active-account check during login, token issue, password change/reset and customer registration. |
| `backend/src/main/java/com/classicstore/identity/TokenService.java` | Signs and validates JWT access/refresh tokens; token claims include role and `typ`; configured access TTL 15 minutes and refresh TTL 7 days. |
| `backend/src/main/java/com/classicstore/identity/security/JwtAuthenticationFilter.java` | Stateless Bearer-token parsing; verifies token type is access and builds Spring Authentication from JWT subject/role. |
| `backend/src/main/java/com/classicstore/config/SecurityConfig.java` | Stateless Spring Security chain, JWT filter, 401/403 handlers, public auth routes and general authenticated fallback. |
| `backend/src/main/resources/application.yml` | JWT secret and TTL configuration; datasource and Flyway configuration. |
| `backend/pom.xml` | Spring Security and JJWT dependencies already exist. |

**Conclusion:** Authentication, login, refresh endpoint and JWT issuance/verification are already implemented. ADM2-01 should extend and secure the existing implementation; it should not rebuild login/JWT from scratch.

### 2.2 Important gaps — do not mistake existing endpoints for a complete session design

Source inspection also found these gaps:

1. `POST /api/v1/auth/refresh` validates the refresh JWT type, then calls `IdentityService.requireUser(subject)`. That method loads the user from the database and filters on `UserRecord.active()`. **Therefore the current refresh endpoint does reject a disabled/missing account** with an invalid-token response. This is an actual DB active-state check at refresh time, not merely a JWT claim check.
2. Refresh currently issues a new access/refresh pair but does not persist token state, rotate a token family, detect reuse or revoke older refresh tokens. `POST /api/v1/auth/logout` currently returns 204 and does not revoke a refresh token/session.
3. The JWT filter derives the current role from the token. It does not re-read the user role/status from the database on each `/api/v1/admin/**` request.
4. `SecurityConfig` has generic authenticated fallback; there is no dedicated, complete ADMIN/EDITOR + permission policy for `/api/v1/admin/**`.
5. The inspected `backend/src/main/java/com/classicstore/admin/` contains only `package-info.java`; no Admin controllers/services were evidenced there.
6. The current browser-facing BFF/cookie design in ADM-1 is a proposed architecture, not an implemented Next.js BFF session. BE-012 / ADM-3 remains the planned BFF phase. Backend refresh-token lifecycle is a separate backend responsibility and must not be deferred to BFF.
7. Password change exists for an authenticated user, but no forced-first-login state is currently represented in the inspected user model/schema.
8. The existing `IdentityIntegrationTest.passwordChangeDoesNotInvalidateExistingRefreshToken` explicitly verifies that a refresh token issued before password change still refreshes successfully afterward. The same implementation path is used after password reset: the password hash changes, but no JWT/session revocation state is changed.

The gaps above must be closed in their appropriate ADM-2 / ADM-3 phases and verified by tests. Do not claim immediate revocation or refresh rotation until the corresponding backend and BFF behavior is implemented and tested. Password-reset tokens are separately fingerprinted using the current password hash, so a successful password change/reset invalidates previously issued reset tokens; this does **not** invalidate existing access or refresh JWTs.

### 2.3 First-login password change requires a schema change

V1 defines `store.users` with identity, password hash, role and active status; it has no `must_change_password` (or equivalent) column. The inspected `UserRecord` / identity DTOs also have no such state.

ADM-1-plan §7 and BE-017 require forced password change for the bootstrapped first ADMIN. Therefore the current schema does not support the required state. V10 must add `must_change_password BOOLEAN NOT NULL DEFAULT false` and `token_version BIGINT NOT NULL DEFAULT 0` to `store.users`. Existing accounts use these safe defaults; V1–V9 remain unchanged. Both access and refresh JWTs carry `token_version`. ADMIN/EDITOR tokens without the claim are rejected. The value is checked against the DB on every `/api/v1/admin/**` request and during ADMIN/EDITOR refresh. This is the approved planning design, not implementation authorization.

The bootstrap-created ADMIN must be unable to use administrative functions until the initial password has been changed. The restriction must be enforced server-side, not just by a UI prompt. The password-change route must remain reachable; access and refresh flows must not provide a bypass. This requirement is part of ADM2-01 / BE-017, not deferred.

## 3. Delivery phases

### ADM2-01 — Existing authentication boundary, first ADMIN bootstrap and audit writer foundation

**Goal:** Extend the existing identity/JWT implementation into a safe administrative entry boundary and deliver the one-time bootstrap path.

Scope:

- Preserve existing login and JWT mechanisms; add admin-specific boundary checks without weakening customer routes.
- Configure `.requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "EDITOR")` before `.anyRequest().authenticated()`.
- For every `/api/v1/admin/**` request, load the user from DB and verify active account, current ADMIN/EDITOR role, `must_change_password=false`, and present/exact `token_version` match. Reject disabled, missing, role-revoked, forced-change and stale/missing-version tokens.
- Allow only ADMIN/EDITOR through the outer admin boundary; permission-specific decisions are ADM2-02.
- Implement one-time first ADMIN bootstrap through a protected operator command/local operational path. No public endpoint, public registration role parameter, default password or hard-coded credential.
- Hash the supplied initial password using the existing password encoder; never log or echo it.
- Set `must_change_password=true` for the bootstrapped ADMIN; block all admin actions and ADMIN/EDITOR refresh while true. Refresh returns 403 and issues no tokens.
- Include `token_version` in access and refresh JWTs; reject ADMIN/EDITOR tokens missing the claim. ADMIN/EDITOR refresh checks active account, current role, `must_change_password=false`, and exact DB/version match before issuing a pair.
- ADMIN/EDITOR forced/ordinary password change and reset update the password hash, clear `must_change_password`, and increment `token_version` in one DB transaction. Old ADMIN/EDITOR access and refresh JWTs are rejected after commit. Customer behavior is unchanged.
- Add the foundational Audit writer and connect the four initial event classes:
  - successful login;
  - failed login, including unknown identifier without storing the identifier/email;
  - rejected access to `/api/v1/admin/**`;
  - successful first-ADMIN bootstrap.
- Use the V9 `store.audit_events` schema. Use a strict allowlist for `action`, entity fields, `before_data`, `after_data` and `metadata`; never serialize arbitrary request bodies.
- Login success/failure and rejected-access events are best-effort and use an independent transaction (`REQUIRES_NEW`). Bootstrap success is a successful administrative operation: write its event in the bootstrap transaction and fail closed if the audit insert fails, so bootstrap creation and its audit event commit together.
- No User-Agent field or metadata. IP is recorded only for login success/failure. Rejected-access events must not record IP.

**Bootstrap concurrency control:** the database is PostgreSQL 16. A transaction-scoped PostgreSQL advisory lock is sufficient without a schema migration for the one-time race, provided every bootstrap path uses the same fixed lock key and the same database transaction/connection:
1. Start a Spring transaction.
2. Acquire `pg_advisory_xact_lock` with a documented, fixed application-specific key.
3. After acquiring the lock, query whether an ADMIN already exists.
4. If one exists, reject bootstrap; otherwise insert the ADMIN and its successful-bootstrap audit event.
5. Commit; PostgreSQL releases the transaction-level lock automatically on commit/rollback.

The lock serializes concurrent bootstrap attempts even when no ADMIN row exists yet, which a simple count/check alone cannot do. It does not require a table or migration. The implementation must ensure the lock query, ADMIN existence check, user insert and audit insert share the same Spring-managed transaction and connection. Do not use a session-level advisory lock or release it manually. Add a real PostgreSQL concurrency integration test proving exactly one of two simultaneous bootstrap attempts can succeed. If the implementation cannot guarantee the same transaction/connection, stop and redesign before implementation.

**Initial ADM2-01 file allowlist (proposed, not authorization):**

Existing files that may need modification:
- `backend/src/main/java/com/classicstore/config/SecurityConfig.java`
- `backend/src/main/java/com/classicstore/identity/IdentityController.java`
- `backend/src/main/java/com/classicstore/identity/IdentityService.java`
- `backend/src/main/java/com/classicstore/identity/IdentityRepository.java`
- `backend/src/main/java/com/classicstore/identity/UserRecord.java`
- `backend/src/main/java/com/classicstore/identity/IdentityDtos.java`
- `backend/src/main/java/com/classicstore/identity/TokenService.java`
- `backend/src/main/java/com/classicstore/identity/security/JwtAuthenticationFilter.java`
- `backend/src/main/resources/application.yml` (only if required for safe bootstrap configuration).
- `backend/scripts/generate-migrations.py` (required to pin the V10 source commit/path/hash, generate V10, add its expected hash and include it in the exact migration list).
- `backend/db-source.lock` (required generated update: V10 source metadata, migration count 10 and V10 migration hash).
- `.github/workflows/backend-ci.yml` (required to fetch the immutable V10 source commit, verify generator/lock, expect 10 migrations, and add clean-apply plus V9-to-V10 upgrade checks).

New files proposed:
- `backend/src/main/java/com/classicstore/admin/bootstrap/AdminBootstrapCommand.java`
- `backend/src/main/java/com/classicstore/admin/bootstrap/AdminBootstrapService.java`
- `backend/src/main/java/com/classicstore/admin/bootstrap/AdminBootstrapRepository.java` (only if repository separation is needed).
- `backend/src/main/java/com/classicstore/audit/AuditEventWriter.java`
- `backend/src/main/java/com/classicstore/audit/AuditEventRepository.java` (only if repository separation is needed).
- `backend/db/reference/Classic_Store_V10.sql` (new immutable, versioned source-of-truth SQL; pin its exact source commit and SHA-256 in the generator and CI, following the V8/V9 source pattern).
- `backend/src/main/resources/db/migration/V10__admin_first_login_password_state.sql` (generated from the pinned V10 source; adds `must_change_password` and `token_version`).
- `backend/src/test/java/com/classicstore/admin/AdminSecurityProbeController.java` (test-only controller under test sources, not a production Admin API; exposes a minimal `/api/v1/admin/__test/security-probe` endpoint so MockMvc can exercise the real security chain before production Admin controllers exist).
- `backend/src/test/java/com/classicstore/db/MigrationUpgradeV9ToV10IntegrationTest.java` (or equivalent test in the existing migration verification harness; proves V9 data is preserved and the V10 default is applied during upgrade).

Tests proposed:
- `backend/src/test/java/com/classicstore/admin/AdminSecurityIntegrationTest.java` (uses `AdminSecurityProbeController` to exercise the actual matcher/security chain without introducing a production Admin endpoint).
- `backend/src/test/java/com/classicstore/admin/AdminSecurityProbeController.java` (test-only endpoint; must be registered only in test context and must not ship in the production artifact).
- `backend/src/test/java/com/classicstore/db/MigrationUpgradeV9ToV10IntegrationTest.java` (clean V1–V10 apply and V9→V10 upgrade assertions; alternatively the same assertions may live in the CI migration verification script, but the test path and evidence must be explicit).
- `backend/src/test/java/com/classicstore/admin/AdminBootstrapIntegrationTest.java`
- `backend/src/test/java/com/classicstore/audit/AuditEventWriterIntegrationTest.java`
- Update `backend/src/test/java/com/classicstore/identity/IdentityIntegrationTest.java` only for changed login/password behavior.

Migration pipeline note: the current generator is `backend/scripts/generate-migrations.py` (not `backend/db/tools/...`); the lock file is `backend/db-source.lock`; the existing workflow is `.github/workflows/backend-ci.yml`. V10 must follow the established immutable-source pipeline: add a new source file under `backend/db/reference/`, pin the exact immutable source commit and SHA-256 in the generator, generate the Flyway migration and lock, and extend CI to fetch that source and verify both a clean V1–V10 install and an upgrade from V9 to V10. V1–V9 hashes and source pins must remain unchanged.

This list is a proposed allowlist for PO review, not blanket permission. If implementation needs any unlisted file, dependency, workflow, migration-tooling change or API-contract change, stop and ask before touching it.

**ADM2-01 acceptance tests:**

- Anonymous request to a protected `/api/v1/admin/**` route returns 401.
- Authenticated CUSTOMER request to `/api/v1/admin/**` returns 403.
- ADMIN and EDITOR with active accounts pass the outer role boundary (permission checks remain ADM2-02).
- Disabled user is denied on the next admin request even if the JWT remains unexpired.
- User whose role was changed/revoked in DB is denied on the next admin request even if the JWT contains the old role.
- Invalid/expired access JWT returns 401; malformed/wrong-type token cannot enter the security context.
- Public registration always creates CUSTOMER, regardless of attempted role injection.
- Bootstrap rejects if an ADMIN already exists; it creates no public bootstrap endpoint.
- Two simultaneous bootstrap attempts produce exactly one ADMIN and one success event; the other attempt is rejected.
- Bootstrapped ADMIN is forced to change password before any admin operation; successful password change clears the restriction, and refresh cannot bypass it.
- `POST /api/v1/auth/refresh` for a disabled ADMIN/EDITOR returns 401 (retain regression coverage for the current active-user check).
- ADMIN/EDITOR refresh while `must_change_password=true` returns 403 and issues no tokens.
- ADMIN/EDITOR tokens missing `token_version` are rejected; old access and refresh JWTs are rejected after password change/reset.
- Password-change and password-reset tests assert the `must_change_password` state is cleared only according to the approved policy. For ADMIN/EDITOR, tests assert the password hash update, flag reset and token_version increment commit atomically, then reject old access and refresh JWTs. Customer behavior remains unchanged.
- Login success and failure events are written; failure for unknown identifier does not persist the identifier/email.
- Login events carry the request IP; rejected-access events carry no IP and no User-Agent.
- Anonymous rejection has NULL actor; authenticated rejected actor is recorded only if safely established; path/method and correlation ID may be stored as allowlisted metadata.
- Audit insert failure for login/rejection does not change the primary response (best-effort); audit insert failure during successful bootstrap rolls back bootstrap creation (fail-closed).
- Audit payload tests prove passwords, password hashes, access/refresh/reset tokens, secrets, raw Authorization headers and payment-sensitive values are never stored.
- Test transaction isolation: rejection/login audit survives rollback of the request transaction where applicable.

### ADM2-02 — Permission enforcement

**Goal:** enforce the V9 ADMIN/EDITOR permission matrix at the backend service/application boundary.

- Implement permission lookup/mapping from V9 `store.permissions` and `store.role_permissions`.
- ADMIN receives the ten seeded permissions; EDITOR receives the six approved permissions. Operational roles receive no administrative permissions unless a later PO-approved migration explicitly changes that.
- Enforce permissions on service/application methods, not only controllers or frontend visibility.
- Deny by default for unclassified routes and operations.
- Keep separate permissions for create/update, publish, archive/restore, price and inventory changes.
- A product create/update request cannot smuggle a price or inventory change without `PRICE_WRITE` / `INVENTORY_WRITE`; archive state cannot be changed through a generic update payload without the archive permission.
- `USER_MANAGE`, `AUDIT_READ` and `SETTINGS_WRITE` remain ADMIN-only under the V9 mapping. No role matrix changes without a new migration and PO approval.
- Recheck current role/status for `/api/v1/admin/**` as defined in ADM2-01; define and test cache/invalidation only if proposed.

### ADM2-03 — Audit integration for administrative operations

**Separate Backend task BE-018 — refresh-token rotation and reuse detection (not part of ADM2-03):**

- Add persistent refresh-token/session state with hashed token identifiers (never store raw refresh JWTs), expiry, revocation state and a token-family/session identifier.
- Implement refresh rotation atomically: consume/revoke the presented refresh token and issue exactly one successor; concurrent reuse must not produce multiple valid successors.
- Detect reuse of a rotated/revoked refresh token and revoke the associated token family/session according to the approved security policy.
- Implement logout revocation and define whether logout revokes the current token or the whole session family.
- ADMIN/EDITOR password-change/reset invalidation is owned by ADM2-01 through V10 `token_version` and DB comparison on every Admin request and refresh. Customer behavior is unchanged. Persistent refresh-token rotation, reuse detection and token-family revocation are a separate Backend task BE-018, not ADM2-03.
- Keep disabled-account rejection at refresh; add tests for inactive user, password change, password reset, logout, expired token, replay/reuse and concurrent refresh.
- BE-018 is a separate Backend task for rotation/reuse detection and logout revocation; it is not part of ADM2-03 and is not delegated to BE-012 / ADM-3.

**BFF boundary:** BE-012 / ADM-3 owns browser-facing BFF session/cookie transport, CSRF and frontend integration. It consumes the backend refresh/revocation contract; it does not own backend token-family persistence or revocation.

**Audit integration for administrative operations:**

**Goal:** extend the ADM2-01 audit writer to all actual admin operations. Token rotation/reuse detection is out of scope.

- Record successful administrative mutations with actor, role, action, entity type/id, timestamp and correlation ID.
- Store minimal before/after snapshots from explicit allowlists; do not capture full entities or arbitrary payloads.
- Successful mutation and audit insert share one transaction; audit failure rolls back the mutation.
- Record denied access and relevant failures in an independent transaction, best-effort.
- Do not expose audit read APIs to EDITOR. `AUDIT_READ` remains ADMIN-only.
- No automatic retention/deletion; V9 append-only semantics remain.
- Keep actor nullable where unknown; do not add cascade/SET NULL behavior to V9.
- Keep IP restricted to login events only; no User-Agent.

### ADM2-04 — Admin APIs, Categories first then Products

**Goal:** deliver admin API contracts and endpoints in a dependency-safe sequence.

1. Categories first: list/detail, create/update, archive/restore only after the category lifecycle and archived-category visibility decisions are approved; enforce two-level depth, cycle prevention and parent/child archive constraints (DB-010).
2. Products second: list/detail, create/update, publish/unpublish and archive/restore as distinct operations; then variants and price/inventory boundaries under ADM2-02.
3. Match OpenAPI contract to actual controller, service and integration/security tests. An OpenAPI route is not evidence that an endpoint exists.
4. Image metadata and upload/storage responsibilities must be separated: image upload/storage adapter is ADM-6 / BE-010 unless the PO explicitly moves a narrowly defined metadata endpoint into ADM2-04. Do not silently absorb upload/storage into ADM2-04.
5. No direct DB writes from controllers; use service/application methods with permission and audit enforcement.

**Scope reconciliation — BE-009, BE-013, BE-014 and BE-017:**

| Existing task | Existing meaning | Proposed ADM-2 mapping | Status treatment |
|---|---|---|---|
| BE-009 / ADM-2 | Umbrella Admin API for categories/products/variants/images | Parent/umbrella tracking for ADM2-04 API delivery; avoid duplicate implementation scope | Remains Planned |
| BE-013 / ADM-4 | Category management API and lifecycle rules | Categories-first slice inside ADM2-04 | Remains Planned |
| BE-014 / ADM-5 | Product/variant/price management API | Products-after-categories slice inside ADM2-04 | Remains Planned |
| BE-017 | One-time first Admin bootstrap, forced password change, public signup CUSTOMER-only | ADM2-01; bootstrap and forced password change are part of the first security foundation | Remains Planned |

This mapping is a proposed reconciliation, not a register status change or a final task hierarchy. **PO decision required:** confirm whether BE-009 remains an umbrella parent with BE-013/BE-014 as child delivery tasks, or whether BE-009 is narrowed to shared API foundations only. Also confirm whether image metadata endpoints belong in BE-009/ADM2-04 or remain with ADM-6 / BE-010. Do not duplicate category/product endpoint implementation across BE-009, BE-013 and BE-014.

### ADM2-05 — Security regression and hardening

- Run the full positive and negative authorization matrix for ADMIN, EDITOR, CUSTOMER, operational roles, disabled users and revoked roles.
- Verify every `/api/v1/admin/**` route has an explicit permission classification and default-deny behavior.
- Verify direct service invocation cannot bypass method-level enforcement.
- Verify price/inventory/archive field tampering and privilege escalation attempts are rejected.
- Verify login rate limiting, token validation, refresh/revocation behavior and BFF integration with ADM-3; do not claim rotation/revocation until implemented.
- Verify CSRF/CORS/cookie controls in the BFF phase (BE-012 / ADM-3), including cross-origin negative tests.
- Verify audit append-only behavior, transaction semantics, allowlists, no secrets and no IP outside login events.
- Verify database runtime role separation before any deployment, as required by ADM-1-plan §3.7.
- Independent security review Q4 / SEC-001 remains a release gate; ADM2-05 does not replace it.

## 4. Database runtime identity — open deployment prerequisite

ADM-1-plan §3.7 records that the current local/default application datasource user is `postgres`, and the CI Flyway user is also `postgres`. This is acceptable only for the documented local setup; a superuser/table owner can bypass ordinary trigger protections.

Before any hosted deployment:
- create a dedicated least-privilege runtime DB role, separate from Flyway/schema owner;
- grant only runtime operations required by the application;
- allow INSERT on `store.audit_events` but deny UPDATE, DELETE and TRUNCATE to the runtime role;
- keep DDL/migration credentials out of runtime;
- add a PostgreSQL integration/deployment check proving the actual runtime role can insert an audit event but cannot update/delete/truncate it;
- record the database role name only in evidence; never log credentials.

**Timing proposal:** define and test the grants during ADM2-03/ADM2-05 design and local verification, and make them a hard gate before any deployment/hosting. Whether to provision the role in the local development environment during ADM-2 or only in the later deployment-preparation task remains a PO decision. No role/grant change is authorized by this document.

## 5. IP and audit event policy

| Event | IP | Actor | Persistence behavior |
|---|---|---|---|
| Login success | Record | Authenticated user | Best-effort, independent transaction |
| Login failure, including unknown identifier | Record | NULL if not safely resolved | Best-effort, independent transaction; do not store the submitted identifier/email |
| Rejected `/api/v1/admin/**` access | Do not record | NULL for anonymous; known actor only when safely established | Best-effort, independent transaction |
| Successful first-ADMIN bootstrap | Do not record unless later explicitly approved; default no IP | New ADMIN | Same transaction as bootstrap; fail closed |
| Successful admin mutation | Do not record under current policy | Acting admin | Same transaction as mutation; fail closed |

Additional rules:
- No User-Agent.
- Never store password, password hash, access token, refresh token, reset token, JWT, secret, Authorization header or payment-sensitive data.
- Use explicit allowlists for action/entity and before/after/metadata values.
- For access rejection, allow only path, HTTP method, correlation ID and a safe rejection category; no raw request body, query string or credentials.
- Trust-proxy handling for login IP must be explicitly configured; do not blindly trust client-supplied `X-Forwarded-For`. Exact trusted proxy policy remains open until deployment topology is known.

## 6. Decisions still open — PO review required

1. **BE-009 hierarchy:** proposed decision is BE-009 as umbrella parent, with BE-013 and BE-014 as child delivery tasks. This is not approved until PO confirms.
2. **Image metadata/API scope:** proposed decision is all image upload/storage and related image API scope remain ADM-6 / BE-010. This is not approved until PO confirms.
3. **ADM-3 boundary:** confirm that BFF session, cookie, CSRF and browser-facing session work remain BE-012 / ADM-3. Backend refresh rotation/reuse detection and logout revocation are a separate BE-018 task; password-change/reset invalidation for ADMIN/EDITOR is ADM2-01 token_version.
4. **First-login schema detail:** V10 uses the approved `must_change_password` and `token_version` columns; no additional PO decision is pending for this design. The requirement itself is not open: forced change is mandatory under ADM-1-plan §7 and BE-017.
5. **Bootstrap invocation/secret source:** proposed operator command; secret supplied through stdin or protected environment/secret store, never command-line argument or logs. This remains a PO decision.
6. **Bootstrap actor/IP metadata:** proposed no IP; actor=new ADMIN. Confirm if an operator identity/audit attribution is required.
7. **Login IP trust boundary:** approved proxy list and how the actual client IP is derived in local vs hosted environments.
8. **Runtime DB role timing:** provision/test locally during ADM-2 or defer provisioning to deployment preparation; in either case it is mandatory before hosting.
9. **Category storefront visibility:** verified from current backend code and recorded in the 2026-12-27 amendment: archived categories are omitted from public category lists and product category projections; otherwise-visible products remain visible.
10. **Refresh/revocation architecture:** decide the backend persistence/token-family design and align it with BE-012 BFF; existing refresh endpoint is not evidence of rotation/revocation.
11. **Exact ADM2-01 file allowlist:** approve the proposed list in §3.1; any extra path requires a stop-and-ask.
12. **ADM2-04 task hierarchy:** categories are the first slice and products remain a later separately authorized slice. BE-013 tracks categories and BE-014 tracks products; BE-009 remains the umbrella until its parent/child hierarchy is resolved.

## 7. Authorization and change control

- This is a documentation-only plan. It does not authorize ADM2-01 or any implementation.
- Every phase requires a separate explicit PO authorization with exact branch/base, file allowlist, tests and stop conditions.
- No code, migration, dependency, OpenAPI, frontend, branch or PR work is allowed without that authorization.
- V1–V9 are immutable; new schema changes use new numbered migrations and preserve all existing hashes.
- Do not mark BE-009, BE-013, BE-014 or BE-017 In progress/Merged/Done merely because this plan exists.
- Before any phase handoff, update STATE and append evidence to RECONCILIATION-LOG under R-01.


## 8. 2026-12-27 amendment — approved Categories-first scope and Phase 2 plan

This amendment supersedes any conflicting earlier proposal in this document about category archive semantics, category visibility, category permissions, category-first sequencing or the status of the next implementation authorization.

### 8.1 PO decisions

1. Reuse the existing store.categories.is_active field: false means archived; true means active/restored. No separate disabled state and no migration.
2. New categories are created active. Create/update requests cannot set is_active. Supplying either is_active or isActive returns HTTP 400; it must not be silently ignored.
3. Archiving a parent with active children returns HTTP 409. Restoring a child while its parent is archived returns HTTP 409.
4. Archive/restore never deletes product/category association rows.
5. Category list/detail and create/update require CATEGORY_WRITE. Archive/restore are ADMIN-only and must be enforced inside the service.
6. Permission checks are DB-backed, service-level and deny by default. Successful category mutation and its audit insert are atomic.
7. ADM2-02 permission enforcement is combined with the Categories slice of ADM2-04. Products remain outside this implementation slice.

### 8.2 Verified database and DB-010 boundary

At BackendApp merge SHA ea458eee46d27a721d2866a501e0d5a934363e5f, V2 defines store.categories with UUID id, nullable self-referencing parent_id (ON DELETE RESTRICT), required name_ar, nullable name_en, globally unique slug, sort_order default 0, and is_active default true. Its only self-hierarchy CHECK rejects direct self-parenting; ix_categories_parent indexes parent_id. The schema does not enforce maximum depth two or prevent multi-row cycles.

V2 store.product_categories contains product_id/category_id foreign keys with ON DELETE CASCADE. Therefore category archive must be an UPDATE of is_active, never a physical delete.

V9 seeds CATEGORY_WRITE for ADMIN and EDITOR. V9 has no separate category archive permission; do not change V9 or invent a permission. ADMIN-only archive/restore is a service-level role rule.

DB-010 appears in REGISTER with scope “maximum category depth two, prevent cycles; archive constraints”; no separate DB-010 specification file was found in canonical docs. Phase 2 must enforce:
- Root categories have parent_id null; children point only to an active root; no third level.
- Reject self-parenting, cycles, and any reparenting that would create depth greater than two.
- A category with children cannot be moved below another category if that would create depth three.
- Archive a parent only after all active children have been archived.
- Restore a child only after its parent is active.

The V2 schema does not protect multi-row depth/cycle or archive-state invariants. Phase 2 must serialize every category mutation that can change parent_id or is_active using one fixed PostgreSQL transaction-scoped advisory lock. Acquire it before reading hierarchy state; hold it through validation, write and audit insertion. Every create/update/archive/restore path must use the same key, transaction and connection. Re-read and validate rows after acquiring the lock. Add PostgreSQL concurrency tests. Do not use a session-level lock. If the implementation cannot guarantee the same transaction/connection, stop and request a revised design. No migration is planned.

### 8.3 Storefront behavior verified in current code

- Public GET /api/v1/categories returns only active categories.
- Public product category projections include only active categories.
- Public categoryId filtering requires an active category; filtering by an archived category returns no products.
- An otherwise-public product is not hidden merely because it has an association with an archived category. Product list/detail visibility continues to depend on product publication and active-variant rules. The archived category association remains stored but is not exposed as active category metadata.
- Preserve this behavior in tests; do not delete product/category links or change product visibility in this category task.

### 8.4 Phase 2 category API contract

Base path is /api/v1. The existing OpenAPI POST /admin/categories entry is a partial design contract only; it is not evidence of an implemented endpoint.

| Method | Path | Authorization | Behavior |
|---|---|---|---|
| GET | /api/v1/admin/categories | CATEGORY_WRITE | List all categories, active and archived; deterministic order by sortOrder then id. |
| GET | /api/v1/admin/categories/{id} | CATEGORY_WRITE | Read one active or archived category; 404 if absent. |
| POST | /api/v1/admin/categories | CATEGORY_WRITE | Create an active category; return 201. |
| PATCH | /api/v1/admin/categories/{id} | CATEGORY_WRITE | Partial update of editable fields only; archive state unchanged; return 200. |
| POST | /api/v1/admin/categories/{id}/archive | ADMIN only | Explicit archive operation; return 200. |
| POST | /api/v1/admin/categories/{id}/restore | ADMIN only | Explicit restore operation; return 200. |

Create fields: nameAr (required), nameEn (optional/nullable), slug (required), parentId (optional/nullable), sortOrder (optional; defaults to 0). PATCH accepts only supplied editable fields from the same set. Neither request accepts is_active or isActive. Response fields: id, parentId, nameAr, nameEn, slug, sortOrder, isActive. Do not invent category timestamps; V2 has no category created_at/updated_at columns.

Errors: 400 VALIDATION_ERROR for malformed UUID/body, invalid values, missing required fields or attempted archive-state input; 401 UNAUTHENTICATED/INVALID_TOKEN; 403 FORBIDDEN for insufficient role/permission; 404 NOT_FOUND for missing category/parent; 409 for duplicate globally unique slug, depth/cycle or parent-child lifecycle conflict, and concurrent state conflict; 500 INTERNAL_ERROR without SQL details.

### 8.5 Category audit contract

Extend the existing AuditEventWriter and V9 store.audit_events table; no migration. Record one event for each successful create/update/archive/restore with actor ID/role, action, entity type CATEGORY, entity ID, correlation ID and allowlisted before/after snapshots. Allowlist only id, parentId, nameAr, nameEn, slug, sortOrder and isActive. Do not serialize arbitrary DTO/entity/request objects. Mutation and audit insert share one transaction; audit failure rolls back the category mutation. Do not record IP or User-Agent for category mutations.

### 8.6 Exact Phase 2 file allowlist

Phase 2 must branch from BackendApp at exact base SHA ea458eee46d27a721d2866a501e0d5a934363e5f. If BackendApp has moved, stop and request a new base decision. Create one Draft PR to BackendApp only. Allowed files:

Existing files to modify:
- backend/src/main/java/com/classicstore/audit/AuditEventWriter.java — same-transaction category mutation audit methods.
- backend/src/main/java/com/classicstore/config/SecurityConfig.java — category route authorization wiring only if required; preserve the ADM2-01 matcher and customer behavior.
- backend/src/test/java/com/classicstore/catalog/CatalogIntegrationTest.java — public archive visibility and retained product visibility regressions.
- docs/api/openapi.yaml — complete category Admin endpoints, request/response schemas and error contract.

New files:
- backend/src/main/java/com/classicstore/admin/category/AdminCategoryController.java
- backend/src/main/java/com/classicstore/admin/category/AdminCategoryService.java
- backend/src/main/java/com/classicstore/admin/category/AdminCategoryRepository.java
- backend/src/main/java/com/classicstore/admin/category/AdminCategoryDtos.java
- backend/src/main/java/com/classicstore/admin/security/AdminPermissionService.java — DB-backed permission/role checks, default deny, used by service methods.
- backend/src/test/java/com/classicstore/admin/AdminCategoryIntegrationTest.java
- backend/src/test/java/com/classicstore/admin/AdminCategoryConcurrencyIntegrationTest.java

No other file, dependency, workflow, migration, schema source, generated migration or product API is authorized. If an unlisted file is required, stop and ask. V1-V10 remain immutable.

### 8.7 Required Phase 2 tests

- ADMIN and EDITOR can list/detail via CATEGORY_WRITE; CUSTOMER and operational roles are denied; anonymous is 401.
- ADMIN and EDITOR can create/update; CUSTOMER and operational roles are denied.
- EDITOR cannot archive/restore; ADMIN can. Direct service invocation without a valid actor/DB permission is denied.
- New categories default active. Create/update reject is_active and isActive with 400; generic update cannot change archive state.
- Invalid fields/IDs return 400, missing category/parent returns 404, duplicate slug returns 409.
- Enforce max depth two, reject self-parent/cycles, and reject reparenting that creates depth three.
- Parent archive with active children returns 409; archive children then parent succeeds. Child restore under archived parent returns 409; restore parent then child succeeds.
- Archive/restore preserves every product/category join row.
- Each successful mutation creates exactly one correctly attributed audit event with allowlisted snapshots. Audit insert failure rolls back the mutation.
- PostgreSQL concurrency tests prove conflicting hierarchy/lifecycle operations cannot violate depth, cycle or parent/child archive invariants.
- Public category API omits archived categories; product category projections omit archived category metadata; otherwise-visible products remain visible; categoryId filtering by an archived category returns no products.

### 8.8 Task mapping and authorization gate

BE-013 is the Categories delivery task. BE-014 products remain a later separately authorized slice. BE-009 remains the broader Admin API umbrella until the PO resolves its parent/child hierarchy. BE-017 is already Merged under ADM2-01 and is not part of this category task.

At the time this Phase 1 plan was first recorded, Phase 2 had not yet been authorized. The PO subsequently authorized Phase 2 on 2026-12-27; see §8.9 for the implementation, final Head, CI evidence and current Draft PR state.


## 8.9. 2026-12-27 implementation update — PO decisions and PR #41

This section supersedes the Phase 2 authorization gate and any earlier statement in §8 that the category implementation has not started. The PO explicitly authorized Phase 2 in the 2026-12-27 instruction. The following four decisions override any conflicting wording elsewhere in §8:

1. **PATCH presence and null semantics:** an omitted field is unchanged. Explicit `parentId: null` makes the category a root. Explicit `nameEn: null` clears the English name. Explicit null for `nameAr`, `slug`, or `sortOrder` returns HTTP 400.
2. **Archived category updates:** an archived category may update `nameAr`, `nameEn`, `slug`, and `sortOrder`. A real change to `parentId` returns HTTP 409. Re-sending the same parent value does not change the parent.
3. **Repeated lifecycle operation:** archiving an already archived category and restoring an already active category each return HTTP 409 and do not create a category mutation audit event.
4. **Service-level authorization rejection:** rejection inside the service returns HTTP 403 and attempts `ADMIN_ACCESS_REJECTED` in an independent `REQUIRES_NEW` transaction, best-effort. Audit failure must not change the 403 response. EDITOR archive/restore rejection is covered by integration tests.

### Implementation delivery

- **PR:** [#41 — feat(admin): add category administration API](https://github.com/mosalah00x-source/classic-store-New/pull/41)
- **State:** Open Draft PR. It has not been marked Ready and has not been merged.
- **Branch:** `backend/adm-2-02-categories-admin`
- **Base:** `BackendApp` at `ea458eee46d27a721d2866a501e0d5a934363e5f`; live ref comparison after implementation still showed this exact base.
- **Final Head SHA:** `788e732cc0c3a9e48e357fe1f741b41eaf6e306c` (after PO-requested test follow-up).
- **CI:** [Run #52125884483](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52125884483) completed `success` on exact final Head `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`. `api-lint`, `verify migrations`, and `backend` all succeeded. Backend Maven verify: 81 tests, 0 failures, 0 errors, 0 skipped; `AdminCategoryIntegrationTest` 20/20 and `AdminCategoryConcurrencyIntegrationTest` 3/3.
- Earlier CI failures were fixed within the allowlist: Run #52116415745 failed test compilation because a Java text block was split around an interpolated UUID; SQL bind parameters replaced interpolation. Run #52117386256 then failed the direct-service rejection audit assertion because the MockHttpServletRequest fixture had no servletPath, so the existing RequestMatcher correctly did not match; the test now sets the servletPath. Run #52117713783 is the successful final rerun on the exact final Head SHA.
- The migration verification job passed: migration lock/source checks, all V1–V10 migrations and PostgreSQL invariants passed. No migration file or V1–V10 source was changed in the PR.

### Exact PR file list (10 files)

1. `backend/src/main/java/com/classicstore/admin/category/AdminCategoryController.java` — new.
2. `backend/src/main/java/com/classicstore/admin/category/AdminCategoryDtos.java` — new; rejects archive-state and unknown input fields, preserves missing/null PATCH semantics.
3. `backend/src/main/java/com/classicstore/admin/category/AdminCategoryRepository.java` — new; category persistence and shared transaction-scoped advisory lock.
4. `backend/src/main/java/com/classicstore/admin/category/AdminCategoryService.java` — new; DB-backed service permission calls, lifecycle/hierarchy rules, transaction and audit orchestration.
5. `backend/src/main/java/com/classicstore/admin/security/AdminPermissionService.java` — new; DB-backed permission/ADMIN role checks and independent best-effort rejection audit.
6. `backend/src/main/java/com/classicstore/audit/AuditEventWriter.java` — modified; atomic CATEGORY mutation audit writer.
7. `backend/src/test/java/com/classicstore/admin/AdminCategoryConcurrencyIntegrationTest.java` — new; PostgreSQL concurrent create/archive and opposing reparent tests.
8. `backend/src/test/java/com/classicstore/admin/AdminCategoryIntegrationTest.java` — new; role, PATCH, lifecycle, audit and rollback tests.
9. `backend/src/test/java/com/classicstore/catalog/CatalogIntegrationTest.java` — modified; archived category storefront visibility while preserving product visibility and links.
10. `docs/api/openapi.yaml` — modified; complete Admin category API contract.

No other file changed. In particular: no `SecurityConfig.java` change was needed because the existing ADM2-01 admin matcher already gates the route boundary; no migration, dependency, workflow, product endpoint or product behavior change was made.

### Current handoff

- BE-013 is In progress and tracked by Draft PR #41; it is not Merged or Done.
- BE-014 products remain outside this PR. BE-009 remains the broader Admin API umbrella pending the PO's parent/child hierarchy decision.
- Review the PR diff and CI evidence. Do not mark Ready, merge, implement products, or start BE-018 without separate PO direction.


## 8.10 PO review follow-up — required category test coverage [USER]

The PO reviewed PR #41's diff and found no production-code defect in the five reviewed areas, but identified missing §8.7 acceptance tests. The PO explicitly authorized **test-only additions** to the two existing category test files, with a production fix permitted only if a new test exposes a real defect and only within the already approved file allowlist.

Required additions:
- 404 for get, patch, archive and restore when the category is absent, and 404 for a missing parent.
- 400 for malformed category IDs and malformed JSON.
- 409 when a category is assigned itself as parent.
- 409 when a root category that has children is moved under another root.
- Deterministic PostgreSQL lock proof: hold the category advisory-lock key from an independent connection and prove create, patch, archive and restore wait until it is released.
- Assert that both `before_data` and `after_data` contain exactly the seven allowlisted snapshot keys: `id`, `parentId`, `nameAr`, `nameEn`, `slug`, `sortOrder`, `isActive`.

The original simultaneous-operation tests remain; no assertion may be weakened. PR #41 must remain Open / Draft. No Ready or Merge action is authorized.

**Separate non-blocking follow-up:** the current slug validation accepts any non-empty string, including whitespace and `/`. If category slugs are used as storefront URL segments, define a URL-safe slug contract and validation/normalization in a separate task. This is not part of PR #41 and no slug behavior is changed here.


### Test-follow-up CI diagnosis

- Run #52125220361 and Run #52125384169 failed on intermediate Heads because the pre-existing concurrent child-create/parent-archive test asserted only one serialization order. The observed `[409, 200]` outcome is also valid: archive wins, then child creation is rejected. The test was corrected to assert only the two valid serialized outcomes and verify the matching final database state; no production code or invariant was weakened.
- Run #52125615206 failed test compilation because the captured status variables were declared inside the `try` block but read after it. Their declarations were moved before the block; no production code changed.
- Final exact-Head Run #52125884483 passed all jobs and all 81 backend tests.
