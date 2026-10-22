# Implementation brief: dependable overview and low-friction actions

**Native follow-through:** The owner subsequently selected Life Atlas with contextual previews and authorized direct changes in the experimental app. See [native implementation and validation](NATIVE-IMPLEMENTATION.md). The original exploration and recommendations below are historical.


This is the bounded production follow-through for the [UX study](README.md). It is a proposed sequence, not an implementation status. The study itself changes no production source, public API, Room schema, mode preference or shipped design token.

## 1. Capture acknowledgement and draft ownership — F36, related F13

**Functional:** Move capture draft/submission state to the existing root presentation lifetime. Preserve text, selected kind, Project, Area, recurrence, reminder, source context, sticky state and decision category. Keep quick Inbox capture and direct structured creation. Add one result-bearing submission entry point using the existing repository/command writes, returning the created kind and ID only after persistence succeeds.

Use explicit editing/saving/failed state. Reject blank input, suppress duplicate submissions while saving, and preserve the submitted draft through failure. Dismiss or clear for multi-capture only after success; refocus an empty field after a successful multi-capture. Closing a dirty capture retains its draft. Prevent dismissal while its save is pending; do not cancel a database write by closing the overlay. Failed writes expose a localized retry action.

**Interface change:** Replace `CaptureSheet`'s fire-and-forget ten-argument callback with a capture draft/state plus submit event. Extend the existing creation commands with awaited results; retain compatibility wrappers for unaffected callers. Do not simply substitute `addNodeForResult`: its current parameter set omits recurrence, reminder, context, sticky and decision-category fields carried by `addNode`. No second persistence path, schema or portable-identity contract is introduced.

**Acceptance:** Inject a repository failure for Inbox, Task and Project creation; no success/dismissal occurs, every draft field survives, and a retry produces one canonical item. Test double activation, voice-result handling, multi-capture, route switches, Enter/IME action, Escape, focus restoration and backing out while saving. Crash recovery is not implied by an in-memory draft controller and must be separately specified if requested.

## 2. Honest and actionable summaries — F19 additions, F38, F15

**Functional:** Remove the unconditional Track bio/sync status until a real state source exists. Replace Health's title-only item lists with references containing canonical IDs/kinds and route them through the existing detail navigation contract. Reuse `TaskRow` for task actions; use existing note/record navigation for other kinds. Never recover an ID by matching its displayed title. Show all items, or label the preview size and provide a complete filtered collection.

Compute Finance-specific summary counts from the same domain-filtered input as its queue, using the existing explicit-membership resolver. A global warning may appear only in clearly labeled global context. Maintain F16's resolved removal of invented currency/confidence values. Do not add an amount schema or infer money values from titles.

Label heuristic weighted counts as derived workload indicators if retained; expose what contributes to them. Prefer dated facts and unknown states on the whole-life home. Unknown data is neither a zero nor a negative judgment. “Last observed” must carry its observation date, not merely the date the screen was opened.

**Acceptance:** Repeated titles still open different IDs correctly; Health item nine is reachable; task completion and edits appear in domain lists without duplicate stores. A Health-only overdue item cannot increase a Finance-specific metric. Multiple explicit memberships continue to work. Missing or old check-ins cannot display current wellbeing or simulated sync activity.

## 3. Today meaning, navigation and keyboard — F37, F19

**Structural:** Keep explicit Today selection separate from deadlines. Use plain labels: Chosen for today, Due today, Overdue. Retain existing route aliases and identities while making their meaning consistent. Preserve Today pin ordering; a top-three preview must say that it is a preview and link to the whole list. Provide a meaningful add/select action in the empty state.

**Functional:** Derive deadline buckets from the existing current-date/time signal and current timezone. Due today uses local calendar-day boundaries; a task due tomorrow morning is not due today merely because it falls within 24 hours. Overdue timed tasks refresh without unrelated data writes; date-only scheduling semantics remain governed by the existing schedule contract. Do not alter recurrence/DST/field authority as part of this UI repair. Where the current model cannot distinguish date-only meaning safely, record the limitation under F06 rather than guessing.

Use shell-owned keyboard handling for Ctrl/Cmd K search and Ctrl/Cmd N capture. Only display shortcuts that exist on the current platform. Focus the opened input, preserve editor-native shortcuts, and return focus to the trigger or surviving item after dismissal. Avoid a new parallel command system for these two actions.

**Acceptance:** Fixed-clock tests cover overdue, today, tomorrow within 24 hours, midnight/timezone changes and unchanged task subscriptions. UI tests cover more than three selected items, empty state, a task both selected and overdue, browser-like back/forward behavior, collapsed navigation, child actions that do not accidentally open rows, and focus recovery.

## 4. Recommended home slice after design selection — F15 / D19

**Visual:** Translate Life atlas into the current Compose shell/theme/scaffold, with a continuous area overview and a secondary commitment list. Use the workspace's contextual inspector on wide screens; narrow screens use the existing detail route/sheet conventions. Preserve the existing native Windows frame and caption controls. Do not embed this browser prototype in the app or introduce a web rendering/runtime dependency.

**Data:** Build summaries over existing Areas, Projects, canonical items and typed observations. Work & craft and People are user-life-area examples, not new `DomainKind` enum values. Do not silently collapse Areas into the four built-in domains. Reuse effective membership/read projections; proposed field-authority changes still require D10 review. No arbitrary “life health” score or generated advice is part of the first slice.

**Compatibility:** Only confirmed new Profiles or explicit owner opt-in may receive the candidate. Preserve current mode/layout JSON byte-for-byte, including unsupported values and nulls; provide a reversible selection. Empty Nodes or missing layout JSON are not enrollment signals. Do not remove specialist workflows, routes or customization to make the overview fit. Update `DESIGN.md` only after an identity is selected.

**Native acceptance:** Evaluate an empty Profile, the same populated fixture, and a dense Profile on actual Desktop and Android. Use 1440×900 and a narrow desktop window, plus 360dp Android width, keyboard/mouse/touch, large text, focus and screen-reader checks. Measure task success, actual navigation actions and observed confusion. Contrast/readability must be checked in rendered Compose, not inferred from this browser study. Retain unmet gates explicitly.

## Validation and integration

For production slices, run the relevant focused regressions first, then shared/Compose JVM tests and Android assembly/lint. Run Desktop packaging when the shell changes. Reuse caches and existing build directories. Validate native interactions in the resulting build; compilation alone does not satisfy the above acceptance criteria. Install validated desktop changes per repository instructions, preserve unrelated work, commit coherent validated slices locally, and do not push without authorization.

Independent corrections in slices 1–3 can precede a home redesign. Slice 4 depends on the owner's concept choice and native evaluation; the study recommendation itself does not resolve that product decision.
