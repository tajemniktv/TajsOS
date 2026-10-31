# Repository test audit

Reviewed **31 October 2026** on `dev`, source commit **`ee5e4a0bd99e0d0de7f37aa164ba53ae67d588e8`**.

## Implementation follow-through

The authorized cleanup is implemented. The original audit below remains a historical record;
its baseline counts and no-change statements describe the reviewed commit. Original source links
are pinned to that commit. The [method ledger](TEST-AUDIT-CASES.csv) now records a resolution and
current owner for **all 674 original declarations**.

The maintained suite now has **458 tests / 72 files**, down from **674 / 92**. Its test and helper
sources occupy **11,972 lines**, down from **15,996**. This is organization and signal improvement,
not a measured coverage percentage: labeled tables still exercise multiple independent inputs.
All **334 keep-as-is recommendations retain their original test methods**. Some consolidation
candidates remain independent methods where that preserves readable diagnostics.

| Finding | Implemented result |
| --- | --- |
| **TA01** | Replaced the two copied dashboard suites with six tests rendering the actual production component. Removed copied ViewModel filters/lifecycle/pin logic after mapping intent onto real calculator, search, command, Room and export contracts. Added command-level pin persistence and archive preservation coverage. |
| **TA02** | Removed the 22 identified template/compiler/explicit-value/duplicate cases. Consolidated Node and Insights default contracts; retained pin-derived getters and raw persisted sidebar-name compatibility. |
| **TA03** | Removed all three copied-algorithm benchmark tests. Production insights/categorization contracts remain, with bounded deterministic fixtures. No CI timing threshold or new benchmark framework was added. |
| **TA04** | Strengthened ordered ranking, exact clock/TZID conversion, distinct forwarding sentinels, checklist draft identity/tag/placement and dashboard item IDs/context. Added negative controls before the expected dashboard item. |
| **TA05** | Consolidated address parsing/classification, ten domain-query files into two owners, matching/filter cases, Briefing hours, route literals, profile names, capture parsing, mapping fallbacks, stale-task exclusions and successful note splitting. Retained distinct ownership/failure boundaries and readable independent cases. |
| **TA06** | Added optional explicit time/zone inputs using existing patterns; defaults retain the system clock. Fixed ICS windows and all protocol recommendation hours, local-date selection and search/reminder cutoffs. Clock formatting has exact DST cases. |
| **TA07** | Moved query predicate/order checks to real Room. File DataStore tests now seed, close, reopen and clear persisted geometry, retaining minimum-size and startup-mode contracts. |
| **TA08** | Reused the existing repository factory, removed repeated DAO scaffolding and owned ViewModels, clients and DataStore jobs. Scoped the experimental server's in-memory sync store to the installed application route, with a two-application isolation regression. Intentionally limited fakes remain limited. |
| **TA09** | Route coverage now reads the authoritative registry, including child/settings/detail routes; duplicate references to the same screen are deduplicated before checking route collisions. Existing interaction/whole-app tests remain; screenshots remain diagnostic rather than golden comparisons. |
| **TA10** | Removed the seven-test tracked `server/bin/test` shadow and ignored that generated test-output directory. No custom/IDE bin test source root was found. Historical result directories are excluded from current counts without clearing build caches. |

The stronger archive regression initially failed because `NodeCommands.archiveNodeInternal`
copied a stale Node directly to the repository: `archivedAt` remained null and newer body fields
could be overwritten. It now calls the existing typed repository lifecycle operation by ID.
The regression verifies the archive timestamp, preservation of a newer body and no recurring
successor on archive. This fixes a command boundary under the existing F05 lifecycle contract;
it does not introduce a new state model.

One original recommendation was narrowed: leave-home checklists currently start as blank editable
drafts. Their test now checks title, tag, kind and non-inbox placement. It does not invent required
prepopulated steps or change the feature's content.

**Validation:** all **458 JVM cases / 72 suites** passed with zero failures, errors or skips
(shared **390 / 56**, Compose **59 / 14**, server **9 / 2**). Android `lintDebug` and
`assembleDebug` passed. Lint reports **zero errors / 33 warnings**, primarily dependency-version
advisories plus existing data-extraction/resource-folder warnings; dependencies and policies were
not changed. The final warm validation command completed in **30s**, with task-level test reruns
and incremental production compilation/build outputs. A preceding run also executed the changed
Android compilation/lint work successfully. This is not a controlled before/after timing study.

Two bounded production mutations demonstrated that the new assertions detect their intended
failures: ascending relevance ranking failed seven tests, including the formerly set-only sort
case; selecting an empty first batch failed two actual renderer tests. Both source files were
restored byte-for-byte before the final passing run. This is focused fault-detection evidence,
not a broad mutation score.

The [validation receipt](TEST-CLEANUP-VALIDATION.json) matches source declarations to current XML
results, records the test-source digest and preserves mutation results. Local logs are
`.codex/temp/test-cleanup-{models,integration,mutants,final}.log`. Android/iOS device, physical-input,
accessibility, image-golden, live-provider and existing product/durability acceptance gates remain
outside this cleanup. No release, schema, distribution or CI policy changed.

## Original audit — pre-cleanup source snapshot

The suite is worth keeping, but it contains a substantial pocket of weak and duplicated work.
The biggest problem is false confidence from tests that reproduce an implementation inside the
test instead of executing its production owner. The best tests protect data loss, ownership,
asynchronous acknowledgement and real interactions. Removing those to reduce the test count
would make the suite worse.

This is an audit and cleanup proposal. No application, test source, dependency, Gradle task or CI
configuration was changed. Stable **TA01–TA10** identify test-maintenance findings; existing
architecture findings **F01–F38** retain their original identities and status.

## Scope and baseline

All **674 maintained test declarations in 92 test files** were inventoried and assigned a
recommendation. Review covered their intent, assertions, exercised boundary and supporting
fixtures; findings were cross-checked against relevant production code. The companion
[file inventory](TEST-AUDIT-INVENTORY.md) explains every file, including **19 helper files**.
The [method ledger](TEST-AUDIT-CASES.csv) lists all 674 tests with source locations, individual
dispositions, reasons and observed duration. This is a source/contract audit with a fresh
baseline run, not exhaustive mutation analysis or proof that every retained assertion is strong.

| Source set | Test files | Tests | What executes here |
| --- | ---: | ---: | --- |
| `shared/commonTest` | 63 | 480 | Shared rules, models, commands, calculators, fake-backed integration |
| `shared/jvmTest` | 9 | 65 | Room/file DataStore integration and one copied-algorithm benchmark |
| `composeApp/commonTest` | 14 | 111 | Mostly pure UI logic, routes, state and editor transformations |
| `composeApp/jvmTest` | 4 | 9 | Eight rendered Compose cases plus one native clipboard conversion case |
| `server/test` | 2 | 9 | Ktor endpoint/serialization/auth/cancellation contracts |
| **Total** | **92** | **674** | **All executed; zero failures, errors or skips** |

The exact source declarations match the executed test names one for one. Test sources occupy
14,756 physical lines; helpers add 1,240, for 15,996 including imports, comments and blanks.
There are also **seven dormant declarations** in the tracked `server/bin/test` shadow source,
outside the active task graph; they are assessed under TA10 rather than added to passing totals.

Fresh execution reused compilation/resource outputs and explicitly reran the three test tasks:

```powershell
.\gradlew.bat :shared:jvmTest --rerun :composeApp:jvmTest --rerun :server:test --rerun --console=plain
```

Result: **BUILD SUCCESSFUL in 37s**. Shared: **545 tests / 72 suites**; Compose: **120 / 18**;
server: **9 / 2**. The earlier ordinary invocation was up-to-date and is not the fresh-run proof.
The compact [baseline receipt](TEST-AUDIT-BASELINE.json) records task scope and slow suites.
Full local logs are `.codex/temp/test-audit-baseline-fresh.log`; current XML roots are
`shared/build/test-results/jvmTest`, `composeApp/build/test-results/jvmTest` and
`server/build/test-results/test`.

No Android/iOS execution, external-provider validation, release packaging, coverage measurement
or mutation score is claimed. The rendered JVM cases did execute; screenshots they write are
diagnostic artifacts, not automatic image comparisons. One run establishes a current baseline,
not a flake rate or a stable performance measurement.

## Disposition

| Recommendation | Existing tests | Meaning |
| --- | ---: | --- |
| **Keep** | **334** | Useful current boundary/behavior; no identified reason to remove or regroup |
| **Consolidate** | **246** | Retain distinct cases, combine overlapping setup/organization/assertions where worthwhile |
| **Replace or strengthen** | **69** | Current claim exceeds what is exercised or asserted; keep until stronger coverage exists |
| **Remove** | **22** | Template/compiler behavior, explicit-value echoes or verified repeats of stronger cases |
| **Retire copied benchmarks from checks** | **3** | Test-local experiments do not guard production performance |

These are exclusive primary dispositions. In particular, **246 consolidation candidates are not
246 redundant tests**. Many protect legitimate boundary inputs. There is no target test count,
no reason to collapse readable independent cases merely to lower a number, and no proposal to
merge everything into large tests. The ledger identifies exactly which methods each count refers to.

## Findings

### TA01 — P1: Supposed regression tests do not call the production behavior

**Source verified.** All **11** tests in `DashboardSuggestionsBlockTest` exercise a private
`firstNonEmptyBatch` helper or local FakeNode/property expressions. **11 of 12** in
`DashboardSuggestionsTest` similarly exercise collection expressions written inside the test;
the remaining test checks a constructor default. Neither suite invokes the production selection
in [`DashboardCoreBlockRenderers.kt`](https://github.com/tajemniktv/TajsOS/blob/ee5e4a0bd99e0d0de7f37aa164ba53ae67d588e8/composeApp/src/commonMain/kotlin/com/tajemniktv/tajos/ui/screens/dashboard/DashboardCoreBlockRenderers.kt#L590).
Restoring `.first()` in that renderer would not change these test computations.

**19 of 23** tests in
[`MainViewModelLogicTest`](https://github.com/tajemniktv/TajsOS/blob/ee5e4a0bd99e0d0de7f37aa164ba53ae67d588e8/shared/src/commonTest/kotlin/com/tajemniktv/tajos/ui/MainViewModelLogicTest.kt#L66)
check copied filters, hand-built `copy(...)` lifecycle transitions or a local pin flip. They do
not instantiate the ViewModel or invoke its commands/calculators. The four export tests need
separate treatment: three genuinely invoke serialization and can be consolidated; the fourth
explicitly sets a version and reads it back.

Some names/comments contradict current behavior: the local blank-search test expects an empty
list while actual ViewModel integration expects active rows for an empty query; a local recurring
completion test claims no new node while the real integration/Room tests intentionally create a
successor. They can all pass because they exercise different, disconnected code.

**Recommendation:** replace the **22 dashboard** local-expression cases with a few real-renderer
cases (empty map, all-empty values, first-empty then valid, valid area and missing-area fallback).
If selection deserves a small production helper, have the renderer call it and test that same
helper; do not extract it solely to preserve copied code. Map the **19 ViewModel** cases to
existing `MainStateAssemblersTest`, `FilterHelperTest`, `NodeCommandsTest`, actual ViewModel
integration and `RepositorySafetyTest`; transfer any unique inputs before removal.

**Value / risk / size:** high confidence gain; small-to-medium test refactor. Blind deletion risks
losing intended cases that were never properly connected. All 41 methods are `REPLACE`, not
preauthorized deletions. No production mutation experiment was performed; the independence is
visible in the call paths.

### TA02 — P3: Template and generated-data-class tests add little protection

**Source verified.** The method ledger identifies **22 removal candidates**:

| Current tests | Count | Why removal is justified |
| --- | ---: | --- |
| `ComposeAppCommonTest.example`, `SharedCommonTest.example` | 2 | Only `assertEquals(3, 1 + 2)` |
| `NodeEntityTest` copy/explicit-assignment/property checks | 8 | Test-generated values or Kotlin accessors, not archiving/completion/recurrence code; retain real lifecycle tests |
| `InsightsDataTest` custom assignment, equality, copy, duplicate sentinel and explicit-hour storage | 6 | Compiler behavior or duplicates; actual no-data/midnight behavior is tested in `InsightsDataCalculationTest` |
| `PackRegistryTest` ownership/dependency repeats | 4 | Exact behavior already covered by `packRegistry_reportsOwnedPacks` and `isDependencySatisfied_returnsCorrectStatus` |
| `MainViewModelLogicTest.exportData_versionIsTwo` | 1 | Explicit `version = 2`, then asserts `2` |
| `DashboardSuggestionsTest.dashboardUIState_defaultBatchableTasks_isEmpty` | 1 | Default empty map; preserve the important empty rendering behavior in TA01 replacement |

Separately, **ten Node defaults** and **nine Insights defaults** can become two concise contract
tests. Defaults such as no-data `-1`, active status and inbox state are product choices, so retain
those contracts. Keep the two real `NodeWithPin.isPinnedToToday` getter cases. Handwritten
entity/model mappings also deserve tests: swapped, dropped and incorrectly parsed fields are
application defects, unlike generated data-class `copy`/equality.

`SidebarMode` names are persisted as strings. Its enum-size assertion is weak, but wholesale
removal would discard a compatibility intention. Move literal stored-name decoding into the
preferences contract; do not replace literals with values derived from the enum under test.

**Value / risk / size:** small cleanup, primarily reading/maintenance benefit. No meaningful
wall-time saving is predicted for tiny tests. Preserve defaults and storage compatibility.

### TA03 — P2: Three copied-algorithm benchmarks consume checks without guarding production

**Source verified; cost observed in this run.**

| Test | Recorded duration | Problem |
| --- | ---: | --- |
| `composeApp/PerformanceTest.benchmarkNodesFind` | 6.720 s | Invented Node types, 100,000 rows, repeated scans; only asserts both elapsed durations are nonnegative |
| `MainViewModelPerformanceTest.benchmarkNodesFiltering` | 0.289 s | Copies two filtering/flow implementations; only checks nonnegative elapsed milliseconds, not parity |
| `MainViewModelBenchmarkTest.benchmarkAlgorithms` | 1.519 s | Compares two local algorithms, not production; random input and mixed nanoTime/currentTimeMillis measurement |

Combined **8.528 s** is about **21.5% of the summed suite durations** in this run. This is not a
claim that removal reduces the 37-second Gradle wall time by the same amount: tasks overlap,
startup costs move, and timings vary.

The last benchmark's 100 random tasks per project also make the interesting neglected-project
result very unlikely: each task independently has roughly a 1/6 chance of a recent completion,
so absence of recent completions across a project is about `(5/6)^100`. This is an inference
from fixture generation, not a recorded result of this run; the test does not report its result
sets. It reinforces the need for deliberately populated positive and negative cases.

**Recommendation:** retire these three from ordinary correctness checks. Retain a bounded
production-call correctness test where needed. If performance experiments remain useful, run
them explicitly with deterministic fixtures, consumed outputs, warmup and the real production
entry point. Do not replace these with fragile absolute timing assertions in CI.

**Value / risk / size:** the clearest avoidable runtime cost, small cleanup. The optimized
implementation would lose its only useful guard if parity were merely deleted without checking
the corresponding production calculator contracts first.

### TA04 — P1/P2: Several assertions cannot detect the failure named by the test

**Source verified; proposed corrections, not observed production failures.**

| Example | What can pass incorrectly | Stronger check |
| --- | --- | --- |
| [`FilterHelperTest.testRelevanceSortOrder`](https://github.com/tajemniktv/TajsOS/blob/ee5e4a0bd99e0d0de7f37aa164ba53ae67d588e8/shared/src/commonTest/kotlin/com/tajemniktv/tajos/ui/FilterHelperTest.kt#L118) | Reversed/unsorted results: IDs are converted to a set | Assert ordered IDs; stronger ordered-ranking tests already exist in this family |
| Four `BriefingScreenTest.formatClockTime_*` cases | A constant `00:00` meets all length/regex/range assertions | Exact expected strings for different instants in controlled timezones, including midnight |
| Two `IcsCalendarProviderTest` TZID fallback cases | Any parsed timestamp; non-null startAt does not establish timezone conversion | Compare exact expected instants for malformed, absent and valid TZID |
| Two non-pin `RepositoryDelegationTest` methods | Wrong empty-returning stub method or hardcoded empty result | Distinct nonempty sentinels and argument capture, or real query coverage |
| `RelationshipCommandsTest.testCreateLeaveHomeChecklist` | A blank protocol/logistics row | Check required checklist steps, title and relevant context |
| Three dashboard assembler list-producing scenarios | Wrong item/context with the same list sizes | Exact IDs and expected context key alongside sizes |

A count assertion is appropriate when the contract is a count. It is weak when the contract is
which items were selected. Likewise, `assertNotNull` on a parsed object can be useful; it cannot
substitute for asserting the timezone or persisted payload named by the test.

**Value / risk / size:** high signal gain with small targeted edits. Prefer strengthening existing
tests over adding nearly identical files. Use independent expected values, not another copy of
the algorithm being tested.

### TA05 — P2/P3: Overlapping cases and historical file splits obscure ownership

**Source verified.** The largest consolidation opportunities are:

| Current organization | Tests | Useful consolidation |
| --- | ---: | --- |
| Five address parser files | 25 | Parsing/normalization and address-classification cases; retain all distinct invalid classes and CIDR boundaries |
| Ten `DomainLensQueries*Test` files | 43 | Signal/eligibility/order cases plus maintenance buckets; keep separate `DomainMembershipTest` authority coverage |
| Three `FilterHelper*Test` files | 44 | Matching, ordering and filter cases with shared fixtures; preserve IDs, null controls and horizon inputs |
| `BriefingScreenTest` | 25 | Period table, elapsed-hour cases and exact clock formatting; nine single-hour tests repeat range tests |
| `ScreenTest` | 35 | Route contract table plus separate resolution/group/reachability behaviors |
| `UserProfileTest` display-name portion | 16 | Format/fallback/trim table; keep five handwritten mapping/identity tests separate |
| Capture parsing in two model files | 6 | One capture-parser family retaining blank, trim, multiline and leading-empty cases |
| `RepositoryDelegationTest` | 13 | Per-operation argument/result/empty/update contract, preserving distinctive sentinels |
| Four successful `splitNote` integration scenarios | 4 | One rich split result with count, title/body, original archive and inherited project/area; retain the two no-op cases |

Concrete repeated inputs include IPv6 `1::2::3`, `:::`, `1:::2`, leading/trailing single colons,
`12345::1` and multiple oversized-segment examples across address files. Health task-only,
active-only and null-deadline-last cases recur across `ActionItems`, `HealthActionItems` and
`Edge`. Blank/hashtag matching and empty query tests recur across all three filter files.
Preserve security-relevant boundary inputs; do not equate many malformed-input cases with waste.

Within `PackRegistryTest`, four methods can be removed outright as described in TA02.
Within preferences tests, initial sidebar/window defaults repeat inside successful update tests.
Two server malformed-payload tests can be distinct rows of one rejection table;
`testSyncEndpoint_GenericException` sends malformed JSON and does not inject a generic exception.
Decision conversion/outcome details repeat between command and repository suites: retain field
semantics at the repository owner and guards/target IDs at the command boundary.

**Recommendation:** organize by production responsibility rather than `Edge`, `Extra`, `AuditFix`
or the PR that introduced a case. Use labeled data cases only where they improve readability and
failure diagnosis. Keep independent test methods when isolation or case-level reporting is more
valuable. No new test framework or generic fixture DSL is needed.

**Value / risk / size:** medium reviewability benefit, several small batches. Most candidates
are fast, so reducing method count alone is unlikely to improve developer latency materially.

### TA06 — P2: Time-dependent tests are incomplete or can age out

**Source verified; the fresh run passed.** Two CalendarManager ICS fixtures generate monthly
events only from **2020 through 2030** while production selects a host-clock-relative
`now - 30 days` to `now + 90 days` window. These fixtures eventually cease to overlap the
window. They assert only nonempty/unique results despite generating 132/264 events.

`MainProtocolHelpersTest.testRecommendProtocolLabel` samples production time and then samples
time again to duplicate the current-hour branch in its expected value. A transition between
samples can fail it, and each run covers only the current hour. The two playbook suggestion
tests also depend on the current date; `(now - 1.days)` is an elapsed duration, not a guaranteed
previous local calendar date across every DST boundary.

Reminder categorization uses a current-clock +/-10-second fixture; last-contact command coverage
only proves a timestamp is non-null. Filtering horizon fixtures also use host time and should
move to explicit boundary instants when consolidated. Passing today does not prove cutoff,
midnight, timezone or DST behavior.

**Recommendation:** extend existing time-input patterns already used by
`InsightsDataCalculationTest`, `TimeArchitectureSnapshotTest` and forgotten-wisdom eligibility.
Use fixed `now`/zone/date inputs at the actual production owner, then table exact cutoffs and
both sides. Keep one wiring test for the real clock where useful. Do not rewrite recurrence
semantics here: fixed-duration 1/7/30-day behavior is the current characterized implementation;
calendar/imported recurrence remains under existing F06/D06/D10 decisions.

**Value / risk / size:** small-to-medium; a few narrow production time seams may be needed.
Do not introduce a global clock framework or change date semantics during test cleanup.

### TA07 — P2: Fake-backed tests are sometimes presented as storage proof

**Source verified.** `AppRepositoryTest.testGetTodayNodes_filtersActiveNodes` and
`testGetNodesByType_filtersOutArchived` get their filtering from `FakeNodeDao`; changing the
actual SQL predicate would not change those predicates. The fake also omits production
`createdAt DESC`/pin-position ordering. Keep fake-backed tests for orchestration, but move SQL
filter/order assertions to real Room with archived, done, wrong-scope and out-of-order controls.

The JVM window-placement suite uses actual file DataStore, which is a useful separate boundary
from common fake preferences. However, it reads back from the same instance and never closes
and reopens that file. Its `clearsGeometryWhenUnset` starts with unset geometry, so it does not
prove clearing previously stored coordinates. Retain its minimum-size check and replace the
durability/clearing claim with seed, write, close, reopen and clear verification.

Other fake limits are deliberate but matter when extending tests: `Fakes.kt` creates snapshot
flows for Review/NodeSnapshot reads, and its calendar DAOs are empty/no-op stubs. They cannot
prove live invalidation. Conversely, `FakeNodePinObservationTest` is worth keeping: it protects
the fake's own required observation contract rather than pretending to prove production Room.

**Recommendation:** maintain a clear split: pure/unit/command tests use fakes; SQL filtering,
ordering, transaction rollback and continuous subscription tests use actual Room. Existing Room
tests already provide this pattern; there is no need for a second persistence harness.

**Value / risk / size:** medium confidence benefit, small focused replacements. Do not remove
SQL-intent tests until equivalent real-database checks exist.

### TA08 — P3: Repeated scaffolding and unowned resources cost more than small assertions

**Source verified.** `MainViewModelTest` is 309 lines for one useful test, including duplicated
DAO setup. `RepositoryDelegationTest` is 399 lines for 13 tests with extensive private stubs.
The existing `TestAppRepositoryFactory`, shared fake DAOs and node/domain fixtures already
provide reusable boundaries. Keep their useful tests and reduce bespoke wiring when touched.

Calendar provider helpers create HTTP clients without exposing cleanup; older ViewModel
integration creates ViewModels outside a ViewModelStore and closes the HTTP client immediately
after construction. The file DataStore helper creates a default unowned scope. These patterns
make teardown and future async tests harder to reason about. The newer `AtlasAppFlowTest`
already owns a ViewModelStore, HTTP client, database and Main dispatcher in `finally`.

`SyncRoutes` stores data in a process-global map, so separate `testApplication` instances do not
automatically isolate server data. Current IDs/timestamps avoid an observed failure, but future
tests can contaminate one another. Keep the exact cancellation regression; establish explicit
server-store isolation before expanding server scenarios. This is a fixture boundary issue,
not a request to redesign the experimental server during cleanup.

**Recommendation:** reuse existing small helpers, own/close resources and keep failure injection
obvious at the call site. Rename historical Room suites by contract only as part of a useful
reorganization; names alone do not justify deleting them. No leak or order-dependent failure
was measured in this audit.

**Value / risk / size:** gradual maintenance benefit; medium if all fixtures are refactored at
once, so prefer the same small batches as the associated tests.

### TA09 — P2: Navigation and UI coverage are narrower than their names/counts imply

**Source verified.** `ScreenTest.allRoutesMustBeUnique` checks a private handwritten test list,
not production's complete registry. It omits actual `TaskDetail`, `RecordDetail`, several settings
routes and child/sub-tab routes. Its graph-exists case checks an object the test itself inserted
into that list. Keep literal route compatibility and real resolution/group assertions, but
establish complete registry coverage and concrete detail/query routes.

`AreasNavigationTest` exercises a route builder, not an area-card click. `BriefingScreenTest`
exercises utilities, not the screen. `AtlasSnapshotTest` tests a data projection, not pixels.
Only **eight** current cases render Compose UI. They are useful: task-row event propagation and
geometry, Atlas narrow routing/preview/editor, and two whole-app Room-backed responsive flows.
The latter are the most expensive suite (**17.300 s**) but have correspondingly stronger value.
Do not remove them just because they are slower or share a flow at two widths.

**Recommendation:** keep those tests and their accurate claims. Route uniqueness should use the
complete authoritative registry; add focused UI checks for risky changed interactions rather
than growing static route/default assertions. Screenshots with no comparison are evidence for
inspection, not visual regression gates. This audit did not manually certify screenshot quality,
physical keys, Android touch, assistive technology or localization completeness.

The absence of maintained Android instrumentation/iOS tests and populated-upgrade durability
tests is an acceptance gap, not a reason to add large generic suites now. Existing F03 covers
upgrade/durability policy; F36 covers capture acknowledgement; F37/F38 cover presentation
membership/time/scope. The current suite does not close them. Follow their accepted priorities
and ownership decisions when adding discriminating tests.

**Value / risk / size:** precise navigation/interaction coverage improves confidence; medium
scope if expanded broadly. No platform certification is implied by the passing JVM baseline.

### TA10 — P3: Orphan source and stale reports inflate apparent suite size

**Source verified.** A tracked
[`server/bin/test/.../ApplicationTest.kt`](https://github.com/tajemniktv/TajsOS/blob/ee5e4a0bd99e0d0de7f37aa164ba53ae67d588e8/server/bin/test/com/tajemniktv/tajos/ApplicationTest.kt)
contains **seven older tests** alongside the maintained eight-test `server/src/test` class.
No custom bin source root is configured. The copy differs from current source and is not executed
by `server:test`; it should not be kept as an alternative owner of endpoint expectations.

Local historical `testAndroidHostTest` XML also contains **384 results**. Recursively adding all
test XML reports produces **1,058**, whereas the three explicitly executed current task roots
contain **674**. This is local historical evidence, not duplicate execution in current CI.

**Recommendation:** remove the tracked bin shadow after checking IDE ownership; keep source
tests as the owner. Summarize named task result directories with a source-to-case match. Clean
stale disposable reports only when useful; do not clear build caches for this audit. Archived
probes and UX-study validation receipts are historical evidence, not active product tests.

**Value / risk / size:** small hygiene improvement; verify any IDE use before deleting tracked
shadow material. No bin source or build output was deleted in this audit.

## What should survive consolidation

- **All real Room safety contracts:** rollback after partial work, exact companion state,
  independent SQLite-instance idempotency, stale callbacks, schedule ownership, credential
  redaction/import authorization and table-complete backup round trips. `Safety`, `Guardrails`,
  `Adversarial`, `AuditFix` and `AgreedDecision` are historically awkward names, not evidence that
  the cases are redundant. Same-instance retry and independent-connection concurrency expose
  different failure modes. Validating all supported schemas and `encodeDefaults` is also distinct
  from one current-format happy path.
- **Distinct failure boundaries:** invalid input before writes and injected failure after writes
  are different contracts. Keep both. Pure medication validation and repository rejection, DTO
  defaults and HTTP endpoint behavior, resolver membership and Notes/live-Room adapter parity
  likewise protect different layers.
- **Acknowledgement and continuous observation:** preserve note-save coalescing/retry, Protocol
  run identity/notes, transfer busy/cancellation/clipboard retries and the already-subscribed
  Today rollover test. A fresh subscription or successful one-shot save cannot replace these.
- **Deterministic calculator/editor boundaries:** no-data versus midnight, ties, nonfinite values,
  local DST/reset dates, explicit schedule precedence and Markdown selection preservation.
- **Actual interaction tests:** keyboard/mouse/child propagation and complete navigation/edit
  paths are higher value than additional constructor or route-string tests.

## Recommended implementation order

1. **Small unambiguous cleanup:** remove the 22 identified template/compiler/duplicate cases;
   retire the three copied benchmarks after mapping any production correctness intention.
   Consolidate default contracts without dropping persisted literals or no-data sentinels.
2. **Repair false confidence:** replace TA01's copied behavior with real owners; fix the set-only
   ranking, clock/TZID, delegation and count-only assertions. Complete the source-to-scenario map
   before deleting disconnected regression cases.
3. **Consolidate one family at a time:** address parser, domain queries, search/filter, then
   Briefing/navigation/profile and split-note cases. Preserve every distinct input, expected
   ordering and negative control; keep small isolation-friendly methods where preferable.
4. **Improve fixtures/time boundaries:** explicit time inputs, bounded ICS data, real Room query
   assertions, DataStore reopen/clear, and resource cleanup. Reuse existing harnesses.
5. **Add new coverage only for prioritized risks:** existing capture/durability/domain/time
   findings and changed platform interactions. Do not replace removed assertion count with
   another batch of low-signal tests or chase a coverage percentage.

For each batch, rerun the affected suite and then the three standard JVM tasks when integration
warrants it. Require a simple failure argument: which production mistake does this test detect,
and which assertion fails? For consequential replacements, a bounded mutation of that actual
production path is stronger evidence than a green baseline. Consolidation is complete when
contracts and diagnostics are preserved, not when the number of tests is smaller.
