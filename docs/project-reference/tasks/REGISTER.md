# Task register — Classic Store

**Repository:** mosalah00x-source/classic-store-New  
**Canonical documentation branch:** docs/project-reference  
**Last live reconciliation:** 2026-12-28

## Status and field rules

Only these statuses are permitted: Planned, In progress, In review, Merged, Done, Blocked, Deferred, Cancelled, Closed. Closed means the PO has explicitly closed a decision/review item without requesting implementation; it is not equivalent to Done. In review means an open PR. Merged means GitHub confirms merge but at least one Done gate is still open. Visual QA is Not required, Pending, Passed or Failed. Unknown evidence stays [UNV].

## Frontend (FE)

| ID | Legacy ID | Title / scope | Status | PR | Merge SHA | CI on Merge (Run) | Visual QA | PO approval | Dependencies | Task file | Last checked |
|---|---|---|---|---|---|---|---|---|---|---|---|
| FE-001 | F1-ui | Catalog and product-detail alignment / showcase | Merged | [#22](https://github.com/mosalah00x-source/classic-store-New/pull/22) | c21a089e69477bf033c0e149835ce1d6b474754a | [Run ID 44118235141](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44118235141) — success on exact Merge SHA | Pending | No explicit PO approval artifact found | — | [PR-22.md](./PR-22.md) | 2026-11-23 |
| FE-002 | Logo | Theme-aware CSS mask logo | Merged | [#23](https://github.com/mosalah00x-source/classic-store-New/pull/23) | c3734268fa3a76ff63bc20f504665198063560c7 | [Run ID 44099650247](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44099650247) — success on exact Merge SHA | Pending | No explicit PO approval artifact found | FE-001 | [PR-23.md](./PR-23.md) | 2026-11-23 |
| FE-003 | Product theme | Product detail theme toggle | Merged | [#24](https://github.com/mosalah00x-source/classic-store-New/pull/24) | e27f5977a12127bc52195c64700f62d82c87d815 | [Run ID 44289634885](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44289634885) — success on exact Merge SHA | Pending | No explicit PO approval artifact found | FE-001 | [PR-24.md](./PR-24.md) | 2026-11-23 |
| FE-004 | Price promotion | Conditional old price/discount/savings in detail fixtures | Merged | [#25](https://github.com/mosalah00x-source/classic-store-New/pull/25) | dd00ddd5fb6c21800f9928662893a27b4a290d63 | [Run ID 44317304438](https://github.com/mosalah00x-source/classic-store-New/actions/runs/44317304438) — success on exact Merge SHA | Pending | No explicit PO merge-approval artifact found | FE-001 | [PR-25.md](./PR-25.md) | 2026-11-23 |
| FE-005 | F-shell | Shared storefront shell | Merged | [#26](https://github.com/mosalah00x-source/classic-store-New/pull/26) | eea323cde726ef17666525bb047f4c2e093af1ac | [Run ID 45021255892](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45021255892) — success on exact Merge SHA | Pending | No explicit PO merge approval; limited visual concession is not merge approval | FE-001 | [PR-26.md](./PR-26.md) | 2026-11-23 |
| FE-006 | F3 | Bilingual Home storefront | Merged | [#27](https://github.com/mosalah00x-source/classic-store-New/pull/27) | 896fe55515a4640c0cd36f6ba4f204afc329ebba | [Run ID 45026797029](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45026797029) — success on exact Merge SHA | Pending — scoped concession only | [PO](https://github.com/mosalah00x-source/classic-store-New/pull/27#issuecomment-7079714545) | FE-005 | [PR-27.md](./PR-27.md) | 2026-11-23 |
| FE-007 | BN / F2 new | Persistent bottom navigation | Merged | [#28](https://github.com/mosalah00x-source/classic-store-New/pull/28) | 8cb49280d7d0cc989ea779b71994928d8e8707c1 | [Run ID 45035234113](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45035234113) — success on exact Merge SHA | Pending | No explicit PO approval artifact found | FE-005 | [PR-28.md](./PR-28.md) | 2026-11-23 |
| FE-008 | F4 | Catalog product card and local favorites | Merged | [#29](https://github.com/mosalah00x-source/classic-store-New/pull/29) | a5d722ec74170ab02b7e121a37619f51bf6c7782 | [Run ID 45038732812](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45038732812) — success on exact Merge SHA | Pending | No explicit PO approval artifact found | FE-001 | [PR-29.md](./PR-29.md) | 2026-11-23 |
| FE-009 | FIX-MM | Mega Menu and SVG favorite heart | Merged | [#30](https://github.com/mosalah00x-source/classic-store-New/pull/30) | 666dd2151172b56f57e10b4446c63a58f5d9d7a2 | [Run ID 45041317755](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45041317755) — success on exact Merge SHA | Pending | No explicit PO approval artifact found | FE-005, FE-008 | [PR-30.md](./PR-30.md) | 2026-11-23 |
| FE-010 | F7 | Remove duplicate logo CSS variables | Planned | — | — | — | Pending | — | — | Planned; no task file yet | 2026-11-23 |
| FE-011 | F8 | Safe JSON/API failure handling in catalog + product detail APIs: empty/malformed JSON, network failures and missing API_BASE_URL | Merged | [#35](https://github.com/mosalah00x-source/classic-store-New/pull/35) | `9eb13ba5d137725bd0684de718433e4ffd2f067f` | [Run #137](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46638643365) — success on exact Merge SHA; 5/5 frontend gates | Pending | [USER] Expanded scope approved; manual smoke test confirmed on exact Head SHA | — | No separate task file; review tracked in PR #35 | 2026-12-01 |
| FE-012 | F10 / V7 | Unify theme key/behavior across app | Planned | — | — | — | Pending | — | FE-005 | Planned; no task file yet | 2026-11-23 |
| FE-013 | F1c | Brand filter | Planned | — | — | — | Pending | — | Contract | Planned; no task file yet | 2026-11-23 |
| FE-014 | FE-MM2 | Second-level store category navigation | Deferred | — | — | — | Pending | — | ADM-2 | Planned; no task file yet | 2026-11-23 |
| FE-015 | F4 badges | Discount/compare-at/New badges | Deferred | — | — | — | Not required until scope reopens | [PO](../../decisions/F4-badges-deferred.md) | Approved backend contract | Planned; no task file yet | 2026-11-23 |
| FE-016 | F5 | Product detail quantity, notes, favorites and cart | Planned | — | — | — | Pending | — | BE-B1 | Planned; no task file yet | 2026-11-23 |
| FE-017 | C1–C4 | Cart, checkout, confirmation and tracking UI | Planned | — | — | — | Pending | — | BE-B1–B5 | Planned; no task file yet | 2026-11-23 |
| FE-018 | F9 | Customer account pages | Planned | — | — | — | Pending | — | T-07/API readiness | Planned; no task file yet | 2026-11-23 |
| FE-019 | Search | Storefront search | Planned | — | — | — | Pending | — | API contract | Planned; no task file yet | 2026-11-23 |
| FE-020 | Fonts | Local fonts instead of remote Google Fonts | Planned | — | — | — | Pending | — | Font assets/licensing | Planned; no task file yet | 2026-11-23 |
| FE-021 | Home categories | Keep 8 homepage category cards as an intentional deviation from the 5-card prototype; no code change | Closed | — | — | — | Not required | [USER] PO decision in 2026-12-01 session | Live comparison: prototype 5; app 8; showcase categories differ | Decision-only; no implementation | 2026-12-01 |

## Backend (BE)

| ID | Legacy ID | Title / scope | Status | PR | Merge SHA | CI on Merge | Visual QA | PO approval | Dependencies | Task file | Last checked |
|---|---|---|---|---|---|---|---|---|---|---|---|
| BE-001 | B1 | Cart API — guest/customer carts and items | Planned | — | — | — | Not required | — | DB V4 | Planned; no task file | 2026-11-23 |
| BE-002 | B2 | Shipping calculation and shipping rates | Planned | — | — | — | Not required | — | B1, DB V5 | Planned; no task file | 2026-11-23 |
| BE-003 | B3 | Checkout quote and order creation | Planned | — | — | — | Not required | — | B1, B2 | Planned; no task file | 2026-11-23 |
| BE-004 | B4 | Payments (COD first) | Planned | — | — | — | Not required | — | B3 | Planned; no task file | 2026-11-23 |
| BE-005 | B5 | Order tracking/lifecycle | Planned | — | — | — | Not required | — | B3, B4 | Planned; no task file | 2026-11-23 |
| BE-006 | B6 | Coupons | Planned | — | — | — | Not required | — | DB V2, B3 | Planned; no task file | 2026-11-23 |
| BE-007 | B7 | Returns, inventory and administration | Planned | — | — | — | Not required | — | DB V3–V7, ADM | Planned; no task file | 2026-11-23 |
| BE-008 | ADM-1 | Auth, ADMIN/EDITOR permissions and append-only audit — staged implementation | In progress | [#39](https://github.com/mosalah00x-source/classic-store-New/pull/39) merged | `1d51a796445d3326be002ff16d65468cfe72ae83` | [Run #205](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46851640254) — push on exact Merge SHA; success; all 3 jobs passed; generator checks and V1–V9 clean/upgrade plus audit guard tests verified | Not required | [USER] V9 schema-only scope approved; Create a merge commit used per PO decision | ADM-1 schema V8/V9; ADM-2 enforcement and application audit integration remain | [ADM-1-plan.md](../ADM-1-plan.md) | 2026-12-02 |
| BE-009 | ADM-2 | Admin API umbrella for categories/products/variants/images | Planned | — | — | — | Not required | — | ADM-1 | [ADM-2-plan.md](../ADM-2-plan.md) — category slice documented under combined ADM2-02/ADM2-04; umbrella/child hierarchy still open | 2026-12-27 |
| BE-010 | ADM-6 | Image upload/storage adapter and homepage content | Planned | — | — | — | Not required | — | ADM-1, ADM-2 | ADMIN-0 roadmap | 2026-11-23 |
| BE-011 | ADM-7 | Orders/users/settings administration | Planned | — | — | — | Not required | — | Cart/checkout, ADM | ADMIN-0 roadmap | 2026-11-23 |
| BE-015 | ADM-8 | Admin hardening and acceptance APIs/security | Planned | — | — | — | Not required | — | ADM-1–ADM-7 | ADMIN-0 roadmap | 2026-11-23 |
| BE-016 | Price contract | Define compareAtPrice, backend-derived discountPercent and isNew in OpenAPI/API and tests | Planned | — | — | — | Not required | — | ADM-5; PO decisions | Planned; no task file | 2026-11-23 |
| BE-017 | First Admin bootstrap | One-time protected first-admin creation, forced password change; public signup CUSTOMER-only | Merged | [#40](https://github.com/mosalah00x-source/classic-store-New/pull/40) Merged | `ea458eee46d27a721d2866a501e0d5a934363e5f` | [Run #52111016778](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52111016778) — exact Merge-SHA push success; backend, api-lint, verify migrations all passed | Not required | [USER] Explicit merge authorization; merged via Create a merge commit only | Manual operator-command exercise remains; disable bootstrap flag after first use. Follow-ups: audit-volume rate limit in ADM2-05; revisit raw-path handling and deprecated AntPathRequestMatcher | [ADM-2-plan.md](../ADM-2-plan.md) — ADM2-01 merged | 2026-12-27 |
| BE-019 | ADM-4 follow-up | Define and validate URL-safe category slug contract if category slugs are used in storefront URLs | Planned | — | — | — | Not required | [USER] Record as separate, non-blocking follow-up; no implementation authorized | BE-013; storefront category-route decision | Planned; no task file yet — follow-up noted in [ADM-2-plan.md](../ADM-2-plan.md) §8.10 | 2026-12-27 |
| BE-018 | Refresh token rotation and reuse detection | Backend-persisted refresh-token family, atomic rotation, reuse detection and logout revocation; separate from ADM2-03 audit integration | Planned | — | — | — | Not required | Separate implementation authorization required | ADM2-01 token_version foundation; align with BE-012 without delegating backend lifecycle | [ADM-2-plan.md](../ADM-2-plan.md) — separate Backend task | 2026-12-22 |
| BE-014 | ADM-5 | Product/variant/price management API | Planned | — | — | — | Not required | — | ADM-2 | [ADM-2-plan.md](../ADM-2-plan.md) — mapped to products slice in ADM2-04; proposal only | 2026-12-22 |
| BE-013 | ADM-4 | Category management API and lifecycle rules (first Admin API slice) | Merged | [#41](https://github.com/mosalah00x-source/classic-store-New/pull/41) — merged | `531d7af81742a239482103f1a24593df06b01172` | [Run #52271835654](https://github.com/mosalah00x-source/classic-store-New/actions/runs/52271835654) — push on exact Merge SHA; success; backend, api-lint, verify migrations all passed | Not required | [USER] Phase 2, test follow-up, Ready and Merge authorized; Merge commit only | ADM2-02 permission enforcement + ADM2-03 audit integration; ADM2-01 | [ADM-2-plan.md](../ADM-2-plan.md) §8.10 — implementation and merge evidence | 2026-12-28 |
| BE-012 | ADM-3 | Admin frontend shell and Next.js BFF session | Planned | — | — | — | Not required | — | ADM-1 | ADMIN-0 roadmap | 2026-11-23 |

### ADM-2 category slice — implementation status (2026-12-28)

- ADM2-02 permission enforcement is combined with the Categories-first slice of ADM2-04 for BE-013. Category read/create/update require DB-backed CATEGORY_WRITE; archive/restore are ADMIN-only inside the service.
- PO-approved lifecycle semantics reuse V2 store.categories.is_active; no migration. PATCH/null/idempotency/service-rejection decisions are recorded in ADM-2-plan.md §8.9.
- Category mutation audit is atomic with the mutation; service-level rejection audit is REQUIRES_NEW and best-effort.
- PR #41 is merged into BackendApp. Final PR Head: `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`; Merge SHA: `531d7af81742a239482103f1a24593df06b01172`.
- Exact Merge-SHA push CI Run #52271835654 completed success on the Merge SHA. `backend`, `api-lint`, and `verify migrations` all passed.
- The merged PR changed exactly the ten approved paths in ADM-2-plan.md §8.9; no migration or product scope changed.
- BE-013 status is Merged pending any remaining Done gates. BE-009 remains the umbrella with parent/child hierarchy open; BE-014 products remain future scope. BE-019 remains a separate, non-blocking planned slug-contract follow-up.
- BE-017 remains Merged, not Done, pending the manual bootstrap-command exercise and disabling the bootstrap flag after first use.

## Database (DB)

| ID | Legacy ID | Title / scope | Status | PR | Merge SHA | CI on Merge | Visual QA | PO approval | Dependencies | Task file | Last checked |
|---|---|---|---|---|---|---|---|---|---|---|---|
| DB-001 | V1 | Baseline schema, extensions, identity/users, addresses/settings | Merged | [#4](https://github.com/mosalah00x-source/classic-store-New/pull/4) | 2e7ce2ab281c62b9af3f66512d2a579eaf045b42 | [Run #12](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) success, 2/2 available jobs on exact Merge SHA | Not required | No explicit PO approval comment/review link found; PR description text is not counted as approval | — | [PR-04-migrations.md](./PR-04-migrations.md) | 2026-11-23 |
| DB-002 | V2 | Brands/categories/products/variants/images/coupons | Merged | [#4](https://github.com/mosalah00x-source/classic-store-New/pull/4) | 2e7ce2ab281c62b9af3f66512d2a579eaf045b42 | [Run #12](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) success, 2/2 available jobs on exact Merge SHA | Not required | No explicit PO approval comment/review link found; PR description text is not counted as approval | DB-001 | [PR-04-migrations.md](./PR-04-migrations.md) | 2026-11-23 |
| DB-003 | V3 | Warehouses/inventory/movements | Merged | [#4](https://github.com/mosalah00x-source/classic-store-New/pull/4) | 2e7ce2ab281c62b9af3f66512d2a579eaf045b42 | [Run #12](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) success, 2/2 available jobs on exact Merge SHA | Not required | No explicit PO approval comment/review link found; PR description text is not counted as approval | DB-002 | [PR-04-migrations.md](./PR-04-migrations.md) | 2026-11-23 |
| DB-004 | V4 | Carts/orders/order items/fulfillment/reservations | Merged | [#4](https://github.com/mosalah00x-source/classic-store-New/pull/4) | 2e7ce2ab281c62b9af3f66512d2a579eaf045b42 | [Run #12](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) success, 2/2 available jobs on exact Merge SHA | Not required | No explicit PO approval comment/review link found; PR description text is not counted as approval | DB-003 | [PR-04-migrations.md](./PR-04-migrations.md) | 2026-11-23 |
| DB-005 | V5 | Payments/refunds/shipping/returns/outbox | Merged | [#4](https://github.com/mosalah00x-source/classic-store-New/pull/4) | 2e7ce2ab281c62b9af3f66512d2a579eaf045b42 | [Run #12](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) success, 2/2 available jobs on exact Merge SHA | Not required | No explicit PO approval comment/review link found; PR description text is not counted as approval | DB-004 | [PR-04-migrations.md](./PR-04-migrations.md) | 2026-11-23 |
| DB-006 | V6 | Distance and warehouse allocation functions | Merged | [#4](https://github.com/mosalah00x-source/classic-store-New/pull/4) | 2e7ce2ab281c62b9af3f66512d2a579eaf045b42 | [Run #12](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) success, 2/2 available jobs on exact Merge SHA | Not required | No explicit PO approval comment/review link found; PR description text is not counted as approval | DB-005 | [PR-04-migrations.md](./PR-04-migrations.md) | 2026-11-23 |
| DB-007 | V7 | Reservation uniqueness and order-item integrity guards | Merged | [#4](https://github.com/mosalah00x-source/classic-store-New/pull/4) | 2e7ce2ab281c62b9af3f66512d2a579eaf045b42 | [Run #12](https://github.com/mosalah00x-source/classic-store-New/actions/runs/42821341163) success, 2/2 available jobs on exact Merge SHA | Not required | No explicit PO approval comment/review link found; PR description text is not counted as approval | DB-006 | [PR-04-migrations.md](./PR-04-migrations.md) | 2026-11-23 |
| DB-008 | ADM-1 | Add EDITOR role to store.user_role safely through Flyway | Merged | [#38](https://github.com/mosalah00x-source/classic-store-New/pull/38) | `e761928f34d3419b1b0ccf1dcc6267e00300dba8` | [Run #201](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46652940802) — push on exact Merge SHA; success; all 3 jobs passed; generator `--check`, clean V1–V8, upgrade V1–V7→V8 and Flyway reruns verified in logs | Not required | [USER] Explicit executive authorization recorded in ADM-1-plan.md §13; PR #38 merged with Create a merge commit per PO decision | ADM-1 V8 scope authorization | [PR #38](https://github.com/mosalah00x-source/classic-store-New/pull/38) — Head Run #200 and Merge Run #201 passed | 2026-12-01 |
| DB-009 | ADM-1 | Append-only audit_events table and DB-enforced UPDATE/DELETE/TRUNCATE guards | Merged | [#39](https://github.com/mosalah00x-source/classic-store-New/pull/39) | `1d51a796445d3326be002ff16d65468cfe72ae83` | [Run #205](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46851640254) — push on exact Merge SHA; success; all 3 jobs passed; generator `--check` + `--self-test`, clean V1–V9, upgrade V1–V8→V9 and append-only rejection tests verified in logs | Not required | [USER] V9 schema-only authorization and subsequent Ready/merge decisions recorded in ADM-1-plan.md §12 | DB-008 / V8 | [PR #39](https://github.com/mosalah00x-source/classic-store-New/pull/39) — Head Run #204 and Merge Run #205 passed | 2026-12-02 |
| DB-010 | ADM-2 / categories | Enforce max category depth of two and prevent cycles; archive constraints | Planned | — | — | — | Not required | — | ADM-2; ADMIN-0 decisions | Planned; no task file | 2026-11-23 |
| DB-011 | Category seed | Seed 15 parent + 9 child categories from reference HTML only | Planned | — | — | — | Not required | — | HTML source validation; DB-010 | Planned; no task file | 2026-11-23 |
| DB-012 | ADM-6 | Store image metadata with relative storage key/path; no absolute path or localhost URL | Planned | — | — | — | Not required | — | Storage adapter design | Planned; no task file | 2026-11-23 |

## Operations / CI / hosting (OPS)

| ID | Legacy ID | Title / scope | Status | PR | Merge SHA | CI on Merge | Visual QA | PO approval | Dependencies | Task file | Last checked |
|---|---|---|---|---|---|---|---|---|---|---|---|
| OPS-001 | CI-01 | Include docs paths in backend-ci path filters (temporary fix) | Merged | [#32](https://github.com/mosalah00x-source/classic-store-New/pull/32) | 4303bfe8941301cb1314a0805e7e0ae8c8a0c1bc | [Run #110](https://github.com/mosalah00x-source/classic-store-New/actions/runs/45154657899) success, 3/3 on exact Merge SHA | Not required | [USER] User confirmed merge; no separate GitHub approval link found | — | [PR-32.md](./PR-32.md) | 2026-11-23 |
| OPS-002 | CI architecture | Replace workflow-level filters safely while preserving required contexts | Deferred | — | — | — | Not required | — | OPS-001 | Planned; no file | 2026-11-23 |
| OPS-003 | Branch protection | Document/verify required check contexts | Planned | — | — | — | Not required | — | CI architecture | Planned; no file | 2026-11-23 |
| OPS-004 | Local stack | Repeatable local Backend + PostgreSQL startup/health/migration flow | Planned | — | — | — | Not required | — | — | Planned; no file | 2026-11-23 |
| OPS-005 | Cloud release | Hosting after local completion and acceptance | Deferred | — | — | — | Not required | — | Local acceptance + Q4 | Planned; no file | 2026-11-23 |
| OPS-006 | Backup/monitoring | Production backup, restore drill and monitoring | Deferred | — | — | — | Not required | — | OPS-005 | Planned; no file | 2026-11-23 |
| OPS-007 | ENV-01 | Add frontend/.env.example and verify .gitignore exception | Merged | [#34](https://github.com/mosalah00x-source/classic-store-New/pull/34) | `d6c3949d2f0313e2f91ca994ae0b1c666c7f3db1` | [Run #135](https://github.com/mosalah00x-source/classic-store-New/actions/runs/46632869665) — push on exact Merge SHA; success, frontend job and all five gates passed; Head Run #134 is separate | Not required | [USER] PO confirmed authorship and approval after GitHub merge; not evidence of pre-merge approval | `.env.example` added; local `.env.local` values remain machine-specific | [PR #34](https://github.com/mosalah00x-source/classic-store-New/pull/34) | 2026-12-01 |
| OPS-008 | Image storage | Local-first upload/storage adapter; cloud provider choice deferred | Planned | — | — | — | Not required | — | ADM-6 | [ADM-EPIC.md](./ADM-EPIC.md) | 2026-11-23 |

## Security (SEC)

| ID | Legacy ID | Title / scope | Status | PR | Merge SHA | CI on Merge | Visual QA | PO approval | Dependencies | Task file | Last checked |
|---|---|---|---|---|---|---|---|---|---|---|---|
| SEC-001 | Q4 | Independent security review — mandatory release gate | Planned | — | — | — | Not required | — | Before production | ADMIN-0/release roadmap | 2026-11-23 |
| SEC-002 | Admin negative tests | ADMIN/EDITOR forbidden-access tests | Planned | — | — | — | Not required | — | ADM-1 implementation | Planned; no file | 2026-11-23 |
| SEC-003 | npm audit | Review seven medium findings; no automatic npm audit fix | Planned | — | — | — | Not required | — | Dependency inventory | Planned; no file | 2026-11-23 |
| SEC-004 | Secrets | Secret inventory, rotation and environment separation | Planned | — | — | — | Not required | — | Local/deployment config | Planned; no file | 2026-11-23 |

## Quality assurance (QA)

| ID | Legacy ID | Title / scope | Status | PR | Merge SHA | CI on Merge | Visual QA | PO approval | Dependencies | Task file | Last checked |
|---|---|---|---|---|---|---|---|---|---|---|---|
| QA-001 | F3 shots | Home EN Dark, EN 390, AR 390 Dark | Planned | — | — | — | Pending | Scoped concession only; remaining states open | FE-006 | Planned; no file | 2026-11-23 |
| QA-002 | BN-verify | Bottom nav at 390px/current FrontendApp | Planned | — | — | — | Pending | [UNV] | FE-007 | Planned; no file | 2026-11-23 |
| QA-003 | F4 shots | Catalog card visual acceptance | Planned | — | — | — | Pending | [UNV] | FE-008 | Planned; no file | 2026-11-23 |
| QA-004 | FIX-MM shots | Mega Menu/favorite Light/Dark, AR/EN, desktop/mobile | Planned | — | — | — | Pending | [UNV] | FE-009 | Planned; no file | 2026-11-23 |
| QA-005 | ADM-8 E2E | Admin hardening, E2E, accessibility and acceptance | Planned | — | — | — | Not required | — | ADM-1–ADM-7 | ADMIN-0 roadmap | 2026-11-23 |
| QA-006 | Accessibility/performance | Storefront accessibility/performance acceptance | Planned | — | — | — | Pending | — | FE implementation | Planned; no file | 2026-11-23 |

## Documentation (DOC)

| ID | Legacy ID | Title / scope | Status | PR | Merge SHA | CI on Merge | Visual QA | PO approval | Dependencies | Task file | Last checked |
|---|---|---|---|---|---|---|---|---|---|---|---|
| DOC-001 | DOC-01 | Project reference and completion audit | In review | [#31](https://github.com/mosalah00x-source/classic-store-New/pull/31) | — | Not merged — Head CI is separate; read live PR checks | Not required | Pending PO review | — | [PR-31-DOC-01.md](./PR-31-DOC-01.md) | 2026-11-23 |
| DOC-002 | DOC-02 | Task register, template, per-task records and reconciliation | In review | [#31](https://github.com/mosalah00x-source/classic-store-New/pull/31) | — | Not merged — Head CI is separate; read live PR checks | Not required | Pending PO review | DOC-001 | [DOC-002-tasks-system.md](./DOC-002-tasks-system.md) | 2026-11-23 |
| DOC-003 | ADMIN-0 | Admin inventory, design and approved decisions | In review | [#31](https://github.com/mosalah00x-source/classic-store-New/pull/31) | — | Not merged — Head CI is separate; read live PR checks | Not required | Design decisions approved; PR #31 pending | — | [ADMIN-0.md](../ADMIN-0.md) | 2026-11-23 |
| DOC-004 | ADM-1-plan | Report-only ADM-1 plan | In review | [#31](https://github.com/mosalah00x-source/classic-store-New/pull/31) | — | Not merged — Head CI is separate; read live PR checks | Not required | Implementation not authorized | DOC-001 + written PO authorization | [ADM-1-plan.md](../ADM-1-plan.md) | 2026-11-23 |
| DOC-005 | DOC-03 | Post-merge close-out: update PR #31 self-record with final Merge SHA, Merge-SHA CI and PO approval evidence | Planned | Follow-up docs PR after #31 merges | — | — | Not required | Explicit PO approval required | DOC-001 merge | Created in DOC-03 follow-up PR | 2026-11-23 |

## Rules

- PR #22–#30 are merged to `FrontendApp`. Each now has a verified `frontend-ci` push run on its exact Merge SHA; Run IDs are recorded in the matching FE row and detailed PR record.
- PR #32 Merge-SHA push Run #110 / ID `45154657899` passed all three jobs on exact SHA `4303bfe8941301cb1314a0805e7e0ae8c8a0c1bc`.
- PR #31 remains Draft/open/unmerged. Its self-record intentionally contains no final Head SHA or Merge SHA; read live PR metadata and exact-Head CI at review time.
- DOC-03 is the planned small post-merge documentation PR to close out the self-referential PR #31 record.
- Never mark Done based on merge or Head CI alone. Update this register after every merge.


## Additional task-register controls

- **Visual QA vocabulary:** Not required / Pending / Passed / Failed. For FE-006 (F3), only the PO-conceded subset is covered; remaining screenshots stay Pending. FE-007 (BN), FE-008 (F4) and FE-009 (#30) remain Pending.
- **PR #31 validation:** current Head and matching CI must be read live from GitHub at the point of review; do not copy historical Head SHA or CI results into the self-record.
- **Task detail links:** all started PR task rows link to their canonical files. Planned tasks without a detailed file remain register-only until work starts. PR #4 migration, PR #22–#32, ADM Epic and DOC-01/DOC-02 records are linked from their rows and the task README.


### PR #41 review follow-up checkpoint

- PO authorized only the missing §8.7 tests in the two existing category test files. PR #41 remains Draft; no Ready/Merge authorization.
- Required coverage: missing-resource and missing-parent 404; invalid ID/malformed JSON 400; self-parent and moving a root with children 409; deterministic advisory-lock wait proof for all four mutation methods; exact seven-key audit snapshots.
- BE-019 records the separate, non-blocking category slug URL-contract follow-up. No slug validation/normalization is part of PR #41.


- Final PR #41 test follow-up Head: `788e732cc0c3a9e48e357fe1f741b41eaf6e306c`; exact-Head Run #52125884483 succeeded across api-lint, verify migrations and backend (81 tests, 0 failures).
- PR #41 remains Draft. No Ready or Merge action is authorized.
