# STATE — Classic Store

**Repository:** mosalah00x-source/classic-store-New
**Branch:** docs/project-reference (canonical documentation branch; documentation PRs target it)
**Last updated:** 2026-11-30
**Basis:** repo snapshot at commit `68d25a4` (RECONCILIATION-LOG entries up to 2026-11-29). Live GitHub state not re-read for this update, so open-PR states below are [UNV] until checked.

> This file is the single entry point for every session. Read it first, then `tasks/REGISTER.md`, then the latest entry in `tasks/RECONCILIATION-LOG.md`. Do not duplicate REGISTER content here.

## Last completed step
- PR #33 (DOC-03, post-merge close-out of PR #31) merged; Merge SHA `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`, CI Run `45182414145` success on that SHA.
- Decision recorded: `docs/project-reference` is the canonical docs branch; docs PRs target it. CI coverage for that base is a separate gate before merge.
- PR #31 recorded as Merged (`67dbd343185742c30ecb5d65eca939bd0efb9d68`). Merge-SHA CI result for Run #186 still to confirm on GitHub.

## Next step (one task at a time)
1. **PR #34 — ENV-01** (`frontend/.env.example`, Draft, base FrontendApp) [UNV]: review variables against the code, confirm the `.gitignore` exception, confirm CI on the exact Head SHA, then PO decides merge.
2. **PR #35 — F8 / FE-011** (empty-JSON handling in `catalog-api.ts`, Draft, base FrontendApp) [UNV]: same flow.
3. **FE-021** (home categories limit): waiting for PO decision, 8 (current code slice) or 9 (prototype).
4. **ADM-1 plan review** (`ADM-1-plan.md`): no implementation before written PO approval.

## Waiting on PO
- Decision on FE-021 (8 or 9 home categories).
- Merge decisions for PR #34 and PR #35 after review.
- Written approval before any ADM-1 implementation.
- Visual QA and an approval comment per merged PR (FE-001 to FE-009, DOC-001 to DOC-005 are Merged, none is Done).

## Open items (pointers only)
- Issue #36 / FE-022: showcase scenario forces page size 10 even with `API_MOCKING` off; separate PR, real-API check not executed.
- FE-010 (F7), FE-012 (F10): planned, no task file.
- QA-001 to QA-004: screenshots pending.

## Session rules
- Read state from GitHub, not from chat memory.
- Do not reopen closed tasks unless a new change affects them.
- Do not edit `FrontendApp` directly; do not merge without PO approval.
- Never record CI success without verifying the exact SHA.
- Never mark Done until the Done gates are met.
- At session end update this file, `REGISTER.md` (only if a task status changed) and add one entry to `RECONCILIATION-LOG.md`.
