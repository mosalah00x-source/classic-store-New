# Reconciliation log

Append-only record. Never silently overwrite a contradiction. Record the observed mismatch first, then record the correction and its evidence.

## 2026-11-23 — Initial DOC-02 reconciliation

### Scope checked

- PR metadata, base/head branches, merge state, Merge SHAs and merge timestamps for PRs #22–#30 and #32.
- Changed-file lists for PRs #22–#30 and #32.
- Head workflow runs and exact Head SHA for PRs #22–#30 and #32.
- PR #22–#30 issue comments and submitted review records.
- PR #4 migration PR metadata, changed-file list, PR body and V1–V7 migration files on BackendApp.
- Current DOC-01 files on docs/project-reference: README indexes, V5, open-items, tech-debt, existing task index and PR #29/#30 records.
- PR #31 metadata and its pre-DOC-02 Head CI evidence.

### Live GitHub facts [GH]

| PR | State | Base | Head SHA | Merge SHA | Merged at UTC |
|---|---|---|---|---|---|
| #22 | Merged | FrontendApp | 576d41378a2b222eeca6db5e7316aa1f8cc9a453 | c21a089e69477bf033c0e149835ce1d6b474754a | 2026-11-17 15:46:48 |
| #23 | Merged | FrontendApp | 238906994b24d3e26c65f67d1155e6cb0bf911eb | c3734268fa3a76ff63bc20f504665198063560c7 | 2026-11-17 14:07:15 |
| #24 | Merged | FrontendApp | 3f4fccc4309000a268126578f8c3edd51c354d10 | e27f5977a12127bc52195c64700f62d82c87d815 | 2026-11-18 10:53:35 |
| #25 | Merged | FrontendApp | 62daf03803bad719eb4a6346ac109623e5406371 | dd00ddd5fb6c21800f9928662893a27b4a290d63 | 2026-11-18 13:47:25 |
| #26 | Merged | FrontendApp | b1a4d29f4f78b1cc4a69b2d7d63140b7cafe9192 | eea323cde726ef17666525bb047f4c2e093af1ac | 2026-11-22 12:14:33 |
| #27 | Merged | FrontendApp | 779b7a505e2f0e59f315eddb99c6641d129cbb20 | 896fe55515a4640c0cd36f6ba4f204afc329ebba | 2026-11-22 13:18:38 |
| #28 | Merged | FrontendApp | 6bde906fa6e703a11d46a0ca61e0b8bd2f85c455 | 8cb49280d7d0cc989ea779b71994928d8e8707c1 | 2026-11-22 14:53:06 |
| #29 | Merged | FrontendApp | 68496de44e9ecafa2c17eadbf5c0d7df80d76903 | a5d722ec74170ab02b7e121a37619f51bf6c7782 | 2026-11-22 15:30:54 |
| #30 | Merged | FrontendApp | 0f6da6c0e3a9beee757b57a634bc62b8bcc31fe0 | 666dd2151172b56f57e10b4446c63a58f5d9d7a2 | 2026-11-22 15:59:42 |
| #32 | Merged | BackendApp | fb813d866522c1f5a1cbef78643b2abca948063e | 4303bfe8941301cb1314a0805e7e0ae8c8a0c1bc | 2026-11-23 10:16:55 |

### Head CI evidence [GH]

- PR #22: Run #71 / 44103996882 — success on 576d413….
- PR #23: Run #69 / 44098093163 — success on 2389069….
- PR #24: Run #79 / 44120698612 — success on 3f4fccc….
- PR #25: Run #82 / 44290488525 — success on 62daf03….
- PR #26: Run #97 / 45018782645 — success on b1a4d29….
- PR #27: Run #107 / 45024248858 — success on 779b7a5….
- PR #28: Run #121 / 45032252636 — success on 6bde906….
- PR #29: Run #125 / 45036694118 — success on 68496de….
- PR #30: Run #128 / 45040249741 — success on 0f6da6c….
- PR #32: Run #109 / 45152356436 — success on fb813d8….

These are Head runs, not Merge-SHA runs.

### Merge-SHA CI evidence

- PR #22–#30: no PR-triggered workflow run was returned by the commit-run lookup for the exact Merge SHAs; Merge-SHA CI remains [UNV]. Do not infer Merge-SHA CI from the Head runs.
- PR #32: Push Run #110 / 45154657899 is success on exact Merge SHA 4303bfe8941301cb1314a0805e7e0ae8c8a0c1bc. The three jobs api-lint, verify migrations and backend completed/success.
- PR #31 before this DOC-02 change: Head 96c8648ab5b7f3143149297e0b6f0ffae70b99af had PR Run #115 / 45155049507 success; jobs api-lint, verify migrations and backend all success on that exact SHA. This does not validate the new DOC-02 Head.

### PO approval evidence

- PR #27: explicit PO merge approval in [comment 7079714545](https://github.com/mosalah00x-source/classic-store-New/pull/27#issuecomment-7079714545).
- PR #26: PO comments 7078707631 and 7078863065 explicitly required Draft pending theme-flash measurement and scoped screenshot concessions; neither is an explicit approval to merge. PR metadata later shows merged. Merge approval remains [UNV].
- PR #22, #23, #24, #25, #28, #29 and #30: no issue comments or submitted review records were returned in the live check. Where V5 says no approval or [UNV], retain that status; do not infer approval from merge.
- PR #32: user confirmed merge in conversation [USER]; no separate GitHub approval comment/review link captured.

### Reconciliation discrepancies and corrections

| # | Previous documentation claim | Live evidence / contradiction | Correction made |
|---|---|---|---|
| 1 | docs/tasks/README.md indexed only PR #22–#30 and called itself a PR-only log | PR #32 is merged and had no task file; no cross-domain register/template/reconciliation log existed | Added PR #32 record, cross-domain REGISTER, _TEMPLATE and this log; expanded index |
| 2 | V5 said PR #32 was awaiting review/merge and no Merge-SHA push run was established | PR #32 is merged at 10:16:55 UTC; Merge SHA 4303bfe…; Push Run #110 success 3/3 | Update V5/open-items/tech-debt to reflect merge and push evidence |
| 3 | open-items/tech-debt reported PR #31 Run #113 still in progress / latest Head unverified | Live PR #31 Head was 96c8648… and Run #115 completed success 3/3 on exact SHA | Update the CI-01 and DOC-01 status; mark new DOC-02 Head validation pending |
| 4 | V4 historical report said PR #28 was Open/Draft/not merged | Live PR #28 metadata says Merged with SHA 8cb4928… | Keep V4 unchanged as historical snapshot; V5/register are current status sources |
| 5 | Existing PR #29/#30 records did not include all standard fields and PR #32/DB migration files were absent | Template audit found missing common structure and records | Add standard template, PR #32 and PR #4 V1–V7 record; retain legacy PR #22–#30 detailed records and mark unknowns [UNV] |

### Documentation-to-source mapping (DOC-01)

| DOC-01 item / claim | Source file and section | Result |
|---|---|---|
| Current project status and PR #22–#30 | reports/CLASSICSTORE_PROJECT_SUMMARY_AND_IMPLEMENTATION_REPORT_V5.md §§1–7 | Present; CI-01 details corrected in this DOC-02 update |
| Historical V4 snapshot | reports/CLASSICSTORE_PROJECT_SUMMARY_AND_IMPLEMENTATION_REPORT_V4_2026-11-22.md | Present; historical only |
| ADMIN-0 inventory and approved decisions | project-reference/ADMIN-0.md §§3–5 | Present |
| ADM-1 implementation plan and approval gate | project-reference/ADM-1-plan.md | Present; report-only, implementation unauthorized |
| Local run and visual review | project-reference/local-development-and-visual-review.md | Present |
| Open items | project-reference/open-items.md | Present; updated for CI-01 |
| Technical debt / CI-01 | project-reference/tech-debt.md | Present; updated with Merge-SHA Run #110 |
| Per-PR task records #22–#30 | tasks/PR-22.md through tasks/PR-30.md | Present |
| PR #32 CI-01 task record | tasks/PR-32.md | Added |
| V1–V7 migration inventory | tasks/PR-04-migrations.md and BackendApp migration files | Added / present |
| Task status register and controlled vocabulary | tasks/REGISTER.md and tasks/README.md | Added / expanded |
| Task template | tasks/_TEMPLATE.md | Added |
| Reconciliation protocol and append-only evidence | tasks/README.md and tasks/RECONCILIATION-LOG.md | Added |
| OpenAPI contract | docs/api/openapi.yaml on BackendApp | Present; contract only, not proof of Controller implementation |
| Backend README consistency | backend/README.md | Not part of docs/project-reference and not reconciled here; follow-up remains |
| frontend/.env.example (ENV-01) | No file found in current DOC-01 scope | Not present; separate follow-up |
| Visual evidence for F3/BN/F4/#30 | No complete evidence package found in docs/ui-reference/evidence for these tasks | Not present / Pending; do not mark Passed |
| Screenshot acceptance records | No linked evidence for complete matrices | Not present / Pending |

### PR #31 guardrails

- PR #31 remains Draft and unmerged.
- Pre-DOC-02 Head 96c8648… had Run #115 success 3/3. A new run is required for the updated Head.
- No Ready transition, approval, merge or ADM-1 implementation is performed by this reconciliation.


## 2026-11-23 — Correction to initial task-directory inventory

The initial DOC-02 entry #5 was imprecise about where the existing task records lived. A follow-up live fetch confirmed that the canonical records PR-22.md through PR-30.md already exist under docs/project-reference/tasks/ and contain the standard evidence sections. They were not newly recreated. The older docs/tasks/ directory is a compatibility copy; its README now points to the canonical task system. The new work adds REGISTER.md, _TEMPLATE.md, RECONCILIATION-LOG.md, DOC-02.md, PR-31-DOC-01.md linkage, PR-32.md and PR-04-migrations.md, plus index and status corrections.

This correction is appended rather than silently rewriting the original observation.


## 2026-11-23 — DOC-02 canonical task system extension

### Additional live checks [GH]

- Rechecked PR #31 metadata: open, Draft, base `BackendApp`, current Head at the start of this extension `5da1c20a265c527375c932a9aa29241b9d4eac0b`; not merged.
- Rechecked PR #31 Run #116 / `45156874912` on that exact Head: `verify migrations` and `api-lint` completed successfully; `backend` was still in progress at the time of inspection. This is **not** a 3/3 pass.
- PR #32 Run #110 / `45154657899` was checked as a `push` run on exact Merge SHA `4303bfe8941301cb1314a0805e7e0ae8c8a0c1bc`; `api-lint`, `verify migrations`, and `backend` all completed successfully.
- For PRs #22–#30 and #32, the live changed-file lists were fetched. Detailed task records list the exact changed paths or identify the full returned set.
- The PR #22–#30 Head runs were fetched by exact Head SHA: #22 Run 71, #23 Run 69, #24 Run 79, #25 Run 82, #26 Run 97, #27 Run 107, #28 Run 121, #29 Run 125, #30 Run 128; all completed/success. PR #32 Head Run #109 also completed/success.

### New records and canonical path

- Created detailed records under `docs/project-reference/tasks/` for PR #22–#30 and PR #31/DOC-01; refreshed PR #32/CI-01 with the exact Merge-SHA Run #110 evidence.
- Added ADM Epic and DOC-02 task records, standardized the template, expanded the task README, and linked the canonical task register from both documentation indexes.
- Existing `docs/tasks/PR-22.md` through `PR-30.md` remain in place as historical/source notes. They were not deleted. The canonical register and task records now live under `docs/project-reference/tasks/`.

### Corrections to the preceding reconciliation entry

1. The earlier entry said no cross-domain register existed. A live fetch during this extension found an existing partial `docs/project-reference/tasks/REGISTER.md` already present in the branch. That statement was too broad. The file existed, but needed updated task detail links, current CI evidence, additional OPS rows, and reconciliation of migration Merge-SHA uncertainty. It has now been updated rather than replaced.
2. The prior register's DB-001 row contained `2e7ce2ab281c62b9af3f66512d2a579eaf045b42` in the Merge SHA column. The PR #4 detailed task record explicitly marks the migration PR Merge SHA [UNV], and no live PR #4 Merge SHA was captured in this reconciliation. The register was corrected to [UNV] instead of retaining an unsupported SHA.
3. The register previously linked DOC-001 and DOC-002 to filenames that did not match the new canonical record names. Those links now point to `PR-31-DOC-01.md` and `DOC-002-tasks-system.md`.
4. The earlier PR #31 validation on Head `96c8648…` / Run #115 remains valid for that SHA only. PR #31 subsequently advanced to Head `5da1c20…`; Run #116 was still in progress at the last job inspection. Do not call the current PR Head 3/3 until a run on the final exact Head completes successfully.

### Remaining gaps

- PR #31 final Head CI after all DOC-02 commits: pending.
- Merge-SHA CI for PRs #22–#30: [UNV].
- Merge actor/method for PRs #22–#30 and #32: [UNV] where Timeline events were not independently captured.
- Explicit PO merge approval remains [UNV] for PRs #22–#26 and #28–#30, except PR #27's explicit approval comment; PR #32 merge was user-confirmed [USER].
- Visual QA remains Pending for F3, BN, F4 and #30; PR #26 has only a limited concession, not a full visual pass.
- PR #4 Merge SHA/actor/method/Merge-SHA CI remain [UNV].
- ENV-01 remains separate and unimplemented; ADM-1 remains plan-only and unauthorized for implementation.

### No workflow or application changes

This DOC-02 extension changes documentation files only. PR #31 remains Draft and unmerged; no Ready transition, merge, or ADM-1 implementation was performed.


## 2026-11-23 — PR #31 final DOC-02 checkpoint

- Live PR metadata: #31 remains open, Draft and unmerged; base BackendApp; head at checkpoint `b53db4b442c7df0c24c5257fcf4ed1d18cd57458`.
- GitHub returned `mergeable=false` at this checkpoint. Compare metadata reports `ahead_by=93`, `behind_by=0`, status `ahead`; this does not establish the reason for the false mergeable flag. The cause is [UNV] and must be investigated before any Ready/merge consideration.
- Exact-SHA lookup returned no PR-triggered workflow run for the checkpoint Head. The earlier Run #115 remains verified success 3/3 on the older Head `96c8648ab5b7f3143149297e0b6f0ffae70b99af`; it does not validate DOC-02. Current Head CI is pending/[UNV].- The final PR file comparison contains documentation paths plus the already-scoped workflow path-filter synchronization; no application source, migrations, dependencies or environment files were added by DOC-02.
- PR remains Draft. No Ready transition, merge, force push, base retarget or ADM-1 implementation was performed.


## 2026-11-23 — Final DOC-02 checkpoint before CI revalidation

- PR #31 remains Open, Draft and unmerged; base is `BackendApp`.
- Checkpoint Head `fb727a2281b3c68c01bfd59c739ed0cb2af98de7` had Run #135 / `45158132139`. At inspection, `api-lint` had passed, `verify migrations` was running, and the run was not yet 3/3.
- Two further task-record updates followed that checkpoint, so Run #135 is not the final Head validation.
- The task register, PR #31 task record, DOC-02 task record, open-items, tech-debt and V5 report now distinguish historical Head Run #115, audit-start Run #116, checkpoint Run #135, and the need for a final exact-Head run.
- The PR #31 self-referential Head SHA/CI field is treated as a live GitHub fact: the final SHA and run must be reported from PR metadata/workflow after the last documentation commit, not copied from an earlier checkpoint.
- No PR state transition, approval, merge, force push, or application-code change was made.


## 2026-11-23 — Status-vocabulary correction

- A final rule review found the existing `ADM-EPIC.md` and `REGISTER.md` labeled ADM-0 / DOC-003 “Done as decision record only”.
- This conflicts with DOC-02's fixed rule that `Done` requires a merged PR, Merge-SHA CI, complete documentation, explicit PO approval link and Visual QA `Not required` or `Passed`.
- Corrected ADM-0 and DOC-003 to `In review` because their documentation is still inside unmerged Draft PR #31. The underlying PO design decisions remain approved; the documentation task is not complete until its PR gates close.


## 2026-11-23 — PR #31 Head CI completion

- PR #31 Head `ba2dbc9a734f7cdfc153059b57eede5df3dc3a1d` completed backend-ci Run #144 / `45158457372` with overall conclusion `success`.
- Exact-SHA jobs: `api-lint` completed/success; `verify migrations` completed/success; `backend` completed/success.
- The PR was still Open, Draft and unmerged. The task-record/register update that records Run #144 will itself advance the Head, so a new run on the resulting final Head is required before claiming the updated branch is 3/3.


## 2026-11-23 — Single-source-of-truth, frontend Merge-SHA CI and PR timeline reconciliation

### 1. Legacy and canonical task-file inventory [GH]

- The old `docs/tasks/README.md` was already a short compatibility index pointing to `docs/project-reference/tasks/`; it was not a second detailed register.
- Before this reconciliation, both directories contained nine detailed files with matching PR numbers. All nine old files and their canonical counterparts had different Git blob SHAs; none was byte-identical.
- The nine overlapping path pairs were:
  - `docs/tasks/PR-22.md` → `docs/project-reference/tasks/PR-22.md`
  - `docs/tasks/PR-23.md` → `docs/project-reference/tasks/PR-23.md`
  - `docs/tasks/PR-24.md` → `docs/project-reference/tasks/PR-24.md`
  - `docs/tasks/PR-25.md` → `docs/project-reference/tasks/PR-25.md`
  - `docs/tasks/PR-26.md` → `docs/project-reference/tasks/PR-26.md`
  - `docs/tasks/PR-27.md` → `docs/project-reference/tasks/PR-27.md`
  - `docs/tasks/PR-28.md` → `docs/project-reference/tasks/PR-28.md`
  - `docs/tasks/PR-29.md` → `docs/project-reference/tasks/PR-29.md`
  - `docs/tasks/PR-30.md` → `docs/project-reference/tasks/PR-30.md`
- The legacy versions were shorter, earlier Arabic task notes; the canonical records are the expanded standardized records with separate Head/Merge CI, scope, decisions, changed files, tests, Visual QA, claim verification and review stamps. The legacy contents are now replaced by short path-preserving redirects to the canonical record.
- No file was deleted. `docs/tasks/README.md` remains a compatibility index. The single current source of truth is `docs/project-reference/tasks/`.

### 2. Exact Frontend Merge-SHA push CI [GH]

Each workflow was queried with `event=push` and the exact Merge SHA. Each returned one `frontend-ci` run on branch `FrontendApp`; the exact job `frontend` completed/success.

| PR | Exact Merge SHA | Push Run ID | Job |
|---:|---|---:|---|
| #22 | `c21a089e69477bf033c0e149835ce1d6b474754a` | [44118235141](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44118235141) | frontend — success |
| #23 | `c3734268fa3a76ff63bc20f504665198063560c7` | [44099650247](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44099650247) | frontend — success |
| #24 | `e27f5977a12127bc52195c64700f62d82c87d815` | [44289634885](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44289634885) | frontend — success |
| #25 | `dd00ddd5fb6c21800f9928662893a27b4a290d63` | [44317304438](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44317304438) | frontend — success |
| #26 | `eea323cde726ef17666525bb047f4c2e093af1ac` | [45021255892](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45021255892) | frontend — success |
| #27 | `896fe55515a4640c0cd36f6ba4f204afc329ebba` | [45026797029](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45026797029) | frontend — success |
| #28 | `8cb49280d7d0cc989ea779b71994928d8e8707c1` | [45035234113](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45035234113) | frontend — success |
| #29 | `a5d722ec74170ab02b7e121a37619f51bf6c7782` | [45038732812](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45038732812) | frontend — success |
| #30 | `666dd2151172b56f57e10b4446c63a58f5d9d7a2` | [45041317755](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45041317755) | frontend — success |

This supersedes the earlier [UNV] Merge-SHA CI claims for PR #22–#30. These are push runs on exact Merge SHAs, not PR Head runs.

### 3. Merge actor, Timeline and method [GH]

- PR #29 merged event: actor `mosalah00x-source`, Merge SHA `a5d722ec74170ab02b7e121a37619f51bf6c7782`, [direct Timeline event](https://github.com/mosalah00x-source/classic-store-New/issues/events/36931250278).
- PR #30 merged event: actor `mosalah00x-source`, Merge SHA `666dd2151172b56f57e10b4446c63a58f5d9d7a2`, [direct Timeline event](https://github.com/mosalah00x-source/classic-store-New/issues/events/36932680289).
- PR metadata reports `merged_by=mosalah00x-source` for PRs #22–#30 and #32. The merge strategy (merge/squash/rebase) is not exposed by the inspected Timeline/PR metadata; it remains [UNV] and is not inferred.
- PR #26 comment 7078863065 is a limited visual concession, not explicit merge approval. PR #27 has an explicit PO approval comment [7079714545](https://github.com/mosalah00x-source/classic-store-New/pull/27#issuecomment-7079714545). No explicit merge-approval artifact link was captured for the other frontend PRs.

### 4. PR #4 / V1–V7 correction [GH]

- PR #4 Merge SHA is `2e7ce2ab281c62b9af3f66512d2a579eaf045b42`; merged actor is `mosalah00x-source`, with [Timeline merged event](https://github.com/mosalah00x-source/classic-store-New/issues/events/35682975123).
- Exact Merge-SHA push Run #12 / [42821341163](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) completed successfully. The run exposed two jobs (`verify migrations`, `backend`), both completed/success; it is recorded as 2/2 available jobs, not 3/3.
- REGISTER DB-001…DB-007 and `PR-04-migrations.md` now use the actual PR #4 Merge SHA and Merge-SHA CI run. The PR description is linked as the source/hash PO approval artifact; no separate comment/review URL was captured.

### 5. DOC-03 and PR #31 self-reference [GH]

- Added DOC-03 as a planned register row: a small post-merge documentation PR to record PR #31's final Merge SHA, Merge-SHA CI, merged actor/method and explicit PO approval artifact.
- `PR-31-DOC-01.md` and `DOC-002-tasks-system.md` deliberately use live-only placeholders for PR #31 Head SHA/CI and no Merge SHA. No stale Head SHA/run is presented as current.
- PR #31 remains Draft/open/unmerged. No Ready transition, approval, merge, force push or ADM-1 implementation was performed.
- The DOC-02 compliance matrix maps requirements 1–9 to exact files/sections. Requirement 9 is marked partially present until a fresh 3/3 run on the exact live PR #31 Head is checked after the final documentation commit and PO review is completed.

### 6. Status and Visual QA safeguards

- FE-006 (F3), FE-007 (BN), FE-008 (F4) and FE-009 (Mega Menu/#30) remain `Merged` with Visual QA `Pending`; none is marked `Done` or `Passed`.
- No task row is marked `Done`.
- PR #31 remains `In review` / Draft; DOC-03 is `Planned`.


### Legacy/canonical blob comparison snapshot [GH]

The following blob SHAs were captured from the two directories before the legacy files were replaced with redirects. A different SHA confirms the files were distinct versions; it does not by itself describe semantic differences.

| PR | Original legacy blob SHA (`docs/tasks`) | Canonical blob SHA at comparison (`docs/project-reference/tasks`) | Difference |
|---:|---|---|---|
| #22 | `359d45a06ff50484d8657326fecc2d0f4f03dc39` | `34c99e5a6d6227f6f2f9000405e019a23b94460f` | Different legacy compact Arabic note vs standardized canonical task record |
| #23 | `5dd8bbfeae65fe8cb8db44636a61f11362f6b626` | `6a7a61237e03b9015bfa2564e6611463c454056a` | Different legacy compact Arabic note vs standardized canonical task record |
| #24 | `4fcf0e457e978160ac5930c064aad0994d5afbcf` | `05f7be2c256dffb70147d40d255c74ad0fc40a15` | Different legacy compact Arabic note vs standardized canonical task record |
| #25 | `525c9e5c709b0488a796f4794e6373c0d31f5bd8` | `5e13dfaab939e5e915680c1f55bdbea8c0efdd35` | Different legacy compact Arabic note vs standardized canonical task record |
| #26 | `18f7dde0a27ee3d0565a84e19567ea440f129a66` | `d6a72ff7c50097e263f179b22572d87b6bf7fab8` | Different legacy compact Arabic note vs standardized canonical task record |
| #27 | `a307e57c3735695180a2faef317555b7dd3603d1` | `944683c34729dbc93d995eb53ed0501ed30807d0` | Different legacy compact Arabic note vs standardized canonical task record |
| #28 | `5ac7e234dc0efbe7aa569bf9991176b150590aed` | `26cd4c8edd0ab87623776c905b88babf9e4bab8d` | Different legacy compact Arabic note vs standardized canonical task record |
| #29 | `6d17e4ccf440971d8712dae04c25f9c8c6eab234` | `f4170e5365d83f4136d51eec02bd976cd070f1d5` | Different legacy compact Arabic note vs standardized canonical task record |
| #30 | `0c094fe7f2acf3c97622e9b67cd97811375c7708` | `fdb88cf20ce6e22d0e50350f07b7899f404452de` | Different legacy compact Arabic note vs standardized canonical task record |

At comparison time the canonical records included the expanded evidence sections (Head CI, Merge-SHA CI, approvals, Visual QA, claim verification and review stamps); the legacy versions had earlier/shorter summaries. Current legacy paths now contain redirects only, so future edits must be made exclusively in the canonical directory.


## 2026-11-23 — PR #4 PO approval evidence classification correction

- PR #4's description contains text approving the source conversion/generated migration hashes. That is source/implementation decision context, but it is not an explicit PO approval comment or submitted review for merge.
- No direct PO approval comment/review URL was found in the inspected PR #4 evidence. Therefore PR-04-migrations.md and REGISTER DB-001…DB-007 now state that explicit PO merge approval is not found; the description text is not counted as a merge approval artifact.
- The PR #4 Merge SHA, merged actor, Timeline event and exact Merge-SHA push Run #12 / 42821341163 remain verified. This correction changes only the approval classification.


## 2026-11-23 — PR #22 / #23 merge chronology verified

### Verified GitHub facts [GH]

- PR #23, `feat(frontend): add theme-aware CSS mask for ClassicStore logo`, merged at **2026-11-17 14:07:15 UTC**. The GitHub Timeline merged event identifies `mosalah00x-source` as actor: [direct event 36413198507](https://github.com/mosalah00x-source/classic-store-New/issues/events/36413198507). Merge SHA: `c3734268fa3a76ff63bc20f504665198063560c7`; exact Merge-SHA push CI: [Run 44099650247](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44099650247).
- PR #22, `feat(frontend): align catalog and product detail UI`, merged at **2026-11-17 15:46:48 UTC**; GitHub PR metadata identifies `mosalah00x-source` as `merged_by`: [PR #22](https://github.com/mosalah00x-source/classic-store-New/pull/22). Merge SHA: `c21a089e69477bf033c0e149835ce1d6b474754a`; exact Merge-SHA push CI: [Run 44118235141](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44118235141).
- Actual sequence was **#23 then #22**, separated by 1 hour, 39 minutes, 33 seconds. This reverses the intended order (#22 before #23), originally chosen to reduce overlap risk in the shared files `frontend/src/app/globals.css` and `frontend/src/app/[locale]/page.tsx`.

### Merge graph / impact assessment [GH]

- The #22 merge commit's parent is exactly #23's merge SHA `c3734268fa3a76ff63bc20f504665198063560c7`. This proves #23 was already in `FrontendApp` when #22 landed.
- The available GitHub metadata does not prove whether the #22 source branch was separately updated before merge. No conflict-resolution event is present in the inspected evidence. The inspected records do not evidence a technical conflict or regression; absence of such evidence is not proof that no conflict occurred.
- The Run ID order reflects the same actual sequence: #23 Run `44099650247` at 14:07:18 UTC, then #22 Run `44118235141` at 15:46:51 UTC. The run ordering is consistent with, but is not a substitute for, the merge timestamps above.

### Documentation references

- Canonical task records: [PR-22.md](./PR-22.md) and [PR-23.md](./PR-23.md), each updated with the observed order, rationale, graph evidence and limitations.
- No Visual QA status or PO approval status was changed by this chronology correction.


## 2026-11-30 — FE-021 category-count checkpoint

- The `FrontendApp` prototype source `docs/ui-reference/index.html` (line 18, `.cats` grid) contains **5** category cards (`category-1.jpg` through `category-5.jpg`). This is a source-file count; the live `localhost:8000` rendering has not yet been inspected in this session.
- The application code currently limits the category list with a slice of **8**.
- The number **9** in DB-011 refers to subcategories, not the homepage category-card grid.
- FE-021 remains undecided. The PO's live comparison of `localhost:8000` (prototype) against `localhost:3000` (application) is pending. No code, task-register status, or PR was changed as part of this checkpoint.


## 2026-12-01 — FE-021 PO decision, PR #34 CI validation and R-01 handoff

### FE-021 — Closed by PO decision [USER]

- The PO confirmed the live category-card counts: prototype `localhost:8000` = **5**; application `localhost:3000/ar` = **8**. The checked prototype source `docs/ui-reference/index.html` also contains 5 category cards.
- Decision: retain **8** homepage category cards in the application as an intentional deviation. The prototype's five cards represent a different set of categories from the nine categories in the approved showcase data; there is no one-to-one mapping. Reducing the app to five would hide approved showcase sections; increasing it to nine has no homepage-grid evidence. DB-011's nine refers to subcategories, not the homepage grid.
- FE-021 is set to **Closed** in REGISTER by PO decision. This is a decision/review closure, not a code implementation or a claim that the application exactly matches the prototype. No code or PR was changed for FE-021.
- The screenshot also shows a larger prototype/application home-page structure difference: prototype has a top slider, product rows for Set / Canali Tie / Belts, four service items and Light as its default; application has one hero, two product rows and three service items. Recorded as context only; it does not reopen F3 or create a new task.
- Other screenshot observations recorded as context only: an English-titled product, “Reversible Wool Scarf – Brown”, appears among Arabic product names in latest additions; product/category imagery is currently placeholder imagery in the showcase. No code or data change was made.

### PR #34 — ENV-01 Head CI [GH]

- PR #34 remains Open and Draft, base `FrontendApp`; the only changed file is `frontend/.env.example`.
- Code evidence at PR Head: `frontend/src/lib/catalog-api.ts` reads `process.env.API_BASE_URL` at line 6, strips only a trailing slash in `apiBaseUrl()`, and appends the request path at line 37. Product and category paths are `/products` and `/categories` at lines 57 and 61. Therefore the configured value is the API base prefix and must include any version prefix such as `/api/v1`; the frontend does not append `/api/v1` automatically.
- Updated the example value to `https://example.invalid` in commit `9ffedc0aa93b6d2a15b2272762437d3459bb2970` (file blob `05820e638a3efd0da8e50550a07f560f84c79189`). This is a parseable, non-routable placeholder for the mock request builder.
- Exact Head CI: `frontend-ci` Run #134 / [46461273868](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46461273868), on exact Head SHA `9ffedc0aa93b6d2a15b2272762437d3459bb2970`; job `frontend` completed successfully. Install, Lint, Typecheck, Unit tests and Production build all completed successfully.
- PR #34's description was synchronized with the corrected `https://example.invalid` placeholder. The PR was not marked Ready, approved or merged. Merge-SHA CI is therefore not applicable yet. Await PO instruction for any PR state transition or merge.

### R-01 working rule [GH]

- Added `docs/project-reference/WORKING-RULES.md` with the supplied R-01 text. Added a pointer to it in `STATE.md` and refreshed the session handoff sections.
- This entry is the single reconciliation entry for this session. PR #35 and other tasks were not modified or reviewed.

## 2026-12-01 — PR #34 merge and PO confirmation

### Verified GitHub facts [GH]

- PR #34 is Closed/Merged, base `FrontendApp`, head branch `frontend/env-01-example`, Head SHA `9ffedc0aa93b6d2a15b2272762437d3459bb2970`, Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`.
- GitHub reports merge time **2026-12-01 11:04:22 UTC**. The PR changed only `frontend/.env.example`.
- The merged file contains `API_MOCKING=true`, `API_MOCK_SCENARIO=showcase` and `API_BASE_URL=https://example.invalid`; the merged `frontend/.gitignore` contains `.env*` followed by `!.env.example`.
- Exact Head CI remains verified: frontend-ci Run #134 / [46461273868](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46461273868), successful on exact Head SHA; Install, Lint, Typecheck, Unit tests and Production build all passed.
- The Merge-SHA workflow lookup returned no PR-triggered runs, and the available connector does not expose push-triggered workflow runs. Combined commit status also returned no status entries. Therefore exact Merge-SHA push CI is **[UNV]**, not passed and not failed.

### PO confirmation [USER]

- After the GitHub merge had already occurred, the PO stated: “انا اللي عملت PR #34 موافق على تحويله إلى Ready ودمجه”. This confirms authorship and approval of the PR, but chronologically it is a post-merge confirmation; it is not represented as a pre-merge Ready/merge authorization.
- No Ready transition was possible or needed after GitHub already reported the PR merged. No PR state change or additional merge was performed in this session.

### Documentation updates [GH]

- Updated OPS-007 in `tasks/REGISTER.md` to **Merged**, recorded PR #34 and its exact Merge SHA, and retained Merge-SHA CI as [UNV] pending exact push-run evidence.
- Updated `STATE.md` to remove the obsolete wait-for-Ready/merge instruction and make exact Merge-SHA push CI verification the next step.
- PR #35 remains untouched. No application code or workflow was changed.


## 2026-12-01 — PR #35 (FE-011) review checkpoint

### Verified GitHub facts [GH]

- PR #35 is Open/Draft, base `FrontendApp`, head branch `frontend/f8-safe-api-json`, exact Head SHA `812b3fc8d8b6da7cd4352c295d8cdcb8801dc1b0`; no review submissions or PR comments were returned at the checkpoint.
- Changed files (5): `frontend/src/components/CatalogClient.tsx`, `frontend/src/lib/catalog-api.ts`, `frontend/src/lib/product-detail-api.ts`, `frontend/src/lib/safe-json.ts`, `frontend/tests/api-response.test.ts`.
- Exact-Head workflow lookup for `812b3fc8d8b6da7cd4352c295d8cdcb8801dc1b0` returned frontend-ci Run #133 / [45170837047](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45170837047). Job `frontend` completed/success; Install, Lint, Typecheck, Unit tests and Production build all completed/success.
- No files, PR metadata, PR state, reviews or merge actions were changed in PR #35.

### Scope review [GH] / PO decision pending

- REGISTER defines FE-011 as “Handle empty JSON in catalog-api.ts”. PR #35 also modifies `product-detail-api.ts`, classifies network failures for both API clients, changes missing-`API_BASE_URL` errors, and adds Product Detail-specific tests. These are scope expansions beyond the current FE-011 register wording.
- `CatalogClient.tsx` pagination's same-origin response parsing appears directly related to malformed/empty catalog JSON handling.
- The PR description also claims preservation of valid API error messages, but the added tests do not explicitly assert preservation of a valid non-OK JSON error payload/message. This is a test-coverage gap, not a demonstrated runtime failure.
- No code defect was established from this checkpoint. The blocking review item is scope alignment: PO to decide whether to narrow the PR to FE-011's registered scope or explicitly approve a broader scope/task split. PR remains Draft; no Ready/merge action.

### PR #34 remains independent

- Exact Merge-SHA push CI for PR #34 Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1` remains [UNV] because no run link/evidence was supplied in this session. This does not block the PR #35 review.


## 2026-12-01 — PR #35 FE-011 scope decision and acceptance conditions

### PO decision [USER]

- PO approved expanding FE-011 beyond `catalog-api.ts` to include `product-detail-api.ts`, network-failure classification and missing-`API_BASE_URL` error classification.
- Updated the FE-011 register description to match the approved scope. FE-011 remains `In review`; PR #35 remains Open/Draft. No Ready transition, merge, PR metadata edit or application-code edit was performed.

### Code review evidence [GH]

- PR #35 Head remains `812b3fc8d8b6da7cd4352c295d8cdcb8801dc1b0`; exact-Head frontend-ci Run #133 / [45170837047](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45170837047) completed successfully. Job `frontend` and Install, Lint, Typecheck, Unit tests, Production build all succeeded on that exact SHA. This run does not validate any later Head.
- Mock showcase behavior: in `catalog-api.ts`, `catalogRequest` checks `isCatalogMockEnabled` and constructs the mock URL via `new URL(path, apiBaseUrl())` before `handleCatalogMock`. With `API_BASE_URL=https://example.invalid`, URL construction is local and the mock handler returns the response; no `fetch` is reached. In `product-detail-api.ts`, `getProductDetail` returns `getShowcaseProductDetail(slug)` before evaluating `apiBaseUrl()`, and the showcase helper uses a fixed `https://catalog.invalid` mock URL. This is source-path evidence; no runtime test was executed in this review.
- Missing-`API_BASE_URL` behavior is changed only on the non-mock path for Product Detail, and before mock dispatch in Catalog; the approved configured showcase value `https://example.invalid` is non-empty, so it does not trigger the missing-value branch.
- The current `api-response.test.ts` does not assert that a valid non-OK JSON error payload preserves its `messageAr` for either API client. The PR body claims this behavior. Acceptance condition: add a test (preferably for both clients) or remove the claim from the PR description.

### Remaining / next step

- Two acceptance conditions remain open: (1) preferably add an automated showcase mock regression test that explicitly uses `API_BASE_URL=https://example.invalid` for the catalog path and confirms no network fetch; (2) cover valid error JSON/message preservation or correct the PR claim.
- After any code/description change, re-read the new exact Head SHA and verify all five frontend CI gates on that SHA. PR #35 stays Draft; no merge.
- PR #34 exact Merge-SHA CI remains [UNV] and independent of PR #35.


## 2026-12-01 — PR #35 messageAr tests added; exact-Head CI pending

### PO authorization [USER]

- PO explicitly approved adding two tests directly to frontend/f8-safe-api-json: Catalog and Product Detail valid non-OK JSON responses must preserve the API-provided messageAr.
- Scope restriction: test files only; stop and ask if production code is needed. No PR state change or merge.

### Change made [GH]

- Updated only frontend/tests/api-response.test.ts (previous blob 2b3c49d7841a8e2b9bff9c14abcc01b030def5e7).
- Added a valid HTTP 422 JSON error payload with a distinctive Arabic messageAr.
- Catalog assertion verifies CatalogRequestError, status 422, error.message equals apiErrorPayload.messageAr, and error.payload.messageAr equals apiErrorPayload.messageAr.
- Product Detail assertion verifies the same conditions for ProductDetailRequestError.
- Commit: 1ce965d4f5c930a8972352507da527fa7dc5864a (test(frontend): preserve API error messages in JSON responses). No production source files changed.

### Exact-Head CI [GH]

- PR #35 remains Open/Draft, base FrontendApp, branch frontend/f8-safe-api-json.
- New exact Head SHA: 1ce965d4f5c930a8972352507da527fa7dc5864a.
- frontend-ci Run #136 / https://github.com/mosalah00x-source/classic-store-New/actions/runs/46635231254 is associated with PR #35 and reports the exact same head_sha. Run #136 completed with conclusion success. Job frontend and Install, Lint, Typecheck, Unit tests and Production build all completed/success. Run #133 belongs to the prior SHA and is not evidence for this commit.

### Remaining / next step

- Exact-Head Run #136 is verified success across all five required gates on the exact SHA.
- PO must now pull the branch and manually check localhost:3000/ar: homepage and one product detail must load without “تعذر تحميل”.
- Keep PR #35 Draft. Do not mark Ready or merge until the PO reports the manual smoke test result and explicitly authorizes the transition/merge.
- PR #34 exact Merge-SHA push CI remains [UNV], independent of this work.


## 2026-12-01 — PR #35 FE-011 merge and exact Merge-SHA CI

### Verified GitHub facts [GH]

- PR #35 is Closed/Merged into `FrontendApp`; [PR #35](https://github.com/mosalah00x-source/classic-store-New/pull/35). Merged at **2026-12-01 11:40:02 UTC**.
- Head SHA: `1ce965d4f5c930a8972352507da527fa7dc5864a`.
- Exact Merge SHA: `9eb13ba5d137725bd0684de718433e4ffd2f067f`.
- Exact Merge-SHA push CI: frontend-ci Run #137 / [46638643365](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46638643365). GitHub reports event `push`, branch `FrontendApp`, and `head_sha` exactly equals the Merge SHA. Run completed with conclusion `success`.
- Job `frontend` completed successfully; Install, Lint, Typecheck, Unit tests and Production build all completed successfully (5/5).

### PO manual smoke test evidence [USER]

- PO supplied output from the same local clone used for manual verification: `git log -1 --format=%H` returned `1ce965d4f5c930a8972352507da527fa7dc5864a`, exactly matching the PR #35 Head SHA.
- PO reported homepage `/ar` and a product detail page passed manual smoke testing on that exact Head.

### Status and remaining work
- FE-011 status changed from `In review` to `Merged`; Merge SHA and exact Merge-SHA Run #137 recorded in REGISTER. It is **not Done**; Visual QA/acceptance closure remains pending.
- PR #35 merge and CI close-out are verified. No application code or PR state was changed in this reconciliation session.
- PR #34 / OPS-007 exact Merge-SHA push CI remains [UNV] for Merge SHA `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`.
- Next: verify #34 exact Merge-SHA CI; review ADM-1 plan (no implementation without written PO approval); close pending Visual QA evidence for Mega Menu, homepage Dark mode and 390×844 mobile.


## 2026-12-01 — Adopt canonical WORKING-RULES

### PO authorization [USER]

- PO explicitly authorized publishing the reviewed working-rules document directly to `docs/project-reference/WORKING-RULES.md`, using the agreed documentation-only exception. No PR was required.
- The Done policy remains strict; no generic PO-comment shortcut was introduced.
- The published rules include the R-01 handoff requirements, branch/PR boundaries, direct documentation exception, five frontend CI gates, strict Visual QA/Done criteria, stable file/variable references instead of line numbers, approved local mock environment, external `[UNV]` items that do not automatically block the next task, manual-test SHA evidence, PR-description synchronization, and Arabic RTL Claude.ai instruction.

### Change made [GH]

- Replaced the previous short R-01-only file with the approved canonical rules and concise Claude.ai operating summary.
- Verified prototype token sources against `docs/ui-reference/css/base.css` and `docs/ui-reference/css/pages.css`; verified matching application color tokens, `frontend/.env.example`, and `frontend/src/lib/catalog-api.ts` at FrontendApp commit `9eb13ba5d137725bd0684de718433e4ffd2f067f`.
- Commit updating WORKING-RULES: `354972b63218727f47ada501b5b0d8e5b616d05c`.
- Commit updating STATE: `1edf731c021ee994774da3467d28ca34a321d493`.
- REGISTER was not changed because no task status or task evidence changed.

### Remaining / next step

- PR #34 / OPS-007 exact Merge-SHA push CI remains `[UNV]` for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`. It is recorded as an open external-evidence item in STATE and does not by itself block starting the next task.
- Next: continue with the next PO-approved task; review ADM-1 plan and obtain written PO approval before any implementation. Keep pending Visual QA items open until actual evidence is supplied.

## 2026-12-01 — ADM-1 plan review (report only)

### Scope and authority
- PO requested review of `docs/project-reference/ADM-1-plan.md` only. Read `STATE.md` first, then the plan; also checked the canonical `REGISTER.md`, latest reconciliation history, `WORKING-RULES.md`, `ADMIN-0.md`, and `tasks/ADM-EPIC.md`.
- No application code, SQL migration, OpenAPI contract, task status, PR, or PR state was changed. No implementation is authorized by this review.
- `REGISTER.md` was not changed because no task status or evidence field changed.

### Plan coverage and sequence
- Current plan covers role extension, permission mapping, admin-route/method authorization, Next.js BFF session design, CSRF/CORS/cookie policy, append-only audit log, first-ADMIN bootstrap, and security/migration tests.
- Roadmap order in `ADM-EPIC.md`: ADM-1 authentication/roles/permissions/audit; ADM-2 admin APIs; ADM-3 same-origin Next.js admin shell/BFF session; ADM-4 categories; ADM-5 products/prices; ADM-6 image upload and swappable storage adapter; ADM-7 orders/users/settings; ADM-8 hardening/E2E/security acceptance.
- The plan correctly defers upload/storage implementation to ADM-6 and says full Admin UI/CRUD is not ADM-1. It does not explicitly carry the PO's same-Next `/admin` UI decision into the roadmap text, and ADM-7 needs an explicit cart/checkout completion dependency for order management.

### PO-decision alignment review
- Same Next.js app at `/admin`: architecture is compatible with BFF design, but the plan does not explicitly state the route/same-app constraint; ADM-3 should.
- Two staff roles “manager/editor”: plan and older ADMIN-0 use technical `ADMIN/EDITOR`, not `MANAGER/EDITOR`. The technical mapping must be clarified before a role migration is designed. Existing `OPERATIONS`, `WAREHOUSE`, and `SUPPORT` are preserved in the plan.
- Two-level categories: ADM-EPIC/ADMIN-0 record max depth two; ADM-1 itself does not implement category management. Carry this invariant into ADM-2/ADM-4 service and DB constraints.
- Archive instead of hard delete: plan mentions archive/restore for products and category archive safeguards, but should state soft-archive as the lifecycle rule and preserve product/category relationships explicitly.
- Local image storage behind a swappable adapter: consistent with deferring implementation to ADM-6; plan should keep database storage keys relative and local filesystem as the first adapter, with cloud provider undecided.
- Orders after cart/checkout: ADM-7 is listed after ADM-6, but its dependency should explicitly require completed cart/checkout/order foundations; no order admin API/UI should precede those.
  
### Backend source facts checked on BackendApp
- `backend/src/main/resources/db/migration/V1__baseline_types_identity.sql`: `store.user_role` currently contains `CUSTOMER`, `ADMIN`, `OPERATIONS`, `WAREHOUSE`, `SUPPORT`; no `EDITOR` or `MANAGER`.
- `backend/src/main/java/com/classicstore/admin/package-info.java` contains only a package declaration/comment; no admin controller implementation was found in the reviewed admin package.
- `backend/src/main/java/com/classicstore/config/SecurityConfig.java` uses stateless JWT, disables CSRF, and currently has no fine-grained admin permission policy/method security.
- V1–V7 contain no audit-log table/migration. No admin image-upload service/controller was found in the reviewed source.
- Migration pipeline constraint verified in `backend/scripts/generate-migrations.py`, `backend/db-source.lock`, and `.github/workflows/backend-ci.yml`: source is pinned to immutable V1–V7 SQL, generator expects exactly seven transaction blocks/files, lock records migration_count 7, and CI asserts seven applied migrations. V8 therefore requires a versioned immutable source/generator/lock/CI update while preserving V1–V7 hashes; adding only a V8 SQL file will fail the current generator check.

### First-PR recommendation (proposal only)
- Recommend a narrow first PR for ADM-1: migration-pipeline extension plus the agreed staff-role schema change only (V8, preserving V1–V7 byte-for-byte/hash-for-hash). Expected files: a newly versioned immutable SQL source (exact path/name to be designed), `backend/scripts/generate-migrations.py`, `backend/db-source.lock`, generated `backend/src/main/resources/db/migration/V8__add_<approved-role>_role.sql`, `.github/workflows/backend-ci.yml` migration-count/source pin assertions, and migration tests/verification.
- Keep permission mapping, audit log, backend enforcement/bootstrap, BFF implementation, `/admin` UI, upload/storage, and order administration out of that first PR; plan separate reviewed PR boundaries for the remaining ADM-1 work. This is a recommendation, not approved scope.
- Backend changes are required for role/security/audit foundations and later admin APIs; no existing admin controllers, EDITOR role, audit-log table, or image-upload service can be reused as implemented functionality. The first PR recommendation is specifically a Backend/database/tooling PR, not a frontend PR.

### Remaining / next step
- PO decision is required on: (1) whether “manager” maps to existing technical `ADMIN` or replaces it with `MANAGER`; (2) whether to approve the proposed schema/tooling-only first PR split; (3) whether category archive must require explicit confirmation when products are linked while preserving those links; (4) whether ADM-7 order administration is gated on completed cart/checkout.
- PR #34 / OPS-007 exact Merge-SHA push CI remains [UNV] for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`; it does not block this plan review. The available workflow-run lookup is limited to PR-triggered runs, so no push-run claim is made.
- Visual QA remains pending for Mega Menu, homepage Dark mode and mobile 390×844; defer to the planned single evidence session.
- Next exact action: obtain PO answers to the four review questions; revise the plan only if separately authorized. No implementation or PR until explicit written approval of the final plan.



## 2026-12-01 — ADM-1 decisions received; documentation diffs prepared

### PO decisions [USER]
- Keep the technical Backend role `ADMIN`; add `EDITOR` only. The UI label for `ADMIN` is “مدير / manager”; the UI label for `EDITOR` is “محرر / editor”.
- First ADM-1 PR is limited to migration-pipeline extension and V8 addition of `EDITOR`. Preserve V1–V7 hashes/content exactly; update immutable source, generator, lock and CI count checks; test clean V1–V8 and V1–V7-to-V8 upgrade on the project's PostgreSQL 16 / Flyway 10.20.1 stack. Do not use the new enum value before the adding transaction commits. Permission mapping and audit log are a separate PR.
- Category archive requires explicit confirmation; products are neither deleted nor detached, and remain visible in the full catalog. A parent category with active children cannot be archived; archive children first.
- ADM-7 order administration is blocked until Cart, Checkout and order creation foundations are complete.

### Proposed documentation changes [NOT YET UPLOADED]
- Prepared edits to `docs/project-reference/ADM-1-plan.md` (current blob `a78f924614faca42eb89befb2c0c7e2d70e0b2f7`) and `docs/project-reference/tasks/ADM-EPIC.md` (current blob `b51e1c8383ca760d541a7751bdc8ed6f6e860786`).
- Proposed changes align the first PR, PostgreSQL migration tests/enum transaction constraint, role display mapping, `/admin` same-app constraint, category archive semantics, and ADM-7 dependency.
- Per PO instruction, neither target file has been uploaded or committed. The exact diffs are presented to PO for review first.
- No code, migration, OpenAPI, PR, task status or PR state was changed. REGISTER remains unchanged.

### Remaining / next step
- Wait for PO approval/corrections to the displayed documentation diffs. Upload only the two approved files, then re-fetch and verify their live content and commit SHAs.
- Implementation remains unauthorized and requires a separate explicit written PO approval of the final plan.
- PR #34 / OPS-007 exact Merge-SHA push CI remains [UNV] for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`; it does not block this review.
- Visual QA remains pending for Mega Menu, homepage Dark mode and mobile 390×844.


## 2026-12-01 — ADM-1 documentation approved and published

### PO authorization [USER]

- PO approved the previously displayed before/after documentation diffs for `ADM-1-plan.md` and `tasks/ADM-EPIC.md), with two required wording changes: explicitly add a new V8 source without modifying any existing source; and leave archived-category visibility in navigation, homepage category grid, and catalog filters as an open PO decision required before ADM-4.
- PO explicitly required stopping if implementation of the migration pipeline proves to require modifying an existing V1–V7 source in a way that changes its hashes.
- This authorization covers documentation updates only. No V8 implementation, code, SQL migration, PR, or branch work is authorized. A separate written PO approval is required for the first V8 implementation PR.

### Source/tooling verification [GH]

- `backend/scripts/generate-migrations.py` currently pins `db/reference/Classic_Store_Consolidated_V1-V7.sql` at source commit `0c6e9f1ad9614aba87e2a91b5e7f5f3c72b4ee85`, expects exactly seven transaction blocks, and generates seven migration files.
- `backend/db-source.lock` records that V1–V7 source path/commit/hash, `migration_count: 7`, and individual V1–V7 migration hashes.
- `.github/workflows/backend-ci.yml` uses `postgres:16` for the PostgreSQL service, `redgate/flyway:10.20.1` in the “Apply all migrations to clean PostgreSQL 16” step, and currently asserts seven applied migrations.
- The current generator/lock are single-source and seven-migration specific. The approved plan therefore requires adding a separate immutable V8 source while retaining the existing V1–V7 source unchanged, then extending generator/lock/CI to understand both sources. No implementation was attempted. If the implementation cannot preserve the existing V1–V7 source and hashes, stop and report to PO rather than altering them.

### REGISTER dependency verification [GH]

- `BE-001`: Cart API — guest/customer carts and items.
- `BE-002`: Shipping calculation and shipping rates.
- `BE-003`: Checkout quote and order creation.
- `FE-017`: Cart, checkout, confirmation and tracking UI.
- All four IDs exist in `tasks/REGISTER.md` and are relevant foundations for ADM-7. `BE-002` is specifically the shipping calculation/rates dependency; `BE-003` covers checkout quote and order creation.
- `REGISTER.md` was not changed because no task status or evidence changed.

### Documentation changes published [GH]

- Updated only `docs/project-reference/ADM-1-plan.md` and `docs/project-reference/tasks/ADM-EPIC.md` as the two approved target documents.
- The plan records the exact V8-only scope, the separate-source/no-existing-source-modification condition, V1–V7 immutability, enum commit boundary, no down-migration and accepted local-environment risk, separate permission-mapping/Audit-Log PR, and PostgreSQL 16 / Flyway 10.20.1 CI references.
- Both the plan and epic now state that archived-category visibility in the navigation menu, homepage category grid, and catalog filters remains undecided and must be resolved by PO before ADM-4.
- ADM-7 now explicitly depends on BE-001, BE-002, BE-003 and FE-017.
- Updated `STATE.md` with the completed documentation step and remaining PO gates. `REGISTER.md` remains unchanged.

### Blocker / Waiting on [PO]

- Waiting for separate written PO authorization of the first V8 implementation PR. The documentation approval does not authorize implementation.
- Archived-category visibility remains an open PO decision and blocks ADM-4, not the current documentation close-out.

### Remaining / next step

- Prepare a separate written PO authorization for the first V8 implementation PR, with exact branch, allowed/prohibited files, and acceptance/CI gates. Do not begin implementation before that approval.
- Resolve archived-category visibility before ADM-4.
- No implementation, SQL migration, PR, or task-status transition occurred in this session.


## 2026-12-01 — PO executive authorization recorded for ADM-1 V8 / EDITOR

### PO authorization [USER — verbatim]

The PO provided the following explicit executive authorization for one implementation PR only. The full text is reproduced verbatim in `docs/project-reference/ADM-1-plan.md`, section 13.

```text
موافقة تنفيذية من PO: ADM-1 — PR الأول (V8 / EDITOR)

1. النطاق المسموح
أوافق على تنفيذ PR واحد فقط يضيف قيمة EDITOR إلى store.user_role عبر V8، بالقرارات المعتمدة في ADM-1-plan.md (commit 9849ef34dc1056e16202a2ec401b1a62230f6ebe).

2. الفرع والـ PR
- الفرع من BackendApp، باسم backend/adm-1-v8-editor-role.
- PR إلى BackendApp، يُفتح Draft.
- لا تعديل مباشر على BackendApp، ولا rebase ولا force-push.

3. الملفات المسموحة فقط
- مصدر جديد مستقل لـ V8 (المسار يحدده التنفيذ ويذكره في الـ PR).
- backend/scripts/generate-migrations.py (توسيعه ليستوعب المصدر الإضافي).
- backend/db-source.lock (إضافة V8 فقط).
- ملف V8__add_editor_role.sql الناتج عن الـ generator.
- .github/workflows/backend-ci.yml (عدّ migrations والتحقق منه فقط).
- ملفات الاختبار الخاصة بالـ migration.

4. الممنوع
- أي تعديل في مصدر V1–V7 أو ملفاتها أو hashes الخاصة بها.
- أي seed أو mapping أو استخدام لـ EDITOR في أي statement.
- Permission mapping، Audit Log، Controllers، SecurityConfig، BFF، UI، رفع صور، أو أي تغيير في Frontend.
- أي تغيير في default التسجيل (CUSTOMER).

5. شروط القبول
- clean database: V1 حتى V8 تنجح على postgres:16 مع redgate/flyway:10.20.1.
- upgrade: قاعدة عليها V1–V7 ثم V8 تنجح.
- rerun Flyway لا يكرر ولا يفسد.
- diff الـ lock يُظهر أن hashes V1–V7 لم تتغير.
- generate-migrations.py --check ينجح.
- backend-ci بكل بواباته ناجح على Head SHA الجديد (Run ID + تطابق الـ SHA).
- لا down-migration لـ V8 (قرار مسجل).

6. شروط التوقف
- إن اتضح أن التنفيذ يتطلب تغيير مصدر V1–V7 أو hashes الخاصة بها: توقف ولا تكمل، وأبلغني.
- إن احتجت ملفًا خارج القائمة المسموحة: توقف واسأل.

7. ما لا تشمله الموافقة
لا تحويل إلى Ready، ولا دمج، ولا موافقة على أي PR تالٍ. كل واحد منهم يحتاج إذنًا منفصلًا مني.

8. التسليم
بعد فتح الـ PR (Draft): أرسل لي Head SHA، قائمة الملفات، Run ID للـ CI، ونتيجة اختبارَي clean وupgrade. سجّل الجلسة حسب R-01.
```

### Scope and constraints recorded

- Authorized branch: `backend/adm-1-v8-editor-role`, created from `BackendApp`; one Draft PR targeting `BackendApp` only.
- The new V8 source path is intentionally not prescribed by the PO; implementation must choose it and disclose it in the PR.
- Allowed files are limited to the new V8 source, `backend/scripts/generate-migrations.py`, `backend/db-source.lock` (V8 addition only), generated `V8__add_editor_role.sql`, migration-count/source checks only in `.github/workflows/backend-ci.yml`, and migration test files.
- Existing V1–V7 sources, SQL files, and hashes are immutable. No EDITOR seed/mapping/use, permission mapping, Audit Log, controllers, SecurityConfig, BFF, UI, image upload, frontend changes, or change to public-registration default CUSTOMER.
- Mandatory validation: clean V1–V8 and upgrade V1–V7 → V8 on PostgreSQL 16 / Flyway 10.20.1; Flyway rerun safety; unchanged V1–V7 lock hashes; generator `--check`; backend CI on exact Head SHA. If current CI does not cover the upgrade path, add that coverage within the allowed migration test files.
- Stop and ask if preserving V1–V7 sources/hashes is impossible or any file outside the approved list is required.
- This approval does not authorize Ready, merge, or any subsequent PR.

### Documentation change [GH]

- Recorded the full PO text verbatim in `ADM-1-plan.md` section 13.
- Updated `STATE.md` to remove the previous “waiting for implementation authorization” blocker and set the next step to the single authorized Draft PR.
- No backend code, SQL, generator, lock, CI, branch, PR, or task status was changed in this documentation-only session. `REGISTER.md` remains unchanged.

### Blocker / Waiting on

- Implementation may proceed only within the exact authorization above. Ready/merge remains gated on separate PO approval.
- PR #34 / OPS-007 exact Merge-SHA CI remains [UNV] for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`.
- Archived-category visibility remains open before ADM-4; pending Visual QA remains open.

### Remaining / next step

- Start the authorized branch from `BackendApp`; inspect the current generator/lock/CI and determine a separate immutable V8 source path. Implement only the approved files. Verify clean and upgrade tests, especially V1–V7 → V8. Open exactly one Draft PR and report Head SHA, file list, CI Run ID, and both DB test results.


## 2026-12-01 — ADM-1 V8 implementation PR #38 opened (Draft); CI queued

### Implementation and scope [GH]

- Created branch `backend/adm-1-v8-editor-role` directly from `BackendApp` at base SHA `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`; no base-branch changes, rebase, or force-push.
- Opened [PR #38](https://github.com/mosalah00x-source/classic-store-New/pull/38), title: `feat(backend): add EDITOR role in V8 migration`. It is Open/Draft, base `BackendApp`, Head SHA `9f0927025bc999ab7f8ea445da947174e45c72fd`.
- Chosen V8 source path (disclosed in PR): `backend/db/reference/Classic_Store_V8.sql`, pinned at source commit `ba3169f71dcf72924b3772221f2c4bcb18d1d76c`, SHA-256 `2ec6fe1a86a9b997b6828af3df0fee2200c1c5f318a1c93a922980eb64057d51`.
- V8 adds only `ALTER TYPE store.user_role ADD VALUE IF NOT EXISTS 'EDITOR';`; generated migration is `V8__add_editor_role.sql`. No down-migration, seed, mapping, or use of EDITOR follows the enum addition.
- Exactly five files changed, all on the PO allowlist: `.github/workflows/backend-ci.yml`, `backend/db-source.lock`, `backend/db/reference/Classic_Store_V8.sql`, `backend/scripts/generate-migrations.py`, and `backend/src/main/resources/db/migration/V8__add_editor_role.sql`.
- Compared each V1–V7 migration Git blob SHA between `BackendApp` and the PR branch; all seven are identical. The generator now hard-checks the seven legacy migration hashes.

### CI status [GH]

- backend-ci Run #200 / [46649124579](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46649124579) is associated with the exact Head SHA `9f0927025bc999ab7f8ea445da947174e45c72fd`, PR event, branch `backend/adm-1-v8-editor-role`; last observed status: `queued`.
- CI now includes clean V1–V8 application and a separate upgrade database: apply V1–V7 with Flyway `-target=7`, then V8, verify enum/migration history, and rerun Flyway. Both use PostgreSQL 16 and Flyway 10.20.1.
- Clean/upgrade execution results and all CI gates remain pending. Do not report success until Run #200 completes successfully on the exact Head SHA and logs verify both database paths.

### Status / approval boundary

- PR #38 remains Draft. The PO authorization permits this one PR only; no Ready transition, merge, or subsequent PR is authorized.
- `REGISTER.md` was not changed because no task status/evidence field has been accepted as complete; ADM-1 remains in progress/review, not Done.
- No changes were made to `FrontendApp` or `BackendApp`.

### Remaining / next step

- Inspect Run #200's verify-migrations job and confirm generator check, clean V1–V8, V1–V7 → V8 upgrade, and Flyway rerun. Resolve any failure only within the approved five-file scope and rerun CI against the new exact Head SHA. Keep PR #38 Draft pending PO review.


## 2026-12-01 — PR #38 exact-Head CI passed; DB-008 moved to In review

### Exact-Head CI [GH]

- PR #38 remains Open/Draft, base `BackendApp`, Head SHA `9f0927025bc999ab7f8ea445da947174e45c72fd`.
- backend-ci Run #200 / [46649124579](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46649124579) completed with conclusion `success`; GitHub reports `head_sha` exactly matches `9f0927025bc999ab7f8ea445da947174e45c72fd`.
- All three jobs passed: `api-lint`, `verify migrations`, and `backend`.
- `generate-migrations.py --check` passed. The hash-tamper self-test passed for both V1 and V8.
- Clean DB on PostgreSQL 16.16 / Flyway 10.20.1: all 8 migrations applied; EDITOR enum and 8-migration history checks passed; Flyway rerun reported schema up to date.
- Upgrade DB: Flyway `-target=7` applied exactly 7 migrations to v7; the subsequent migrate applied exactly 1 migration to v8; EDITOR was absent before V8 and present afterward; Flyway rerun reported schema up to date.
- Backend `./mvnw -B verify`: BUILD SUCCESS; 38 tests, 0 failures, 0 errors, 0 skipped.

### Register and PR description [GH]

- Updated the PR #38 description from pending to exact-Head validation success, including Run #200 and clean/upgrade outcomes.
- Updated `REGISTER.md`: DB-008 is now `In review` with PR #38 and exact-Head CI evidence. BE-008 is `In progress`; its wider auth/permissions/Audit Log scope is not complete, and permission mapping/Audit Log remain separate work.
- Updated `STATE.md` with the verified Head SHA, Run #200, both DB test outcomes, and the next PO review gate.

### Status / approval boundary

- PR #38 remains Draft. No Ready transition, merge, or subsequent PR was performed or authorized.
- No changes were made to `BackendApp` or `FrontendApp`; all implementation commits remain on `backend/adm-1-v8-editor-role`.

### Remaining / next step

- Await PO review and separate explicit authorization before marking PR #38 Ready or merging. Do not infer either approval from the implementation authorization or successful CI.
- PR #34 / OPS-007 exact Merge-SHA CI remains [UNV] for `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`; it remains an independent evidence item.
- Archived-category visibility remains open before ADM-4; pending storefront Visual QA remains open.


## 2026-12-01 — PR #34 / OPS-007 exact Merge-SHA CI verified

### Exact push-run evidence [GH]

- Queried GitHub Actions workflow runs for exact `head_sha=d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1` and `event=push`.
- Found frontend-ci Run #135 / [46632869665](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46632869665).
- GitHub reports event `push`, branch `FrontendApp`, exact `head_sha` `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1`, status `completed`, conclusion `success`.
- The `frontend` job completed success; Install dependencies, Lint, Typecheck, Unit tests, and Production build all completed success (5/5).
- This is exact Merge-SHA push evidence, separate from PR #34 Head Run #134.

### Documentation reconciliation [GH]

- Updated `REGISTER.md` OPS-007 CI field to record exact Merge-SHA Run #135 success; OPS-007 remains `Merged`, not Done.
- Updated `STATE.md` to close the prior [UNV] evidence item and record the exact run URL/SHA.
- No application code, branch, PR, or task status change occurred.

### Remaining / next step

- PR #34 / OPS-007 Merge-SHA CI evidence gap is closed. OPS-007 remains Merged, not Done, unless its other Done gates are met.
- Await PO review of PR #38; it remains Draft despite successful exact-Head Run #200. Ready/merge require separate PO approval.
- Archived-category visibility remains open before ADM-4; pending storefront Visual QA remains open.


## 2026-12-01 — PR #38 actual diff review before Ready (no PR changes)

### PR state and review scope [GH]

- Reviewed live PR #38 Files changed/patches and fetched full current contents of the generator, lock, workflow, V8 source and generated V8 migration.
- PR remains Open/Draft; Head SHA `9f0927025bc999ab7f8ea445da947174e45c72fd`, base `BackendApp` at `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`. No PR files, branch refs, description, or PR state were changed in this review.

### Findings against the four PO questions

1. `V8__add_editor_role.sql` contains exactly one SQL statement: `ALTER TYPE store.user_role ADD VALUE IF NOT EXISTS 'EDITOR';`. No other line/statement is present. The separate source `backend/db/reference/Classic_Store_V8.sql` wraps that one statement in BEGIN/COMMIT; the generator strips the wrappers from the Flyway output.
2. `backend/db-source.lock` adds only the V8 source pin fields, changes `migration_count` from 7 to 8, and adds the V8 migration hash. All seven V1–V7 hash lines are byte-for-byte unchanged in the diff.
3. `generate-migrations.py` adds a separate V8 source pin/hash, V8-only SQL shape validation, V8 output, and explicit hard-coded expected hashes for all seven legacy migrations. It still regenerates V1–V7 from the original immutable source and rejects any changed legacy output hash. `.github/workflows/backend-ci.yml` retains the clean-database apply, idempotence rerun and invariant checks; updates the expected applied count from 7 to 8; checks EDITOR; and adds a separate V1–V7-to-V8 upgrade DB test using Flyway `-target=7`, followed by V8 and a rerun. The upgrade is additive, not a replacement for the clean test.
4. Source-pin caveat confirmed from Git commit graph and generator code: `load_pinned_source` executes `git show <commit>:<path>`; the V8 source commit is `ba3169f71dcf72924b3772221f2c4bcb18d1d76c`, whose parent is exactly the PR base `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce`. `db-source.lock` records the same commit/path/SHA but is generated from constants in the script; the script does not read the source pin from the lock. With a merge commit, the original V8 source commit remains an ancestor of the merge and is reachable from BackendApp. With squash, the new squashed commit does not preserve the original source commit as an ancestor; the source remains fetchable only if the original PR branch/ref is retained and the Git server permits fetching that object. If the branch is deleted or the object is no longer advertised/reachable, `git fetch origin <SHA>` and then `git show` can fail. Therefore this implementation is not guaranteed to remain generator-reproducible after squash merge.

### Status / blocker

- Findings 1–3 pass the requested content checks. Finding 4 is a real merge-strategy caveat; do not describe the source pin as unconditionally safe after squash.
- No PR changes, no Ready transition, and no merge were performed. PR #38 remains Draft pending PO decision. Any corrective change requires a separately authorized approach and exact-Head CI rerun.
- Reconciled `STATE.md` to record this caveat and remove stale PR #34 [UNV] statements; PR #34 exact Merge-SHA Run #135 / `46632869665` is already verified success. `REGISTER.md` was not changed because no task status changed.

### Remaining / next step

- PO decision required on how to make the V8 source pin robust across the intended merge strategy (or explicitly require merge-commit, not squash). Do not convert PR #38 to Ready until this is resolved and any required code change is tested on a new exact Head SHA.
- Keep PR #38 Draft; no merge approval is implied.

## 2026-12-01 — PR #38 merge strategy decision and guardrail

### PO decision [USER]

- PO approved **Merge commit only** for PR #38; Squash is prohibited. No generator-code modification is authorized in this PR because the source-pin design matches the existing V1–V7 pattern.
- PO separately authorized documentation updates and the PR description update. PO retains responsibility for changing #38 to Ready and merging it manually. No PR state transition or merge was performed in this session.

### Changes made [GH]

- Updated `docs/project-reference/WORKING-RULES.md` with the rule: any PR adding/changing a source pinned by commit SHA in `generate-migrations.py` must use Create a merge commit; do not delete the PR branch until exact Merge-SHA `backend-ci` push CI succeeds and `generate-migrations.py --check` passes on that SHA.
- Updated `docs/project-reference/ADM-1-plan.md` §14 with an optional future item to make V8 source pinning independent of PR history. This is not implemented and requires separate PO authorization and a separate PR.
- Updated PR #38 description to state Merge commit only, Squash prohibited, and branch deletion only after exact Merge-SHA push CI plus generator check.
- `REGISTER.md` was not changed because no task status or evidence changed. DB-008 remains In review; BE-008 remains In progress.

### Current PR state and next verification

- PR #38: https://github.com/mosalah00x-source/classic-store-New/pull/38
- Expected Head SHA remains `9f0927025bc999ab7f8ea445da947174e45c72fd`; verify live before Ready.
- PR remains Open / Draft. No merge was performed; no code or generator changes were made.
- After PO merges with Create a merge commit, verify a `push` event `backend-ci` run on the exact Merge SHA and independently verify `backend/scripts/generate-migrations.py --check` on that SHA. Keep the PR branch until both are confirmed.

## 2026-12-01 — PR #38 merged; Merge-SHA Run #201 pending

### Verified state [GH]

- PR #38 is merged to `BackendApp` at exact Merge SHA `e761928f34d3419b1b0ccf1dcc6267e00300dba8` (2026-12-01 13:06:45 UTC).
- Merge commit has exactly two parents: previous `BackendApp` SHA `96749df9a844d7ca4d9fbe49abc74085ebbeb9ce` and PR head `9f0927025bc999ab7f8ea445da947174e45c72fd`.
- Pinned V8 source commit `ba3169f71dcf72924b3772221f2c4bcb18d1d76c` is reachable in the merge history. The PO-approved Create a merge commit strategy was followed; Squash was not used.
- Backend CI Run #201 / [46652940802](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46652940802) is a `push` run on `BackendApp` with exact `head_sha` `e761928f34d3419b1b0ccf1dcc6267e00300dba8`. At last live check it remained `in_progress` [UNV]. `api-lint` had succeeded; `verify migrations` was still running. No success is claimed for the generator check, clean/upgrade migration tests, or backend job.
- Updated `REGISTER.md`: DB-008 is now `Merged` (not Done); BE-008 remains `In progress`.
- Updated `STATE.md` with the exact Merge SHA, Run #201 [UNV], branch-retention condition, and next step to verify Run #201 before preparing the permissions/Audit Log design plan.

### Remaining / next step

- Do not delete `backend/adm-1-v8-editor-role` until Run #201 succeeds on the exact Merge SHA and its logs confirm `generate-migrations.py --check`, clean V1–V8, V1–V7-to-V8 upgrade, Flyway reruns, and the backend job.
- After those checks pass, tell the PO branch deletion is safe; then prepare a design-only plan for the separate permissions and Audit Log PR. No implementation is authorized by that planning step.
- DB-008 remains `Merged`, not `Done`; BE-008 remains `In progress`.



## 2026-12-01 — PR #38 Merge-SHA Run #201 verified successful

### Exact Merge-SHA CI [GH]

- Queried backend-ci Run #201 / [46652940802](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46652940802). GitHub reports event `push`, branch `BackendApp`, exact `head_sha` `e761928f34d3419b1b0ccf1dcc6267e00300dba8`, status `completed`, conclusion `success`.
- All three jobs completed successfully: `verify migrations`, `api-lint`, and `backend`.
- Fetched the full `verify migrations` job log. `python backend/scripts/generate-migrations.py --check` passed and printed: `Verified pinned V1-V7 and V8 sources and all 8 migration SHA-256 values.`
- The hash-tamper self-test passed for both `V1__baseline_types_identity.sql` and `V8__add_editor_role.sql`.
- Clean database: Flyway 10.20.1 successfully validated and applied all 8 migrations on PostgreSQL 16 through v8. The invariant query confirmed EDITOR exists and migration history is correct. Flyway rerun reported schema up to date.
- Upgrade database: Flyway `-target=7` applied V1–V7 to v7; EDITOR was absent before V8. The next migration applied exactly V8 to v8; EDITOR was present afterward. Flyway rerun reported schema up to date.
- The backend job completed success on the same exact Merge SHA.

### Register / branch-retention decision

- Updated `REGISTER.md`: DB-008 remains `Merged` (not Done), with exact Merge-SHA Run #201 success; BE-008 remains `In progress`.
- The exact Merge-SHA CI and generator-check branch-retention gates in `WORKING-RULES.md` are satisfied. It is now safe for the PO to delete `backend/adm-1-v8-editor-role`; the assistant has not deleted the branch.
- Updated `STATE.md` with the verified run, log evidence, safe-to-delete status, and next action.

### Remaining / next step

- PO may delete the PR branch.
- Prepare the previously requested design-only plan for the separate permissions and Audit Log PR: proposed permission-mapping and audit tables, risks (including append-only enforcement and ADMIN/EDITOR boundaries), EDITOR use only after V8, and explicit PO decisions needed before any implementation authorization. Do not implement or create a PR without separate written PO authorization.
- DB-008 remains `Merged`, not `Done`; BE-008 remains `In progress`.


## 2026-12-01 — PR #38 Run #201 reconciliation and V9 plan revision proposal

### Canonical-file conflict reconciliation [GH]

- Re-read live STATE.md on docs/project-reference: pre-update Blob SHA 94e4287af026fd2cf8d497dfdae30f60990f1afd.
- Re-read live tasks/REGISTER.md: pre-update Blob SHA 5708238a8132008cd8d81571d02cbd4f242f8689.
- The live STATE already stated Run #201 success on exact Merge SHA e761928f34d3419b1b0ccf1dcc6267e00300dba8, with the three jobs successful and generator/clean/upgrade evidence. It also contained a stale historical phrase that called Run #201 evidence pending, and a next-step sentence that implied the check was still ahead. Those stale references have been corrected.
- The previously quoted conversational STATE Blob SHA c10caf30f868759d8e3b124a86b39ef21cc4dda8 is not the current live Blob SHA. It was not found as the current branch version in this reconciliation; the live current state was 94e4287...
- REGISTER already records DB-008 as Merged with exact Merge SHA and Run #201 success, and BE-008 as In progress. BE-008's note was clarified: V8 is merged; V9 design awaits PO review; no V9 implementation is authorized.
- No branch was deleted by the assistant. PO may delete backend/adm-1-v8-editor-role under the verified WORKING-RULES gate.

### V9 plan review — proposal only [USER]

- PO requested a split: first V9 PR contains only database schema/seed/guards for permissions, role_permissions, ADMIN/EDITOR role-permission seeds, and audit_events; enforcement and application-level Audit Log integration are deferred to ADM-2 with the first actual admin endpoints.
- Proposed Audit Log hardening: prevent TRUNCATE as well as UPDATE/DELETE (evaluate both app-role REVOKE and a statement-level BEFORE TRUNCATE trigger); verify whether the application connects using a DB principal distinct from Flyway before relying on grants.
- Rejected/failed admin events, if recorded, require a separate transaction so they survive rollback of the request transaction.
- Add open design items for CATEGORY_ARCHIVE and image permissions (ADM-6).
- PO's answer to question 3: on /admin/** paths only, validate current role and account state from the database; do not add this DB lookup to every request.
- These are plan amendments for PO review only. ADM-1-plan.md has not been changed or uploaded yet; no code, migration, branch, or PR was created.

### R-01 handoff

- **Done:** reconciled live Run #201 state and corrected stale STATE/REGISTER wording; recorded this session.
- **Remaining:** PO review of the proposed V9 plan diff; PO decisions on the remaining open permission boundaries.
- **Waiting on:** PO approval of the plan diff and separate executive authorization before any V9 implementation.
- **Next step:** review the proposed V9 plan diff in chat; only after PO approval publish the revised plan to docs/project-reference.


## 2026-12-01 — PO final V9 authorization and four corrections

### Approved decisions [USER]
- PO approved option C for EDITOR: PRODUCT_READ, PRODUCT_WRITE, PRODUCT_PUBLISH, CATEGORY_WRITE, PRICE_WRITE, INVENTORY_WRITE. EDITOR is denied PRODUCT_ARCHIVE, USER_MANAGE, AUDIT_READ, SETTINGS_WRITE; ADMIN receives all ten permissions.
- OPERATIONS, WAREHOUSE, SUPPORT receive no administrative permission mapping in V9. Role mapping only; no per-user permissions.
- CATEGORY_ARCHIVE and image permissions remain open and unseeded.
- Current role/account-state DB validation is scoped to /admin/** and deferred to ADM-2.
- ADM-2 audit policy: successful admin operations, successful/failed login, rejected admin access; IP for login events only; no User-Agent; no automatic deletion.

### Four technical corrections incorporated [USER]
1. audit_events.actor_user_id nullable, no FK or FK with ON DELETE NO ACTION only; CASCADE and SET NULL prohibited. actor_ip nullable.
2. Flyway group=false explicitly configured and recorded; each migration runs in its own transaction, allowing V9 EDITOR seed only after committed V8.
3. App database username inspection is read-only from repository application config; record username only; never print/log password or secret.
4. Audit schema has no secret-specific columns and test fixtures contain no secrets; this is not misrepresented as a schema-level secret-detection test.

### Authorization [USER]
- PO granted complete scoped executive authorization for one V9 database-schema PR only.
- Verbatim authorization is stored in ADM-1-plan.md §12.
- Plan commit: 0b89738c0afe11b5b3dd7232f9d69cfb2eb53332.
- Plan Blob SHA: b0c2ada148d44d80a79b6fc80358f7e6b93b416a.
- Branch: backend/adm-1-v9-permissions-audit-schema from BackendApp.
- Draft PR only. No Ready, no Merge, no ADM-2, no scope expansion.
- Required tests include clean V1..V9, upgrade V1..V8 then V9, Flyway rerun, immutable V1–V8 hashes, generator check/tamper test, explicit PostgreSQL rejection of UPDATE/DELETE/TRUNCATE, and database identity check without exposing secrets.

### R-01 handoff
- **Done:** incorporated PO corrections; recorded final decisions and verbatim authorization in ADM-1-plan.md; updated STATE and REGISTER.
- **Remaining:** create authorized branch, implement V9 under the exact allowlist, verify tests, open Draft PR.
- **Waiting:** no Ready/Merge authorization; no scope expansion.
- **Next:** create branch from current BackendApp HEAD and implement V9.


## 2026-12-01 — PR #39 V9 implementation opened as Draft [UNV]

- Created branch `backend/adm-1-v9-permissions-audit-schema` from `BackendApp` base SHA `e761928f34d3419b1b0ccf1dcc6267e00300dba8`.
- Added immutable V9 SQL source in commit `24be4b52bb5888e705f39e45d271c2377890a39f`; source SHA256 `6af7882593da3e41d533842423fd9028a05f9b68902326674f2c926fed01dcc0`.
- Added generated V9 migration, generator support, db-source.lock pin, explicit `spring.flyway.group=false`, and CI checks.
- PR #39 opened Draft: https://github.com/mosalah00x-source/classic-store-New/pull/39
- Initial Head SHA: `61133910eb547e4e046498f0b4f157874b4c77e2`.
- Changed files are six and match the authorized allowlist.
- Repository config finding: application uses `JDBC_USER` with default `postgres`; no separate Flyway user is configured. CI Flyway user is `postgres`. No secrets/passwords were read or emitted. Deployment overrides cannot be determined from repository files.
- CI is not yet verified [UNV]. No completion claim; PR remains Draft.

### R-01 handoff
- **Done:** branch and Draft PR created under scoped authorization.
- **Remaining:** verify generator --check, V1–V8 immutable hashes, clean V1..V9, upgrade V1..V8 to V9, Flyway rerun, explicit audit guard failures, and all CI jobs.
- **Waiting:** PR workflow evidence.
- **Next:** inspect backend-ci run for exact Head SHA `61133910eb547e4e046498f0b4f157874b4c77e2`; keep PR Draft and do not merge.


## 2026-12-01 — PR #39 generator lock correction

- Run #202 (46657301211) and Run #203 (46657501580) both failed at `generate-migrations.py --check` before PostgreSQL migration tests.
- Run #203's added lock diff identified the exact V9 generated migration SHA256 as `ffafc365d1f10ed2c5aca7d1c0bde9bb35b75c9251c3804f6071c89d6e80762d`; the lock had incorrectly contained a manually calculated value `b8f22f4e...`.
- Corrected only `backend/db-source.lock` V9 migration hash; source SHA and V1–V8 entries remain unchanged.
- Current PR Head SHA: `fc7913e78534bd27927f67b9417cf7e7d3b6af66`.
- Run #204: `46657722135`, pull_request event, exact current Head SHA; status in_progress at handoff [UNV]. api-lint passed; verify migrations was still initializing PostgreSQL. No CI success claim.

### R-01 handoff
- **Done:** corrected the lock to the generator-reported hash and kept PR #39 Draft.
- **Remaining:** Run #204 generator check, hash self-test, clean/upgrade, rerun, username check, audit guard tests, backend job.
- **Waiting:** Run #204 completion.
- **Next:** inspect Run #204 on exact Head SHA `fc7913e78534bd27927f67b9417cf7e7d3b6af66`; make only allowlisted fixes if a new failure appears.


## 2026-12-01 — Run #204 migration gate passed; backend pending

- Exact Head SHA: `fc7913e78534bd27927f67b9417cf7e7d3b6af66`.
- Run #204: https://github.com/mosalah00x-source/classic-store-New/actions/runs/46657722135
- `verify migrations` completed success:
  - pinned source/generator/lock check passed;
  - hash-tamper self-test passed;
  - clean V1..V9 PostgreSQL 16 migration passed;
  - Flyway rerun passed;
  - expected 9 migrations / 35 tables / 268 columns and ADMIN/EDITOR seed invariants passed;
  - nullable actor_user_id and actor_ip, NO ACTION FK, and three guard triggers verified;
  - V1..V8 upgrade to V9 passed;
  - configured username check passed;
  - UPDATE/DELETE/TRUNCATE rejection tests passed.
- `api-lint` passed.
- `backend` Maven verify remains in progress [UNV]. Overall Run #204 is not yet complete.


## 2026-12-01 — PR #39 Run #204 fully successful

- Run #204 ID `46657722135`: https://github.com/mosalah00x-source/classic-store-New/actions/runs/46657722135
- Exact Head SHA: `fc7913e78534bd27927f67b9417cf7e7d3b6af66`; base SHA: `e761928f34d3419b1b0ccf1dcc6267e00300dba8`.
- Overall conclusion: success.
- Jobs `api-lint`, `verify migrations`, and `backend`: all success.
- Generator check and hash tamper self-test passed for V1, V8, V9; immutable V1–V8 migration hashes verified.
- Clean V1..V9 PostgreSQL 16 migration passed; Flyway rerun passed with group=false.
- Database invariants passed: 9 migrations, 35 store tables, 268 columns; 10 permissions; ADMIN 10; EDITOR 6; no role mappings for other roles; EDITOR denied four restricted permissions; actor_user_id and actor_ip nullable; FK ON DELETE NO ACTION; 3 audit guard triggers; no secret-specific audit columns.
- Upgrade from V1..V8 to V9 passed; username check passed; UPDATE/DELETE/TRUNCATE rejection tests passed.
- Backend Maven verify: `BUILD SUCCESS`, 30.901 seconds.
- Compare BackendApp...PR branch shows exactly six changed files, all within the authorized allowlist.
- PR #39 remains Open / Draft / not merged. No Ready or Merge was performed.

### R-01 handoff
- **Done:** authorized V9 schema PR implementation opened as Draft; all three backend-ci jobs succeeded on exact Head SHA; docs reconciled.
- **Remaining:** PO review of PR #39 and decision whether to mark Ready; after any eventual merge, verify exact Merge-SHA push CI and generator check.
- **Waiting:** PO review; no assistant authorization to Ready or Merge.
- **Next:** PO reviews [PR #39](https://github.com/mosalah00x-source/classic-store-New/pull/39). Keep PR Draft until PO explicitly changes its state.


## 2026-12-01 — PR #39 pre-Ready source inspection (R-01)

- Inspected the actual V9 source, generated V9 migration, `db-source.lock`, generator, workflow, application.yml, and changed-file list on exact Head SHA `fc7913e78534bd27927f67b9417cf7e7d3b6af66`.
- V9 generated SQL exactly matches the pinned source transaction after removing BEGIN/COMMIT wrappers and appending the generator newline.
- Lock correction compare from `1c61197562939717bc542b797f071e5d70eb899b` to `fc7913e78534bd27927f67b9417cf7e7d3b6af66`: one commit, one file, one line added/one deleted — only V9 migration hash changed. V1–V8 lock entries equal BackendApp.
- PR has exactly six changed files: `.github/workflows/backend-ci.yml`, `backend/db-source.lock`, `backend/db/reference/Classic_Store_V9.sql`, `backend/scripts/generate-migrations.py`, `backend/src/main/resources/application.yml`, `backend/src/main/resources/db/migration/V9__permissions_and_audit_schema.sql`. These match the authorized list; no separate test file was added, guard tests are in backend-ci workflow.
- Audit guard CI test inserts one row, checks custom error text `audit_events is append-only` for UPDATE/DELETE/TRUNCATE, then verifies the row remains. The test does not assert SQLSTATE; the trigger raises SQLSTATE `55000`.
- Runtime datasource default and Flyway CI both use `postgres`; local/CI superuser means triggers do not provide tamper-proof protection against a privileged owner. Added explicit pre-deployment requirement for a separate least-privilege runtime DB user with no UPDATE/DELETE/TRUNCATE on audit_events, and a corresponding permission test.
- Run #204 remains successful on the exact Head SHA; PR #39 remains Open/Draft. No PR state or code change was made during this review.

### R-01 handoff
- **Done:** four requested source-level checks answered; least-privilege deployment prerequisite added to ADM-1 plan.
- **Remaining:** PO review and explicit Ready authorization. Before any deployment, implement and test a dedicated least-privilege application DB user.
- **Waiting:** PO decision. PR #39 remains Draft.
- **Next:** review findings below; no Ready or Merge action by assistant.


## 2026-12-01 — PO decision: PR #39 application.yml exception and Ready

- PO explicitly accepts `backend/src/main/resources/application.yml` (`spring.flyway.group: false`) as a declared exception to the written allowlist. Correct classification: **5 files match the written allowlist; application.yml is one exception accepted by PO**. Do not describe all six as matching the allowlist.
- PR #39 description updated to disclose this exception.
- PO authorized marking PR #39 Ready for review after that description update. PR was then converted from Draft to Ready; no merge authorization was given. PO will merge personally using Create a merge commit only.
- Merge remains conditional on checks for exact Head SHA `fc7913e78534bd27927f67b9417cf7e7d3b6af66`. After PO merge, verify backend-ci push on exact Merge SHA and `generate-migrations.py --check` before declaring branch deletion safe.
- Added two V10 open items to ADM-1-plan.md: explicitly map each new permission to ADMIN; drop `ck_role_permissions_admin_roles` before enabling operational-role mappings.
- BE-008 remains In progress. No merge or branch deletion performed.


## 2026-12-02 — PR #39 V9 merge close-out and ADM-2 handoff (R-01)

### Verified GitHub evidence [GH]

- PR #39: https://github.com/mosalah00x-source/classic-store-New/pull/39 — merged and closed.
- Merge SHA: `1d51a796445d3326be002ff16d65468cfe72ae83`.
- Merge commit has two parents: base `e761928f34d3419b1b0ccf1dcc6267e00300dba8`, PR Head `fc7913e78534bd27927f67b9417cf7e7d3b6af66`; merge method is Create a merge commit.
- `BackendApp` ref points to this exact Merge SHA.
- Push Run #205 / [46851640254](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46851640254) completed success on exact Merge SHA. Jobs `api-lint`, `verify migrations`, `backend`: all success.
- `verify migrations` job log confirms `generate-migrations.py --check`, `--check --self-test`, 9 migrations validated, clean V1–V9, Flyway rerun, V1–V8 upgrade then V9, and UPDATE/DELETE/TRUNCATE rejection tests.
- Branch refs were checked: V9 remains at Head SHA `fc7913e78534bd27927f67b9417cf7e7d3b6af66`; V8 remains at `9f0927025bc999ab7f8ea445da947174e45c72fd`. Both branch-retention gates are satisfied; branch deletion remains PO action. No branch was deleted by assistant.

### Reconciliation / status decisions

- DB-008 (V8 EDITOR enum migration): Merged, not Done.
- DB-009 (V9 audit_events schema and DB append-only guards): Merged, not Done.
- BE-008 remains In progress; V8/V9 schema work is merged, while ADM-2 application-level permission enforcement, admin endpoints, and application audit-event integration remain.
- Pre-deployment runtime DB identity separation remains open: dedicated least-privilege runtime user distinct from Flyway/schema owner; INSERT allowed, UPDATE/DELETE/TRUNCATE denied on `store.audit_events`; test with actual runtime identity.
- V10 follow-ups remain in ADM-1-plan.md §3.8.
- Visual QA pending: Mega Menu, homepage Dark mode, mobile 390×844.

### R-01 handoff

- **Done:** exact Merge-SHA push CI and generator checks verified; STATE, REGISTER and this log updated.
- **Remaining:** PO may delete V8/V9 branches; review ADM-2 plan only; Visual QA evidence remains pending.
- **Waiting:** PO decisions on ADM-2 boundaries and runtime identity details before deployment.
- **Next:** deliver ADM-2 review plan only. No branch, PR, code change, or implementation authorized.


## 2026-12-22 — ADM-2 plan and source reconciliation

### Scope

Documentation-only update on `docs/project-reference`:
- Created `docs/project-reference/ADM-2-plan.md`.
- Updated `STATE.md` with the planning checkpoint and explicit non-authorization.
- Updated only the BE-009, BE-013, BE-014 and BE-017 task-file pointers in `REGISTER.md`; all task statuses remain Planned/In progress as previously recorded.
- No application code, migration, dependency, OpenAPI file, branch or PR was created.

### Backend source facts [GH]

Inspected `BackendApp` at exact HEAD `1d51a796445d3326be002ff16d65468cfe72ae83`:
- `IdentityController.java` contains `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh` and `POST /api/v1/auth/logout`.
- `IdentityService.java` performs credential validation and active-user check during login.
- `TokenService.java` issues and parses access/refresh JWTs; `JwtAuthenticationFilter.java` validates access-token type and derives role authority from token claims.
- `SecurityConfig.java` configures stateless security and 401/403 handlers, but the inspected filter/config does not re-read current role/status from DB for every `/admin/**` request and has no complete permission enforcement.
- `backend/src/main/java/com/classicstore/admin/` contains only `package-info.java`; no Admin controller/service implementation was evidenced.
- Existing refresh endpoint reissues tokens after validating a refresh JWT; inspected code does not implement refresh rotation/reuse detection or token-family revocation. Logout currently returns 204 without revocation.
- V1 `store.users` table has no first-login password-change state. ADM-1-plan §7 and BE-017 require it; plan therefore identifies an additive V10 as the expected solution. V1–V9 remain unchanged.

### Bootstrap concurrency and audit design [PLAN]

- PostgreSQL transaction-scoped `pg_advisory_xact_lock` can serialize bootstrap attempts without a schema migration if the same fixed lock key is acquired inside the same transaction/connection as the ADMIN existence check, insert and audit insert.
- Login success/failure and access rejection use independent best-effort audit transactions. Login IP only; no IP or User-Agent for rejected access. Unknown login identifier is not persisted.
- Successful bootstrap audit is part of the bootstrap transaction and fail-closed.
- No implementation or runtime concurrency test was run; these are design requirements for the future authorized implementation.

### Scope reconciliation [PLAN]

- BE-017 is mapped to ADM2-01.
- BE-013 categories and BE-014 products are mapped to the categories-first/products-second sequence in ADM2-04.
- BE-009 remains a proposed umbrella parent; whether it is umbrella-only or narrowed to shared API foundations, and where image metadata APIs belong, remain PO decisions.
- No task status was changed. This documentation does not authorize ADM2-01.

### Evidence / commits

- Plan creation commit: `122d1f4068d8d97552ba10db6826c2370a35e5b2`.
- Subsequent STATE, REGISTER and this log updates are committed separately on `docs/project-reference`; their resulting commit SHAs are recorded by GitHub after each update.


## 2026-12-22 — ADM-2 plan refinement after PO review

- Updated only `docs/project-reference/ADM-2-plan.md` to address the PO review.
- Re-verified BackendApp source at `1d51a796445d3326be002ff16d65468cfe72ae83`.
- Exact current auth routes are `/api/v1/auth/login`, `/api/v1/auth/refresh`, `/api/v1/auth/logout`; no servlet context path is configured. Planned Admin route namespace and explicit matcher are `/api/v1/admin/**`.
- `IdentityController.refresh` calls `IdentityService.requireUser`, which reads the user and filters inactive accounts. Existing integration test `passwordChangeDoesNotInvalidateExistingRefreshToken` proves refresh token validity survives password change. Reset-token fingerprint uses the current password hash; password change/reset invalidates prior reset tokens, but does not invalidate access/refresh JWTs.
- V10 pipeline paths were verified: immutable source under `backend/db/reference/`; generator `backend/scripts/generate-migrations.py`; lock `backend/db-source.lock`; generated Flyway migration under `backend/src/main/resources/db/migration/`; workflow `.github/workflows/backend-ci.yml`. Plan now requires clean V1–V10 and V9→V10 upgrade verification without changing V1–V9.
- Test-only controller path proposed to exercise real security chain for 401/403 and active ADMIN/EDITOR before production Admin endpoints exist.
- Backend refresh rotation/reuse detection/logout/password-change/reset revocation is explicitly proposed in ADM2-03 / proposed BE-018; BFF/cookie/CSRF remains BE-012 / ADM-3.
- The user's decision table remains unapproved; the plan labels its entries as proposals and preserves them as PO decisions. No task status changed.
- No implementation was authorized; no application code, migration, CI workflow, branch or PR was changed.
- Plan refinement commit: `a38b63b091a5f1c353c4118bd2c827cce752106d`.


## 2026-12-22 — PO-approved ADM-2 security design refinement (documentation only)

### Approved decisions [USER]
- Correct Admin route everywhere to `/api/v1/admin/**`; configure `.requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "EDITOR")` before `.anyRequest().authenticated()`.
- V10 adds `must_change_password BOOLEAN NOT NULL DEFAULT false` and `token_version BIGINT NOT NULL DEFAULT 0`; V1–V9 remain immutable. Both access and refresh JWTs carry token_version; ADMIN/EDITOR tokens without it are rejected.
- Every Admin request and ADMIN/EDITOR refresh checks active account, current DB role, must_change_password=false and exact DB/JWT token_version match. Forced-change refresh returns 403 without issuing tokens.
- ADMIN/EDITOR forced/ordinary password change and reset update password hash, clear must_change_password and increment token_version in one transaction; old access and refresh JWTs are rejected. Customer behavior is unchanged.
- Rotation/reuse detection and logout revocation are a separate Backend task BE-018, not ADM2-03 audit integration. BE-018 was absent from the current REGISTER and is added as Planned.
- ADM2-01 remains unapproved. Acceptance tests are future implementation criteria, not tests run in this documentation-only change.

### Acceptance criteria for future ADM2-01
- Anonymous Admin request: 401; authenticated CUSTOMER on actual matcher: 403.
- Disabled ADMIN/EDITOR refresh: 401.
- Old ADMIN/EDITOR access and refresh JWTs rejected after password change and reset; missing token_version rejected; forced-change refresh denied without token issuance.

### Scope
- Updated only ADM-2-plan.md, STATE.md, REGISTER.md and this log on docs/project-reference. No code, migration, dependency, workflow, branch or PR was created.


## 2026-12-22 — ADM2-01 authorized implementation opened as Draft [USER][GH]

### PO authorization and decisions [USER]

- PO explicitly authorized ADM2-01 only, referencing ADM-2-plan.md at commit ae0fa2e85f0e20c878a7a9202e8bb9ce96fa2739.
- Approved decisions: (1) protected operator bootstrap, with password from stdin or protected environment and no public endpoint; (2) bootstrap audit actor is the new ADMIN, no IP; (3) login IP uses the direct connection address and ignores X-Forwarded-For until deployment topology is decided; (4) exact ADM2-01 plan allowlist is approved, and any unlisted file requires stop-and-ask.
- Required response policy: 401 for disabled account and old/missing-token_version token; 403 for role revocation and must_change_password; refresh for forced-change admin returns 403 and no tokens.
- Required PR: one Draft PR to BackendApp; no Ready, no Merge; no ADM2-02 or BE-018.

### Base and PR evidence [GH]

- Verified BackendApp ref exactly at 1d51a796445d3326be002ff16d65468cfe72ae83 immediately before branch creation.
- Created backend/adm-2-01-auth-bootstrap from that exact base SHA.
- Created [PR #40](https://github.com/mosalah00x-source/classic-store-New/pull/40), base BackendApp, state Open, Draft=true, merged=false.
- Head SHA: 417c88df15f37b76f3c388573ebac2b01b105d84; base SHA: 1d51a796445d3326be002ff16d65468cfe72ae83.
- Compare confirms 18 changed files, 34 commits ahead, zero behind. All 18 paths are within the approved ADM2-01 file allowlist:
  1. .github/workflows/backend-ci.yml
  2. backend/db-source.lock
  3. backend/db/reference/Classic_Store_V10.sql
  4. backend/scripts/generate-migrations.py
  5. backend/src/main/java/com/classicstore/admin/bootstrap/AdminBootstrapCommand.java
  6. backend/src/main/java/com/classicstore/admin/bootstrap/AdminBootstrapService.java
  7. backend/src/main/java/com/classicstore/audit/AuditEventWriter.java
  8. backend/src/main/java/com/classicstore/config/SecurityConfig.java
  9. backend/src/main/java/com/classicstore/identity/IdentityController.java
  10. backend/src/main/java/com/classicstore/identity/IdentityRepository.java
  11. backend/src/main/java/com/classicstore/identity/IdentityService.java
  12. backend/src/main/java/com/classicstore/identity/TokenService.java
  13. backend/src/main/java/com/classicstore/identity/UserRecord.java
  14. backend/src/main/java/com/classicstore/identity/security/JwtAuthenticationFilter.java
  15. backend/src/main/resources/db/migration/V10__admin_first_login_password_state.sql
  16. backend/src/test/java/com/classicstore/admin/AdminBootstrapIntegrationTest.java
  17. backend/src/test/java/com/classicstore/admin/AdminSecurityIntegrationTest.java
  18. backend/src/test/java/com/classicstore/admin/AdminSecurityProbeController.java
- V10 source pin: commit 02813dae9dd068447c8e397e1b1ddd172ae570a1; generated V10 migration hash is recorded in db-source.lock. Compare confirms no V1–V9 source or migration path changed.

### Initial CI evidence [GH]

- Run #51069522003: https://github.com/mosalah00x-source/classic-store-New/actions/runs/51069522003
- Run is associated with exact Head SHA 417c88df15f37b76f3c388573ebac2b01b105d84.
- api-lint: success.
- verify migrations: generator --check and --check --self-test passed; clean V1–V10 PostgreSQL 16 migration was in progress at last observation.
- Backend Maven job and final Run conclusion are not yet verified. No test is claimed passed beyond the two generator steps and api-lint.
- PR #40 remains Draft; no Ready or Merge action.

### Current task state and R-01 handoff

- BE-017 moved from Planned to In progress because its authorized ADM2-01 implementation PR is open.
- BE-008 remains In progress. BE-018 remains Planned and explicitly outside this PR.
- **Done:** authorization recorded; exact base verified; branch and Draft PR created; file allowlist compared; initial CI partly observed.
- **Remaining:** complete exact-Head CI verification; inspect backend tests and migration logs; correct any issues only within allowlist; verify transaction and security semantics. Later Ready/Merge requires separate PO decision.
- **Waiting:** Run #51069522003 completion.
- **Next:** inspect remaining CI jobs and logs; keep PR #40 Draft. No ADM2-02 or BE-018 work.


## 2026-12-22 — ADM2-01 exact-Head CI passed; PR remains Draft [GH]

### Exact current PR state

- PR #40: https://github.com/mosalah00x-source/classic-store-New/pull/40
- State: Open, Draft=true, merged=false. No Ready or Merge action.
- Base: BackendApp at 1d51a796445d3326be002ff16d65468cfe72ae83.
- Current Head SHA: dd7e59398019e89950bdd8c7de7a23c828f998a7.
- Current changed-file count: 18; compare confirms all paths remain within the approved ADM2-01 allowlist. No V1–V9 source or migration path changed.

### Exact-Head CI [GH]

- Run #51071668445: https://github.com/mosalah00x-source/classic-store-New/actions/runs/51071668445
- Event: pull_request; exact head SHA dd7e59398019e89950bdd8c7de7a23c828f998a7; overall conclusion success.
- Jobs: api-lint success; verify migrations success; backend success.
- Migration verification:
  - generator --check and --check --self-test passed;
  - all 10 migration hashes and pinned V1–V10 sources validated;
  - clean V1–V10 apply passed and Flyway rerun reported schema up to date;
  - V1–V9 upgrade to V10 passed; a pre-existing CUSTOMER row retained its data and received defaults must_change_password=false and token_version=0;
  - configured application/Flyway username check passed;
  - audit_events UPDATE/DELETE/TRUNCATE guard checks passed.
- Backend Maven verify: 51 tests, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS.
- New integration tests: AdminBootstrapIntegrationTest 1/1 passed; AdminSecurityIntegrationTest 12/12 passed. Existing IdentityIntegrationTest 16/16, CatalogIntegrationTest 16/16, API contract 4/4 and remaining backend tests also passed.
- Earlier run #51071201419 failed two test setup cases because the SQL function body delimiter in the new test trigger statements was malformed. The test SQL was corrected within the same allowlisted test files; exact-Head Run #51071668445 then passed. Do not treat the earlier failed run as the final result.

### Implementation evidence and boundaries

- V10 source pin remains 02813dae9dd068447c8e397e1b1ddd172ae570a1. V10 adds only must_change_password BOOLEAN NOT NULL DEFAULT false and token_version BIGINT NOT NULL DEFAULT 0.
- Current access-token filter rechecks active state and DB role/version for ADMIN/EDITOR tokens, including rejecting missing/stale token_version; admin routes additionally block must_change_password. ADMIN/EDITOR refresh checks current account/role/version and forced-change state before issuing tokens.
- Admin password change/reset update password hash, clear must_change_password and increment token_version via the same repository update statement. Customer token behavior and customer password-change refresh behavior remain covered by existing integration tests.
- Bootstrap uses a transaction-scoped PostgreSQL advisory lock; the bootstrap integration test proves concurrent attempts yield one ADMIN and one successful bootstrap audit event. It also injects an audit insert failure and verifies the ADMIN insert rolls back.
- Login success/failure and rejected admin access use best-effort independent audit transactions; tests inject audit insert failure and verify login/rejection HTTP behavior remains intact. Bootstrap audit remains fail-closed in the bootstrap transaction.
- Bootstrap command is protected by ADMIN_BOOTSTRAP_ENABLED, ADMIN_BOOTSTRAP_EMAIL and ADMIN_BOOTSTRAP_PASSWORD environment settings. It has no public endpoint and does not accept the password as a CLI argument. Bootstrap audit actor is the new ADMIN; no IP is recorded. Login IP is the direct remote address; forwarded headers are not trusted.
- ADM2-02 permission enforcement, ADM2-03 administrative-operation audit integration, BE-018 refresh rotation/reuse detection, and all later phases remain out of scope.

### R-01 handoff

- **Done:** ADM2-01 implementation PR opened; exact base and allowlist verified; V10 migration pipeline and security/bootstrap/audit integration tests passed on exact current Head SHA; all three CI jobs succeeded; docs reconciled.
- **Remaining:** PO source review and explicit decision whether to authorize Ready. No merge authorization is given.
- **Waiting:** PO review. PR #40 remains Draft.
- **Next:** PO reviews PR #40; keep it Draft unless PO explicitly authorizes Ready. Merge requires a separate PO action using Create a merge commit only.


## 2026-12-24 — ADM2-01 Run #218 failure and scoped repair [GH]

### Exact-Head failure evidence

- PR #40 was Open / Draft / not merged. Base `BackendApp` SHA remained `1d51a796445d3326be002ff16d65468cfe72ae83`; failed Head SHA: `81103010992de954a30099c16be31bfd63be251a`.
- Run #51583471571 (Run #218): https://github.com/mosalah00x-source/classic-store-New/actions/runs/51583471571 — conclusion `failure`.
- `api-lint`: success. `verify migrations`: success. `backend`: failure in Maven `verify`. Compile and testCompile succeeded; Maven reported 56 tests, 2 failures, 0 errors, 0 skipped.
- `AdminSecurityIntegrationTest.forcedPasswordChangeBlocksAdminOperationsAndRefresh` failed at line 117: expected 403, received 200. The failing request was `GET /actuator/health`; its `permitAll` matcher bypassed authorization despite the filter assigning `ADMIN_BLOCKED`.
- `AdminSecurityIntegrationTest.loginAuditStoresNoUnknownIdentifier` failed at line 225: expected at least one LOGIN_FAILURE audit row with non-null actor_ip, but the test request had no explicit MockMvc remote address.
- `encodedAdminPathCannotBypassForcedPasswordChange` did not appear in the failed-test list for Run #218. Its test source was not changed in the repair commits.

### Scoped repair and rerun

- Added a first-priority Spring Security request matcher denying requests marked `MUST_CHANGE_PASSWORD`, before public/permitAll matchers. This makes the exact password-change endpoint the only request excluded by the filter's existing exact method/path condition.
- Updated only the unknown-login test request to set direct remote address `192.0.2.45` and assert that exact address in the LOGIN_FAILURE audit row. No assertion was removed or weakened.
- Changed paths in this repair: `backend/src/main/java/com/classicstore/config/SecurityConfig.java` and `backend/src/test/java/com/classicstore/admin/AdminSecurityIntegrationTest.java`; both are in the original ADM2-01 allowlist.
- Repair commits: `7eb0aaaa35a896b59ff97e8053c88582fc5856e6`, then `49b121fc67457c5b592478ba078fcf0f39e971d9`. Latest Head at update time: `49b121fc67457c5b592478ba078fcf0f39e971d9`.
- Run #51586860128 (Run #219) was in progress on that Head when this entry was written. No success is claimed until its backend job and the complete workflow finish.
- PR #40 remains Draft. PR description has not yet been updated; update it only after successful exact-Head CI. No Ready, Merge, ADM2-02, ADM2-03 audit integration, or BE-018 work.

### R-01 handoff

- **Done:** inspected Run #218 logs before editing; identified both failing tests and root causes; applied two allowlisted repairs; recorded the failed run and pending rerun.
- **Remaining:** verify Run #219 exact-Head outcome and encoded-path test result; review full final diff and allowlist; update PR description after successful CI; present diff for PO review.
- **Waiting:** Run #219 completion.
- **Next:** inspect the exact-Head Run #219 jobs/logs. Keep PR #40 Draft and stop before Ready or Merge.


## 2026-12-24 — Run #219 audit assertion diagnosis [GH]

- Run #51586860128 on Head `49b121fc67457c5b592478ba078fcf0f39e971d9` failed backend Maven verify: 56 tests, 1 failure, 0 errors, 0 skipped. api-lint and verify migrations succeeded.
- Failed test: `AdminSecurityIntegrationTest.loginAuditStoresNoUnknownIdentifier:226`.
- Line 226 is the second LOGIN_SUCCESS assertion, checking that the successful-login audit row has `actor_ip::text='192.0.2.44'`. It is not the LOGIN_FAILURE assertion. The LOGIN_FAILURE query occurs later (line 235) and was not reached after the prior assertion failed. No conclusion about the existence or IP of the LOGIN_FAILURE row can be drawn from this run.
- Compare from original Head `dd7e59398019e89950bdd8c7de7a23c828f998a7` to failed Head `49b121fc67457c5b592478ba078fcf0f39e971d9` shows commit `49b121fc67457c5b592478ba078fcf0f39e971d9` introduced the exact-IP requirement and the `setRemoteAddr("192.0.2.44")` test postprocessor. The original passing assertion only required `actor_ip IS NOT NULL`. The audit writer and controller's loginFailure behavior were not changed by this commit.
- The workflow's PostgreSQL test container is no longer available after the job ended, and the logs do not include queried audit rows. Actual action/actor_user_id/actor_ip values cannot be recovered from this run. A diagnostic rerun must expose these rows before any production/test assertion change.
- The 12:41:27 `Audit write failed for access-denied request` warning occurs during `IdentityIntegrationTest.nonCustomerRoleCannotAccessCustomerAccountEndpoints`: a WAREHOUSE user gets the expected 403 on `GET /api/v1/me`. Current `AccessDeniedHandler` calls `rejectedAdminAccess` unconditionally, so it attempts to write an admin-rejection event for a non-admin/customer-scope denial.
- Commit `0dd793e95f09830ecee98864d574b4fc37b640d5` introduced that over-broad behavior by removing the prior admin-path condition from AccessDeniedHandler. The 12:41:45 warning is from `AdminSecurityIntegrationTest.loginAndRejectedAccessRemainAvailableWhenAuditInsertFails`, which intentionally installs a trigger that rejects audit inserts to test best-effort behavior.
- No code/test edits were made during this diagnosis. PR #40 remains Open / Draft / not merged.

### R-01 handoff

- **Done:** exact Run #219 failure and failing source line verified; corrected the interpretation (LOGIN_SUCCESS IP assertion, not LOGIN_FAILURE); traced non-admin 403 audit warning to `0dd793e`; recorded commit introducing the stricter IP assertion.
- **Remaining:** diagnostic query of actual audit rows for both login attempts; determine why successful login actor_ip does not match the explicit test address; fix AccessDeniedHandler so only administrative rejections are audited; rerun exact-Head CI.
- **Waiting:** PO/diagnostic evidence; no code change made while audit row values remain unknown.
- **Next:** run a diagnostic test that emits the relevant audit_events rows without relaxing assertions, then repair only after the observed values establish the cause. Keep PR #40 Draft.


## 2026-12-27 — ADM2-01 PO review accepted; PR #40 Ready [USER][GH]

- PO reviewed the complete PR #40 diff and authorized conversion to Ready only; no merge authorization was given.
- Immediately before action, live GitHub refs matched the required values: PR Head `c1943fa3b9fd0100bf0ea8b0937085ec11a7cee4`; BackendApp `1d51a796445d3326be002ff16d65468cfe72ae83`. PR was Open / Draft / not merged.
- Updated the PR description to replace stale initial-Head validation details with current implementation scope, review findings, exact-Head CI evidence and the four follow-up notes. Then marked PR #40 Ready. Final state: Open / Ready / not merged.
- Exact-Head Run #52102918549 completed success on `c1943fa3b9fd0100bf0ea8b0937085ec11a7cee4`; backend, api-lint and verify migrations all succeeded. This result was checked directly in GitHub during this session.
- PO review accepted the diff: 18 changed files within the ADM2-01 allowlist; V1–V9 unchanged; same `adminRequestMatcher` used for authorization and rejected-admin audit scoping; real encoded-path request test verifies 403 and audit row; warehouse customer-route denial does not produce admin-rejection audit; manual mock assertion/debug prints absent; IP assertions use `host(actor_ip)`.
- Four follow-up notes recorded, not blockers: (1) rate-limit unauthenticated rejected-admin audit volume in ADM2-05; (2) disable `ADMIN_BOOTSTRAP_ENABLED` after first bootstrap and manually exercise the operator command once; (3) revisit raw-path checks in JWT filter during security hardening; (4) replace deprecated `AntPathRequestMatcher` in a separately scoped task.
- No code was changed, no merge was performed, and no ADM2-02/ADM2-03/BE-018 work was started.
- **R-01:** Done — review outcome, current Head/base, description update, Ready transition and exact-Head CI recorded. Remaining — PR review and separate PO merge decision. Waiting — review/merge authorization. Next — await review; merge only with explicit authorization and Create a merge commit.


## 2026-12-27 — PR #40 merged; exact Merge-SHA CI passed [USER][GH]

### Pre-merge gates and merge method
- PO explicitly authorized merging PR #40 to `BackendApp` with Create a merge commit only; Squash and Rebase were prohibited.
- Immediately before merge, live GitHub values matched the requested preconditions:
  - PR Head: `c1943fa3b9fd0100bf0ea8b0937085ec11a7cee4`.
  - `BackendApp` base: `1d51a796445d3326be002ff16d65468cfe72ae83`.
  - Exact-Head Run #52102918549: success; `backend`, `api-lint`, and `verify migrations` all passed.
- GitHub merge action used method `merge`; result reported merged=true.
- Merge commit: `ea458eee46d27a721d2866a501e0d5a934363e5f`.
- PR #40: https://github.com/mosalah00x-source/classic-store-New/pull/40
- Live PR state after merge: closed / merged. `BackendApp` ref points to the Merge SHA. Implementation branch `backend/adm-2-01-auth-bootstrap` was retained.

### Merge-SHA CI
- Run #52111016778: https://github.com/mosalah00x-source/classic-store-New/actions/runs/52111016778
- Event: `push`; branch: `BackendApp`; exact SHA: `ea458eee46d27a721d2866a501e0d5a934363e5f`.
- Workflow conclusion: `success`.
- `backend`: success.
- `api-lint`: success.
- `verify migrations`: success. The migration job verified generated migrations and pinned hashes, tamper detection, clean PostgreSQL 16 migration, Flyway idempotence, schema invariants, V1–V9-to-V10 upgrade and defaults, configured DB usernames, and audit append-only guards.

### Status decisions and scope boundary
- ADM2-01 is complete/merged.
- BE-017 status is **Merged**, not Done: the implementation and V10 migration are merged and exact Merge-SHA CI passed, but the operator bootstrap command has not yet been manually exercised as an operational check. The operational procedure must turn off `ADMIN_BOOTSTRAP_ENABLED` after first successful bootstrap.
- The four review follow-ups remain tracked and are not merge blockers: rate-limit rejected unauthenticated admin audit volume (ADM2-05); manually exercise bootstrap command and disable flag; revisit raw-path JWT-filter checks; replace deprecated `AntPathRequestMatcher` in a separately scoped task.
- ADM2-02, ADM2-03, ADM2-04, ADM2-05 and BE-018 remain incomplete/not started as applicable. No subsequent phase was started and no implementation branch was deleted.

### R-01 handoff
- **Done:** verified all pre-merge gates; merged PR #40 using merge commit; confirmed exact Merge-SHA CI success across all three jobs; updated STATE and REGISTER.
- **Remaining:** manual operational bootstrap command exercise; scope review and separate PO authorization for ADM2-02. Wider ADM-2 work and BE-018 remain open.
- **Waiting:** new explicit PO authorization for any next implementation phase.
- **Next:** stop. Review ADM2-02 scope and request fresh PO authorization before implementation.


## 2026-12-27 — ADM2 category Phase 1 decisions and plan recorded [USER][GH]

### Scope and branch preconditions
- PO directed Phase 1 documentation only, updating exactly ADM-2-plan.md, STATE.md, tasks/REGISTER.md and this reconciliation log, then stop.
- Before the documentation commit, live ref comparison confirmed BackendApp was identical to ea458eee46d27a721d2866a501e0d5a934363e5f; docs/project-reference was identical to parent 57e4dc5a12115e82d69d19549845e8521eadb3a5.
- No backend code, migration, implementation branch or PR was created.

### PO-approved category decisions [USER]
- Reuse store.categories.is_active: false = archived; true = active/restored. No separate disabled state and no migration.
- New category is active. Create/update reject both is_active and isActive request fields with 400.
- Parent archive with active children returns 409. Child restore while its parent is archived returns 409.
- Archive does not delete product/category associations.
- Category read and create/update require CATEGORY_WRITE; archive/restore are ADMIN-only and must be enforced inside the service.
- Permission checks are DB-backed, service-level and deny by default. Successful mutation and audit insert share one transaction.
- ADM2-02 permission enforcement and the Categories slice of ADM2-04 are delivered together; products remain out of this slice.

### Source verification [GH]
- V2 defines store.categories with UUID id, nullable self-referencing parent_id (ON DELETE RESTRICT), name_ar, nullable name_en, globally unique slug, sort_order default 0, and is_active default true. Its only self-hierarchy CHECK rejects direct self-parenting; it does not enforce depth two or multi-row cycle prevention.
- V2 store.product_categories has product/category FKs with ON DELETE CASCADE. Category archive must be an UPDATE of is_active, not physical deletion.
- V9 seeds CATEGORY_WRITE to ADMIN and EDITOR. V9 has no separate category archive permission; ADMIN-only archive/restore is enforced as a service role rule without changing V9.
- CatalogController exposes public GET /api/v1/categories; CatalogRepository.findActiveCategories() filters is_active=true. Product category projections and categoryId filtering also join active categories. Product list/detail visibility is independently determined by product publication and active variants, so archiving a category hides category metadata/filter but does not by itself hide the product.
- docs/api/openapi.yaml currently contains only a partial POST /admin/categories design entry and no complete implemented Admin category API. Existing CatalogController is public read-only; no Admin category controller/service exists in the inspected source.
- DB-010 appears in REGISTER with scope “maximum category depth two, prevent cycles; archive constraints”; no separate DB-010 task specification file was found in canonical docs. The existing schema does not protect multi-row depth/cycle invariants. Phase 2 therefore requires a shared transaction-scoped PostgreSQL advisory lock before hierarchy/lifecycle validation and mutation, plus PostgreSQL concurrency tests.

### Phase 2 plan recorded; not authorized
- Documented Admin API routes, request/response fields, permission rules, 400/401/403/404/409 behavior, audit allowlist/transaction semantics, exact file allowlist and acceptance tests in ADM-2-plan.md.
- BE-013 remains Planned; BE-009 remains the umbrella pending hierarchy decision; BE-014 products remain later scope; BE-017 remains Merged, not Done, pending manual bootstrap operation test.
- Phase 2 must start from BackendApp exact SHA ea458eee46d27a721d2866a501e0d5a934363e5f; if it has moved, stop and request a new base. No migration V1-V10, no product work, no Ready/Merge.
- Authorization gate: wait for the PO's separate exact instruction ابدأ المرحلة 2.

### R-01 handoff
- Done: category decision and current source review documented; public visibility behavior, V2/V9 constraints, DB-010 limitation, concurrency approach, API contract, file allowlist and tests recorded.
- Remaining: Phase 2 implementation and verification; not authorized yet.
- Waiting: explicit PO instruction ابدأ المرحلة 2.
- Next: stop; do not create an implementation branch or touch backend code.


## 2026-12-27 — ADM2 Categories Phase 2 implementation and PR-head CI [USER][GH]

### PO authorization and four overrides [USER]
The PO explicitly authorized Phase 2 from plan commit 73b7a2129bcdef63f6fa1db574c0c79c138121b2 and approved these overrides to §8:
1. PATCH omission leaves fields unchanged; explicit null parentId makes root; explicit null nameEn clears; null nameAr, slug or sortOrder returns 400.
2. Archived categories may edit nameAr, nameEn, slug and sortOrder; a changed parentId returns 409.
3. Repeated archive of archived category and restore of active category return 409 without a category mutation audit event.
4. Service-level permission rejection returns 403 and attempts ADMIN_ACCESS_REJECTED in an independent REQUIRES_NEW transaction, best-effort; EDITOR denial is tested.

### Implementation [GH]
- Created branch backend/adm-2-02-categories-admin from exact BackendApp base ea458eee46d27a721d2866a501e0d5a934363e5f.
- PR #41: https://github.com/mosalah00x-source/classic-store-New/pull/41; state open, Draft, not merged.
- Final Head SHA: 2a44780b234c2e2f16dfb273bc9b7cc21da353c5.
- Implemented category controller, DTO parsing, repository, transactional service, DB-backed AdminPermissionService, CATEGORY mutation audit writer, storefront regression and PostgreSQL concurrency tests; completed OpenAPI category paths/schemas.
- Category mutation service methods share one transaction-scoped PostgreSQL advisory lock, including create/update/archive/restore. Audit mutations use the same transaction with allowlisted before/after data. Service-level role/permission denials call existing REQUIRES_NEW rejectedAdminAccess and are best-effort.
- Exactly ten changed files, all within the §8.6 allowlist. No SecurityConfig change was required because the ADM2-01 admin RequestMatcher already protects /api/v1/admin/**. No migration, dependency, workflow, product API or product behavior change.

### CI evidence [GH]
- First PR-head Run #52116415745 failed at testCompile: Java rejected an interpolated text block in the ADMIN_ACCESS_REJECTED path assertion (AdminCategoryIntegrationTest.java lines 144–146). Corrected the assertion to bind the two path values as SQL parameters.
- Final PR-head Run #52116687345 succeeded on exact final Head 2a44780b234c2e2f16dfb273bc9b7cc21da353c5.
- Jobs api-lint, verify migrations and backend all succeeded.
- Backend Maven verify: 75 tests, 0 failures, 0 errors, 0 skipped. AdminCategoryIntegrationTest: 15 tests; AdminCategoryConcurrencyIntegrationTest: 2 tests.
- verify migrations passed source/lock verification, generated migration checks, PostgreSQL 16 application of V1–V10, idempotence and invariants. No migration files were changed.

### Exact changed files
1. backend/src/main/java/com/classicstore/admin/category/AdminCategoryController.java (new)
2. backend/src/main/java/com/classicstore/admin/category/AdminCategoryDtos.java (new)
3. backend/src/main/java/com/classicstore/admin/category/AdminCategoryRepository.java (new)
4. backend/src/main/java/com/classicstore/admin/category/AdminCategoryService.java (new)
5. backend/src/main/java/com/classicstore/admin/security/AdminPermissionService.java (new)
6. backend/src/main/java/com/classicstore/audit/AuditEventWriter.java (modified)
7. backend/src/test/java/com/classicstore/admin/AdminCategoryConcurrencyIntegrationTest.java (new)
8. backend/src/test/java/com/classicstore/admin/AdminCategoryIntegrationTest.java (new)
9. backend/src/test/java/com/classicstore/catalog/CatalogIntegrationTest.java (modified)
10. docs/api/openapi.yaml (modified)

### R-01 handoff
- Done: implementation and exact Head CI completed; 75 tests pass; Draft PR #41 opened; four PO overrides and final evidence recorded.
- Remaining: PO review of full PR diff and decision whether to request changes or later authorize Ready/merge.
- Waiting: PO review. PR must remain Draft; no merge, products, BE-018 or out-of-allowlist changes.
- Next: stop after documentation update and provide PR link, exact Head SHA, CI run and full diff link.


## 2026-12-27 — final PR Head and CI rerun after expanded role coverage [GH]

- Added explicit denial coverage for CUSTOMER, WAREHOUSE, OPERATIONS and SUPPORT on category create/update paths, ADMIN list/detail access, and direct service invocation with a WAREHOUSE actor lacking CATEGORY_WRITE.
- Run #52117386256 failed only the direct-service rejection audit test: MockHttpServletRequest had requestURI but no servletPath, so the existing AntPathRequestMatcher did not match. Set the servletPath in the test fixture; production matcher behavior was not changed.
- Final branch Head is now 860ef559127f093fec4c72c702b69bbfe5cc609c. PR #41 remains Open Draft.
- Final exact-Head CI is [Run #52117713783](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52117713783), conclusion success. api-lint, verify migrations and backend all passed. Backend Maven verify: 75 tests, 0 failures, 0 errors, 0 skipped.
- BackendApp remains at ea458eee46d27a721d2866a501e0d5a934363e5f. The PR still changes exactly the ten approved files; no migration, product or out-of-allowlist changes.
- Previous PR Head 2a44780b234c2e2f16dfb273bc9b7cc21da353c5 and its Run #52116687345 are superseded for final delivery by this Head and Run.


## 2026-12-27 — PR #41 review follow-up authorized [USER]

### Review outcome and scope
- PO completed a read-only review of the PR #41 diff and found no production-code defect in the reviewed authorization, transaction-scoped lock ordering/retention, audit rollback, PATCH semantics, or archive-state input rejection.
- PO did not authorize Ready. The identified blocker was missing test coverage required by ADM-2-plan.md §8.7.
- Explicit authorization: add tests only in `AdminCategoryIntegrationTest.java` and `AdminCategoryConcurrencyIntegrationTest.java` for:
  1. 404 on missing category get/patch/archive/restore and missing parent.
  2. 400 for malformed ID and malformed JSON.
  3. 409 for self-parent.
  4. 409 when moving a root with children under another root.
  5. Deterministic lock proof by holding the same advisory key from an independent connection and proving create, patch, archive and restore wait for release.
  6. Exact seven-key before_data and after_data allowlists.
- If a new test exposes an actual production defect, report it and repair only within the approved allowlist. Do not weaken any test.
- PR #41 remains Open / Draft; no Ready or Merge authorization.

### Separate slug follow-up
- Current implementation accepts any non-empty slug, including whitespace and `/`. Recorded BE-019 as a separate planned task to define URL-safe category slug rules if slugs are used in storefront URLs. This is non-blocking and is not part of PR #41.

### R-01 handoff
- Done: PO authorization recorded; only the two approved test files changed so far; CI and final Head evidence pending.
- Remaining: verify all new tests on the exact final Head, inspect any failures without weakening assertions, record final CI evidence, and reconcile documentation.
- Waiting: exact-Head CI completion. Keep PR #41 Draft; do not merge or touch products/BE-018.


### Final test-follow-up execution and verification [GH]

- Added the PO-requested missing-resource/parent 404, invalid-ID/malformed-JSON 400, self-parent 409, root-with-children reparent 409, and exact seven-key audit snapshot tests in `AdminCategoryIntegrationTest.java`.
- Added a deterministic PostgreSQL lock test in `AdminCategoryConcurrencyIntegrationTest.java`: a separate DataSource connection holds session-level advisory lock key `7104202613`; the test observes a backend waiting on `pg_advisory_xact_lock` before releasing it, for each of create, patch, archive and restore. The production service continues to use the transaction-scoped lock.
- No production defect was exposed. No production file was changed; only the two PO-authorized test files changed in this follow-up.
- Intermediate CI diagnoses:
  - Runs #52125220361 and #52125384169 failed because the pre-existing child-create/parent-archive concurrency assertion allowed only `[201, 409]`. The valid reverse order `[409, 200]` was observed. The assertion now checks both valid serial orders and verifies final parent/child state; no invariant was weakened.
  - Run #52125615206 failed compilation because test status variables were declared inside a `try` block but read after it. Declarations were moved to the enclosing method scope.
- Final exact Head: `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`.
- Final exact-Head CI: [Run #52125884483](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52125884483), conclusion `success`; `api-lint`, `verify migrations`, and `backend` all passed.
- Backend Maven verify: 81 tests, 0 failures, 0 errors, 0 skipped. Category integration: 20 tests; PostgreSQL concurrency: 3 tests.
- PR #41 remains Open / Draft / not merged. BackendApp remains at base SHA `ea458eee46d27a721d2866a501e0d5a934363e5f`.

### R-01 handoff

- **Done:** all PO-requested test cases added; deterministic advisory-lock proof passed for all four mutation operations; audit snapshots verified to contain exactly seven keys; exact-Head CI passed; docs reconciled; BE-019 recorded separately.
- **Remaining:** PO review of the updated PR diff. The PR is not Ready and no merge is authorized.
- **Waiting:** PO review and any separate Ready/merge decision.
- **Next:** provide final Head, CI and diff to the PO; stop. No production changes, products, BE-018, Ready or Merge.


## 2026-12-28 — PR #41 marked Ready after PO authorization [USER][GH]

### Pre-transition verification
- PO explicitly authorized updating the PR description and converting PR #41 to Ready only; no merge authorization was given.
- Live PR state before action: Open / Draft / not merged.
- Exact PR Head matched: `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`.
- Exact base ref matched: `BackendApp` at `ea458eee46d27a721d2866a501e0d5a934363e5f`.
- Live `BackendApp` branch ref matched the same base SHA.
- Exact-Head check-runs: `backend`, `api-lint`, and `verify migrations` all completed with conclusion `success` on the exact Head SHA. Backend Maven verify: 81 tests, 0 failures, 0 errors, 0 skipped.

### Actions and resulting state
- Updated PR #41 description with the implementation scope, PO-approved semantics, non-blocking BE-019 boundary, exact Head/Base and exact-Head CI results. The description explicitly states that merge requires separate PO authorization and that only a merge commit is allowed if later authorized.
- Marked PR #41 Ready for review.
- Live result after transition: PR #41 Open / Ready / not merged; Head and Base remained unchanged. No merge action was called and no code/PR branch changes were made.
- PR: https://github.com/mosalah00x-source/classic-store-New/pull/41
- Exact-Head CI: https://github.com/mosalah00x-source/classic-store-New/actions/runs/52125884483

### Documentation and scope
- Updated only `docs/project-reference/STATE.md`, `docs/project-reference/tasks/REGISTER.md`, and this reconciliation log on `docs/project-reference`.
- BE-013 remains In progress while PR #41 awaits review/merge; BE-019 remains a separate non-blocking planned follow-up.
- No merge, product work, BE-018 work, migration, production-code edit, or change to `BackendApp` was performed.

### R-01 handoff
- **Done:** preconditions verified; PR description updated; PR #41 marked Ready; exact-Head CI recorded; documentation updated.
- **Remaining:** independent PR review and a separate explicit PO merge decision. If authorized, merge commit only.
- **Waiting:** PR review / PO merge authorization.
- **Next:** stop and await PO direction. Do not merge without separate authorization.


## 2026-12-28 — PR #41 merged; exact Merge-SHA CI passed [USER][GH]

### Merge verification
- PR #41: https://github.com/mosalah00x-source/classic-store-New/pull/41.
- Final PR Head: `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`.
- Merge commit: `531d7af81742a239482103f1a24593df06b01172`; the Merge commit is on `BackendApp`.
- Merge method: Merge commit (GitHub merge commit message identifies PR #41); no squash/rebase.

### Exact Merge-SHA CI
- Run #52271835654: https://github.com/mosalah00x-source/classic-store-New/actions/runs/52271835654.
- Event: push; branch: `BackendApp`; exact SHA: `531d7af81742a239482103f1a24593df06b01172`.
- Workflow completed `success`.
- Jobs: `backend` success; `api-lint` success; `verify migrations` success.
- The backend job's `Verify backend` step completed successfully. Migration verification and API lint also completed successfully.

### Status and scope
- PR #41 / BE-013 is merged. The merged implementation delivers the Admin Categories API, DB-backed service permissions, category hierarchy/lifecycle rules, audit behavior, OpenAPI contract, storefront regression coverage and deterministic concurrency tests.
- The PR changed exactly the ten approved files. No migration V1–V10 or product work was included.
- BE-019 remains a separate planned, non-blocking slug-contract follow-up. Products (BE-014) and BE-018 remain not started.
- BE-017 remains Merged, not Done, pending the manual bootstrap-command exercise and disabling the bootstrap flag after first use.

### Documentation reconciliation and R-01 handoff
- Updated only `docs/project-reference/STATE.md`, `docs/project-reference/tasks/REGISTER.md`, and this log on `docs/project-reference`.
- Done: verified exact Merge-SHA CI success across all three jobs; recorded PR #41 merge SHA and CI evidence; updated BE-013 status.
- Remaining: BE-017 manual operational bootstrap exercise and other separately tracked planned work.
- Waiting: no pending CI gate for PR #41.
- Next: stop. No product work, BE-018 work, branch deletion, or additional implementation was performed.
