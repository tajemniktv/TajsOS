# TajsOS whole-life UX study

**Native follow-through:** The owner subsequently selected Life Atlas with contextual previews and authorized direct changes in the experimental app. See [native implementation and validation](NATIVE-IMPLEMENTATION.md). The original exploration and recommendations below are historical.


**Design exploration, not a shipped app or a replacement frontend.** Reviewed against production `dev` at `973cb021` on 22 October 2026. The owner requested desktop priority, a home view describing the state of their life, and exploration of a full redesign/new identity. The study does not select a production default.

Open [the interactive comparison](index.html). Each concept contains an overview, five life areas, commitments, knowledge, Inbox, search, capture, and connected item details. Use **Walkthrough** for the comparison tasks, a simulated save failure, enlarged text, and sample reset. The data is fictional. Edits live in this browser tab's session storage only; no application database, account, analytics or external service is connected.

For the most reliable preview, serve the repository root on loopback:

```powershell
python -m http.server 8765 --bind 127.0.0.1
```

Then open `http://127.0.0.1:8765/.codex/docs/ux-study/index.html`. The two Outfit fonts are referenced from the existing Compose resources; keep the study inside the checkout. There is no npm install, framework, production web target or KMP build dependency. The former website remains archived.

## The three concepts

| | Life atlas | Personal journal | Connected workspace |
| --- | --- | --- | --- |
| Core question | What is the latest picture across my areas? | What has been happening in my life? | What is the state, and where is its working context? |
| Structure | Continuous area ledger; commitments to the side | Dated, linked passages; upcoming items alongside | Compact area table; persistent navigation; record inspector |
| Visual identity | Cool mineral surfaces, evergreen ink, Outfit | Porcelain blue, indigo ink, Georgia headings and Outfit text | Slate surfaces, subdued blue, Segoe UI |
| Base tokens | Canvas `#F2F5F3`; surface `#FFFFFF`; ink `#203B36`; muted `#5E7069`; accent `#236B5D`; line `#D9E2DC` | Canvas `#F3F5FA`; surface `#FFFFFF`; ink `#283650`; muted `#626E83`; accent `#575F97`; line `#DBE0EB` | Canvas `#222A33`; surface `#29333E`; ink `#E3EAF1`; muted `#A6B4C3`; accent `#A1C5E2`; line `#3B4856` |
| Deliberate tradeoff | Strong overview, less space for dense work | Readable context, more scanning and scrolling | Efficient inspection, more visual density |

The colors and serif experiment are proposal-local exceptions for the expressly requested identity exploration. They do not amend `DESIGN.md`. All concepts retain item identity and use the same underlying fixture; they do not create three competing domain implementations. Titles, source dates, missing information and linked records are primary. No progress rings, invented life scores, simulated sync status or financial totals are presented as measurements.

```text
Life atlas                 Personal journal              Connected workspace
navigation | overview      top navigation                navigation | overview
           | area ledger   dated linked passages | week             | area table | context
           | changes       area context           | notes           | work items | inspector
           | commitments   direct item links                         | changes
```

The initial review removed an explanatory filler paragraph, a duplicate date, and an oversized mobile action that wrapped into four lines. The resulting mobile action sits below the heading. Desktop inspector behavior intentionally differs between concepts, while storage and actions are shared. Android-sized layouts use a bottom navigation bar and a menu for all areas.

## What is real in this prototype

- Capture supports a focused input, optional type/area, pending state, explicit failure/retry, and draft retention on Escape or dismissal. Retry inserts one item; a failed operation inserts none.
- Search finds title/body/area content. Captured items are searchable; Inbox conversion retains the same synthetic ID. Task completion is reversible.
- Detail edits update the same object everywhere it appears. Linked items open their canonical record, and closing returns to the domain or collection.
- Chosen-for-today, due-today and overdue filters remain distinct. The fixed study date is **22 October 2026**; this is not a live clock or recurrence simulation.
- Completing the sample renewal or review changes its matching overview summary. Other summary sentences are authored fixture content with explicit sources; this study does not implement a general narrative-generation engine.
- Ctrl/Cmd K opens search; Ctrl/Cmd N opens capture. Dialogs use native browser focus containment. A 125% text setting is available in the study controls.

Not represented: every specialist production route, mode customization, database persistence, real calendar import, attachments, device sharing, sync, full Track editing, error recovery for every kind of write, or operating-system accessibility behavior. An edited detail form is committed with Save changes; closing/cancelling that form discards its unsaved edits. Only **capture** drafts are retained across dismissal/reload in this study.

## Outcomes and next implementation slice

See [evaluation](EVALUATION.md) for the recommendation, observed tradeoffs, screenshots and explicit acceptance boundaries. See [implementation brief](IMPLEMENTATION-BRIEF.md) for repair ordering, interfaces, compatibility and tests. New defects and continuing UX concerns are consolidated into [the existing audit](../AUDIT.md#whole-life-ux-review--22-october-2026); historical resolved findings remain resolved.

The recommended direction is **Life atlas**, borrowing the workspace's context-preserving inspector for desktop details. This is a design recommendation, not evidence of user preference or authorization to replace existing layouts. The next production slice begins with capture reliability and honest/actionable summaries; the home redesign remains opt-in until the owner chooses the direction and the native workflow evaluation passes.

## Reproduce browser validation

`validate-browser.mjs` contains the interaction scenarios and layout inspector used through the available CUA browser runtime. It does not launch a second browser or install packages. After obtaining `tab` through `cua.createBrowserTab`, import the module in the CUA JavaScript session and run `validateConcept` for each concept. Supply an assertion callback that throws on failure and a screenshot callback using `tab.getScreenshot()`. Then run `validateResponsive` with the documented browser viewport capability and a results array; it covers 1440×900 and 360×800. Reset the viewport override after validation.

The [evidence manifest](evidence/validation.json) records the executed checks. Layout checks inspect overflow, unnamed controls and focus/route outcomes; they are not screen-reader certification or a human usability score. Native Android/Desktop checks remain a separate acceptance gate.
