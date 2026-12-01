# WORKING-RULES

**Repository:** mosalah00x-source/classic-store-New
**Branch:** docs/project-reference

## Rule R-01: Unfinished-task handoff (applies to every AI model and every contributor)

If a task is not finished, for any reason (session end, blocker, waiting on PO, CI pending, merge done but follow-up open), the model must record the status on this branch before stopping:

1. Done: what was completed, with PR / commit / SHA / CI run links.
2. Remaining: what is left, in order, one line each.
3. Blocker or waiting on: who or what (PO decision, CI, backend, etc.).
4. Next step: the exact next action, so the next session continues without re-auditing.

Where to record it:
- `STATE.md`: update "Last completed step", "Next step" and "Waiting on PO".
- `tasks/REGISTER.md`: only if the task's status changed.
- `tasks/RECONCILIATION-LOG.md`: add one entry per session.

Also required after every merge: confirm CI on the merge SHA, then record the result here. A merge without this record counts as incomplete handoff.

Do not mark a task Done unless its Done gates are met. Do not record CI success without verifying the exact SHA. Do not reopen closed tasks unless a new change affects them.
