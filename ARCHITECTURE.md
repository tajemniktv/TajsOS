# TajsOS Architecture

This document explains the intended structural boundaries of TajsOS at a practical level.
It is not meant to fossilize the project. It is meant to keep the app understandable while it evolves.

## Core architectural stance

TajsOS is:
- local-first,
- multiplatform,
- opinionated,
- modular enough to preserve boundaries,
- pragmatic rather than framework-worshipping.

The architecture should help the app feel like one system.
It should not become an abstraction museum.

## Primary goals

The architecture should make it easier to:
- evolve the product without chaos,
- preserve shared behavior across platforms,
- keep business logic out of presentation code,
- keep UI patterns consistent,
- support Android and Desktop as first-class targets,
- add future surfaces without rewriting the whole app.

## Repository shape

At a high level, the repo currently centers around:

- `shared/`  
  Core data models, entities, repositories, and business/domain logic.

- `composeApp/`  
  Shared Compose UI, navigation, screen structure, and presentation logic.

- `androidApp/`  
  Android entry point and platform-specific wiring.

- `server/`  
  Ktor-based remote/sync-oriented backend work.

- `iosApp/`  
  iOS scaffold.

The former website is archived under `.codex/archive/website` and has no active build/deployment workflow.

## Layering intent

### 1. Data / persistence layer
Responsible for:
- entities,
- database access,
- local persistence shape,
- repository implementations,
- serialization/storage details,
- platform-agnostic persistence logic where possible.

This layer should not know about screen composition details.

### 2. Domain / application logic
Responsible for:
- use-case-like operations,
- business rules,
- object relationships,
- transformations between raw storage and app behavior,
- consistency rules.

This layer should not depend on visual presentation.

### 3. Presentation layer
Responsible for:
- navigation,
- screen state,
- UI orchestration,
- layout scaffolding,
- user interaction handling,
- platform-aware presentation decisions.

This layer may call into domain/data logic, but should avoid becoming the place where the product rules secretly live.

### Editor and aggregate writes

- Note text and metadata patches load the current row inside the writer transaction. Shared
  `NoteEditController` keeps per-item drafts, coalesces writes, and retains failed text for retry
  across Notes route changes. Drafts are in memory; abrupt process termination is not draft recovery.
- Track check-ins and medication joins commit together. Review completion commits its reflection,
  review row, and optional check-in together. Current saves append check-ins. The agreed target
  is separately editable timestamped check-ins with derived daily summaries; editing and summary
  aggregation are not implemented by the atomic-write fix.
- Parent deletion preserves children and detaches their Project, Area, and parent pointers in
  the same transaction. Pointer changes reconcile only their matching membership edges; independent
  graph memberships remain. Surviving children can be reassigned.
- Protocol session drafts belong to the root presentation lifetime and carry an explicit history
  ID. End saves notes to that history before clearing; switching runs saves the previous draft.
  Failed saves retain the session for retry. Drafts do not provide process-crash recovery.
- A Person's important date lives in `PeopleMetadata.importantDateEpochMs`. An actionable follow-up
  is a canonical Task connected by a directed `FOLLOW_UP` relation; its due date belongs to the Task.
  Rescheduling reuses the active Task; clearing archives it, preserving history. Completed Tasks
  are retained, and a subsequent follow-up creates a new Task. Ambiguous legacy Person `dueAt`
  values remain preserved and are not interpreted as either date role.
- One shared local-date signal switches existing Today queries across midnight or device timezone
  changes, checking the device clock while subscribed. The supported refresh bound is about one second.

### Analytical and time snapshots

- Insight peak hours use `-1` for no eligible activity; `0` means genuine midnight activity.
  Tied nonempty histograms choose the earliest hour. Missing comparison groups and nonfinite
  comparison results produce a zero delta rather than leaking NaN/Infinity into presentation.
- Insights, time architecture, and dashboard eligibility accept a reference instant and timezone
  for deterministic tests. Time architecture retains rolling 7/30/120-day horizons (inclusive),
  not calendar weeks/months/semesters. Today membership comes from the explicit Today payload.
  The monthly reset is the first day of the next local calendar month, using the same reference
  instant as the snapshot. Forgotten-wisdom eligibility is separate from randomized selection.

## UI structure intent

The UI is moving toward a clearer three-part structure:

### AppShell
Owns:
- persistent chrome,
- shell-level responsive behavior,
- route host placement,
- shell overlays,
- global header/sidebar behavior.

### ScreenScaffold family
Owns:
- per-screen page structure,
- titles and header slots,
- content insets,
- width constraints,
- scrolling rules,
- optional multi-pane layouts.

### Screen content / route composables
Own:
- state gathering,
- feature-specific rendering,
- small local interactions,
- wiring blocks together.

They should not all reinvent layout, spacing, header behavior, and shell integration from scratch.

The default Dashboard presentation is `AtlasDashboardRoute`. Its pure `buildAtlasSnapshot`
projection reads canonical Nodes, excludes archived/deleted items and uses the same direct
Area assignments as current DAO collections. It does not infer missing inheritance, write
membership, or replace the D04 migration contract. Projects remain outcome containers and
Areas remain ongoing responsibilities. Existing configured Dashboard blocks have a separate
modules view; their persisted layout JSON is untouched.

`App` owns the preview selection and uses the existing detail navigation contract when the user
opens a full editor. A wide preview reserves content width; narrow previews cover the content
pane. Notes workspace previews share `ItemPreviewPane`. Markdown editing uses `noteEdits` and
the existing field-specific save command; no alternate document store is introduced. Native
back events, Escape and mouse back close the preview before leaving its context.

Task-list presentations in Command, Inbox, Today, and Archive reuse `TaskRow` for titles,
metadata, open semantics, mouse context menus and keyboard activation. Views still own their
actions; compact rows wrap actions below the title. The All Tasks master-detail table retains its
column layout and selection contract rather than forcing it into a summary row.

## Product model direction

TajsOS is trying to stay built around a small set of connected life objects rather than a million disconnected feature silos.

Core objects include ideas like:
- inbox captures,
- tasks,
- notes,
- records,
- projects,
- areas,

with cross-cutting layers such as:
- relations,
- reminders,
- schedules,
- review/tracking surfaces.

The architecture should reinforce this shared ontology rather than encourage every new feature to invent its own standalone mini-database and UI universe.

### Agreed target contracts

These directions guide incremental work; they do not describe every current query or writer.

- **Hybrid ownership:** a shared Node core plus typed facets, with one authoritative owner per
  logical field is the investigation direction. Review the actual field-owner matrix, writers,
  readers, mirrors, compatibility paths and proposed transitions **before authority changes or
  migrations**. Preserve canonical IDs, specialist workflows and unknown metadata; no blanket rewrite.
- **Membership:** Tasks inherit their Project's Area unless explicitly overridden with an Area
  or explicit no Area. Persist typed INHERIT / EXPLICIT_AREA / NO_AREA, not a metadata flag, and
  centralize effective resolution across SQL, lists, filters and counts. Legacy null assignments
  are ambiguous; document migration effects and preserve raw data. Project deletion must retain
  valid inherited effective Areas explicitly on surviving Tasks, preserving overrides/NO_AREA.
  Current pointer detachment does not yet implement that inheritance refinement. Explicit domain
  assignments take priority; heuristics suggest or infer only for unclassified items.

- **Time:** daily/weekly/monthly recurrence follows calendar rules, retaining original anchors
  and appropriate timezone semantics. Clamp short months without anchor drift, shift nonexistent
  times by the gap duration, and choose one first overlap occurrence. Date-only, zoned calendar,
  elapsed-duration and imported RFC policies stay separate. Preserve legacy interval meanings;
  imported invalid recurrence instances skip under their own rules. The current ICS importer does
  not expand or retain recurrence sets; this is future work, not current RFC compliance.
- **Observations:** Track retains timestamped check-ins edited by ID, with daily projections
  selecting latest observed values per metric by observation time. Omission and explicit clearing
  are distinct; editing must not silently change observedAt. Medication observations require
  explicit recorded states and stable medication/dose identities. Sparse Reviews cannot erase
  medication evidence; no automatic historical deduplication.
- **Identity:** a local Profile exists by default (Operator); an optional remote Account is a
  separate identity. Local operation must not require remote account creation.
- **Durability:** development profiles may be disposable. Protect real user data before public
  release. Current recovery files remain private and scoped; sanitized exports are separate work,
  and complete portable archives come later. Private URLs/credential-bearing content remain
  sensitive after token redaction. Review a versioned manifest covering asset integrity, portable
  settings, restore limitations and target reauthorization before full portability; do not assume
  arbitrary cross-database merging.
- **Future synchronization:** local-first, initially one owner across devices, with eventual
  direct/self-hosted sync. Cover reasonably portable data, attachments, and meaningful preferences.
  Managed hosting and collaboration come later. Final encryption/key-recovery architecture is
  undecided; E2EE is not a current guarantee. The experimental server is not production-ready sync.
  Its current sync working set is in memory and belongs to one installed application instance.

The accepted decision registry and outstanding implementation choices are in
[the audit decision record](.codex/docs/AUDIT-DECISIONS.md).
The [actual field-owner matrix](.codex/docs/FIELD-OWNERSHIP.md) and
[refined implementation contracts](.codex/docs/IMPLEMENTATION-CONTRACTS.md) are review artifacts;
they do not change current persistence authority.

### Current domain read contract (D05)

`NodeWithPin` loads `item_domains` through a Room relation on all, Project and Area projections.
`DomainLensQueries.membership` resolves every explicit domain, including non-primary assignments.
Any stored assignment suppresses heuristics; unknown domain keys remain stored and suppress inference,
while recognized assignments on the same item remain usable. With no rows, Finance/Health retain
maintenance-type, tag, title/content and note-type inference. Removing the final assignment restores
this fallback; there is no persisted explicit opt-out from all inferred domains.

Finance/Health actions, knowledge, deadlines and maintenance buckets use the same resolver, and
screen counts derive from those filtered lists. Vaults Health Reference uses the same knowledge query;
its legacy `health_reference`/`vault_medical` tags and insurance keyword are retained in shared
Health fallback signals (unclassified insurance can infer both Finance and Health). Maintenance now accepts all shared signals, including
tags and keywords, rather than only maintenance types. Inferred results carry a localized label.
Notes uses these memberships for filters and labels, supports multiple memberships, and maps Education
to Study. Finance and Relationships are also filterable. Personal/Work and unmatched Study keyword
buckets remain local Notes groupings for otherwise unclassified notes; Notes health membership now
uses the shared Health signals rather than its former broad `med` substring rule.

The Education and Relationships screens remain specialist Study/Person views, not general lists of
all domain-assigned objects. This change does not invent heuristics or generic lens UI for them.

The assignment table was already the typed aggregate read source. Area `associatedDomains` metadata
continues to be a legacy writer/mirror, not an additional membership read source and not child-domain
inheritance. Its delete-and-rebuild synchronization can still replace table assignments when Area
metadata is saved. Final metadata/table conflict ownership and migration remain under D10; no writer
or stored data is migrated here. Domain inference is read-only.

## Architectural constraints

### Prefer explicitness over magic
Typed structures and clear boundaries beat hidden behavior.

### Prefer evolution over rewrite
Improve the current system in-place when possible.
Do not blow up stable foundations for aesthetic reasons.

### Prefer shared primitives over duplicated flows
If multiple screens keep reinventing the same structural pattern, extract the pattern.

### Avoid speculative abstraction
Do not introduce layers just because “large apps usually have them.”

### Keep platform-specific code where it belongs
Platform glue belongs in platform modules, not leaked everywhere.

## What good architectural change looks like

A strong architectural PR usually:
- removes duplication,
- clarifies boundaries,
- improves naming,
- reduces accidental complexity,
- preserves or improves behavior,
- makes future work easier without making current work harder.

## What bad architectural change looks like

A weak architectural PR usually:
- adds indirection without payoff,
- renames everything while solving nothing,
- introduces generic helpers nobody can reason about,
- mixes UI, domain, and persistence concerns more than before,
- optimizes for theoretical scale while hurting current clarity.

## Documentation rule

When architecture changes materially, update:
- `README.md` if the high-level story changed,
- `AGENTS.md` if contributor/agent guardrails changed,
- this file if boundaries or structural intent changed,
- `ROADMAP.md` if priorities shifted.

## Final principle

TajsOS should feel engineered, not accidental.

The architecture is successful when it gives the project room to become more ambitious without becoming more chaotic.
