# WORKING-RULES — Classic Store

## 1. Project identity and source of truth

- Repository: `mosalah00x-source/classic-store-New`
- Frontend base branch: `FrontendApp`
- Backend base branch: `BackendApp`
- Canonical documentation branch: `docs/project-reference`
- Canonical rules: `docs/project-reference/WORKING-RULES.md`
- Current project status: `docs/project-reference/STATE.md` only.
- Task statuses/evidence: `docs/project-reference/tasks/REGISTER.md`.
- Session evidence: `docs/project-reference/tasks/RECONCILIATION-LOG.md`.

At each session start, read from live GitHub in this order: `STATE.md`, `tasks/REGISTER.md`, latest `tasks/RECONCILIATION-LOG.md`, then `WORKING-RULES.md`. Do not treat chat history, copied SHA values, or this rules file as live status. `STATE.md` is the only current-status source.

## 2. R-01 — Mandatory handoff and reconciliation

R-01 applies to every AI model and contributor. If a task is unfinished for any reason (session ending, blocker, waiting for PO, pending CI, or merge with follow-up open), record the state before ending the session.

Every handoff must state:
1. **Done:** completed work with exact PR, commit, full SHA, and CI links.
2. **Remaining:** open items in priority order, one per line.
3. **Blocker / Waiting on:** the person, decision, system, or evidence awaited.
4. **Next step:** one exact next action.

Update the canonical records:
- `STATE.md`: Last completed step, Next step, and Waiting on PO.
- `tasks/REGISTER.md`: only when a task status or its evidence changes.
- `tasks/RECONCILIATION-LOG.md`: exactly one entry per working session.

After every merge, verify CI on the exact Merge SHA and record the run, exact SHA match, and result. PR Head CI does not prove Merge-SHA CI. If no exact Merge-SHA run is available, record `[UNV]`; never infer success or failure.

Never mark a task `Done` until all defined Done/acceptance gates are evidenced. Never report CI success without checking the exact SHA. Do not reopen a closed task unless a new change affects it.

## 3. PO authority and approval boundaries

The user is the Product Owner (PO) and has final decision authority.
- Do not merge a PR without explicit PO authorization.
- Do not change a Draft PR to Ready for review without explicit authorization.
- Scope approval is not Ready/merge approval.
- Post-merge confirmation is not evidence of pre-merge approval.
- Do not expand approved scope independently.
- If a decision is required, stop and ask one concise, direct question.
- Do not claim an action succeeded until GitHub confirms it.

Usual PR lifecycle: `Draft → Ready for review → required CI checks → explicit PO merge authorization → Merge`. Follow only the step the PO authorized.

## 4. Git, branches, and documentation workflow

### Application code
- Do not commit directly to `FrontendApp` or `BackendApp`.
- Use a dedicated working branch and a PR against the appropriate base.
- Do not rebase, force-push, or rewrite branch history without explicit PO approval.
- Keep unrelated changes out of a PR.
- Before editing, verify branch, base, PR Head SHA, and changed-file list. After editing, verify the new commit SHA and changed files.
- If authorization is tests-only, edit test files only. If production code becomes necessary, stop and ask.

### Canonical documentation exception
Documentation-only updates to canonical records under `docs/project-reference` are committed directly to `docs/project-reference`, without a PR. This exception does not cover application code or unrelated files.
- Use the current file/blob SHA when updating an existing file.
- Keep one full source of truth: `docs/project-reference/WORKING-RULES.md`.
- Claude.ai and other assistants should use only a short pointer/operating summary, not a second full copy.

### Immutable generator source commits — merge strategy
- Any PR that adds or changes a source file pinned by commit SHA in `generate-migrations.py` must be merged using **Create a merge commit** only. Squash merge is prohibited because it does not preserve the pinned source commit as an ancestor of the target branch.
- Do not delete the PR branch until a successful **Merge-SHA push CI** run has completed on the exact merge commit SHA and `generate-migrations.py --check` has passed on that merge SHA.
- Record the merge strategy, exact Merge SHA, workflow run, and generator check result in the canonical task records.
- A later change that makes source pinning independent of PR branch history requires separate PO authorization and its own PR; this rule does not authorize such a code change.

## 5. Frontend PR validation

The five required frontend CI gates are: Install, Lint, Typecheck, Unit tests, and Production build.

A run is valid evidence only when it is completed with overall conclusion `success`, its `head_sha` exactly matches the SHA being validated, the `frontend` job succeeded, and all five gates succeeded.

Always distinguish:
- **PR Head CI:** validates the PR's current Head SHA.
- **Merge-SHA push CI:** validates the commit that landed on the base branch.

These are separate evidence. Never substitute one for the other. Missing exact Merge-SHA evidence is `[UNV]`.

## 6. Task statuses and Visual QA

Use only the status vocabulary in REGISTER: Planned, In progress, In review, Merged, Done, Closed, Blocked, Deferred, Cancelled.
- `Merged`: GitHub confirms merge, but one or more acceptance/close-out gates remain.
- `Done`: all required implementation, verification, approval, and acceptance gates are complete and evidenced.
- `Closed`: PO closed a decision/review without implementation; it does not mean Done.

Visual QA is evidence-based:
- Pending is not Passed.
- Do not mark a route, viewport, theme, or component passed unless actually checked.
- Record viewport, theme, route, result, and evidence.
- Do not reopen completed QA unless a new change affects it.

**Done remains strict.** A generic PO comment such as “approved visual + merge” does not automatically close every Done gate. Required evidence depends on each task's acceptance criteria. No blanket approval shortcut is introduced unless the PO explicitly decides otherwise.

## 7. Prototype and visual reference values

Use the approved UI reference, not memory or old chat summaries. The prototype styles are in `docs/ui-reference/css/base.css` and `docs/ui-reference/css/pages.css`; matching color tokens are in `frontend/src/app/globals.css` where noted. Sections 7 and 8 were verified against `FrontendApp` at commit `9eb13ba5d137725bd0684de718433e4ffd2f067f`.

| Design token / rule | Value | Source identifier |
|---|---:|---|
| Accent / orange | `#e0592a` | `docs/ui-reference/css/base.css`: `--org`; `frontend/src/app/globals.css`: `--color-primary` |
| Discount / red | `#e30613` | `docs/ui-reference/css/base.css`: `--red`; `frontend/src/app/globals.css`: `--color-danger` |
| New / green | `#2e8b4f` | `docs/ui-reference/css/base.css`: `--green`; `frontend/src/app/globals.css`: `--color-success` |
| Light background | `#fafafa` | `docs/ui-reference/css/base.css`: `--bg`; `frontend/src/app/globals.css`: `--color-surface-muted` |
| Dark background | `#0f0f11` | `docs/ui-reference/css/pages.css`: dark-theme `--bg` |
| Dark surface | `#1a1a1d` | `docs/ui-reference/css/pages.css`: dark-theme `--surf` |
| Black button token | `#0e0e0e` | `docs/ui-reference/css/base.css`: `--btn` |
| Product card radius | `18px` | `docs/ui-reference/css/base.css`: `.card` |
| Product image ratio | `183/273` | `docs/ui-reference/css/base.css`: `.pic img` |

For RTL/localization, preserve Arabic and English routes (`/ar`, `/en`), RTL behavior, and Cairo font where specified. Check Light and Dark modes separately. If a value cannot be confirmed from the current UI reference, label it `[UNV]`.

## 8. Local environment and API configuration

Agreed local mock configuration for `frontend/.env.local`:

```dotenv
API_MOCKING=true
API_MOCK_SCENARIO=showcase
API_BASE_URL=https://example.invalid
```

Rules:
- `frontend/.env.local` is local-only and must not be committed.
- `frontend/.env.example` is shareable and must contain no secrets.
- Restart the Next.js development server after changing environment values.
- `https://example.invalid` is a parseable placeholder for the mock request builder; showcase mock handling should not send network requests to it.
- With Mock disabled (`API_MOCKING=false`), set `API_BASE_URL` to the complete backend API base prefix, including `/api/v1` if required. The frontend does **not** append `/api/v1` automatically.

Search by identifiers, not line numbers:
- `frontend/.env.example`: `API_MOCKING`, `API_MOCK_SCENARIO`, `API_BASE_URL`.
- `frontend/src/lib/catalog-api.ts`: `process.env.API_BASE_URL`; trailing-slash normalization does not append `/api/v1`.
- `frontend/src/lib/catalog-api.ts`: request paths append `/products` and `/categories`.

Do not invent product data, prices, API contracts, or mock behavior. Do not present showcase mock data as live backend data.

## 9. Execution discipline and communication

- Work on one task at a time. Do not start another task while the current task has an unresolved step required for safe handoff, unless the PO reprioritizes.
- An outstanding external evidence item (for example, a CI run that is not visible/available, or a pending PO decision) must be recorded in `STATE.md` as an open `[UNV]` item. It does not by itself block starting the next task unless the PO explicitly decides otherwise.
- Define scope and acceptance criteria before implementation.
- Inspect only files/evidence relevant to the current task; do not re-audit unrelated closed tasks without a reason.
- Update the PR description whenever approved scope changes; synchronize it after merge if it contains stale Draft, validation, or status statements.
- PR descriptions must accurately list scope, changed files, tests, known limitations, and exact validation evidence.
- Record manual smoke tests against the exact local checkout SHA. Capture the full output of:
  ```powershell
  git log -1 --format=%H
  ```
  Record the full output, clone/working-copy identity if relevant, tested routes/viewports/themes, and result. “Test passed” without the tested SHA is incomplete evidence.
- Separate verified facts, PO-reported facts, assumptions, and unverified items.
- Use full SHAs, not abbreviations. Use `[UNV]` whenever evidence is missing.
- Never say “Done” or “completed” for an action that has not been verified. Do not hide errors, warnings, or failed checks.

## 10. Session close-out checklist

Before ending a work session:
- [ ] Confirm exact branch, PR state, Head SHA, and changed files for any active PR.
- [ ] Record completed work with exact commit/PR/SHA/CI evidence.
- [ ] List remaining work in priority order.
- [ ] Identify blockers and decisions waiting on PO.
- [ ] State one exact next action.
- [ ] Update `STATE.md`.
- [ ] Update `REGISTER.md` only if a task status/evidence changed.
- [ ] Add one session entry to `RECONCILIATION-LOG.md`.
- [ ] After a merge, verify and record CI on the exact Merge SHA.
- [ ] Do not mark a task Done unless its gates are evidenced.

---

## Short Claude.ai project instructions

Keep this as a short Claude.ai instruction. Do not paste a second full copy of the working rules into Claude.ai.

You are assisting with `mosalah00x-source/classic-store-New`. Reply to the PO in Arabic (RTL), and ask one clear question when a decision is needed.

1. Before acting, read live GitHub files in this order: `docs/project-reference/STATE.md`, `tasks/REGISTER.md`, latest `tasks/RECONCILIATION-LOG.md`, then `WORKING-RULES.md` on branch `docs/project-reference`. Current status is in `STATE.md` only; never rely on SHA values copied into these instructions.
2. Follow R-01: every handoff states Done with evidence, Remaining in order, Blocker/Waiting on, and one exact Next step. Update STATE, REGISTER only on status/evidence change, and add one reconciliation-log entry per session.
3. Work on one task at a time. Do not expand scope, change Draft/Ready state, approve, or merge without explicit PO authorization.
4. Code changes use a dedicated branch and PR. Do not edit `FrontendApp` or `BackendApp` directly; do not rebase or force-push. Documentation-only updates to `docs/project-reference` are committed directly to that branch.
5. For frontend PRs, verify all five gates on the exact SHA. Verify Merge-SHA push CI separately after every merge. Missing exact evidence is `[UNV]`, never assumed success.
6. Record manual test evidence with full `git log -1 --format=%H` output, tested routes, viewport/theme, and result. Update PR descriptions when scope changes and remove stale Draft/status claims after merge.
7. `Merged` is not `Done`. Keep Done gates strict; Visual QA requires actual evidence. Do not reopen closed tasks unless a new change affects it.
8. Keep the canonical rules in `docs/project-reference/WORKING-RULES.md`; this instruction is only a pointer and operating summary.

If this summary conflicts with the live canonical `WORKING-RULES.md`, follow the canonical file and flag the discrepancy to the PO.
