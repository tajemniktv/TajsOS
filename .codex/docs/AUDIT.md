# TajsOS code quality audit

Reviewed **16 October 2026**, on `dev` at `92b90a607336d07857c3fc2f6e1ed061658aceee`.

## Test-suite audit — 31 October 2026

The [test audit](TEST-AUDIT.md) reviewed 674 active declarations across 92 files at
`ee5e4a0b`, with a [complete file inventory](TEST-AUDIT-INVENTORY.md) and
[method-by-method recommendations](TEST-AUDIT-CASES.csv). All 674 cases passed a fresh JVM run.
The authorized [implementation follow-through](TEST-AUDIT.md#implementation-follow-through)
addresses TA01–TA10 with **458 tests / 72 suites**, all passing, plus Android debug assembly/lint.
The method ledger preserves all original recommendations and maps their resolutions/current owners.
It retains all 334 keep recommendations, removes copied benchmarks and weak cases, consolidates
overlaps and replaces false-confidence checks with real UI/storage/behavior assertions. Strengthening
archive coverage exposed and fixed a stale-row/timestamp bypass in `NodeCommands` under F05.
Two bounded production mutations were rejected by the tests and restored before final validation.
Existing F01–F38 product/platform acceptance gates remain separate; see the test audit for limits.

## Native Atlas follow-through — 22 October 2026

The owner selected Life Atlas with workspace-style previews, then explicitly requested direct
changes in the experimental native app rather than another prototype or an opt-in experiment.
That authorization supersedes the D19 enrollment gate for this presentation change. Persisted
mode/layout JSON and the D10 field-authority review remain unchanged.

**F15, partial:** Atlas is now the default Dashboard presentation over actual Nodes. Areas lead
with their Projects; Project homes put tasks and knowledge together. Breadcrumbs expose the
Space/Area/Project path. Configured Dashboard modules and specialist routes remain available.
Area counts use current direct DAO membership; typed inheritance under D04 is still open.
No filesystem/folder schema or authority migration is introduced.

**F19, partial:** Notes/Records open in a context-preserving preview; note editing opens the
full content-first screen and reuses `noteEdits` autosave/retry. The existing Notes workspace
also opens a preview first. Project/Area headers no longer lead with dead status chips and
unexplained health/load percentages. Other F19 findings, including Track fake state and
Health's noninteractive title sections, remain open. F36–F38 are not fixed by this slice.

**Visual correction:** rendered Compose evidence showed unspecified heading sizes collapsing
to body size. The shared typography now defines explicit sizes and line heights. Shared colors
follow the Atlas palette; saved theme/accent preferences still win. Markdown is a bounded
source editor/renderer, not a rich-document storage migration or full CommonMark implementation.

Validation results for this implementation are recorded in `ux-study/NATIVE-IMPLEMENTATION.md`.
The earlier browser study remains historical design evidence.

## Whole-life UX review — 22 October 2026

Current-source review at **`973cb021`**. The owner prioritized **Desktop**, an overview of **the state of their life**, and exploration of **a full redesign/new visual identity**. The [interactive study](ux-study/README.md), [evaluation](ux-study/EVALUATION.md), and [production implementation brief](ux-study/IMPLEMENTATION-BRIEF.md) implement that discovery scope. They are isolated design artifacts, not a new website target or a production UI replacement. No app storage, public API, mode default, customization or design token changed.

This section adds **F36–F38** and extends **F15/F19**. It does not reopen repaired mechanisms merely because their broader acceptance remains incomplete. October 13 screenshots were used only as historical visual evidence; current source was inspected separately. Browser-prototype interaction evidence is not native Desktop/Android acceptance, database durability proof or human usability research.

### F36 — P1: Capture discards its draft before persistence acknowledges success

**Source verified; production fix open.** `CaptureSheet.kt:132` owns text in local composition state. Both its IME and Save handlers invoke a `Unit` callback, then clear the text for multi-capture or dismiss the sheet (`:266–281`, `:598–613`). `App.kt:811–830,853–900` forwards to asynchronous ViewModel creation commands. `MainViewModel.kt:1199–1215` launches Inbox persistence without returning a result to the form. Project/Area creation delegates to the same fire-and-forget Node command path. Failure cannot be reflected in that dismissed draft; the UI acknowledges submission rather than a completed write. This review did not inject a failure into the live production database.

**Repair:** awaited capture result plus root-owned draft/submission state, pending protection and retry. Preserve all structured fields and multi-capture behavior. Existing `addNodeForResult` omits several fields from the ordinary add command, so substituting it unchanged is not a complete fix. See the implementation brief for the interface/acceptance contract. This is a new acknowledgement defect associated with F13, not a reason to remove direct structured creation.

### F37 — P2: Today surfaces have different membership and incomplete time invalidation

**Source verified; production fix open.** The root Today screen renders `todayNodes.take(3)` without an all-items affordance (`TodayDashboardBlocks.kt:81`). Its data is date-specific active pins from `Daos.kt:24–32`. Tasks → Today instead renders incomplete tasks in overdue, next-24-hour and pinned sections; each section takes eight (`TasksTodayView.kt:60–69,158`). A date tomorrow morning can enter its due-soon section even though it is not due on today's calendar date. The different sets are real, but their presentation under the same Today label is an ambiguity, not evidence that explicit pin selection itself is wrong.

The overdue/due-soon calculations use `remember(tasks)` while capturing `now`. They do not invalidate when time advances without a changed task list. **F28's fixed repository date-pin invalidation stays resolved**; this is a separate presentation bucket problem.

**Repair:** distinguish Chosen for today, Due today and Overdue; use current local day/time inputs; preserve pin order and make capped previews explicit with complete-list access. Test fixed-clock rollover, tomorrow within 24 hours, unchanged subscriptions, more than three selected items and date-only limitations under F06. Do not silently change schedule authority or recurrence semantics.

### F38 — P2: Finance lens insights use global maintenance aggregates

**Source verified; production fix open.** `FinanceDashboardBlocks.kt:220–245` collects `viewModel.maintenanceSnapshot` for its “LENS INSIGHTS” block and displays its global overdue warning, break-risk count and admin-debt percentage. `MainViewModel.kt:264–267` builds that snapshot from all active Nodes. The Finance queue's domain filtering is not applied to those aggregates. Unrelated-domain maintenance can therefore influence information presented inside the Finance lens.

**Repair:** calculate domain-specific indicators from the same effective-membership-filtered input as the Finance queue, or explicitly label a deliberately global signal. Keep D05's shared explicit-assignment precedence. F16's removal of invented money/confidence and fake Finance actions remains resolved; F38 concerns aggregate scope, not currency storage.

### F19 — additional verified interaction and status gaps

- **Health summaries are not actionable:** `HealthDashboardBlocks.kt:95–111` maps overdue/actions/knowledge entries to strings, and the latter lists take eight. `OperationsScreenCommon.kt:73–101` renders those strings as plain `Text` with no identity/callback. The separate maintenance queue does have clickable rows; this finding applies to the title-only sections, not the entire Health screen. Retain IDs/kinds, provide canonical navigation and a full-list path.
- **Track claims nonexistent UI state:** `TrackDashboardBlocks.kt:194–228` always renders `track_sync_in_progress` and `track_active` inside a card with an empty click callback. Its `context` supplies no sync state, and the `track_bio` block is included in the active layout. Remove the claim/dead affordance until it has a real source; do not invent a sync implementation to justify the label.
- **The desktop capture hint has no implementation:** `DashboardScreen.kt:349` displays the `dash_placeholder_capture_shortcut` resource, “CMD + K to capture anything...”. A production-source scan found no corresponding key handler. Implement shell-owned platform-correct shortcuts or remove the hint. This is source evidence; physical-key behavior in the native app was not exercised here.
- **Empty states do not consistently help users continue:** root Today uses `EmptyState(message=...)` with no action; its resources say “NO PAYLOAD DETECTED // TODAY IS EMPTY”. The shared default secondary text is “SYSTEM READY”. Provide a relevant action and plain-language state rather than making an empty collection look like an operational error.

### F15 — whole-life overview experiment and visual findings

Navigation currently groups Briefing, Dashboard, Today, Tasks and numerous specialist destinations; desktop Dashboard defaults populate two independently scrolling columns. These facts motivate investigation, not automatic feature deletion. Area stress load (`MainSnapshotCalculators.kt:533–541`) and maintenance admin debt (`:881–887`) are weighted counts clamped to 0–100. The inspected UI does not explain that basis when showing percentages. They are not validated measures of life balance or wellbeing.

The new study compares a continuous area ledger, a linked daily journal, and a dense workspace using the same fictional records. It foregrounds observation dates, unknown data and direct source access. **Recommendation:** Life atlas with the workspace-style desktop inspector, subject to owner selection and native task evaluation. D19 still protects existing customization and requires safe enrollment before adopting any new default. This pass does not implement that cohort or adoption.

**Validation and evidence:** see the executable browser scenarios and screenshots under `ux-study/`, with the exact assertion/layout results in `ux-study/evidence/validation.json`. Source syntax, local links and Git whitespace are checked for the study. No production Gradle suite or native app interaction was rerun because no production source changed. Physical Android/Desktop, screen-reader, human task-time/confusion and populated-profile acceptance remain open. The repaired prototype behaviors do not close F36–F38 in the production ledger.

## Refined contracts and ownership review

The owner's refined D04/D06/D07/D10/D02/D13/D19 constraints supersede the earlier implementation
alternatives. **D10 requires investigation and review before authority changes or migration.**
The [field-owner matrix](FIELD-OWNERSHIP.md) enumerates all **38 Room tables / 321 columns**,
**16 DataStore keys**, and **29 named metadata fields**, with current writers/readers, mirrors,
compatibility paths and proposed transitions. The schema inventory was checked against both
Room schema 35 and Kotlin entity constructors; each SQL column is covered exactly once.

[IMPLEMENTATION-CONTRACTS.md](IMPLEMENTATION-CONTRACTS.md) records typed Area modes and Project
deletion preservation, separate calendar/elapsed/imported recurrence policies, observation-time
aggregation and dose identity, a draft versioned archive manifest, and a new-profile-only Dashboard
evaluation plan. These are review/design artifacts, not implemented storage or usability claims.

Additional source verification: `IcsEventBuilder.processLine` currently ignores recurrence rules,
exclusions and overrides. Imported RFC-compliant recurrence is a future requirement under F06;
the local clamp/gap-shift policy must not be used as its substitute. Current Track storage has
no explicit observation-time/edit/presence/clear/dose identity contract. Empty Nodes, absent layout
JSON and newly seeded modes are not reliable fresh-Profile cohort signals for D19.

No application/schema/build configuration changed in this review pass. Documentation coverage,
links and manifest example syntax were checked; the previously recorded 649-test runtime baseline
is historical evidence and was not rerun for documentation-only changes. Field-authority migration,
full archive portability and Dashboard task evaluation remain open.

## Decision follow-through — 19 October 2026

The owner accepted **D01–D20** in [AUDIT-DECISIONS.md](AUDIT-DECISIONS.md). The final
D10 specifies a shared Node core plus typed facet ownership, one authority per field;
D14 defers encryption until sync development. Accepted directions and deferrals are not
implementation closures. Architecture and roadmap now reflect those constraints.
The bounded correctness fixes below are committed on `dev` as `33fe7036`.

| Findings | Implementation result |
| --- | --- |
| **F08** | Parent deletion now detaches surviving Project/Area/parent pointers atomically, including archived children, and retains children for reassignment. Pointer edits preserve unrelated `BELONGS_TO` memberships. Broader graph-role authority, endpoint validation, and historical orphan repair remain open under D10. |
| **F26** | Person important dates use their existing typed metadata field; follow-ups use linked canonical Tasks. Rescheduling reuses the active Task; clearing archives it, and completed/archived history remains. Relationship projections read each date from its owner. Ambiguous legacy Person `dueAt` values are retained without guessing their role. |
| **F35** | Protocol drafts carry an explicit history ID in root-owned presentation state. End saves to that history before clearing; switching runs saves the previous draft as incomplete. Failure retains text and run identity for retry. In-memory drafts do not provide crash recovery. |

Calendar recurrence (F06), three-state Area overrides (F07), domain writer ownership (remaining F09),
field-owner transitions (F11/F14), and editable Track history/daily aggregation (F18) remain
implementation work with approved directions. Remaining details and recommendations are in
the decision record. F03 is an accepted development limitation with a pre-public durability
gate; Saved Views UI, broader integrations, and formal release commitments are accepted deferrals.

**Validation:** `:shared:jvmTest :composeApp:jvmTest :server:test :androidApp:lintDebug
:androidApp:assembleDebug :composeApp:createDistributable --console=plain` passed using the
existing build directories/caches. **649 tests / 86 suites**, zero failures/errors/skips:
shared 536, Compose 104, server 9. Eleven added regressions cover deletion/detachment and
rollback, unrelated memberships, independent Person dates and linked Task rollback, date
projections, exact Protocol history persistence/backup round-trip, failed-save retry,
run switching, repeated-click suppression, and Protocol identity reuse without a UI snapshot refresh.
Android lint remains zero errors / three existing warnings. English/Polish resource XML is
valid without duplicate string keys. D01–D20 are unique; F01–F35 and the archived audit's
original SHA-256 are retained.

The Desktop package was installed to `%LOCALAPPDATA%/Programs/TajemnikTV/TajsOS`, with all
270 files hash-matched and a responsive `TajsOS` window verified. The previous installation
is retained at `%LOCALAPPDATA%/Programs/TajemnikTV/.TajsOS.backup-20261019-154926` for rollback.
Startup is not proof of the changed interactions: Desktop visual/keyboard checks, Android
device flows, and process-crash recovery remain unverified. No schema or migration policy changed.

## Implementation follow-through — 16 October 2026

Implemented on `dev`, starting from `a5425e24`: data fixes `831f8301`, UI cleanup `8e469a19`, and workflow cleanup `914e2177`. This status supersedes the pre-fix descriptions below. No schema, migration policy, persisted identity, daily-check-in semantics, or production sync contract changed.

| Findings | Current result |
| --- | --- |
| **F04** | Fixed inspected Track/Review aggregate gaps. Check-in + medication joins and reflection + Review + optional check-in commit together. Injected failures prove whole-operation rollback. |
| **F27** | Fixed active Notes text/metadata writes with fresh-row patches, per-item coalesced saves, optimistic drafts, and explicit retry. Drafts survive route changes in the ViewModel; they are not crash-recovery storage. Favorite toggles also reload current state. |
| **F28** | Fixed existing-subscriber Today rollover. One shared date signal switches all-node, Today, Project, Area, and per-node pin queries without a database write; a continuous-subscriber test changes the date forward and back. General hour-sensitive score refresh was not redesigned. |
| **F29, F31** | Removed isolated old Notes UI, unused shell/Room wrappers, unused generic planner, and duplicate Android Parcelable implementations. Live Note/Record/Task detail delegation remains. |
| **F30** | One medication dialog and shared validation serve Profile/Settings. Blank substance and invalid hours are rejected before persistence; blank optional hour remains valid. |
| **F32** | Removed equivalent MOBILE/DESKTOP branches in 18 engines while preserving their signatures and block IDs. Distinct feature layouts/overrides remain. |
| **F33** | Localized active Notes list/editor/context, counts, dates, duplicate labels, and assignment fallback in English/Polish; named inspected note actions. This is not full application translation/accessibility certification. |
| **F16** | Removed title-derived currency, invented confidence, and fake LIVE/SYNC/expense actions. Finance shows actual item counts/activity; no new money schema was invented. |
| **F18** | Stored medication joins now hydrate selection, with Save gated during hydration. Repeated Save still appends check-ins; D07 now approves editable timestamped check-ins and derived summaries, with implementation outstanding. |
| **F19** | Fixed inspected Area tab shortcuts and Dashboard task selection, removed Finance fake actions, disabled inapplicable compact/focus context toggles, and labeled inspected Notes icons. Wider platform interaction/accessibility acceptance remains open. |
| **F23** | Removed obsolete Astro/website CI/website CodeQL paths and aligned repository docs. Release/signing/target policy and live Pages state remain separate gates. |
| **F34** | Moved Track/Review aggregate orchestration out of the root ViewModel and isolated note write state. Broader state/calculator coupling remains incremental maintenance debt. |

The 19 October decision follow-through above supersedes this section's original decision gates.
See **[AUDIT-DECISIONS.md](AUDIT-DECISIONS.md)** for accepted directions and remaining implementation choices, options, implications, and recommendations.

**Validation:** 638 JVM tests / 83 suites, zero failures/errors/skips (shared 525, Compose 104, server 9). Android debug assembly/lint and Desktop `createDistributable` passed. New regression coverage includes disjoint text/metadata patches, deleted targets, per-note save coalescing/retry, five continuously collected date projections, medication input/persistence validation, and injected Track/Review rollback. Locale XML has no duplicate keys. `actionlint` 1.7.12 passed both changed workflows, and the actual CI classifier passed all 12 docs/KMP/event combinations. Incremental compilation/caches were reused.

Lint has **zero errors / three warnings**: a Firebase BOM update advisory (no dependency change), backup-rule compatibility (existing `allowBackup=false`), and an empty local `drawable-v24` directory. Fourteen unused legacy launcher assets and the ellipsis warnings were removed; active logo assets remain. Git does not track the empty directory. The local folder remains; clean checkouts do not recreate it.

The validated Windows distribution was installed at `%LOCALAPPDATA%\Programs\TajemnikTV\TajsOS\`; all **270 files** matched the package. A responsive `TajsOS` child window was verified after launch; its bootstrap launcher has no window. Previous install retained at `%LOCALAPPDATA%\Programs\TajemnikTV\.TajsOS.audit-backup-20261016-141243`. This proves startup/process behavior, not physical typing, screen-reader, visual, Android-device, iOS, or live deployment acceptance. No push was performed.

Local evidence: `.codex/temp/audit-fixes-acceptance.log`, `audit-fixes-test-results/`, `audit-fixes-validation-summary.json`, and `audit-fixes-desktop-result.json`. Scoped regression tests are committed with the source. Earlier characterization probes assert the old defective mechanisms; use the new regression tests for repaired behavior.

## Assessment and scope

The existing KMP architecture is worth retaining. Shared commands, Room transactions, typed companions, the shell/scaffold system, and `TaskRow` already provide useful consolidation. The main quality problems are incomplete ownership boundaries, obsolete UI implementations left alongside their replacements, and duplicated forms/layout machinery. Some of those problems cause observable persistence errors; others are maintenance costs and should receive lower priority.

The highest-value work is to protect edits and aggregate writes first: stale full-row note saves can overwrite another edit (**F27**); Track/Review orchestration still spans separate transactions (**F04**); deletion can leave dangling membership pointers (**F08**); and Today queries do not advance their captured date during a long-lived subscription (**F28**). Avoid starting with a broad rewrite or indiscriminate duplicate removal.

This review inventoried **404 Kotlin files** under the four modules' `src/` trees: **305 production files / 66,572 lines**, plus 99 test files. Production breakdown: `shared` 66, `composeApp` 235, `androidApp` 1, `server` 3. These are physical source counts, including comments and platform variants, excluding generated/build output. Inventory and text scans covered those roots; detailed manual inspection sampled persistence, commands, reactive state, navigation, Notes, Profile/Settings, Track, Protocols, domain lenses, layouts, Android share handling, server routes, and build/workflow configuration. It was not a line-by-line review of every screen, translation, platform, or dependency.

The previous audit is preserved unchanged as [`../archive/AUDIT.1.md`](../archive/AUDIT.1.md), SHA-256 `3ce3ed0ae744a3a89d4aa32cf640f85ac5746f1466b879258ac5998be112714a`. Its attachment provenance, historical results, and detailed proposals remain there. This document replaces its active backlog. **F01–F26 retain their IDs**; F27–F35 are new ledger entries. F35 promotes an unresolved observation from the previous audit's route narrative. SP01–SP05 remain subfindings under their original parents, not additional backlog items.

Evidence labels:

- **Reproduced**: a disposable real-Room characterization probe demonstrated the stated behavior. This does not establish UI/device reproduction.
- **Source verified**: the implementation/call path is present; no runtime claim is implied.
- **Decision / acceptance gate**: a contract or platform check remains open; it is not automatically a defect.
- **Resolved mechanism / partial**: the old specific bug is repaired, while explicitly named limitations remain.

Priority is independent of ID: **P1** protects stored data or core behavior; **P2** affects product consistency or substantial maintenance; **P3** is bounded cleanup or a conditional capability. The prior audit's **G0** durability/privacy gates are retained as gates, without implying a newly reproduced production incident.

Source shorthand below: **S** = `shared/src/commonMain/kotlin/com/tajemniktv/tajos/`; **C** = `composeApp/src/commonMain/kotlin/com/tajemniktv/tajos/`; **A** = `androidApp/src/main/`. Line references describe the audited commit.

## Findings recorded before fixes

### F27 — P1: Notes autosave replaces whole stale node snapshots

**Current status:** Fixed for inspected text/editor paths; see regression evidence above.

**Reproduced at the repository boundary; UI trigger source verified.** Both narrow and wide Notes editors save title/content changes with `selectedNote.source.copy(...)`. `NodeCommands.updateNode` launches a separate coroutine and eventually replaces the entire row. Reading the current row there only helps calculate postpone metadata; it does not merge the changed field. `AppRepository.updateNode` wraps the replacement in a transaction, which cannot recover fields already stale in the supplied value.

Evidence: [NotesRoute.kt:227](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/composeApp/src/commonMain/kotlin/com/tajemniktv/tajos/ui/screens/notes/NotesRoute.kt#L227), also lines 287–303; [NodeCommands.kt:293](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/shared/src/commonMain/kotlin/com/tajemniktv/tajos/ui/main/actions/NodeCommands.kt#L293); `S/data/Repository.kt:845–849`. The editor's displayed text is fed from the persisted note (`C/ui/screens/notes/NotesEditorPane.kt:114–155`), without a local editing model that serializes these patches.

A Room probe loads one rendered note, saves `rendered.copy(title = "Edited title")`, then saves `rendered.copy(content = "Edited body")`. The final title is **Original**, while the body is updated. No concurrency is required to demonstrate stale replacement. Rapid callbacks before a new rendered snapshot, or independent edits to another field, can reach that same mechanism. Physical typing/recomposition behavior was not measured.

**Recommendation:** add field-specific repository commands that reload and patch within one transaction, and give the editor an explicit draft/save/error model. Serialize or coalesce body saves while retaining the newest draft; cancellation must not discard the final edit. Reuse these commands across existing note surfaces. Merely adding a delay/debounce to the existing stale full-row replacement does not solve the overwrite.

**Acceptance:** title/body edits from one stale render preserve both fields; a concurrent pin/assignment survives a body save; switching notes cannot save a draft to the wrong ID; failed saves retain recoverable text. Existing lifecycle-specific commands already illustrate the reload-and-patch approach.

### F28 — P1: Today projections retain yesterday's query after midnight

**Current status:** Fixed for inspected Today queries and existing subscribers.

**Source verified.** [TodayPinProjection.kt:25](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/shared/src/commonMain/kotlin/com/tajemniktv/tajos/data/TodayPinProjection.kt#L25) resolves the date once when collection starts, then observes pins for that fixed string. `S/data/Repository.kt:345–352` captures a date when building `getTodayNodes()`, and line 1282 similarly captures the date for `isPinnedToToday`. `S/ui/MainViewModel.kt:211–214` eagerly keeps `allNodes` collected for the ViewModel lifetime.

A running Desktop session can therefore keep observing the previous day's pins even when subsequent node/Room emissions occur. A new subscription fixes the date, so fresh-subscription historical-pin tests do not cover this case. Device timezone changes have the same invalidation problem. Date-sensitive calculators also depend on their upstream emissions; injecting reference instants into calculators has not itself made the live graph tick.

**Recommendation:** supply a shared, testable local-date signal and switch the affected queries when its date/timezone changes. Re-evaluate on app resume as appropriate. Reuse one signal rather than separate ad hoc timers per screen.

**Acceptance:** keep the same subscriber alive across midnight and timezone changes; yesterday's pins disappear and today's appear without restarting, navigating away, or writing a node. Also check the Today membership/read models together.

### F29 — P2: Superseded Notes implementations remain in production source

**Current status:** Fixed; live detail delegation retained.

**Source verified maintenance issue.** `C/App.kt:392,404` calls the responsive `NotesRoute`. In contrast, source-wide symbol checks found only the declaration for `NotesWorkspaceDetail` ([file:103](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/composeApp/src/commonMain/kotlin/com/tajemniktv/tajos/ui/screens/notes/NotesWorkspaceDetail.kt#L103)) and `NotesDashboardBlockRegistry` (`NotesDashboardBlocks.kt:53`). The old registry points to `NotesMainBlock`, but has no source consumer. Its associated `NotesDashboardContracts.kt` and `NotesDashboardLayoutEngine.kt` form another unused layout path. `NotesScreen.kt:17` is also an unreferenced wrapper around the active route.

These leave multiple filters, list/editor renderers, and node-action implementations available for accidental maintenance of the wrong surface. The unused workspace is substantial, not just a harmless forwarding function. Source absence is the evidence; a minifier's treatment of this code was not measured.

Related P3 cleanup candidates also have declaration-only source matches: `C/ui/components/layout/DashHeader.kt:50`, `HeaderComponents.kt:64,106` (`SystemOnlineStatus`, `DesktopSearchSurface`), `C/ui/components/common/AbortSlider.kt:42`, and `S/data/AppDatabase.kt:168` (`getDatabaseBuilder`). The live shell uses its newer header path, and platform database builders configure Room directly. Confirm intended API/preview use individually before deletion; these extra examples are not separate behavioral defects.

**Recommendation:** remove the isolated old workspace/dashboard path after checking its helper symbols and previews individually. Transfer any still-desired behavior into `NotesRoute`; do not revive the whole old implementation. **Keep `notes/detail/NoteDetailScreen`**: App, Task detail, and Record detail still call it. The Notes route and this active detail surface require a shared edit contract, not blind deletion of both.

**Acceptance:** application routes still open Notes and canonical item IDs; Record/Task note delegation works; Notes filters, attachments, and editing keep their current behavior. No direct or indirect source references should remain to deleted helpers.

### F30 — P2: Profile and Settings duplicate the medication form and disagree on validation

**Current status:** Fixed with one editor and shared validation.

**Source verified behavior divergence.** [ProfileRoute.kt:190](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/composeApp/src/commonMain/kotlin/com/tajemniktv/tajos/ui/screens/profile/ProfileRoute.kt#L190) and [SettingsDashboardBlocks.kt:743](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/composeApp/src/commonMain/kotlin/com/tajemniktv/tajos/ui/screens/settings/SettingsDashboardBlocks.kt#L743) separately implement substance, brands, dosage, hour, optional state, and the save button. Settings disables Save for a blank substance at line 801; Profile's button at lines 243–253 has no such condition. `S/ui/MainViewModel.kt:1893–1908` accepts the supplied values without validation. Both dialogs parse an arbitrary integer hour without a 0–23 bound.

**Recommendation:** use one localized medication editor and one domain-level validation contract. Preserve the two legitimate entry points. Validate required substance and the hour range before persistence; distinguish an absent hour from invalid input rather than silently converting invalid text to null.

**Acceptance:** Profile and Settings accept/reject the same inputs, including whitespace substance, blank hour, nonnumeric hour, -1, 0, 23, and 24. No blank medication row is persisted through another caller. UI/device interaction remains untested in this audit.

### F31 — P3: Android share handling contains two implementations of each Parcelable helper

**Current status:** Fixed by retaining only the called implementations.

**Source verified redundancy.** [MainActivity.kt:502](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/androidApp/src/main/kotlin/com/tajemniktv/tajos/MainActivity.kt#L502) and line 516 define member reified helpers. Lines 532 and 550 define top-level class-parameter helpers with the same `IntentCompat` calls and exception handling. The actual image-share callers at lines 261 and 281 use the class-parameter versions; a source search found no call to the member versions.

**Recommendation:** keep one implementation per operation. Remove unused member helpers, or make a needed convenience overload delegate to the existing implementation. Keep malformed parcel handling and secret-safe diagnostics. Do not collapse single-item and multi-item return types merely to reduce the count.

**Acceptance:** single/multiple image shares retain behavior and malformed parcelables still fail safely. Android device share-sheet acceptance was not performed.

### F32 — P3: Screen layout scaffolding repeats equivalent surface branches

**Current status:** Fixed equivalent branching in 18 engines; distinct layouts retained.

**Source verified maintenance issue; no distinct Desktop content loss established here.** There are 36 `*LayoutEngine.kt` files under common UI. For example, Health, Identity, Track, and Time Architecture repeat the same block list for MOBILE and DESKTOP. Their feature contracts repeat surface/block/plan structures. Six routes hardcode MOBILE with “Default for now”: Identity, Review, Rules, Templates, Track, and Time Architecture.

Evidence: `C/ui/screens/{health,identity,track,timearchitecture}/*LayoutEngine.kt`; `IdentityScreen.kt:49`, `ReviewScreen.kt:99`, `RulesScreen.kt:66`, `TemplatesScreen.kt:81`, `TrackScreen.kt:120`, `TimeArchitectureScreen.kt:51`. `C/ui/components/common/ScreenBlockLayout.kt:26` already offers a small shared planner but has no caller.

**Recommendation:** remove equivalent branches or adopt the existing small shared planner where it actually reduces code. Keep feature-specific context and richer layout overrides where they earn their keep. Do not introduce another framework or assume all 36 engines are interchangeable. Select width-based surfaces when a feature truly has distinct layouts.

**Acceptance:** preserve block IDs, order, overrides, and compact navigation. Identical plans alone do not prove a responsive-layout bug; measure the actual layout before prescribing a redesign.

### F33 — P2: Active Notes UI bypasses localization resources

**Current status:** Fixed inspected workspace strings/actions; full app localization is outside this finding.

**Source verified.** Examples include `C/ui/screens/notes/NotesListRail.kt:107` (`Search notes...`), `NotesEditorPane.kt:125` (`Untitled note`), and labels/actions in that pane and `NotesContextPanel.kt`. `notes/detail/NoteDetailScreen.kt:203,210` builds `Unassign` labels directly. These are visible strings in active paths, not persisted protocol keys. Localized surrounding components and `values/` / `values-pl/` resources already exist.

**Recommendation:** move these strings into the existing Compose resources, including pluralized counts and accessible action names. Review generated captions from shared calculators separately: presentation should map typed states to localized labels rather than translate stored identifiers. Avoid duplicating another English string map.

**Acceptance:** core Notes list/editor/context and assignment dialogs consistently use the selected locale. Keep storage keys, imported user text, and item identity unchanged. A full translation audit was not performed.

### F34 — P2: Root state and persistence still concentrate unrelated responsibilities

**Current status:** Partially improved; broader coupling remains maintenance debt.

**Source verified architectural debt; file length is supporting evidence, not a bug by itself.** `S/ui/MainViewModel.kt` is 2,852 lines; `main/calculators/MainSnapshotCalculators.kt` 2,879; `data/Repository.kt` 1,995. The ViewModel mixes search filter state, settings, health writes, focus sessions, reviews, exports, and a chain of identity/direction/capacity snapshots. Existing `main/actions`, `main/state`, and `main/calculators` extractions are useful, but Track and Review aggregate orchestration remain in the root (F04), while note edits lack field ownership (F27).

`C/ui/screens/dashboard/DashboardScreen.kt:290–320` and `DashboardBlockContracts.kt:22+` also repeat a large dependency bundle, passed again through the renderer. This is real repeated wiring, but the independent context types are not duplicate business implementations merely because their fields match.

**Recommendation:** continue the existing incremental extraction: first move transactional application operations behind repository/application commands; then separate coherent feature state ownership while retaining the root facade where useful. Reduce repeated dashboard arguments around an existing context contract. Avoid a wholesale ViewModel/repository replacement or generic “service” abstraction.

**Acceptance:** preserved observable contracts and targeted command/read-model tests, followed by the shared/Compose suite. No performance or defect-rate improvement is claimed from splitting files alone.

### F35 — P1: Ending a Protocol session discards its entered notes

**Current status:** Fixed the inspected note-loss path under accepted D08: explicit run ID, save before clearing/switching, retained draft on failure. Desktop/Android interaction and process-restart acceptance remain separate from source/test validation.

**Source verified; carried from the previous audit's unnumbered Protocol observation.** `C/ui/screens/protocols/ProtocolsScreen.kt:224` stores notes in `rememberSaveable`. The active run passes this text only to the input at lines 304–305/919–924. End session invokes `onSkipToLibrary` (lines 691,731,884), whose handler at [line 314](https://github.com/tajemniktv/TajsOS/blob/92b90a607336d07857c3fc2f6e1ed061658aceee/composeApp/src/commonMain/kotlin/com/tajemniktv/tajos/ui/screens/protocols/ProtocolsScreen.kt#L314) clears `sessionNotes` without a persistence call. `S/ui/main/actions/ProtocolCommands.kt:59–104` records trigger history with generated source text, not the entered session notes.

**Original recommendation, now implemented:** persist notes to the existing session/history lineage before clearing the editor, with failure feedback. D08 selects that history owner; no second history store was introduced.

**Acceptance:** type notes, end a session, reopen its history, and recover the exact text. A failed save must retain the draft. Also check switching sessions and restart. No UI run was performed for this source-confirmed path.

## Earlier findings carried forward

These are the active remaining portions of F01–F26. Policy questions, hypotheses, and deferred capabilities are separated from defects. Closed mechanisms are listed afterwards so they are not repeatedly rediscovered.

| ID | Current disposition and evidence | Remaining action / acceptance |
| --- | --- | --- |
| **F01 — backup credentials/privacy** | **Private/scoped direction agreed (D02); boundary work remains.** Token redaction/import identity handling stays repaired. Private provider URLs remain in unencrypted JSON. | Treat current output as private recovery, never sanitized sharing. Separate sanitized exports are future work. Encryption is not newly promised by D14. Preserve SP01 and verify actual export UI wording/device behavior. |
| **F02 — backup completeness/portability** | **Scoped recovery retained; complete portability deferred (D02/D13).** Schema 4 covers Room tables, not external attachment bytes, URI grants, DataStore settings, or unrelated-store ID remapping. | Keep scope explicit; define/test a future archive manifest before promising whole-profile recovery. Device clipboard/import acceptance remains open. SP02 remains closed. |
| **F03 — destructive migration/reseeding** | **Accepted development limitation; pre-public durability gate (D01).** Destructive fallback/reseeding remain; development profiles may be disposable. | Protect real user data before public release. That work needs populated-upgrade, unsupported-schema recovery, and empty-profile tests. No migration policy changed in this follow-through. |
| **F04 — aggregate transaction coverage** | **Fixed for inspected aggregate gaps.** Track check-in/medication writes and Review/reflection/optional check-in share the repository writer transaction. | Injected rollback regression tests cover failures after earlier writes. Preserve existing Node/triage/pin/backup/calendar/saved-view safeguards; future aggregates need their own contracts. |
| **F05 — retries/pins/recurring successors** | **Reported repository bugs resolved; stronger identity contract deferred.** Current lifecycle/triage/pin commands reload state, serialize writers, and deduplicate. Non-unique pin indexes still permit direct DAO duplicates; generic operation/occurrence IDs are absent. | Preserve current tests. Add SQL uniqueness/operation identity only when the approved contract requires it. This is not a claim that normal repository retries currently duplicate successors. SP03/SP04 remain closed. |
| **F06 — schedule ownership** | **Partial, P1; refined D06 agreed, D10 review first.** Current recurrence is still fixed 1/7/30-day duration. ICS recurrence sets are not retained/expanded. | Preserve anchors with local short-month clamping, actual-gap shifts and one first overlap event; separate date-only/zoned, elapsed legacy and imported RFC semantics. Matrix identifies scalar/rich-row authority and mirror-identity work before migration. SP04/SP05 remain closed. |
| **F07 — effective Area membership** | **Typed mode/resolution direction agreed; implementation open, P1 (D04).** Current queries still use direct membership. | INHERIT / EXPLICIT_AREA / NO_AREA with one SQL/list/filter/count contract; document legacy-null ambiguity without silently rewriting preserved data. Project moves and deletion must preserve the agreed semantics. Review owner placement before changes. |
| **F08 — pointers/relations/deletion** | **Partial, P1 (D03/D04/D10).** Atomic child detachment and unrelated-edge preservation are fixed. Effective inherited Area preservation on Project deletion is not yet implemented. | Snapshot effective Area before deleting Project; retain valid Area explicitly on inherited Tasks and preserve overrides/NO_AREA. Broader graph roles, endpoint validation and historical orphan repair remain open. |
| **F09 — domains versus heuristic lenses** | **Read precedence implemented (D05); writer ownership remains open, P1 (D10).** `NodeWithPin` includes assignment rows; Finance/Health, Vaults Health Reference and Notes resolve explicit membership before inference. Multiple memberships, inferred labels, filters and counts share this result. | Regression coverage includes explicit Education despite health/finance signals, non-primary assignments, unknown keys, fallback restoration and live Room invalidation. Area metadata synchronization can still replace assignment rows on save; reconcile writer ownership/provenance before migration. Education/Relationships remain specialist screens, not generic membership lists. |
| **F10 — portable identity/deletion** | **Deferred portability/sync gate, P3.** Room-generated local Long IDs and physical deletion remain. | Do not present same-store restore as unrelated-store merge. Define stable identity, reference remapping, revisions, and tombstones if that capability is approved; local integer keys need not all be replaced. |
| **F11 — legacy spine/typed facet authority** | **Actual matrix produced; review pending, P1 (D10).** Node/facet, body/document, domain/metadata and schedule mirrors remain unchanged. | Review FIELD-OWNERSHIP.md and proposed transitions before authority changes/migration. Preserve IDs, specialist workflows, raw unknown values and explicit clear semantics. No blanket rewrite. |
| **F12 — saved views lack UI execution** | **Accepted deferral (D17).** Persistence groundwork remains; no active Saved Views UI is promised. | Keep stored definitions/schema. Defer UI until query/filter/field-ownership semantics settle, then validate save/restart/open/live queries. |
| **F13 — capture versus direct create** | **Workflow direction agreed; acceptance open, P2 (D18).** Raw Inbox capture and direct structured creation are both supported directions; triage retry safety is repaired. | Preserve both paths without mandatory Inbox detours. Prove later assignment/provenance and one canonical ID; their coexistence is not redundant functionality. |
| **F14 — legacy types/core ontology** | **Hybrid direction agreed; compatibility work open, P2 (D10).** Specialist aliases still serve real routes alongside the core kinds. | Document field/facet/alias ownership and test old IDs/routes. Preserve useful specialist flows; route count alone does not prove feature duplication. |
| **F15 — Dashboard density** | **New-profile-only experiment agreed; evaluation not run, P2 (D19).** No task failure established by block count. | Use confirmed first Profile creation, never empty Nodes or absent JSON, for enrollment. Preserve every existing customization; evaluate capture/next action/commitments on narrow/wide targets before adoption. |
| **F16 — synthetic Finance values/status** | **Fixed.** Synthetic money, arbitrary confidence, and fake status/action chips are gone; actual item counts/activity remain. | Persisted amount/currency support is future product work, not an inferred fact from titles. |
| **F17 — Study/global identity** | **Acceptance gate, P2.** Shared student commands and assignment/reading/session workflows remain substantive. No new duplicate Study store was established. | Prove global Task/Note identity, completion/date propagation, and one session lineage. Retain the workflow rather than deleting it to simplify navigation. |
| **F18 — Track/Health state and daily save semantics** | **Partial; refined D07 agreed.** Atomic saves/hydration fixed; current schema lacks explicit observation-time/presence/clear and stable dose identity. | Plan ID editing and latest-observed-per-metric projections. Omission cannot erase prior metrics; explicit clear is distinct; sparse Reviews cannot erase medication observations. Preserve raw history; review schema/authority transitions first. |
| **F19 — active dead controls/accessibility** | **Partial.** Inspected Area shortcuts/Dashboard selection work; Finance fake actions are gone; inapplicable context toggles are disabled; inspected Notes icons have localized names. | Broader mouse/keyboard/screen-reader/large-text acceptance remains open. Informational chips are not all treated as missing features. |
| **F20 — ephemeral server store** | **Deferred prototype limitation, P3.** `server/.../routes/SyncRoutes.kt:21` uses process-global `LinkedHashMap`; no app sync caller was established. | If production sync is approved, add durable owner-scoped storage and prove restart/multi-instance/offline behavior. Do not claim durability from passing server request tests. |
| **F21 — timestamp sync protocol** | **Deferred prototype limitation, P3.** Same route accepts `updatedAt >= existing` and exports `updatedAt > lastSyncTime`; DTO version/client/delete fields do not establish complete semantics. | Before production use, define ordered checkpoints, equal-clock conflicts, revisions, tombstones, pagination, and retry behavior. Keep cancellation handling that is already tested. |
| **F22 — server principal model** | **Deferred hosted-service gate, P3.** `server/.../Application.kt:33–64` authenticates one configured token as `sync-client`. | Suitable scope must be stated; hosted multi-user exposure requires owner isolation and separate acceptance. A single-owner prototype is not automatically a broken account system. |
| **F23 — target/release/documentation drift** | **Checked-in website workflow/doc drift fixed; formal release commitments deferred (D16).** | No release/signing/support policy change. No live Pages state changed; iOS/device/upgrade/release acceptance remains unverified. Pre-public durability remains D01. |
| **F24 — historical website claims** | **Checked-in source manifestation closed; publication unverified.** `b704903e` removed the site pages containing unsupported service/security/pricing claims. | No active source-copy finding remains to fix. Live Pages content/configuration was not inspected; if the site returns, substantiate its claims. |
| **F25 — wider integrations** | **Accepted deferral (D20), P3.** Preserve calendar ICS and Android sharing; defer a broad connector ecosystem. | Keep provenance and canonical item identity for current adapters. Absence of an unpromised integration is not a defect. |
| **F26 — relationship date collision** | **Fixed inspected collision (D09).** Important dates use Person metadata; actionable follow-ups use linked Tasks and their own due dates. | Keep both save-order and rollback regressions. Preserve ambiguous legacy dates without guessing their role. UI/device acceptance and any future multi-date Person model remain separate work. |

## Existing repairs and exclusions

The current full test pass preserves the earlier fixes: **SP01/F01–F02–F04** provider credential identity/redaction; **SP02/F02** explicit backup version; **SP03/F04–F05** stale-target pin protection/all-date deletion; **SP04/F04–F05–F06** repeated batch-ID last-row side effects; **SP05/F06** recurrence-only unknown-timezone preservation. The relevant adversarial, persistence, import, safety, guardrail, and Settings-transfer suites are included in the shared/Compose baseline. F04's new gaps concern different application-level operations, not a reversal of those repairs.

Also retain schedule ambiguity rejection/rollback, nullable facet clearing, deterministic analytical inputs, cancellation propagation, and shared `TaskRow` interactions. The review found no basis to re-open those repaired mechanisms.

The following were deliberately excluded from duplicate-defect counts:

- `expect`/`actual` platform adapters and generated Room code; same names express required platform contracts.
- MainViewModel → command → repository → DAO delegation and type-specific `toModel`/`fromStorageKey` overloads. Matching names do not mean matching responsibility.
- Legitimate specialized views over the same IDs, including Study and Record's delegation to note detail.
- Material/Compose container repetition without a stable shared behavior to extract.
- Previews with no production caller; declaration-only searches alone cannot mark a preview dead.
- Finance's richer layout overrides and feature-specific contexts; F32 does not justify one universal dashboard implementation.
- The old blanket Places linkage concern: `PlacesScreen.kt:385–386` now passes a place ID to `createWhatToBringList`, which forwards it through `RelationshipCommands`. No blanket claim that this path drops the place ID is carried forward. Other draft/template semantics still need a focused product test before being called broken.

## Recommended cleanup order

1. **Protect persisted intent:** F27 note patches/drafts, F04 complete Track/Review operations, F08 deletion consistency, F18 medication reload/daily-save contract, F26 independent dates, F35 Protocol notes. Decide F03's durability promise before inviting irreplaceable data.
2. **Repair time invalidation:** F28 with an injected date/timezone signal and a same-subscription rollover test.
3. **Remove demonstrated duplication:** F29 obsolete Notes islands, F30 one medication editor/validator, F31 one Parcelable implementation. Review independent changes in small coherent commits.
4. **Reduce repeated presentation machinery:** F32 equivalent branches, F33 localization, F34 targeted ownership/wiring. Preserve canonical IDs, rich layouts, and current command contracts.
5. **Resolve truth/documentation gaps:** F16, F19, F23; settle F07/F09/F11 field/domain ownership before expanding projections. Keep conditional sync/integration work deferred unless separately requested.

The original audit recommendations did not authorize product/data-policy changes. The subsequent request authorized the bounded fixes above; remaining choices are documented separately.

## Original audit validation and reproducibility

**Pre-fix audit baseline: 626 tests / 80 suites, zero failures, errors, or skips.** Shared: 513 / 65 suites; Compose: 104 / 13; server: 9 / 2. Test tasks were explicitly executed with task-level `--rerun`, while compilation/resource outputs reused incremental caches. Original command:

```powershell
.\gradlew.bat :shared:jvmTest --rerun :composeApp:jvmTest --rerun :server:test --rerun --console=plain
```

After the isolated audit probes, the normal shared suite was executed again without adding the probe source directory, together with Android lint:

```powershell
.\gradlew.bat :shared:jvmTest --rerun :androidApp:lintDebug --console=plain
```

Both runs returned **BUILD SUCCESSFUL**. The latter reused some Android lint/build outputs; this is validation of current inputs with Gradle's cache, not a claim that all Android analysis was recomputed. Lint XML reports **0 errors / 8 warnings**: one DataExtractionRules compatibility warning, one unnecessary drawable-v24 qualifier, four unused launcher-resource groups, and two TypographyEllipsis warnings. `android:allowBackup="false"` is already set; the compatibility warning alone does not prove private data is exposed. The unused old launcher assets are bounded P3 cleanup candidates, separate from the active logo resources. Existing JDK native-access/Unsafe and Gradle deprecation warnings also remain. No detekt/ktlint configuration was found in the inspected build/workflow configuration; this audit does not imply those tools ran.

**Four additional real-Room characterization probes passed**, deliberately asserting the current problematic behavior: stale disjoint note edit overwrites the earlier title; same-date Track save shapes create separate IDs; injected Track join failure leaves a committed check-in; deleted Project leaves a dangling child pointer. These are evidence of defects/contract mismatches, not passing regression tests for correct behavior, and are excluded from the 626 baseline total. No real profile or device data was used.

The probes live locally at `.codex/temp/quality-audit-probes/QualityAuditProbeTest.kt`; an init script adds that directory only for the isolated invocation:

```powershell
.\gradlew.bat -I .codex/temp/quality-audit-probes.init.gradle --no-configuration-cache :shared:jvmTest --tests com.tajemniktv.tajos.data.QualityAuditProbeTest --rerun --console=plain
```

Local evidence: `.codex/temp/quality-audit-{jvm-tests,shared-lint,probes}.log`, `quality-audit-probes.xml`, `quality-audit-baseline-results/`, and `quality-audit-test-summary.json`. The read-only candidate scanner and raw results are `quality-audit-scan.py` / `quality-audit-clones.json`. Its 12-line normalized exact-window scan is a **candidate finder**, not a semantic duplicate percentage: it found 22 matching windows in five file-pair groups; manual call-path review found additional semantic duplication and excluded parameter/delegation boilerplate. Temporary evidence files are not application source or required build inputs.

The original audit changed no production source, schema, policy, dependency, or normal test source. Subsequent implementation/validation is recorded above. No Android device/physical-key, Desktop visual/typing/accessibility/install, iOS, live server/deployment, full translation, upgrade-loss, private-data recovery, or dependency-advisory validation was performed. At that original snapshot, Today rollover and Protocol UI paths were source verified rather than dynamically reproduced; current rollover regression evidence is recorded above. Passing baseline tests does not close these acceptance gaps.

At the original audit snapshot, pre-existing worktree deletions of `.tmp_closed_prs.json`, `gitapplypatchbuild.txt`, and `renovate.json` were preserved. The source snapshot remained the same throughout the audit; its documentation commit is recorded in Git history rather than changing this reviewed-source reference.
