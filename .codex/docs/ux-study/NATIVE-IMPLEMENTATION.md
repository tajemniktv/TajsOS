# Native Life Atlas

Implemented directly in the experimental Android/Desktop app on 22 October 2026, following
the owner's selection of Life Atlas visuals and Connected workspace previews. This replaces
the default dashboard presentation; it is not an opt-in experiment or another web frontend.

## Functional changes

- The overview reads actual Nodes: Areas, direct Project/item counts, latest updates, dated
  tasks and recent Notes/Records. Archived and deleted items are excluded. Capped lists have
  full-list actions. The time used for overdue labels refreshes each minute.
- Area homes lead with Projects. Project homes put tasks and knowledge together, with
  contextual creation. Creating a Project, Task or Note awaits persistence, prevents duplicate
  submissions, keeps the title on failure, supports Enter/IME submission and opens the new ID.
- Opening a Note/Record preserves the current page in a preview. Wide windows reserve a side
  pane; narrower windows cover the content pane. Close, Escape and native back are wired.
- Opening a note editor uses the canonical NoteDetail route. The old Notes query route remains
  accepted for compatibility. Editing goes through the existing field-specific `noteEdits`
  controller, including optimistic text, autosave, retry and in-memory draft retention.
- The Markdown source editor offers headings, bold, lists, quotes and fenced code, with a
  bounded native preview. Formatting preserves unselected text; line formatting starts at the
  line boundary. This is not a complete CommonMark implementation or a new document store.

## Structural and visual changes

My space, Areas, Projects and Notes lead navigation. Space → Area → Project breadcrumbs expose
existing ownership. Projects and Areas have readable home headings and scoped creation actions;
secondary details sit behind an expander. Existing work, notes, activity, files and review tabs,
configured Dashboard modules, and specialist destinations remain available.

Shared light/dark surfaces follow the Atlas palette, with evergreen as the default and a
selectable Settings accent. Saved appearance preferences still win. Outfit headings now have
explicit sizes and line heights; previously unspecified styles collapsed to body size. The
shell prioritizes the current location and actions, removes the duplicate greeting/protocol
banner and decorative mode pulse, and keeps controls reachable. Desktop capture uses the
sidebar; note connections use the header, eliminating overlapping floating buttons.

No Room schema, item identity, field authority or persisted layout JSON changed. Area membership
continues to use direct assignments, matching current DAO collections. Missing inheritance is
not invented. The D04 typed hierarchy decision remains open.

## Validation

The combined build completed successfully:

```powershell
.\gradlew.bat :shared:jvmTest :composeApp:jvmTest :server:test :androidApp:lintDebug :androidApp:assembleDebug :composeApp:createDistributable --console=plain
```

After adding true wide/narrow viewport coverage, `:composeApp:jvmTest` was rerun successfully.
Final XML results: **545 shared + 120 Compose + 9 server tests = 674 passing**, no failures,
errors or skipped tests. Android lint completed with six warnings: four dependency update
notices, DataExtractionRules, and ObsoleteSdkInt. Android debug assembly and desktop packaging
passed. No dependency, manifest backup-policy or SDK cleanup was folded into this redesign.

`AtlasAppFlowTest` uses the actual App, navigation, ViewModel, Room and save controller with
an isolated in-memory database. Both 1440×900 and 1024×768 flows cover Space → Area → Project →
preview → editor, persisted Markdown changes, preserved Project/Area assignments, creation
inside a Project via IME, and access to the existing Dashboard modules. At 1440 px it also
asserts the Project remains visible beside the preview. The test host's viewport is explicitly
configured; changing only the content's requested size does not resize that viewport.

Component checks cover canonical IDs, area count formatting, a 360 dp overview, Escape dismissal,
and the editor at 130% text scale. Pure tests cover archive/deletion exclusion, deadline order,
direct membership and source-preserving formatting.

### Rendered native evidence

These are actual Compose renders with isolated test fixtures, not screenshots of the user's
database or an interactive OS window:

- [Space overview, 1440 px](native/space-home-app.png)
- [Project home, 1440 px](native/project-home-app.png)
- [Project and note preview, 1440 px](native/project-preview-app.png)
- [Preview at 1024 px](native/project-preview-app-narrow.png)
- [Full note editor](native/note-editor-app.png)
- [Editor preview at 130% text](native/note-editor-large-text.png)

The packaged desktop app was installed to `%LOCALAPPDATA%\Programs\TajemnikTV\TajsOS`.
All 270 installed files matched the distribution by SHA-256. The actual TajsOS window process
was verified running and responsive separately from its launcher process. The app was left
open for use. Automatic approval review blocked removal of the task-created installation
backup, which remains alongside the installation.

## Remaining acceptance and scope

Rendered tests and a responsive process do not establish physical keyboard, mouse, Android
back/IME, screen-reader or human usability acceptance. Those remain hands-on checks. The
Markdown renderer is intentionally bounded. Specialist screens retain older presentation and
can be refined incrementally after using this connected flow.

Audit F15/F19 are partially addressed, not closed wholesale. Global capture acknowledgement
(F36), Today semantics/time buckets (F37), Finance aggregate scope (F38), and the remaining
specialist-screen findings retain their existing IDs and open status in [AUDIT.md](../AUDIT.md).
