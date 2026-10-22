# TajsOS

## Introduction

**TajsOS** is a local-first personal operating system for life, projects, thoughts, execution, and
insight. It is not necessarily for ADHD brains, but it is designed with neurodivergent brains in
mind.

### Application identity

The application ID and source package root are `com.tajemniktv.tajos`.
Android treats this as a separate app from the previous ID; existing Android app data is not
automatically transferred. Desktop data remains in the existing TajsOS data directory.
Firebase builds require a `google-services.json` downloaded for the new Android registration,
including the `GOOGLE_SERVICES_JSON` repository secret when configured. Do not relabel the old
Firebase client configuration. The public CI placeholder is only for build checks.

### Features

- a **Life Atlas overview** of your areas, upcoming commitments and recent knowledge,
- a **knowledge layer** for notes, records, and reference,
- a **project/life manager** for keeping different domains organized,
- an **insight layer** for lightweight patterns, reviews, and self-understanding.

---

### Core model

The app is built around a small set of shared life objects that can still stay connected:

- **Inbox captures** for fast unstructured intake
- **Tasks** for execution
- **Notes** for durable knowledge and reference
- **Records** for chronological reflections, logs, and observations
- **Projects** for outcomes
- **Areas** for ongoing responsibility
- **Relations, schedules, and reminders** as shared layers across the system
- **Focus, review, and tracking data** as read models over shared life objects

Instead of splitting everything into isolated tools, TajsOS tries to make them work as one system.
Quick Inbox capture and direct structured creation are both supported workflows; there is no
mandatory Inbox detour for a new Task or Note.

### Using your space

The dashboard opens Life Atlas. Open an Area to see its Projects and directly assigned items;
open a Project to work with its tasks, notes, records, files and activity. Breadcrumbs show the
path back through Area and Space. These are views over existing relationships, not filesystem
folders or a new storage hierarchy. The configured block dashboard remains available through
**Dashboard modules**, and specialist destinations remain in navigation.

Notes and records open in a preview while preserving the originating screen. On wide desktop
windows the preview sits alongside the page; narrow windows use the full content pane. Choose
**Open note editor** to write in the full note screen. It supports Markdown source and a preview
of headings, bold, lists, quotes and fenced code. Existing note autosave, failure/retry and
in-memory draft retention still apply. **Details & connections** exposes organization,
attachments and the other existing note tools. This is a bounded Markdown renderer, not full
CommonMark or a rich-text document migration.

The default appearance uses mineral light surfaces, evergreen accents and Outfit typography.
Previously saved light/dark and custom accent choices remain respected.

### Local persistence shape

The local model now keeps a compatibility `NodeEntity` spine for the current app shell, while moving
deeper behavior into typed companion tables instead of growing one giant nullable row.

- `InboxEntryEntity` stores raw capture before triage.
- `NodeEntity` remains the shared local identity row for task/note/record/project/area items.
- Typed companion tables (`TaskFacet`, `NoteFacet`, `RecordFacet`, `ProjectFacet`, `AreaFacet`)
  hold object-specific state.
- `RelationEntity`, tags, attachments, and domain assignments stay cross-cutting and first-class.
- `ScheduleEntryEntity` stores time-supporting structure with epoch-based local date support instead
  of expanding string-matched date logic.
- `RichContentDocumentEntity` provides optional long-form/structured bodies without turning the whole
  ontology into generic blocks.
- Saved Views have persistence groundwork over typed shared objects; their UI is deferred until
  query, filter, and field-ownership semantics are settled.

This keeps the ontology small, typed, and local-first while still leaving room for richer
knowledge, review, and planning surfaces.

---

## Current status

TajsOS is in a **highly experimental** stage and the product, architecture, and UX may still change
significantly.

Development profiles may be disposable: unsupported schema upgrades can reset local data.
Private recovery exports cover Room data, with external attachment bytes and device settings
outside their scope. Complete portable backups and separate sanitized sharing exports are future work.

Deleting a parent preserves its children and detaches their membership pointers. Person important
dates are separate from actionable follow-up Tasks. Protocol session notes save to their specific
history entry and can be read in Session history; failed saves retain the current draft for retry.
Unsaved drafts are held in memory and do not provide crash recovery.

### Current priorities

- Android
- Desktop

Other platforms and integrations may be explored later, but Android/Desktop are the main focus for
now.

### Desktop mouse controls

Desktop surfaces now use a shared mouse interaction model:

- Left click: primary activation.
- Right click: context menu on major navigable shell/list/card items.
- Middle click: mirrors primary activation on navigable surfaces.
- Mouse back/forward buttons: wired into app navigation.
- The desktop header search entry opens global search by click or keyboard activation;
  compact layouts expose the same destination through a search icon.

Current limits:

- Forward navigation can only replay concrete routes (dynamic route patterns with unresolved
  placeholders are intentionally skipped).
- Context menus are currently focused on shared shell/navigation and high-traffic list/card surfaces
  rather than every form control.

---

## Documentation

- See [`ROADMAP.md`](./ROADMAP.md) for the phased roadmap.
- See [`AGENTS.md`](./AGENTS.md) for agent rules and project guardrails.
- See [`CHANGELOG.md`](./CHANGELOG.md) for release notes
- See [`CONTRIBUTING.md`](./CONTRIBUTING.md) for contributing guidelines
- See [`CODE_OF_CONDUCT.md`](./CODE_OF_CONDUCT.md) for code of conduct
- See [`DESIGN.md`](./DESIGN.md) for visual design principles
- See [`LICENSE.md`](./LICENSE.md) for license information

---

## Tech stack

- **Language:** Kotlin
- **App model:** Kotlin Multiplatform
- **UI:** Compose Multiplatform
- **Design system:** Material 3
- **Architecture:** pragmatic layered architecture
- **State management:** ViewModel + StateFlow + immutable UI state
- **Async:** Kotlin coroutines
- **Persistence:** Room + DataStore
- **Backend:** Ktor (for sync / remote features)
- **Build system:** Gradle Kotlin DSL

---

## Repository structure

```text
androidApp/   Android-specific app entrypoint
composeApp/   Shared Compose UI and navigation
shared/       Core data models, entities, repository, business logic
server/       Ktor backend for sync / remote features
iosApp/       iOS scaffold
```

The former website is archived under `.codex/archive/website`; it is not a current build or deployment target.

CI validates the KMP application on `dev` pushes and pull requests to `dev`/`main` when app or build
files change; manual runs also execute the Gradle checks. CodeQL analyzes Kotlin/Java and GitHub
Actions, including a weekly scan. Website builds, deployment, JavaScript/TypeScript scanning, and
website dependency updates are retired here; Dependabot maintains Gradle and Actions dependencies.

---

## Project stats

[![CI](https://img.shields.io/github/actions/workflow/status/tajemniktv/TajsOS/ci.yml?branch=dev&label=CI)](https://github.com/tajemniktv/TajsOS/actions/workflows/ci.yml)
[![Codecov](https://codecov.io/gh/tajemniktv/TajsOS/branch/dev/graph/badge.svg)](https://codecov.io/gh/tajemniktv/TajsOS)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/tajemniktv/TajsOS/codeql.yml?branch=dev&label=CodeQL)](https://github.com/tajemniktv/TajsOS/actions/workflows/codeql.yml)
[![Latest release](https://img.shields.io/github/v/release/tajemniktv/TajsOS?display_name=release)](https://github.com/tajemniktv/TajsOS/releases)
[![Last commit](https://img.shields.io/github/last-commit/tajemniktv/TajsOS)](https://github.com/tajemniktv/TajsOS/commits/main)
[![Open issues](https://img.shields.io/github/issues/tajemniktv/TajsOS)](https://github.com/tajemniktv/TajsOS/issues)
[![Open PRs](https://img.shields.io/github/issues-pr/tajemniktv/TajsOS)](https://github.com/tajemniktv/TajsOS/pulls)

![TajsOS repository stats](https://github-readme-stats.vercel.app/api?username=tajemniktv&repo=TajsOS&show_icons=true&hide_border=true&rank_icon=github)

![TajsOS top languages](https://github-readme-stats.vercel.app/api/top-langs/?username=tajemniktv&repo=TajsOS&layout=compact&hide_border=true)
