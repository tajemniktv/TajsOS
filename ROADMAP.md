# TajsOS Roadmap

This roadmap is directional, not contractual.
TajsOS is still experimental, so priorities may shift when the product becomes clearer.

## Current product direction

TajsOS is moving toward a cohesive local-first system for:
- capture,
- execution,
- knowledge,
- review,
- life-domain organization,
- lightweight insight.

The goal is not maximum feature count.
The goal is a system that feels coherent, deliberate, and satisfying to operate.

## Current priorities

### 1. Foundation before expansion
- strengthen core architecture boundaries
- reduce ad hoc screen structure
- improve consistency of state, layout, and interaction patterns
- keep the domain model coherent

### 2. Polish a small number of core flows
Priority depth over breadth, especially around:
- dashboard / now surfaces
- notes
- tasks
- capture / inbox
- detail flows

### 3. Platform focus
Primary focus:
- Android
- Desktop

Secondary / later:
- web
- iOS
- richer sync and integrations

## Near-term themes

### Product
- make TajsOS feel more like one operating system and less like several disconnected tools
- sharpen the distinction between core objects and support layers
- keep domains/lenses intentional rather than incidental

### UX / UI
- strengthen shell + scaffold consistency
- improve responsive behavior across mobile and desktop
- refine greeting / briefing / dashboard-like entry surfaces
- keep the visual identity tactile, high-end, and system-like

### Data / architecture
- investigate shared Node core and typed specialized owners; review the actual field-owner matrix
  and proposed transitions before authority changes or migrations
- reduce overloaded generic structures where they hurt clarity
- preserve local-first behavior as a default assumption
- keep cross-cutting layers like relations, schedules, and reminders first-class
- plan typed INHERIT / EXPLICIT_AREA / NO_AREA membership with centralized effective resolution,
  documented legacy ambiguity, and effective-Area preservation during Project deletion
- prioritize explicit domain classification over heuristic fallback
- add original-anchor calendar recurrence with short-month clamping and defined DST behavior;
  retain elapsed legacy meanings and separate imported RFC semantics
- add ID-based check-in editing and latest-observed-per-metric daily summaries, distinguishing
  omission from clear and preserving stable medication/dose observation identity
- protect real user data before public release; development profiles may remain disposable

### Agreed workflow and scope
- support quick Inbox capture and direct structured creation without mandatory triage
- experiment with calmer fresh-profile Dashboard defaults: capture, next actions, upcoming commitments;
  preserve all existing customization and evaluate narrow/wide task flows before adoption;
  do not remove functionality merely because there are many blocks
- retain Saved Views persistence groundwork; defer UI until shared query/filter/ownership semantics settle
- preserve calendar ICS and Android sharing; defer a broad connector ecosystem
- keep private, clearly scoped recovery separate from sanitized sharing exports; complete portable
  backups require a reviewed versioned manifest with asset integrity, portable settings, restore
  limitations and platform reauthorization; arbitrary dataset merge is not assumed
- keep the default local Operator Profile separate from any optional remote Account
- pursue direct/self-hosted synchronization eventually, single-owner multi-device first, including
  reasonably portable attachments and meaningful preferences; encryption/key recovery remains undecided
- defer managed hosting, collaboration, and formal release/signing/support policies

These are accepted directions, not a shipped-feature list. See
[the audit decision record](.codex/docs/AUDIT-DECISIONS.md) for the stable D01–D20 mapping and
remaining implementation choices.
The [field-owner matrix](.codex/docs/FIELD-OWNERSHIP.md) and
[refined contracts/archive design](.codex/docs/IMPLEMENTATION-CONTRACTS.md) provide the review
baseline; authority migrations and experiment adoption have not been authorized by those drafts.

### Quality
- improve documentation discipline
- add tests where logic is brittle
- improve performance in high-frequency flows
- reduce accidental complexity

## Not a priority right now

These are not “never”, just not the center of gravity right now:
- feature spam for the sake of feature count
- broad enterprise/team collaboration features
- premature settings explosion
- over-designed sync/server systems before the local model is solid
- flattening the product into a generic productivity clone

## How to read this roadmap

If a proposed change:
- improves coherence,
- sharpens core flows,
- strengthens foundations,
- supports Android/Desktop quality,
- and fits the product identity,

it is probably in bounds.

If it mainly adds novelty, complexity, or fragmentation, it is probably out of bounds.
