# Redesign evaluation

**Native follow-through:** The owner subsequently selected Life Atlas with contextual previews and authorized direct changes in the experimental app. See [native implementation and validation](NATIVE-IMPLEMENTATION.md). The original exploration and recommendations below are historical.


## Recommendation

**Continue with Life atlas for the whole-life home, and use the Connected workspace's inspector for desktop item context.** It makes the area-by-area picture explicit while retaining a direct path from a summary to its sources. Personal journal is a worthwhile optional briefing view, but its reading/scrolling cost makes it a weaker default for comparing several areas quickly.

This is an expert design judgment informed by rendered prototypes and scripted interaction checks. It is **not** a measured preference, a human usability score, or permission to replace an existing Profile's layout. The owner has asked to explore alternatives; their final identity choice remains open.

## Comparative observations

| Criterion | Life atlas | Personal journal | Connected workspace |
| --- | --- | --- | --- |
| Compare life areas | The five current-state rows share a clear visual alignment | Context is explicit, but distributed through passages | Compact columns make comparison quick; more table-like |
| See missing information | Learning's unknown state is visible as a peer of recorded states | Unknown learning progress appears later in the reading flow | Unknown state and update date remain separate columns |
| Understand provenance | Area → observation → related note | Direct links from the passage can shorten access | Area → observation in a contextual inspector |
| Act without leaving context | Centered details retain the area route behind them | Dialogs interrupt reading but keep the page | Side inspector provides the strongest spatial relationship |
| Narrow layout | Area rows stack naturally; commitments move below | Continuous reading remains comfortable, but longer | Table becomes a labeled list; density advantage narrows |
| Main risk | Area summaries could grow verbose or become an unexplained scorecard | Authored passages would need explicit evidence and update rules | Could drift toward a database tool and underplay whole-life understanding |

All three use 12 synthetic items: two active projects, five tasks, four notes and one dated observation. The due-today set is deliberately empty; selected tasks may be due tomorrow or have no deadline. Finances has no balances or spending data. Learning has one older note and no current progress record. The same records, IDs and actions serve every concept.

### Navigation actions exercised

| Task | Scripted path | Navigation actions, excluding typing |
| --- | --- | --- |
| Trace an observation | Home → Open Health → Tuesday check-in | 2 |
| Reach its context | Open Care notes from the check-in | 1 additional |
| Find a known item | Open search → enter “insurance” → open matching task | 2 |
| Capture from anywhere | Ctrl/Cmd N → enter text → Save | 2 |
| Recover a failed capture | Existing failure → Retry save | 1 additional, no retyping |
| Complete a commitment | Existing detail → Mark complete | 1 |

These are actions in a deterministic browser walkthrough, not user task completion times. Journal additionally offers a direct Tuesday check-in link on home; its natural path is one click. No human participants were observed, so no confusion rate, task-time improvement or satisfaction score is claimed.

## Verification

The browser scenarios cover domain/source navigation, connected records, route preservation, input focus through shortcuts, a simulated failed save and retry, one searchable insertion, Inbox-to-Task conversion, title/body editing, completion/reversal, summary refresh, Escape/draft preservation, and distinct chosen/due/overdue filters. The layout checks cover 1440×900 desktop, 360×800 narrow home/domain/capture, 125% text and a longer area title through the mobile menu.

The exact results are in [validation.json](evidence/validation.json). The checks completed without failed assertions. Inspected layouts had no horizontal overflow or unnamed main/header controls. Browser dialogs fit inside the narrow viewport. This is a focused semantic and geometry check, not a complete accessibility audit.

Issues discovered during the prototype's own validation were repaired: an initial home-render dispatch error, a mobile heading action squeezed into multiple lines, duplicate date copy, filler copy, and a skip-link interaction that would have conflicted with hash navigation. Two test-selector ambiguities were corrected by scoping to the detail dialog and the searchbox. These are prototype changes, not production bug fixes. The initial runtime error remains in browser history; the final validation interval has no new runtime errors.

### Remaining acceptance

- Production F36–F38 and the F19 additions remain open; the browser study demonstrates intended behavior, not repaired Kotlin paths.
- Current native Desktop and Android interaction were not exercised. Native computer control is unavailable in this session, and no Android device was connected during the audit. No production build or installed application was modified.
- Native large text, screen readers, physical keys, mouse/touch behavior and performance need fresh supported-target evaluation.
- The authored summaries demonstrate information hierarchy, not a general analytics/narrative engine. Additional data shapes, large real datasets and uncertainty rules need the bounded native implementation work in the brief.
- Existing Profile/layout preservation and a safe opt-in/new-Profile cohort remain D19 adoption requirements. There is no cohort/default mutation in this study.

## Screens

### Life atlas

![Life atlas desktop overview](evidence/atlas-home.jpg)

[Health](evidence/atlas-health.jpg) · [Connected record](evidence/atlas-detail.jpg) · [Recoverable capture](evidence/atlas-capture-failure.jpg) · [Narrow overview](evidence/atlas-mobile-home.jpg) · [Narrow Health](evidence/atlas-mobile-health.jpg) · [Narrow capture](evidence/atlas-mobile-capture.jpg)

### Personal journal

![Personal journal desktop overview](evidence/journal-home.jpg)

[Health](evidence/journal-health.jpg) · [Connected record](evidence/journal-detail.jpg) · [Recoverable capture](evidence/journal-capture-failure.jpg) · [Narrow overview](evidence/journal-mobile-home.jpg) · [Narrow Health](evidence/journal-mobile-health.jpg) · [Narrow capture](evidence/journal-mobile-capture.jpg)

### Connected workspace

![Connected workspace desktop overview](evidence/workspace-home.jpg)

[Health](evidence/workspace-health.jpg) · [Connected record](evidence/workspace-detail.jpg) · [Recoverable capture](evidence/workspace-capture-failure.jpg) · [Narrow overview](evidence/workspace-mobile-home.jpg) · [Narrow Health](evidence/workspace-mobile-health.jpg) · [Narrow capture](evidence/workspace-mobile-capture.jpg)
