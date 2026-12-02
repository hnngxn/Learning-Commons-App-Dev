# Saurav's final feature review — December 1, 2026

The latest team request was to finish the reversal/reset pages and add Javadoc.
For a shorter commit-by-commit walkthrough, start with the
[PR #71 review map](pr71-review-map.md).
These updates are on draft PR #71 (`saurav/integration-staff-points-review` →
`main`). No PR or issue was automatically merged, closed or reopened.

## Current PR structure

| PR | State at this review | Role |
| --- | --- | --- |
| #71 | Open draft → main | Combined review branch; current home for this implementation |
| #49 | Open draft → event_log | Reversal backend already included in #71 |
| #50 | Open draft → main | Semester reset backend already included in #71 |
| #51 | Open draft → main | Raise-threshold lookup already included in #71 |
| #52 | Open draft → event_log | Positive-input calculation already included in #71 |
| #53 | Open draft → event_log | Form/review/receipt flow already included in #71 |
| #38 | Closed | Old reset preview; do not use it as the live reset feature |
| #47 | Merged | Training materials; updated here to describe verified screens |
| #61 / #60 | Merged | Current staff API and real-data eligibility dashboard |
| #63 | Closed without merge | Earlier program PR; newer work continues in #72 |
| #72 | Open → main | Uyen's history/program branch; history page/service reused here with attribution |
| #73 | Closed without merge | Van's point-range UI; original authored commit cherry-picked here |

Issue #8 now has a live reversal page in #71. Issues #9/#45 were already closed
for the old reset preview, but the actual connected reset workflow is now
implemented here. The entry/review/confirmation work for #3/#4/#5/#16 remains
in the combined branch. #18's threshold lookup/dashboard indication is not an
email notification implementation.

## Implementation and review order

1. `744ff0a` — merge current main, preserving the staff sort fixes, dashboard and updated mockups.
2. `6203d55` — retain Van's original point-range UI commit (`764f3a5`) with authorship preserved.
3. `3b27268` — align the point services and tests with the shared singular `service` package.
4. `22acc0c` — live reversal/reset pages, saved receipts and history navigation.
5. `163fedd` — 14 rendered-page and persistence cases.
6. `ae716b1` — Javadoc contracts for the point workflows, DTOs, repositories and audit entities.
7. Final documentation commit — screenshots, training instructions and this guide.

History scaffolding is adapted from Uyen's #72 `EventLogPageController`,
`EventLogService` and `event-history.html`. This branch adds Reverse links,
reversed markers and persistent offset/reason rows. It does not claim to finish
all filtering/pagination requirements of issue #67 or approve #72's migrations.

## User routes and behavior

| Route | Behavior |
| --- | --- |
| `/history` | Original entries plus reversal audit rows; Reverse links only on unreversed entries |
| `/admin/reverse/{id}` | Preview original entry, required reason, offset and projected balance |
| `/admin/reverse/PE-{id}` | Wireframe-compatible record reference |
| POST `/admin/reverse/{id}` | Locked balance recalculation, one saved reversal, redirect to saved state |
| `/admin/reset` | Full roster, both positions, program/name/position filters and explicit statuses |
| POST `/admin/reset` | Requires final confirmation; excludes Not continuing selections |
| `/admin/reset/{id}` | Persisted before/after receipt; refresh never reapplies a reset |

All reset rows default to Returning. Filtering hides rows without disabling or
removing their inputs, so selections survive filtering and submit together.
Cancel/Escape closes the native confirmation dialog without a request. New hires
start at 65, returning staff at 70; Not continuing balances and prior logs remain.

The reversal page retains the original event, adds a separate `point_reversals`
audit row and changes the one shared staff balance. It does not silently replace
the existing audit schema with the wireframe's alternative `reverses_id` design.

## Validation performed

From `LearningCommonsProject`:

```sh
JAVA_HOME=$(/usr/libexec/java_home -v 17) bash mvnw -B verify
JAVA_HOME=$(/usr/libexec/java_home -v 17) bash mvnw -B javadoc:javadoc
```

- Full build passed: **117 tests**, no failures/errors, executable JAR produced.
- New `PointAdminPagesTest`: **14 cases** covering rendered routes, confirmation,
  exclusion, duplicate protection, stable receipts, rollback and error handling.
- Chrome browser checks used a separate local H2 demo with synthetic staff:
  hidden selections, all three filters, Clear, Cancel/Escape without POST,
  confirmed reset including hidden rows, excluded balances, reversal-once,
  active-event ranges, inactive-event exclusion and a 390px viewport all passed.
- Desktop screenshots were visually inspected. A mobile overflow caused by
  absolutely positioned screen-reader legends was fixed and the browser checks rerun.
- Javadoc generated successfully at `target/reports/apidocs/index.html`.
  Shared/team code still reports missing-comment warnings; these are not build errors.

The new UI was verified against isolated H2 on December 1. The earlier fresh
MySQL/Flyway V1–V16 check is recorded separately in the integration guide; it was
not rerun today. No new migration was added or historical migration edited today.

## Screenshots

All names and records below are synthetic.

![Semester reset roster](screenshots/semester-reset.png)

![Confirmation includes hidden selections](screenshots/reset-confirmation.png)

![Reversal preview](screenshots/point-reversal.png)

## What still needs team agreement

- Keep #71 draft until the migration lineage is accepted. #72 currently carries
  `V7__fix_event_log.sql` and `V12__fix_event_log.sql`, whereas #71 preserves main's
  V7 and uses V12 for balance widening. Do not merge these histories blindly.
- #72's program SQL uses `programName`; #71's mapped/schema column is
  `program_name`. Agree on the schema before integrating that migration.
- Agree on the final program catalog and whether #71 is the aggregate merge or
  its fixes will be moved back into individual PRs. Do not merge duplicate copies.
- Email notifications, bulk intake and deployed database upgrades remain separate
  work. No email delivery is claimed by these pages.
- Teammate acceptance and the final recorded demo still require human completion.

## Suggested 90–120 second demo segment

1. Briefly name the five backend features and the connected reversal/reset pages.
2. Show `PointReversalPageController` and `PointReversalService.reverse`: the page
   calls the transactional operation rather than calculating a balance in JavaScript.
3. In the browser, open history → Reverse, enter a reason, save and show the
   original plus offset; refresh to show that the balance is unchanged.
4. Open Semester reset. Mark Returning/New/Not continuing; filter to hide a
   selected row. Open the dialog, Cancel once, then confirm and show the receipt.
5. Show `PointAdminPagesTest`, the 117-test build result and generated Javadoc.

Use sample data and keep this segment short so the full team video stays under
10 minutes. The team still needs to record/assemble/upload the final video and
submit its link and slides as required by the assignment.
