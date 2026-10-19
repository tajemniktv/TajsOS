# Agreed audit decisions

Accepted by the owner on **19 October 2026**. This registry supersedes the 16 October
recommendations. Decision IDs D01–D20 and finding IDs F01–F35 remain stable.
An agreed direction does not mean the corresponding capability has shipped; implementation
and validation status belong in [AUDIT.md](AUDIT.md).

The final D10 and D14 statements override their earlier “undecided” entries: **hybrid
ownership is agreed; encryption is deferred until sync development.** E2EE is a proposal,
not an approved guarantee.

## Accepted directions

| ID | Decision | Agreed direction | Audit mapping |
| --- | --- | --- | --- |
| **D01** | Profile durability | Profiles may be disposable during development. Protect real user data before public release. This replaces the earlier recommendation for immediate durability. | F03 |
| **D02** | Backups | Private, clearly scoped backups; separate sanitized exports. Complete portable backups come later. | F01, F02 |
| **D03** | Parent deletion | Preserve children, detach relationships to the deleted parent, and allow reassignment. | F08 |
| **D04** | Area inheritance | Tasks inherit their Project's Area unless explicitly overridden, including explicitly **no Area**. | F07 |
| **D05** | Domain classification | Explicit assignments take priority. Heuristics suggest or infer membership only when unclassified. | F09 |
| **D06** | Recurrence | Calendar-based daily/weekly/monthly recurrence, preserving original anchors and timezone rules. | F06 |
| **D07** | Track entries | Timestamped check-ins, separately editable, with derived daily summaries. | F18 |
| **D08** | Protocol notes | Persist notes to their specific session history. | F35 |
| **D09** | Person dates | Store important dates independently. Actionable follow-ups become linked Tasks. | F26 |
| **D10** | Data ownership | Hybrid: shared Node core plus typed facet ownership, with one authoritative owner per field. | F11, F14; informs F06–F09 |
| **D11** | Profile / Account | Create a local Profile by default, named Operator. An optional remote Account is separate. | Identity boundary; informs F22 |
| **D12** | Synchronization | Local-first; eventual direct/self-hosted sync. Managed hosting is far in the future. | F10, F20–F22 |
| **D13** | Sync scope | Everything reasonably portable, including attachments and meaningful preferences. | F02, F10, F20–F22 |
| **D14** | Privacy / encryption | Defer the encryption decision until sync development. | F02, F20–F22 |
| **D15** | Collaboration | Single-owner, multi-device first. Collaboration later. | F20–F22 |
| **D16** | Release commitments | Defer formal release, signing, and support policies for now. The pre-public durability requirement in D01 still applies. | Remaining F23 |
| **D17** | Saved Views | Keep persistence groundwork; defer UI until query, filter, and field-ownership semantics are settled. | F12 |
| **D18** | Capture workflow | Support quick Inbox capture and direct structured Task/Note/etc. creation. No mandatory Inbox detour. | F13 |
| **D19** | Dashboard defaults | Experiment with calmer defaults prioritizing capture, next actions, and upcoming commitments. Preserve full customization. | F15 |
| **D20** | Wider integrations | Preserve current integrations, including calendar ICS and Android sharing. Defer a broad connector ecosystem. | F25 |

## Implementation boundaries

- D03 does not authorize cascading child deletion. Detachment must update surviving pointers
  and matching graph relationships atomically, retain unrelated memberships, and permit reassignment.
- D04 requires three distinguishable states: inherit, assigned Area, explicit no Area. A nullable
  Area ID alone cannot represent both inheritance and explicit absence. Project moves must update
  effective membership consistently across lists, filters, and totals without cloning Tasks.
- D05 does not make keywords a second writer of explicit classifications. Existing assignment
  tables and metadata mirrors still need the D10 ownership contract.
- D06 must retain the original anchor across short months. January 31 → a February occurrence
  must not silently change the anchor to the 28th for March. Calendar recurrence and elapsed-duration
  windows are separate concepts.
- D07 preserves existing timestamped history. Editing must target a check-in ID; daily summaries
  are projections, not another independently writable record. Sparse Review values must not erase
  observations they do not contain.
- D08 must address a specific history ID, retain failed saves for retry, and save before clearing
  or switching a draft. “Latest history row” is not a safe session identity. In-memory drafts are
  not a promise of crash recovery.
- D09 must not guess whether an old Person `dueAt` meant a birthday or a follow-up. New writes
  use separate owners; ambiguous legacy values remain preserved until explicitly classified.
- D10 settles the architecture direction, not every field's migration. Core and facets must not
  remain competing writers. Compatibility projections, unknown metadata, imports, and old routes
  need explicit preservation rules as each field moves.
- D12–D15 are future-sync constraints. The prototype server is not a durable production service.
  Portable scope does not automatically include device credentials, URI grants, or entitlements;
  a future archive/sync manifest must identify exclusions and required reauthorization.
- D17, D20 and D16 are accepted deferrals. D19 authorizes an experiment, not an untested permanent
  replacement of existing layouts or user customization.

## Remaining implementation choices

These details do not reopen the accepted directions. Recommendations below are proposals
where the decision list does not yet select a precise behavior.

| Area | Issue and options | Direct / indirect implications | Recommendation |
| --- | --- | --- | --- |
| **D04: override representation** | Add an explicit membership mode alongside the Area reference, or encode an override flag in metadata. | Lists/counts must agree; backups and legacy nulls need interpretation. Metadata avoids an SQL column but hides a frequently queried rule. | Use an explicit typed mode and one shared effective-Area query contract; treat legacy null as inheritance unless separately classified. |
| **D06: short months / DST** | Persist a calendar rule with original anchor and timezone; choose short-month clamp versus skip and DST gap/overlap behavior. Repeatedly adding to the previous result loses the anchor. | Occurrence dates change; legacy interval conversion and imported unresolved zones need compatibility tests. | Persist anchor and zone. Propose clamping only the occurrence while retaining the anchor; specify gap/overlap rules before replacing fixed-duration recurrence. These edge policies are not yet approved. |
| **D07: daily aggregation** | Latest observed value per metric, averages, or latest entire check-in; medication observations also need explicit absence versus omission. | Trends and daily completion differ; sparse Review rows can otherwise overwrite meaningful data. | Prefer latest observed value per metric initially, with explicit medication observations and ID-based editing. Confirm aggregation before changing analytics. |
| **D10: field-owner matrix** | Choose the shared core fields and each typed facet/document/schedule owner, then define compatibility projections. | Determines winning writes, query behavior, import/export mapping, and migration risk. | Document existing writers/readers and transition one field group at a time. Preserve IDs and unknown metadata; avoid a simultaneous model rewrite. |
| **D02 / D13: portability manifest** | Scoped Room recovery now versus a future archive with attachment bytes and meaningful preferences; sanitized sharing is a separate output. | Restore completeness, private URL exposure, reauthorization, versioning, and unrelated-store ID mapping differ. | Keep current recovery explicitly private/scoped; design and test the archive manifest before promising full portability. Decide encryption with sync under D14. |
| **D19: experiment design** | Trial calmer defaults on fresh profiles or alter every existing layout. | Discoverability changes; resetting persisted customization would discard user intent. | Trial fresh-profile defaults with capture/find-next-action/upcoming-commitment tasks on narrow and wide screens. Keep saved layouts intact. |

F17's cross-view Study proof and F19's platform/accessibility checks remain acceptance work.
F34's incremental state extraction remains maintenance work. Neither requires choosing a new
product direction or a broad rewrite.
