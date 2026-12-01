# STATE — Classic Store

**Repository:** mosalah00x-source/classic-store-New
**Branch:** docs/project-reference (canonical documentation branch; documentation PRs target it)
**Last updated:** 2026-12-01
**Basis:** live GitHub verification on 2026-12-01; PR #34 merge metadata and exact Head Run #134 checked. Exact Merge-SHA push CI remains unverified.

> This file is the single entry point for every session. Read it first, then `tasks/REGISTER.md`, then the latest entry in `tasks/RECONCILIATION-LOG.md`. Do not duplicate REGISTER content here. Follow [WORKING-RULES.md](./WORKING-RULES.md), Rule R-01, for every unfinished-task handoff.

## Last completed step
- FE-021 closed by explicit PO decision: retain the application's 8 homepage category cards as an intentional deviation; prototype is 5 cards, and its card categories differ from the 9 showcase categories. No code change or PR. Live counts confirmed by PO: localhost:8000 = 5; localhost:3000/ar = 8. DB-011's 9 are subcategories, not homepage cards.
- PR #34 ENV-01: code inspection confirms `API_BASE_URL` is the base prefix and catalog paths `/products` and `/categories` are appended by the frontend. Example value changed to `https://example.invalid` in commit `9ffedc0aa93b6d2a15b2272762437d3459bb2970`.
- PR #34 merged to `FrontendApp` at 2026-12-01 11:04:22 UTC; Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. The PO subsequently confirmed authorship and approval in chat; this is recorded as post-merge confirmation, not pre-merge approval.
- PR #34 Head `9ffedc0aa93b6d2a15b2272762437d3459bb2970` passed frontend-ci Run #134 / `46461273868`; Install, Lint, Typecheck, Unit tests and Production build all completed successfully on that exact Head SHA.
- Exact Merge-SHA push CI for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1` remains [UNV]. The available workflow lookup returned no PR-triggered run and does not expose push runs; no success/failure is inferred.
- PR #33 (DOC-03, post-merge close-out of PR #31) merged; Merge SHA `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`, CI Run `45182414145` success on that SHA.
- `docs/project-reference` remains the canonical docs branch; docs PRs target it.

## Next step (one task at a time)
1. **PR #34 — ENV-01** is merged; OPS-007 is recorded as Merged. Verify `frontend-ci` push CI on exact Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. Do not infer success from Head Run #134.
2. After exact Merge-SHA CI is verified, update OPS-007's CI field and complete its close-out record.
3. **PR #35 — F8 / FE-011**: begin review only after #34 close-out, using exact-Head and Merge-SHA discipline.
4. **ADM-1 plan review** (`ADM-1-plan.md`): no implementation before written PO approval.

## Waiting on PO
- No Ready/merge action remains for PR #34: GitHub already reports it merged. The PO's confirmation in this session is post-merge confirmation.
- Exact Merge-SHA push CI evidence for PR #34 is still required before its close-out is complete.
- PR #35: review and subsequent merge decision after #34 close-out.
- Written approval before any ADM-1 implementation.
- Visual QA and an approval comment per merged PR (FE-001 to FE-009, DOC-001 to DOC-005 are Merged, none is Done).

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
