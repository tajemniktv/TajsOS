# Agreed audit decisions

Accepted by the owner on **19 October 2026**. This registry supersedes the 16 October
recommendations. Decision IDs D01–D20 and finding IDs F01–F35 remain stable.
An agreed direction does not mean the corresponding capability has shipped; implementation
and validation status belong in [AUDIT.md](AUDIT.md).

The refined constraints from 19 October supersede the earlier implementation proposals.
**D10 authorizes hybrid-model investigation and a field-owner matrix for review, not an
authority migration.** D14's encryption/key-recovery architecture remains undecided.
E2EE is a proposal, not an approved guarantee.

## Accepted directions

| ID | Decision | Agreed direction | Audit mapping |
| --- | --- | --- | --- |
| **D01** | Profile durability | Profiles may be disposable during development. Protect real user data before public release. This replaces the earlier recommendation for immediate durability. | F03 |
| **D02** | Backups | Private, clearly scoped backups; separate sanitized exports. Complete portable backups come later. | F01, F02 |
| **D03** | Parent deletion | Preserve children, detach relationships to the deleted parent, and allow reassignment. | F08 |
| **D04** | Area inheritance | Typed INHERIT / EXPLICIT_AREA / NO_AREA; centralized effective membership. Document legacy-null ambiguity. Project deletion preserves valid effective Area explicitly and retains explicit overrides/NO_AREA. | F07, F08 |
| **D05** | Domain classification | Explicit assignments take priority. Heuristics suggest or infer membership only when unclassified. | F09 |
| **D06** | Recurrence | Persist original anchor/rule/timezone; clamp short months without anchor drift, shift DST gaps by their duration and choose one first overlap occurrence. Separate date-only, zoned, elapsed legacy and imported RFC policies. | F06 |
| **D07** | Track entries | Timestamped check-ins edited by ID; latest observed value per metric by observation time. Omission differs from clear; explicit medication states and stable medication/dose identity; no history deduplication. | F18 |
| **D08** | Protocol notes | Persist notes to their specific session history. | F35 |
| **D09** | Person dates | Store important dates independently. Actionable follow-ups become linked Tasks. | F26 |
| **D10** | Data ownership | Investigate shared Node core plus specialized typed owners, one authority per logical field. Produce actual field-owner matrix and proposed transitions for review **before** authority changes/migration. Preserve IDs/workflows/unknown metadata; no blanket rewrite. | F11, F14; informs F06–F09 |
| **D11** | Profile / Account | Create a local Profile by default, named Operator. An optional remote Account is separate. | Identity boundary; informs F22 |
| **D12** | Synchronization | Local-first; eventual direct/self-hosted sync. Managed hosting is far in the future. | F10, F20–F22 |
| **D13** | Sync scope | Everything reasonably portable, including attachments and meaningful preferences. Design versioned manifest/integrity/limitations/reauthorization before full portability; no assumed arbitrary cross-database merge. | F02, F10, F20–F22 |
| **D14** | Privacy / encryption | Final encryption and key-recovery architecture remains undecided; address during sync development. | F02, F20–F22 |
| **D15** | Collaboration | Single-owner, multi-device first. Collaboration later. | F20–F22 |
| **D16** | Release commitments | Defer formal release, signing, and support policies for now. The pre-public durability requirement in D01 still applies. | Remaining F23 |
| **D17** | Saved Views | Keep persistence groundwork; defer UI until query, filter, and field-ownership semantics are settled. | F12 |
| **D18** | Capture workflow | Support quick Inbox capture and direct structured Task/Note/etc. creation. No mandatory Inbox detour. | F13 |
| **D19** | Dashboard defaults | Experiment only for newly created Profiles. Preserve all existing customization; evaluate capture, next action and upcoming commitments on narrow/wide screens before adoption. No functionality removal based on block count. | F15 |
| **D20** | Wider integrations | Preserve current integrations, including calendar ICS and Android sharing. Defer a broad connector ecosystem. | F25 |

## Implementation boundaries

- D03 does not authorize cascading child deletion. Detachment must update surviving pointers
  and matching graph relationships atomically, retain unrelated memberships, and permit reassignment.
- D04 requires typed INHERIT / EXPLICIT_AREA / NO_AREA, not a metadata flag. One resolution
  contract must serve queries, lists, filters and counts. Preserve legacy assignments and expose
  ambiguity. Before Project deletion, snapshot inherited effective Areas and preserve valid ones
  explicitly on surviving Tasks; retain overrides and NO_AREA.
- D05 does not make keywords a second writer of explicit classifications. Existing assignment
  tables and metadata mirrors still need the D10 ownership contract.
- D06 retains original anchor across clamping (January 31 → February 28 → March 31), shifts
  nonexistent local times by the gap duration and chooses the first overlapping occurrence once.
  Date-only, zoned local, elapsed-duration and imported RFC recurrence remain distinct. Imported
  invalid occurrences are skipped under their own rules; legacy intervals are not reinterpreted.
- D07 preserves history and edits by ID. Daily projections use latest observed values per metric
  by observation time, not modification time. Omission differs from explicit clear. Medication
  states require stable medication/dose identity; sparse Reviews cannot erase them.
- D08 must address a specific history ID, retain failed saves for retry, and save before clearing
  or switching a draft. “Latest history row” is not a safe session identity. In-memory drafts are
  not a promise of crash recovery.
- D09 must not guess whether an old Person `dueAt` meant a birthday or a follow-up. New writes
  use separate owners; ambiguous legacy values remain preserved until explicitly classified.
- D10 is investigation/review first: no authority changes or migrations yet. Review current
  persisted fields, writers/readers, mirrors, compatibility paths and migration implications
  in the actual matrix before implementation; preserve IDs, specialist flows and unknown metadata.
- D12–D15 are future-sync constraints. The prototype server is not a durable production service.
  Portable scope does not automatically include device credentials, URI grants, or entitlements;
  a future archive/sync manifest must identify exclusions and required reauthorization.
- D02/D13 keep current export private/scoped and sanitized sharing separate. URLs/credential-bearing
  data remain sensitive after token redaction. Design versioned archive integrity/settings/restore/
  reauthorization first; encryption/key recovery remains unresolved under D14.
- D17, D20 and D16 are accepted deferrals. D19 experiments only on confirmed new Profiles, with
  narrow/wide task evaluation before adoption; existing layouts/customizations remain exact.

## Review artifacts and implementation sequence

- [FIELD-OWNERSHIP.md](FIELD-OWNERSHIP.md): actual field inventory and current read/write paths,
  competing representations, proposed owners, compatibility/migration implications and staged
  transitions. **Review before authority changes.**
- [IMPLEMENTATION-CONTRACTS.md](IMPLEMENTATION-CONTRACTS.md): refined membership/deletion,
  recurrence and observation contracts, draft versioned archive manifest, and new-profile Dashboard
  evaluation plan. Local calendar policy is separate from imported RFC behavior; current ICS
  recurrence support is explicitly limited.

The prior alternatives are superseded by these accepted refinements. The matrix's proposed
owner placements, lifecycle split, conflict handling and transitions are review material,
not implementation authorization. Legacy data interpretation and exact medication dose/state
schema must preserve evidence rather than invent missing history.

F17's cross-view Study proof and F19's platform/accessibility checks remain acceptance work.
F34's incremental state extraction remains maintenance work. Neither requires choosing a new
product direction or a broad rewrite.
