# STATE — Classic Store

**Repository:** mosalah00x-source/classic-store-New
**Branch:** docs/project-reference (canonical documentation branch; documentation-only updates are committed directly without a PR)
**Last updated:** 2026-12-01
**Basis:** live GitHub review on 2026-12-01; canonical working rules adopted in commit `354972b63218727f47ada501b5b0d8e5b616d05c`. PR #34 exact Merge-SHA push CI is verified success: frontend-ci Run #135 / [46632869665](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46632869665) on exact Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`.

> This file is the single entry point for every session. Read it first, then `tasks/REGISTER.md`, then the latest entry in `tasks/RECONCILIATION-LOG.md`. Do not duplicate REGISTER content here. Follow [WORKING-RULES.md](./WORKING-RULES.md), Rule R-01, for every unfinished-task handoff.

## Last completed step
- Adopted the approved canonical working rules directly on `docs/project-reference` (documentation-only exception; no PR). Commit: `354972b63218727f47ada501b5b0d8e5b616d05c`; [view WORKING-RULES.md](https://github.com/mosalah00x-source/classic-store-New/blob/docs/project-reference/docs/project-reference/WORKING-RULES.md).
- PR #35 (FE-011 / F8) merged into `FrontendApp` on 2026-12-01 at 11:40:02 UTC. Head SHA: `1ce965d4f5c930a8972352507da527fa7dc5864a`; Merge SHA: `9eb13ba5d137725bd0684de718433e4ffd2f067f`. Exact Merge-SHA push CI: frontend-ci Run #137 / [46638643365](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46638643365), success on the exact Merge SHA; all five frontend gates passed.
- PR #34 ENV-01 merged to `FrontendApp`; Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. Exact Merge-SHA push CI verified success: frontend-ci Run #135 / [46632869665](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46632869665), event `push`, exact SHA, frontend job and all five gates passed.
- Completed ADM-1 documentation review and applied the PO-approved changes to `ADM-1-plan.md` and `tasks/ADM-EPIC.md` directly on `docs/project-reference`. The plan now defines V8 as an `EDITOR`-only enum addition, requires a new separate V8 source without modifying existing sources, preserves V1–V7 contents/hashes, records no down-migration, separates permission mapping/Audit Log into a later PR, and leaves archived-category visibility open for a PO decision before ADM-4. ADM-7 explicitly depends on BE-001, BE-002, BE-003 and FE-017. `REGISTER.md` was not changed because no task status/evidence changed. No code, migration, OpenAPI, PR, or implementation was created.
- Earlier review gaps on role naming, `/admin` placement, category archive semantics, and ADM-7 dependencies were resolved in the PO-approved documentation update. Archived-category visibility across navigation, homepage category grid, and catalog filters remains intentionally open for a PO decision before ADM-4.
- Backend facts verified on `BackendApp`: `store.user_role` in V1 contains `CUSTOMER, ADMIN, OPERATIONS, WAREHOUSE, SUPPORT` and no `EDITOR`; `backend/src/main/java/com/classicstore/admin/package-info.java` is only a package marker; `SecurityConfig.java` currently uses stateless JWT, disables CSRF, and has no fine-grained admin permission policy; no admin controllers are evidenced by the reviewed admin package; no audit-log migration or admin image-upload service is present in the reviewed source. Migration tooling is pinned to V1–V7 and exactly seven files, and backend CI asserts seven migrations, so V8 requires a versioned immutable-source/generator/lock/CI update, not just a new SQL file.
- PO has now granted written executive authorization for exactly one ADM-1 implementation PR (V8 / EDITOR), recorded verbatim in `ADM-1-plan.md` section 13. Authorized branch: `backend/adm-1-v8-editor-role` from `BackendApp`; PR must target `BackendApp` and remain Draft. Only the listed files/scope are allowed. The V8 source path is intentionally left to implementation and must be disclosed in the PR. The clean V1–V8 and V1–V7-to-V8 upgrade tests are mandatory; if CI does not cover upgrade, add a migration test within the allowed test files. Stop if any V1–V7 source/file/hash would change or an unlisted file is required. No Ready transition, merge, or subsequent PR is authorized.
- PO resolved the PR #38 source-pin caveat: **Merge commit only; Squash prohibited**, with no generator-code change in this PR. Added the canonical rule to `WORKING-RULES.md`, documented optional follow-up source-pin hardening in `ADM-1-plan.md` §14, and updated PR #38 description. PR remains Draft; PO will change it to Ready and merge manually only after reviewing current checks.
- Opened [Draft PR #38](https://github.com/mosalah00x-source/classic-store-New/pull/38) from `backend/adm-1-v8-editor-role` to `BackendApp`. Head SHA: `9f0927025bc999ab7f8ea445da947174e45c72fd`; base SHA: `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`. The implementation chose and disclosed `backend/db/reference/Classic_Store_V8.sql` as the separate V8 source. Exactly five files changed, all within the PO allowlist. V1–V7 migration Git blob SHAs were individually compared with `BackendApp` and all seven are identical. Backend CI Run #200 / [46649124579](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46649124579) completed success on the exact Head SHA; jobs `api-lint`, `verify migrations`, and `backend` all passed. Clean V1–V8 passed on PostgreSQL 16.16 / Flyway 10.20.1; Flyway rerun reported schema up to date. Upgrade DB applied V1–V7 with `-target=7`, then exactly V8; EDITOR was absent before and present after; upgrade Flyway rerun reported schema up to date. Backend `./mvnw -B verify` reported BUILD SUCCESS (38 tests, 0 failures/errors/skips). Review of the actual PR diff found a merge-strategy caveat: the generator runs `git show ba3169f...:backend/db/reference/Classic_Store_V8.sql`; the pinned source commit is a child of the PR base and is not inherently included in a squash commit. Merge-commit strategy preserves it as an ancestor; squash does not, unless the original PR branch/ref remains fetchable. Therefore post-squash generation is not guaranteed. PR #38 must remain Draft pending PO decision on this caveat.
- FE-021 remains Closed by explicit PO decision: retain 8 homepage category cards as an intentional deviation from the 5-card prototype; no code change.
- PR #35 manual smoke test was reported by PO on exact Head SHA `1ce965d4f5c930a8972352507da527fa7dc5864a`; homepage `/ar` and one product detail page passed. FE-011 remains Merged, not Done, pending applicable acceptance/Visual QA gates.

## Next step (one task at a time)
1. PO decision recorded: PR #38 must use Create a merge commit; Squash is prohibited. No generator code change is authorized or required for this PR. PR description now records the rule and branch-retention condition. PO will transition to Ready and merge manually after checking required checks on exact Head SHA `9f0927025bc999ab7f8ea445da947174e45c72fd`. After merge, verify `backend-ci` push on exact Merge SHA and confirm `generate-migrations.py --check` succeeds there before branch deletion.
2. Resolve the archived-category visibility decision (navigation menu, homepage category grid, catalog filters) with the PO before ADM-4.
3. PR #34 / OPS-007 exact Merge-SHA CI is closed as an evidence gap: push Run #135 / `46632869665` completed success on exact Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`; frontend job and all five gates passed.
4. Collect pending Visual QA evidence in one later session: Mega Menu, homepage Dark mode, and mobile 390×844. Keep all pending QA rows open until actual evidence is supplied.

## Waiting on PO
- PO has explicitly approved the Merge commit-only strategy for PR #38. The PO will change it to Ready and merge it manually; ChatGPT must not change PR state or merge. After merge, wait for exact Merge-SHA push CI and generator-check evidence before branch deletion.
- Decide whether archived categories disappear from the navigation menu, homepage category grid, and catalog filters; this decision is required before ADM-4.
- PR #34 / OPS-007 exact Merge-SHA CI is verified success by push Run #135 / `46632869665`; no further action is waiting on this item.
- Visual QA remains open for the pending storefront states/screens; FE-011 is Merged, not Done, until its applicable QA/acceptance gates are closed.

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
