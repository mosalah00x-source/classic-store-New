# STATE — Classic Store

## Current handoff — ADM2 category implementation (2026-12-28)

- **Phase 1:** documentation-only planning completed.
- **Phase 2:** PR [#41](https://github.com/mosalah00x-source/classic-store-New/pull/41) is **Open / Ready / not merged**.
- **Branch:** `backend/adm-2-02-categories-admin`.
- **Base:** `BackendApp` exact SHA `ea458eee46d27a721d2866a501e0d5a934363e5f`; live ref was verified at this SHA before the Ready transition.
- **Final PR Head:** `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`; live PR Head matched before the Ready transition.
- **CI:** exact-Head Run [#52125884483](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52125884483) succeeded. `backend`, `api-lint`, and `verify migrations` all passed; backend Maven verify reported 81 tests, 0 failures, 0 errors, 0 skipped.
- **PO-approved semantics:** PATCH omission leaves a field unchanged; null `parentId` makes root and null `nameEn` clears it; null `nameAr`, `slug`, or `sortOrder` returns 400. Archived categories may edit the four non-parent fields; changing `parentId` returns 409. Repeated archive/restore returns 409 without a category mutation audit event. Service-level permission rejection returns 403 and attempts best-effort `ADMIN_ACCESS_REJECTED` in an independent transaction.
- **Implementation and tests:** category API, DB-backed service permissions, two-level hierarchy/lifecycle enforcement with a shared transaction-scoped PostgreSQL advisory lock, atomic allowlisted category audit, storefront regressions, HTTP/audit tests, and deterministic lock/concurrency tests. Backend test coverage includes 20 category integration tests and 3 PostgreSQL concurrency tests.
- **Diff:** exactly 10 approved files. No migration V1–V10, dependency, workflow, product, or product-behavior changes. The final follow-up changed only the two authorized test files; no production code changed.
- **BE-013:** In progress pending review and separate merge authorization; PR #41 is Ready, not merged. **BE-019** remains a separate, non-blocking planned slug-contract follow-up. BE-014 products remain future scope. BE-017 remains Merged, not Done, pending the manual bootstrap-command exercise.
- **Next:** await PR review and a separate explicit PO merge decision. If authorized later, use Create a merge commit only; no squash/rebase. No merge was performed in this session.



**Repository:** mosalah00x-source/classic-store-New
**Branch:** docs/project-reference (canonical documentation branch; documentation-only updates are committed directly without a PR)
**Last updated:** 2026-12-27
**Task status snapshot:** DB-008 = `Merged` (not Done); DB-009 = `Merged` (not Done); BE-008 = `In progress`; BE-017 = `Merged`. `tasks/REGISTER.md` is the canonical task-status table.
**Basis:** live GitHub review on 2026-12-01. PR #38 is merged to `BackendApp` at exact Merge SHA `e761928f34d3419b1b0ccf1dcc6267e00300dba8` (13:06:45 UTC); merge commit has two parents and pinned V8 source commit `ba3169f71dcf72924b3772221f2c4bcb18d1d76c` is an ancestor of the merge. Backend CI push Run #201 / [46652940802](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46652940802) completed `success` on that exact Merge SHA. All three jobs (`verify migrations`, `api-lint`, `backend`) succeeded. The `verify migrations` log confirms `generate-migrations.py --check`, pinned V1–V7/V8 sources and all eight migration hashes, hash-tamper self-tests, clean V1–V8 on PostgreSQL 16 / Flyway 10.20.1, Flyway idempotence, migration invariants, and V1–V7-to-V8 upgrade with EDITOR absent before V8 and present after, followed by an idempotent rerun. The branch-retention gates are satisfied; PO may now delete `backend/adm-1-v8-editor-role`.

> This file is the single entry point for every session. Read it first, then `tasks/REGISTER.md`, then the latest entry in `tasks/RECONCILIATION-LOG.md`. Do not duplicate REGISTER content here. Follow [WORKING-RULES.md](./WORKING-RULES.md), Rule R-01, for every unfinished-task handoff.

## Last completed step
- Reconciled the conflicting conversational handoff claims against the live canonical files. Current live STATE.md Blob SHA before this update was 94e4287af026fd2cf8d497dfdae30f60990f1afd; current live REGISTER.md Blob SHA was 5708238a8132008cd8d81571d02cbd4f242f8689. The current STATE already recorded Run #201 success and safe branch deletion, but retained one obsolete phrase referring to pending Run #201 evidence and a stale next-step sequence; these are corrected in this session. The earlier conversational Blob SHA c10caf30f868759d8e3b124a86b39ef21cc4dda8 does not match the current live blob and was not found as the current branch version during this reconciliation.
- Adopted the approved canonical working rules directly on `docs/project-reference` (documentation-only exception; no PR). Commit: `354972b63218727f47ada501b5b0d8e5b616d05c`; [view WORKING-RULES.md](https://github.com/mosalah00x-source/classic-store-New/blob/docs/project-reference/docs/project-reference/WORKING-RULES.md).
- PR #35 (FE-011 / F8) merged into `FrontendApp` on 2026-12-01 at 11:40:02 UTC. Head SHA: `1ce965d4f5c930a8972352507da527fa7dc5864a`; Merge SHA: `9eb13ba5d137725bd0684de718433e4ffd2f067f`. Exact Merge-SHA push CI: frontend-ci Run #137 / [46638643365](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46638643365), success on the exact Merge SHA; all five frontend gates passed.
- PR #34 ENV-01 merged to `FrontendApp`; Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. Exact Merge-SHA push CI verified success: frontend-ci Run #135 / [46632869665](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46632869665), event `push`, exact SHA, frontend job and all five gates passed.
- Completed ADM-1 documentation review and applied the PO-approved changes to `ADM-1-plan.md` and `tasks/ADM-EPIC.md` directly on `docs/project-reference`. The plan now defines V8 as an `EDITOR`-only enum addition, requires a new separate V8 source without modifying existing sources, preserves V1–V7 contents/hashes, records no down-migration, separates permission mapping/Audit Log into a later PR, and leaves archived-category visibility open for a PO decision before ADM-4. ADM-7 explicitly depends on BE-001, BE-002, BE-003 and FE-017. `REGISTER.md` was not changed because no task status/evidence changed. No code, migration, OpenAPI, PR, or implementation was created.
- Earlier review gaps on role naming, `/admin` placement, category archive semantics, and ADM-7 dependencies were resolved in the PO-approved documentation update. Archived-category visibility across navigation, homepage category grid, and catalog filters remains intentionally open for a PO decision before ADM-4.
- Backend facts verified on `BackendApp`: `store.user_role` in V1 contains `CUSTOMER, ADMIN, OPERATIONS, WAREHOUSE, SUPPORT` and no `EDITOR`; `backend/src/main/java/com/classicstore/admin/package-info.java` is only a package marker; `SecurityConfig.java` currently uses stateless JWT, disables CSRF, and has no fine-grained admin permission policy; no admin controllers are evidenced by the reviewed admin package; no audit-log migration or admin image-upload service is present in the reviewed source. Migration tooling is pinned to V1–V7 and exactly seven files, and backend CI asserts seven migrations, so V8 requires a versioned immutable-source/generator/lock/CI update, not just a new SQL file.
- PO has now granted written executive authorization for exactly one ADM-1 implementation PR (V8 / EDITOR), recorded verbatim in `ADM-1-plan.md` section 13. Authorized branch: `backend/adm-1-v8-editor-role` from `BackendApp`; PR must target `BackendApp` and remain Draft. Only the listed files/scope are allowed. The V8 source path is intentionally left to implementation and must be disclosed in the PR. The clean V1–V8 and V1–V7-to-V8 upgrade tests are mandatory; if CI does not cover upgrade, add a migration test within the allowed test files. Stop if any V1–V7 source/file/hash would change or an unlisted file is required. No Ready transition, merge, or subsequent PR is authorized.
- PO resolved the PR #38 source-pin caveat: **Merge commit only; Squash prohibited**, with no generator-code change in this PR. Added the canonical rule to `WORKING-RULES.md`, documented optional follow-up source-pin hardening in `ADM-1-plan.md` §14, and updated PR #38 description. PR #38 was subsequently merged by the PO using a merge commit. Run #201 is now verified successful on the exact Merge SHA; there is no pending Run #201 evidence.
- [PR #38](https://github.com/mosalah00x-source/classic-store-New/pull/38) was created from `backend/adm-1-v8-editor-role` to `BackendApp`. Head SHA: `9f0927025bc999ab7f8ea445da947174e45c72fd`; base SHA: `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`. The implementation chose and disclosed `backend/db/reference/Classic_Store_V8.sql` as the separate V8 source. Exactly five files changed, all within the PO allowlist. V1–V7 migration Git blob SHAs were individually compared with `BackendApp` and all seven are identical. Backend CI Run #200 / [46649124579](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46649124579) completed success on the exact Head SHA; jobs `api-lint`, `verify migrations`, and `backend` all passed. Clean V1–V8 passed on PostgreSQL 16.16 / Flyway 10.20.1; Flyway rerun reported schema up to date. Upgrade DB applied V1–V7 with `-target=7`, then exactly V8; EDITOR was absent before and present after; upgrade Flyway rerun reported schema up to date. Backend `./mvnw -B verify` reported BUILD SUCCESS (38 tests, 0 failures/errors/skips). The PO selected Create a merge commit; Squash was prohibited. PR #38 was merged on 2026-12-01 at 13:06:45 UTC; actual Merge SHA: `e761928f34d3419b1b0ccf1dcc6267e00300dba8`. The merge commit has exactly two parents (old `BackendApp` base `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce` and PR head `9f0927025bc999ab7f8ea445da947174e45c72fd`); pinned V8 source commit `ba3169f71dcf72924b3772221f2c4bcb18d1d76c` is reachable in merge history. Backend CI Run #201 / [46652940802](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46652940802) is a `push` on `BackendApp` targeting the exact Merge SHA and completed `success`. All three jobs (`verify migrations`, `api-lint`, `backend`) succeeded. The `verify migrations` log explicitly shows `python backend/scripts/generate-migrations.py --check` passing and verifies all eight source/migration hashes; its tamper self-tests for V1 and V8 pass. Clean DB applied all 8 migrations through v8 on PostgreSQL 16 / Flyway 10.20.1; rerun reported schema up to date and invariant checks confirmed EDITOR and migration history. Upgrade DB applied V1–V7 to v7 with EDITOR absent, then exactly V8 to v8 with EDITOR present; rerun reported schema up to date. The branch-retention gates are satisfied; the PO may delete the PR branch.
- FE-021 remains Closed by explicit PO decision: retain 8 homepage category cards as an intentional deviation from the 5-card prototype; no code change.
- PR #35 manual smoke test was reported by PO on exact Head SHA `1ce965d4f5c930a8972352507da527fa7dc5864a`; homepage `/ar` and one product detail page passed. FE-011 remains Merged, not Done, pending applicable acceptance/Visual QA gates.

## Next step (one task at a time)
1. Run #201 / [46652940802](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46652940802) is verified `success` on exact Merge SHA `e761928f34d3419b1b0ccf1dcc6267e00300dba8`; all three jobs succeeded and logs confirm generator check, clean V1–V8, V1–V7-to-V8 upgrade, Flyway reruns and backend job. The PO may delete `backend/adm-1-v8-editor-role` now. The assistant has not deleted it.
2. Review the proposed documentation-only V9 plan diff presented in this session. Do not update ADM-1-plan.md until the PO approves the diff. The proposed scope is V9 schema/seed/guards only; permission enforcement and application Audit Log integration are deferred to ADM-2 with the first real admin endpoints. No implementation is authorized.
3. Resolve the archived-category visibility decision (navigation menu, homepage category grid, catalog filters) with the PO before ADM-4.
4. Collect pending Visual QA evidence in one later session: Mega Menu, homepage Dark mode, and mobile 390×844. Keep all pending QA rows open until actual evidence is supplied.
5. PR #34 / OPS-007 exact Merge-SHA CI remains verified success: push Run #135 / `46632869665` completed success on exact Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`; frontend job and all five gates passed.

## Waiting / blocked
- Run #201's exact Merge-SHA gates are verified successful. Branch deletion is now safe under WORKING-RULES.md; deletion remains the PO's action and has not been performed by the assistant.
- Await PO review of the proposed V9 plan diff and decisions on the remaining permission boundaries. No V9 implementation, branch, or PR is authorized.
- Decide whether archived categories disappear from the navigation menu, homepage category grid, and catalog filters; this decision is required before ADM-4.
- Visual QA remains open for the pending storefront states/screens; FE-011 is Merged, not Done, until its applicable QA/acceptance gates are closed.
- PR #34 / OPS-007 exact Merge-SHA CI is verified success by push Run #135 / `46632869665`; no further action is waiting on this item.

## Open items (pointers only)
- Issue #36 / FE-022: showcase scenario forces page size 10 even with `API_MOCKING` off; separate PR, real-API check not executed.
- FE-010 (F7), FE-012 (F10): planned, no task file.
- QA-001 to QA-004: screenshots pending.

## Session rules
- Follow [WORKING-RULES.md](./WORKING-RULES.md), especially R-01 unfinished-task handoff.
- Read state from GitHub, not from chat memory.
- Do not reopen closed tasks unless a new change affects them.
- Do not edit `FrontendApp` or `BackendApp` directly; do not merge without PO approval.
- Never record CI success without verifying the exact SHA.
- Never mark Done until the Done gates are met.
- At session end update this file, `REGISTER.md` (only if a task status changed) and add one entry to `RECONCILIATION-LOG.md`.


## V9 PO authorization and execution handoff — 2026-12-01

- PO approved the four required corrections and granted scoped executive authorization for exactly one V9 schema-only PR.
- Canonical authorization text is recorded verbatim in `ADM-1-plan.md` §12; plan commit `0b89738c0afe11b5b3dd7232f9d69cfb2eb53332`, plan Blob SHA `b0c2ada148d44d80a79b6fc80358f7e6b93b416a`.
- V9 scope: permissions, role_permissions, ADMIN/EDITOR seed, audit_events, UPDATE/DELETE/TRUNCATE guards. Application enforcement and event integration remain deferred to ADM-2.
- Required corrections: nullable actor_user_id with no FK or NO ACTION only; nullable actor_ip; explicit Flyway group=false; read-only app DB username discovery from repository configuration, record username only, never expose secrets; no secret-specific audit columns and no secrets in test fixtures.
- EDITOR matrix is option C and immutable after V9 merge; changes later require a new migration (e.g. V10). CATEGORY_ARCHIVE and image permissions remain open with no seed.
- Authorization permits implementation and one Draft PR only. No Ready, merge, or scope expansion.
- Branch target: `backend/adm-1-v9-permissions-audit-schema` from `BackendApp`.
- **Current execution state:** documentation authorization recorded. Branch/PR creation and implementation are next; no claim of code completion or CI success.
- **R-01:** Done — PO authorization recorded and plan updated. Remaining — create branch, implement V9 within exact file allowlist, run tests, open Draft PR. Waiting — no external blocker; do not transition to Ready or merge. Next — create the authorized branch from current BackendApp HEAD and implement V9.


## PR #39 — V9 permissions and audit schema [UNV]

- PR: https://github.com/mosalah00x-source/classic-store-New/pull/39
- Branch: `backend/adm-1-v9-permissions-audit-schema`
- Base: `BackendApp` at `e761928f34d3419b1b0ccf1dcc6267e00300dba8`.
- Current PR Head SHA: `fc7913e78534bd27927f67b9417cf7e7d3b6af66` (initial Head `61133910eb547e4e046498f0b4f157874b4c77e2`).
- PR opened Draft; no Ready or Merge.
- Changed files (6): backend-ci workflow, db-source.lock, V9 source, migration generator, application.yml, generated V9 migration. All are within the authorized allowlist.
- V9 source pin: commit `24be4b52bb5888e705f39e45d271c2377890a39f`; source SHA256 `6af7882593da3e41d533842423fd9028a05f9b68902326674f2c926fed01dcc0`.
- Application DB username: config placeholder `JDBC_USER`, default `postgres`; no separate Flyway user configured. CI Flyway username `postgres`. No passwords/secrets were read or printed. Runtime environment overrides remain unknown.
- `spring.flyway.group=false` explicitly configured; all CI Flyway invocations set `-group=false`.
- **Verification status:** Run #202 and #203 failed at `generate-migrations.py --check` due an incorrect manually entered V9 migration hash in db-source.lock. Run #203 diff identified generator hash `ffafc365d1f10ed2c5aca7d1c0bde9bb35b75c9251c3804f6071c89d6e80762d`; lock corrected. Run #204 (`46657722135`) has `verify migrations` success on exact current Head SHA `fc7913e78534bd27927f67b9417cf7e7d3b6af66`; `api-lint` success; `backend` Maven verify still in progress [UNV]. Do not mark implementation complete or request Ready.
- **R-01:** Done — branch and Draft PR created within scope. Remaining — inspect workflow run, generator output, clean/upgrade/rerun, audit UPDATE/DELETE/TRUNCATE rejection, and exact file allowlist. Waiting — CI evidence. Next — verify backend-ci on exact PR Head SHA, fix only within allowlist if required, keep PR Draft.


### Run #204 partial verification update
- Exact Head SHA: `fc7913e78534bd27927f67b9417cf7e7d3b6af66`.
- `verify migrations`: completed success. Generator check, hash tamper, clean V1..V9, Flyway rerun, schema/seed invariants, V1..V8 upgrade to V9, username check, and UPDATE/DELETE/TRUNCATE rejection tests all succeeded.
- `api-lint`: success.
- `backend`: completed success; Maven reports `BUILD SUCCESS` (30.901 s).
- Run URL: https://github.com/mosalah00x-source/classic-store-New/actions/runs/46657722135


### Run #204 final result [GH]
- Run #204 completed `success` on exact Head SHA `fc7913e78534bd27927f67b9417cf7e7d3b6af66`: https://github.com/mosalah00x-source/classic-store-New/actions/runs/46657722135
- Jobs: `api-lint` success, `verify migrations` success, `backend` success.
- Backend Maven log reports `BUILD SUCCESS`.
- PR #39 remains Open / Draft / not merged. No Ready or Merge action was taken.
- Six changed files exactly match the allowlist. Base `BackendApp` SHA remains `e761928f34d3419b1b0ccf1dcc6267e00300dba8`.
- **Next:** PR is ready for PO review only. PO decides whether/when to mark Ready; merge requires separate PO action. Keep branch until exact Merge-SHA push CI and generator check after merge.


### R-01 review follow-up — PR #39 source-level inspection

- Reviewed actual V9 source, generated migration, lock, CI workflow, application config and PR changed-file list at Head SHA `fc7913e78534bd27927f67b9417cf7e7d3b6af66`; PR remains Draft and unchanged.
- Generated V9 migration is byte-for-byte equal to the pinned V9 source transaction with BEGIN/COMMIT wrappers removed and one trailing newline.
- The V9 lock hash correction commit is exactly one commit after the diagnostic-generator commit and changes exactly one file: `backend/db-source.lock`, one line added and one deleted (the V9 migration hash only). V1–V8 hash lines match BackendApp.
- Six changed files: `.github/workflows/backend-ci.yml`, `backend/db-source.lock`, `backend/db/reference/Classic_Store_V9.sql`, `backend/scripts/generate-migrations.py`, `backend/src/main/resources/application.yml`, `backend/src/main/resources/db/migration/V9__permissions_and_audit_schema.sql`.
- CI guard test performs an INSERT first, then requires the custom append-only error text for UPDATE, DELETE and TRUNCATE, and verifies the inserted row remains. It checks the message text, not SQLSTATE.
- Application datasource default username and Flyway CI username are both `postgres`; this is a superuser in the current local/CI setup. Triggers are not tamper-proof against a superuser/table owner. New pre-deployment least-privilege runtime DB user requirement recorded in ADM-1-plan.md §3.7.
- No PR file, PR state, or branch was changed in this review. No Ready/Merge action.


### PO decision on PR #39 allowlist exception and Ready
- Accepted exception: `backend/src/main/resources/application.yml` (`spring.flyway.group: false`). Classification is **5 allowlist matches + 1 PO-accepted exception**.
- PR #39 description records the exception. PO authorized Ready; PR is now Ready for review, not merged.
- PO will merge personally using Create a merge commit only. Await exact Merge-SHA push CI and generator check after merge; do not delete branch before both pass.
- V10 open items recorded in ADM-1-plan.md §3.8. BE-008 remains In progress.


## PR #39 — V9 merged and post-merge verification closed — 2026-12-02

- PR #39 is merged and closed: https://github.com/mosalah00x-source/classic-store-New/pull/39.
- Merge method verified as Create a merge commit: Merge SHA `1d51a796445d3326be002ff16d65468cfe72ae83`, with two parents: base `e761928f34d3419b1b0ccf1dcc6267e00300dba8` and PR Head `fc7913e78534bd27927f67b9417cf7e7d3b6af66`.
- `BackendApp` points to the exact Merge SHA. Backend CI push Run #205 / [46851640254](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46851640254) completed success on that exact SHA. Jobs `api-lint`, `verify migrations`, and `backend` all succeeded.
- Run #205 `verify migrations` log explicitly confirms `python backend/scripts/generate-migrations.py --check` and `--check --self-test`; 9 migrations validated; clean V1–V9 apply; Flyway rerun is up to date; V1–V8 upgrade then V9 succeeds; append-only UPDATE/DELETE/TRUNCATE rejection tests pass. Backend job succeeded.
- Branch-retention gates are satisfied. The PO may delete `backend/adm-1-v9-permissions-audit-schema`. Assistant has not deleted it.
- PR #38 branch `backend/adm-1-v8-editor-role` also remains present at last branch-ref check; its Merge-SHA gates were previously verified by Run #201. PO may delete it. Assistant has not deleted either branch.
- DB-008 remains Merged (not Done). DB-009 audit schema/database guards are delivered by PR #39 and are recorded Merged (not Done). BE-008 remains In progress: application-level permission enforcement, admin endpoints, and application audit-event integration are still outstanding.
- Pre-deployment condition remains: a separate least-privilege runtime DB user, distinct from Flyway/schema owner, with INSERT permitted but UPDATE/DELETE/TRUNCATE denied on `store.audit_events`. V10 permission-mapping follow-ups remain documented in ADM-1-plan.md §3.8.
- Visual QA remains pending for Mega Menu, homepage Dark mode, and mobile 390×844 evidence.

### R-01 handoff
- **Done:** PR #39 merged with a two-parent merge commit; exact Merge-SHA push Run #205 succeeded; generator check/self-test and V1–V9 migration checks verified. Close-out recorded.
- **Remaining:** PO branch deletion for V8/V9 if desired; prepare ADM-2 review plan only (no implementation); collect pending Visual QA evidence.
- **Waiting:** PO review/decisions for ADM-2 security boundaries and API scope; runtime DB-user separation remains a pre-deployment requirement.
- **Next:** review the ADM-2 planning proposal; no branch, PR, or code execution is authorized.


## ADM-2 planning checkpoint — 2026-12-22

- Added [ADM-2-plan.md](./ADM-2-plan.md) as a documentation-only proposal on `docs/project-reference`; plan commit: `122d1f4068d8d97552ba10db6826c2370a35e5b2`.
- Verified the live `BackendApp` source at `1d51a796445d3326be002ff16d65468cfe72ae83`: identity login, refresh endpoint, JWT issuance/validation and stateless Spring Security filter already exist. No complete Admin controller/API implementation was found in the admin package. Refresh rotation/revocation and per-request DB role/status enforcement are not implemented by the inspected code.
- V1 `store.users` schema has no persisted first-login password-change flag. ADM-1-plan §7 and BE-017 require forced first-login password change; the plan records an additive V10 as the expected schema solution, without changing any migration.
- PostgreSQL transaction-scoped advisory lock is documented for serializing first-ADMIN bootstrap without a schema migration, subject to one transaction/connection covering lock, ADMIN check, insert and audit insert.
- The plan maps BE-017 to ADM2-01 and BE-013/BE-014 to the category-first/product-second delivery in ADM2-04. BE-009 remains a proposed umbrella task; task hierarchy and image metadata scope are explicitly left for PO decision. No task status changed.
- **Authorization:** no ADM2-01 or later implementation is approved. No code, migration, dependency, branch or PR was created. This checkpoint is documentation only.


## ADM-2 plan refinement — 2026-12-22

- Updated [ADM-2-plan.md](./ADM-2-plan.md) in commit `a38b63b091a5f1c353c4118bd2c827cce752106d`.
- Backend source rechecked at `BackendApp` commit `1d51a796445d3326be002ff16d65468cfe72ae83`: application context path is root (no servlet context-path configured); planned Admin matcher is `/api/v1/admin/**`, while login/refresh remain `/api/v1/auth/**`.
- `POST /api/v1/auth/refresh` calls `requireUser`, which checks the current DB account is active; disabled/missing users are rejected. Existing test `passwordChangeDoesNotInvalidateExistingRefreshToken` confirms old refresh tokens remain usable after password change. Reset-token fingerprints depend on password hash, so old reset tokens become invalid after password change/reset; JWTs are not similarly invalidated.
- Corrected V10 pipeline paths: `backend/db/reference/Classic_Store_V10.sql` (new immutable source), `backend/scripts/generate-migrations.py`, `backend/db-source.lock`, `backend/src/main/resources/db/migration/V10__admin_first_login_password_state.sql`, and `.github/workflows/backend-ci.yml`; added clean V1–V10 and V9→V10 upgrade verification requirements.
- Added test-only Admin security probe/controller path to verify 401/403 and ADMIN/EDITOR access before production Admin controllers exist.
- Backend refresh-token rotation/reuse detection/logout/password-change/reset revocation is proposed as ADM2-03 and a proposed BE-018 task; BE-012 / ADM-3 remains BFF/cookie/CSRF scope. BE-018 ID availability is not yet verified.
- PO decision suggestions remain proposals only: V10 `must_change_password BOOLEAN NOT NULL DEFAULT false`, operator-command bootstrap with secret via stdin/protected environment, no bootstrap IP, BE-009 umbrella with BE-013/BE-014 children, and image scope in ADM-6. No proposal is recorded as an approved decision.
- No implementation authorization was granted; no backend code, migration, CI workflow, branch or PR was changed.


## ADM-2 security design decisions — 2026-12-22

- PO approved the documentation-only design: matcher `.requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "EDITOR")` before `.anyRequest().authenticated()`; duplicated route prefixes were corrected.
- V10 adds `must_change_password BOOLEAN NOT NULL DEFAULT false` and `token_version BIGINT NOT NULL DEFAULT 0` to `store.users`; both access and refresh JWTs carry token_version. ADMIN/EDITOR tokens missing the claim are rejected.
- Every Admin request and ADMIN/EDITOR refresh checks active account, current role, must_change_password and exact DB/JWT token_version match. Refresh while forced change is pending returns 403 and issues no tokens.
- ADMIN/EDITOR password change (forced or ordinary) and reset update password hash, clear must_change_password and increment token_version in one transaction. Previous ADMIN/EDITOR access and refresh tokens are rejected; customer behavior is unchanged.
- BE-018 is a separate Planned Backend task for refresh-token rotation, reuse detection, token-family revocation and logout revocation; it is not part of ADM2-03 audit integration. Its ID was absent from the current REGISTER before this addition.
- ADM2-01 remains not authorized. No implementation is authorized.


## ADM2-01 implementation opened as Draft — 2026-12-22

- PO explicitly authorized ADM2-01 only and approved the four implementation decisions: operator-command bootstrap with password from stdin/protected environment; bootstrap actor is the new ADMIN with no IP; login IP uses the direct connection address and ignores X-Forwarded-For until deployment topology is defined; the plan's ADM2-01 file allowlist is approved and any extra file requires stopping for PO approval.
- Verified immediately before branching that BackendApp was exactly 1d51a796445d3326be002ff16d65468cfe72ae83. Created backend/adm-2-01-auth-bootstrap from that exact SHA.
- Opened [PR #40](https://github.com/mosalah00x-source/classic-store-New/pull/40) as Draft to BackendApp; PR remains Open / Draft / not merged. Head SHA: dd7e59398019e89950bdd8c7de7a23c828f998a7; base SHA: 1d51a796445d3326be002ff16d65468cfe72ae83.
- The PR changes 18 files, all within the approved ADM2-01 allowlist: .github/workflows/backend-ci.yml, backend/db-source.lock, backend/db/reference/Classic_Store_V10.sql, backend/scripts/generate-migrations.py, backend/src/main/java/com/classicstore/admin/bootstrap/AdminBootstrapCommand.java, backend/src/main/java/com/classicstore/admin/bootstrap/AdminBootstrapService.java, backend/src/main/java/com/classicstore/audit/AuditEventWriter.java, backend/src/main/java/com/classicstore/config/SecurityConfig.java, backend/src/main/java/com/classicstore/identity/IdentityController.java, backend/src/main/java/com/classicstore/identity/IdentityRepository.java, backend/src/main/java/com/classicstore/identity/IdentityService.java, backend/src/main/java/com/classicstore/identity/TokenService.java, backend/src/main/java/com/classicstore/identity/UserRecord.java, backend/src/main/java/com/classicstore/identity/security/JwtAuthenticationFilter.java, backend/src/main/resources/db/migration/V10__admin_first_login_password_state.sql, backend/src/test/java/com/classicstore/admin/AdminBootstrapIntegrationTest.java, backend/src/test/java/com/classicstore/admin/AdminSecurityIntegrationTest.java, and backend/src/test/java/com/classicstore/admin/AdminSecurityProbeController.java.
- V10 source is pinned to commit 02813dae9dd068447c8e397e1b1ddd172ae570a1; V1–V9 sources and migrations are unchanged in the compare result.
- Exact-Head PR CI Run #51071668445 ([run](https://github.com/mosalah00x-source/classic-store-New/actions/runs/51071668445)) completed success on the exact Head SHA dd7e59398019e89950bdd8c7de7a23c828f998a7. All three jobs passed: api-lint, verify migrations, backend. Migration logs confirm generator --check and --check --self-test, clean V1–V10, Flyway rerun, V9→V10 upgrade preserving an existing CUSTOMER row with defaults false:0, and audit append-only guard checks. Backend Maven verify: 51 tests, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS.
- No ADM2-02, ADM2-03 audit integration, BE-018 rotation/reuse detection, Ready transition, or Merge action was performed.

### R-01 handoff

- **Done:** exact base verified; scoped branch created; one Draft PR opened; 18 changed paths checked against the approved allowlist; V10 source/generator/lock/migration/CI scaffolding committed.
- **Remaining:** PO source review before any Ready decision. The exact-Head CI gates and tests are successful; do not change PR state without explicit PO instruction.
- **Waiting:** PO review; no Ready or Merge authorization.
- **Next:** PO reviews PR #40 and decides whether to authorize Ready. Keep PR #40 Draft.


## ADM2-01 repair follow-up — 2026-12-24

- PR #40 remains Open / Draft / not merged. Base remains `BackendApp` at `1d51a796445d3326be002ff16d65468cfe72ae83`. Before this follow-up, Head was `81103010992de954a30099c16be31bfd63be251a`.
- Exact-Head Run #51583471571 ([Run #218](https://github.com/mosalah00x-source/classic-store-New/actions/runs/51583471571)) completed failure. `api-lint` and `verify migrations` succeeded; `backend` failed in Maven `verify`: 56 tests, 2 failures, 0 errors, 0 skipped; compilation and test compilation succeeded.
- Failed tests:
  - `AdminSecurityIntegrationTest.forcedPasswordChangeBlocksAdminOperationsAndRefresh`: expected 403 but got 200 on the `/actuator/health` request. Root cause: `permitAll` allowed that request despite the filter assigning `ADMIN_BLOCKED`; a first-priority authorization matcher now denies requests marked `MUST_CHANGE_PASSWORD`.
  - `AdminSecurityIntegrationTest.loginAuditStoresNoUnknownIdentifier`: expected a LOGIN_FAILURE audit row with a non-null IP, but the MockMvc request did not set a remote address. The test now sets a deterministic direct remote address and asserts that exact address.
- `encodedAdminPathCannotBypassForcedPasswordChange` was not in the failed-test list in Run #218; the encoded-path test itself was not edited in this follow-up.
- Repairs were limited to two files already in the ADM2-01 allowlist: `SecurityConfig.java` and `AdminSecurityIntegrationTest.java`. Commits: `7eb0aaaa35a896b59ff97e8053c88582fc5856e6` and `49b121fc67457c5b592478ba078fcf0f39e971d9`. Latest PR Head at documentation time: `49b121fc67457c5b592478ba078fcf0f39e971d9`.
- Exact-Head Run #51586860128 (Run #219) was observed in progress at documentation time. Its final result is not yet known. Do not claim ADM2-01 repair complete until this run finishes and all required tests pass.
- `docs/project-reference/tasks/REGISTER.md` and `docs/project-reference/tasks/RECONCILIATION-LOG.md` are updated alongside this file. PR description remains unchanged until successful exact-Head CI.
- No Ready transition, Merge, ADM2-02, ADM2-03 audit integration, or BE-018 work was performed.


## ADM2-01 Run #219 failure diagnosis — 2026-12-24

- Run #51586860128 (Run #219) failed on exact Head `49b121fc67457c5b592478ba078fcf0f39e971d9`: api-lint and verify migrations succeeded; backend Maven verify failed with 56 tests, 1 failure, 0 errors, 0 skipped.
- Important correction: failure at `AdminSecurityIntegrationTest.loginAuditStoresNoUnknownIdentifier:226` is **not** the LOGIN_FAILURE query. Line 226 is the assertion for the successful-login row with `actor_ip::text='192.0.2.44'`. The LOGIN_FAILURE assertion is later in the method (line 235); execution stopped before it. Therefore Run #219 does not establish whether LOGIN_FAILURE was inserted or what IP it carries.
- Compare `dd7e59398019e89950bdd8c7de7a23c828f998a7...49b121fc67457c5b592478ba078fcf0f39e971d9` identifies the stricter exact-IP assertion and `setRemoteAddr("192.0.2.44")` as introduced by commit `49b121fc67457c5b592478ba078fcf0f39e971d9`. The earlier passing test only required a non-null actor_ip; it did not assert the exact address. The controller's loginFailure flow and AuditEventWriter were not changed in that commit.
- The failed workflow's PostgreSQL test container has been stopped; GitHub job logs contain the failed assertion but do not expose the audit_events rows. Actual actor_ip/action rows therefore remain unverified; do not claim the LOGIN_FAILURE row is absent.
- The warning at 12:41:27 occurred during `IdentityIntegrationTest.nonCustomerRoleCannotAccessCustomerAccountEndpoints`: a WAREHOUSE token requests `GET /api/v1/me`, receives the expected 403, and the current AccessDeniedHandler attempts to write `ADMIN_ACCESS_REJECTED`. This is an unrelated non-admin denial being audited.
- The over-broad AccessDeniedHandler behavior was introduced by commit `0dd793e95f09830ecee98864d574b4fc37b640d5`, which removed the admin-path condition and made every 403 call `rejectedAdminAccess`. The 12:41:45 warning is associated with the explicit test `loginAndRejectedAccessRemainAvailableWhenAuditInsertFails`, which deliberately installs an audit-insert rejection trigger and verifies best-effort behavior.
- No code or test file was changed during this diagnosis. PR #40 remains Draft. Next step is a diagnostic run that exposes the actual audit rows for the successful and failed login requests without weakening assertions; then fix the observed issue and scope rejection auditing to administrative rejections only.


## 2026-12-27 — ADM2-01 review accepted; PR #40 Ready [USER][GH]

### Exact refs and PR transition
- Before action, PR #40 was Open / Draft / not merged; Head SHA was exactly `c1943fa3b9fd0100bf0ea8b0937085ec11a7cee4`, and `BackendApp` was exactly `1d51a796445d3326be002ff16d65468cfe72ae83`. Both matched the PO's required preconditions.
- PO reviewed the full PR diff and authorized **Ready only**, explicitly withholding merge authorization.
- PR description was refreshed to describe the current implementation, exact-Head CI, the review findings, and the four follow-up notes before the Ready transition.
- PR #40 was then marked Ready for review. It remains Open, not merged. No merge action was performed.
- PR: https://github.com/mosalah00x-source/classic-store-New/pull/40
- Exact Head: `c1943fa3b9fd0100bf0ea8b0937085ec11a7cee4`; base BackendApp: `1d51a796445d3326be002ff16d65468cfe72ae83`.

### Exact-Head CI evidence
- Run #52102918549: https://github.com/mosalah00x-source/classic-store-New/actions/runs/52102918549 — completed `success` on exact Head `c1943fa3b9fd0100bf0ea8b0937085ec11a7cee4`.
- Jobs `backend`, `api-lint`, and `verify migrations` all completed successfully. The exact commit check-runs also report success.
- This is the CI result verified from GitHub during this session; the earlier Run #51071668445 on the older Head is historical and is not the current validation evidence.

### PO review findings and follow-up notes
- Review accepted the code diff: 18 changed files remain within the approved ADM2-01 allowlist; V1–V9 are unchanged; the shared `adminRequestMatcher` scopes both authorization and rejected-admin auditing; the real encoded-path request test asserts 403 and the matching audit row; the warehouse `/api/v1/me` denial does not create an admin-rejection event; manual mock assertion/debug output are absent; IP comparisons use `host(actor_ip)`.
- Follow-up 1 — rejected-access audit volume: unauthenticated requests to `/api/v1/admin/**` can create append-only audit rows; consider rate limiting in ADM2-05.
- Follow-up 2 — bootstrap operations: disable `ADMIN_BOOTSTRAP_ENABLED` after the first successful bootstrap; manually exercise the operator command once in the deployment procedure because the command itself is not covered by an execution test.
- Follow-up 3 — JWT filter path handling: the filter still checks the raw path for non-admin token handling; the reviewed admin matcher rejects encoded admin paths, so the review found no bypass in the current boundary. Revisit during security hardening.
- Follow-up 4 — matcher deprecation: `AntPathRequestMatcher` is deprecated in newer Spring Security versions; evaluate a supported replacement in a separately scoped maintenance/security task.
- These are follow-up notes, not blockers to the Ready decision. No ADM2-02, ADM2-03 audit integration, BE-018, or merge work was performed.

### R-01 handoff
- **Done:** exact base/head preconditions verified; PR description refreshed; exact-Head CI verified; PO review outcome recorded; PR moved from Draft to Ready.
- **Remaining:** independent review/approval and a separate explicit PO merge decision. If merged, use Create a merge commit only; Squash/Rebase are prohibited.
- **Waiting:** PR review and separate merge authorization.
- **Next:** wait for review. Do not merge or start another ADM-2 phase without separate authorization.


## 2026-12-27 — ADM2-01 merged; Merge-SHA CI passed [USER][GH]

### Merge evidence
- PO explicitly authorized merging PR #40 to `BackendApp` with **Create a merge commit only**. The required pre-merge values matched: PR Head `c1943fa3b9fd0100bf0ea8b0937085ec11a7cee4`; BackendApp base `1d51a796445d3326be002ff16d65468cfe72ae83`; exact-Head CI Run #52102918549 had all three jobs successful.
- PR #40 was merged successfully using GitHub merge method `merge` (not Squash or Rebase). Merge SHA: `ea458eee46d27a721d2866a501e0d5a934363e5f`.
- PR: https://github.com/mosalah00x-source/classic-store-New/pull/40
- BackendApp now points to the Merge SHA. The implementation branch `backend/adm-2-01-auth-bootstrap` was not deleted.

### CI on the exact Merge SHA
- Run #52111016778: https://github.com/mosalah00x-source/classic-store-New/actions/runs/52111016778 — event `push`, branch `BackendApp`, exact Head/Merge SHA `ea458eee46d27a721d2866a501e0d5a934363e5f`, completed `success`.
- All three jobs succeeded: `backend`, `api-lint`, and `verify migrations`.
- Migration verification included pinned source/hash checks, clean migration application, Flyway idempotence, migration invariants, V1–V9 to V10 upgrade with existing CUSTOMER default state `false:0`, database-user checks, and append-only audit guard checks.
- Backend job completed successfully on the Merge SHA.

### Completion boundary and remaining work
- **ADM2-01 is complete and merged.** Its authorized authentication boundary, V10 token-version/forced-password foundation, protected first-admin bootstrap, and foundational audit work are now on `BackendApp`.
- BE-017 is recorded as **Merged, not Done**: code and migration are merged and Merge-SHA CI passed, but the approved operator command has not yet been manually exercised as an operational check. The deployment procedure must disable `ADMIN_BOOTSTRAP_ENABLED` after the first successful bootstrap.
- The four non-blocking follow-ups remain tracked: rejected-admin audit-volume rate limiting in ADM2-05; manual bootstrap command exercise and disabling its flag; revisit raw-path checks in the JWT filter; replace deprecated `AntPathRequestMatcher` in a separately scoped task.
- ADM2-02, ADM2-03, ADM2-04, ADM2-05 and BE-018 remain incomplete/not started as applicable. Do not infer completion of the wider ADM-2 epic from ADM2-01 merge.
- No further implementation was started. No branch was deleted.

### R-01 handoff
- **Done:** pre-merge refs and all three Head checks verified; PR #40 merged with merge commit; exact Merge-SHA Run #52111016778 completed success across all three jobs; documentation reconciled.
- **Remaining:** manually exercise the bootstrap command during controlled operational setup; plan and obtain separate authorization for ADM2-02. ADM2-03 and BE-018 remain separate scopes.
- **Waiting:** no implementation authorization for the next phase.
- **Next:** stop. ADM2-02 requires scope review and fresh explicit PO authorization.


## 2026-12-27 — PR #41 PO review and test-coverage follow-up [USER]

- PO reviewed the PR #41 diff without running it. No production-code defect was identified in the five reviewed areas: DB-backed service authorization (including ADMIN-only archive/restore), lock acquisition before hierarchy reads and retention through audit in the transaction, rollback on audit failure, PATCH missing/null semantics, and rejection of `is_active`/`isActive`.
- PO withheld Ready because §8.7 coverage was incomplete. Explicitly authorized adding tests only to `AdminCategoryIntegrationTest.java` and `AdminCategoryConcurrencyIntegrationTest.java`: missing-resource/parent 404s; invalid ID and malformed JSON 400s; self-parent 409; moving a root with children under another root 409; deterministic waiting on the same advisory lock for create/patch/archive/restore using an independent lock-holding connection; and exact seven-key `before_data`/`after_data` assertions.
- Production changes are allowed only if one of these tests reveals an actual defect, and only within the approved PR file allowlist. Do not weaken tests.
- Non-blocking follow-up recorded separately as BE-019: assess/define URL-safe category slug rules if category slugs are used in storefront URLs. Current code accepts any non-empty slug including whitespace and slash; no slug behavior change is included in PR #41.
- PR #41 remains Open / Draft. No Ready or Merge authorization. `BackendApp` must remain at `ea458eee46d27a721d2866a501e0d5a934363e5f`.
- Test additions are committed to `backend/adm-2-02-categories-admin`. Final Head `788e732cc0c3a9e48e357fe1f741b41eaf6e306c` passed exact-Head [Run #52125884483](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52125884483): all three jobs passed; backend 81/81 tests passed, including 20 category integration tests and 3 PostgreSQL concurrency tests. No production file changed.


### Final test follow-up verification [GH]

- Final PR #41 Head: `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`.
- Exact-Head CI [Run #52125884483](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52125884483): success. `api-lint`, `verify migrations`, and `backend` all passed.
- Backend Maven verify: 81 tests, 0 failures, 0 errors, 0 skipped. `AdminCategoryIntegrationTest`: 20/20; `AdminCategoryConcurrencyIntegrationTest`: 3/3.
- Deterministic lock test held the same advisory key through an independent connection and observed create, patch, archive, and restore waiting before lock release. The test uses the same key as the production transaction-scoped lock; no production implementation change was needed.
- Two intermediate CI failures were test-only: a concurrency test assumed one valid operation ordering, and a follow-up assertion read local variables outside their scope. Both were corrected without weakening the invariant or changing production code.
- PR #41 remains Open / Draft / not merged. BackendApp remains at `ea458eee46d27a721d2866a501e0d5a934363e5f`.
