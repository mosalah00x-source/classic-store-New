# STATE — Classic Store

**Repository:** mosalah00x-source/classic-store-New
**Branch:** docs/project-reference (canonical documentation branch; documentation-only updates are committed directly without a PR)
**Last updated:** 2026-12-01
**Basis:** live GitHub verification on 2026-12-01; canonical working rules adopted in commit `354972b63218727f47ada501b5b0d8e5b616d05c`. PR #34 exact Merge-SHA push CI remains [UNV].

> This file is the single entry point for every session. Read it first, then `tasks/REGISTER.md`, then the latest entry in `tasks/RECONCILIATION-LOG.md`. Do not duplicate REGISTER content here. Follow [WORKING-RULES.md](./WORKING-RULES.md), Rule R-01, for every unfinished-task handoff.

## Last completed step
- Adopted the approved canonical working rules directly on `docs/project-reference` (documentation-only exception; no PR). Commit: `354972b63218727f47ada501b5b0d8e5b616d05c`; [view WORKING-RULES.md](https://github.com/mosalah00x-source/classic-store-New/blob/docs/project-reference/docs/project-reference/WORKING-RULES.md).
- PR #35 (FE-011 / F8) merged into `FrontendApp` on 2026-12-01 at 11:40:02 UTC. Head SHA: `1ce965d4f5c930a8972352507da527fa7dc5864a`; Merge SHA: `9eb13ba5d137725bd0684de718433e4ffd2f067f`. GitHub confirms merge: [PR #35](https://github.com/mosalah00x-source/classic-store-New/pull/35).
- Exact Merge-SHA push CI: frontend-ci Run #137 / [46638643365](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46638643365), event `push`, head_sha exactly matches Merge SHA; completed success. Job `frontend`: Install, Lint, Typecheck, Unit tests and Production build all succeeded (5/5).
- PO confirmed manual smoke test was performed from clone `classic-store-New03`; `git log -1 --format=%H` returned exact PR #35 Head SHA `1ce965d4f5c930a8972352507da527fa7dc5864a`. Homepage `/ar` and one product detail page passed per PO report.
- FE-021 closed by explicit PO decision: retain the application's 8 homepage category cards as an intentional deviation; prototype is 5 cards, and its card categories differ from the 9 showcase categories. No code change or PR. Live counts confirmed by PO: localhost:8000 = 5; localhost:3000/ar = 8. DB-011's 9 are subcategories, not homepage cards.
- PR #34 ENV-01: code inspection confirms `API_BASE_URL` is the base prefix and catalog paths `/products` and `/categories` are appended by the frontend. Example value changed to `https://example.invalid` in commit `9ffedc0aa93b6d2a15b2272762437d3459bb2970`.
- PR #34 merged to `FrontendApp` at 2026-12-01 11:04:22 UTC; Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. The PO subsequently confirmed authorship and approval in chat; this is recorded as post-merge confirmation, not pre-merge approval.
- PR #34 Head `9ffedc0aa93b6d2a15b2272762437d3459bb2970` passed frontend-ci Run #134 / `46461273868`; Install, Lint, Typecheck, Unit tests and Production build all completed successfully on that exact Head SHA.
- PR #35 (FE-011): PO approved the expanded scope. Added two tests in frontend/tests/api-response.test.ts only; each asserts error.message and error.payload.messageAr exactly match the API messageAr for a valid non-OK JSON response (Catalog and Product Detail). No production files changed.
- New PR #35 Head commit: 1ce965d4f5c930a8972352507da527fa7dc5864a. Exact-Head frontend-ci Run #136 / 46635231254 completed success with Install, Lint, Typecheck, Unit tests and Production build all successful; run head_sha matches exactly. Run #133 is not validation for this new Head.
- Exact Merge-SHA push CI for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1` remains [UNV]. The available workflow lookup returned no PR-triggered run and does not expose push runs; no success/failure is inferred.
- PR #33 (DOC-03, post-merge close-out of PR #31) merged; Merge SHA `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`, CI Run `45182414145` success on that SHA.
- `docs/project-reference` remains the canonical docs branch; docs PRs target it.

## Next step (one task at a time)
1. Verify exact Merge-SHA push CI for PR #34 / OPS-007: `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. Run #137 has already verified PR #35's Merge SHA.
2. Review the ADM-1 plan (`ADM-1-plan.md`) and obtain written PO approval before any implementation.
3. Close pending Visual QA evidence: Mega Menu screens, homepage Dark mode, and 390×844 mobile; preserve other pending QA rows until evidence is supplied.
4. After PR #34 Merge-SHA CI is verified, update OPS-007 and complete its close-out.

## Waiting on PO
- PR #34 / OPS-007 exact Merge-SHA push CI remains `[UNV]` for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. This external evidence item remains open but does not by itself block starting the next task; revisit when the run becomes visible or the PO reprioritizes.
- Written PO approval is required before ADM-1 implementation.
- Visual QA remains open for the pending storefront states/screens; FE-011 is Merged, not Done, until its applicable QA/acceptance gates are closed.

## Open items (pointers only)
- Issue #36 / FE-022: showcase scenario forces page size 10 even with `API_MOCKING` off; separate PR, real-API check not executed.
- FE-010 (F7), FE-012 (F10): planned, no task file.
- QA-001 to QA-004: screenshots pending.

## Session rules
- Follow [WORKING-RULES.md](./WORKING-RULES.md), especially R-01 unfinished-task handoff.
- Read state from GitHub, not from chat memory.
- Do not reopen closed tasks unless a new change affects them.
- Do not edit `FrontendApp` directly; do not merge without PO approval.
- Never record CI success without verifying the exact SHA.
- Never mark Done until the Done gates are met.
- At session end update this file, `REGISTER.md` (only if a task status changed) and add one entry to `RECONCILIATION-LOG.md`.
