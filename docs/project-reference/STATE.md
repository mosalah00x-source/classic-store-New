# STATE — Classic Store

**Repository:** mosalah00x-source/classic-store-New
**Branch:** docs/project-reference (canonical documentation branch; documentation-only updates are committed directly without a PR)
**Last updated:** 2026-12-01
**Basis:** live GitHub review on 2026-12-01; canonical working rules adopted in commit `354972b63218727f47ada501b5b0d8e5b616d05c`. PR #34 exact Merge-SHA push CI remains [UNV].

> This file is the single entry point for every session. Read it first, then `tasks/REGISTER.md`, then the latest entry in `tasks/RECONCILIATION-LOG.md`. Do not duplicate REGISTER content here. Follow [WORKING-RULES.md](./WORKING-RULES.md), Rule R-01, for every unfinished-task handoff.

## Last completed step
- Adopted the approved canonical working rules directly on `docs/project-reference` (documentation-only exception; no PR). Commit: `354972b63218727f47ada501b5b0d8e5b616d05c`; [view WORKING-RULES.md](https://github.com/mosalah00x-source/classic-store-New/blob/docs/project-reference/docs/project-reference/WORKING-RULES.md).
- PR #35 (FE-011 / F8) merged into `FrontendApp` on 2026-12-01 at 11:40:02 UTC. Head SHA: `1ce965d4f5c930a8972352507da527fa7dc5864a`; Merge SHA: `9eb13ba5d137725bd0684de718433e4ffd2f067f`. Exact Merge-SHA push CI: frontend-ci Run #137 / [46638643365](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46638643365), success on the exact Merge SHA; all five frontend gates passed.
- PR #34 ENV-01 merged to `FrontendApp`; Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. Exact Merge-SHA push CI remains [UNV]; no success/failure inferred.
- Completed the ADM-1 plan review and received PO decisions on role naming, first-PR scope, category archival behavior, and ADM-7 dependencies. Prepared proposed edits to `ADM-1-plan.md` and `tasks/ADM-EPIC.md`; these two files have **not been uploaded** and await PO review of the diffs. No code, migration, OpenAPI, PR, or task status was changed.
- Review findings: the plan's `ADMIN/EDITOR` model does not explicitly resolve the PO's latest “manager/editor” naming; it omits the approved same-Next `/admin` shell from its phase description (currently ADM-3); it does not state soft-archive behavior consistently for products/categories; and ADM-7's order administration needs an explicit hard dependency on completed cart/checkout. The plan's image adapter deferral to ADM-6 is directionally consistent with the PO decision.
- Backend facts verified on `BackendApp`: `store.user_role` in V1 contains `CUSTOMER, ADMIN, OPERATIONS, WAREHOUSE, SUPPORT` and no `EDITOR`; `backend/src/main/java/com/classicstore/admin/package-info.java` is only a package marker; `SecurityConfig.java` currently uses stateless JWT, disables CSRF, and has no fine-grained admin permission policy; no admin controllers are evidenced by the reviewed admin package; no audit-log migration or admin image-upload service is present in the reviewed source. Migration tooling is pinned to V1–V7 and exactly seven files, and backend CI asserts seven migrations, so V8 requires a versioned immutable-source/generator/lock/CI update, not just a new SQL file.
- ADM-1 first-PR recommendation: isolate the migration-pipeline extension and role-schema change first (V8 only, preserving V1–V7 hashes), with migration source/generator/lock, generated V8 SQL, backend CI migration-count assertions, and migration tests. Keep permission mapping, audit log, enforcement/bootstrap, BFF implementation, admin UI, uploads, and order administration out of that first PR unless the PO approves a different split. Exact source filename for the new immutable SQL source remains to be designed; no filename is assumed here.
- FE-021 remains Closed by explicit PO decision: retain 8 homepage category cards as an intentional deviation from the 5-card prototype; no code change.
- PR #35 manual smoke test was reported by PO on exact Head SHA `1ce965d4f5c930a8972352507da527fa7dc5864a`; homepage `/ar` and one product detail page passed. FE-011 remains Merged, not Done, pending applicable acceptance/Visual QA gates.

## Next step (one task at a time)
1. PO reviews the proposed diffs for `ADM-1-plan.md` and `tasks/ADM-EPIC.md`; upload only after explicit approval of those diffs.
2. After the documentation diffs are approved and uploaded, separate written PO approval of the final ADM-1 plan is required before any implementation. No code or PR is authorized now.
3. Keep PR #34 / OPS-007 exact Merge-SHA push CI (`d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`) open as [UNV]; if an exact push run becomes visible in Actions, record its URL and verify the SHA. This external evidence item does not block ADM-1 review.
4. Collect pending Visual QA evidence in one later session: Mega Menu, homepage Dark mode, and mobile 390×844. Keep all pending QA rows open until actual evidence is supplied.

## Waiting on PO
- Review/approve the proposed diffs to `ADM-1-plan.md` and `tasks/ADM-EPIC.md` before they are uploaded.
- After those docs are updated, separate written PO approval is required before any ADM-1 implementation. Approval of documentation diffs is not implementation approval.
- PR #34 / OPS-007 exact Merge-SHA push CI remains [UNV] for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`; this external evidence item does not by itself block the next task.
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
