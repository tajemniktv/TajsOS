# Refined implementation contracts

Owner constraints accepted **19 October 2026**, refining D04, D06, D07, D10, D02/D13 and D19. These replace the earlier alternatives in [AUDIT-DECISIONS.md](AUDIT-DECISIONS.md). The [field-owner matrix](FIELD-OWNERSHIP.md) is a **review draft**. No authority migration, new recurrence engine, Track schema, portable archive or Dashboard default is implemented by these documents.

## D04 — typed Area membership

Accepted storage intent: an explicit typed mode, **INHERIT / EXPLICIT_AREA / NO_AREA**, never a metadata flag. Proposed placement is beside the common membership fields in Node; D10 review must approve the owner/schema before implementation.

| Mode | Task's effective Area | Change/deletion behavior |
| --- | --- | --- |
| INHERIT | Resolve the linked Project's Area; no linked valid Project/Area means no effective Area. | Project moves change the derived result. Do not copy inherited Area into every Task during ordinary reads or moves. |
| EXPLICIT_AREA | The explicitly referenced valid Area, independent of Project Area. | Project moves/deletion preserve this override. A missing explicit target is an orphan to report/repair, not permission to inherit instead. |
| NO_AREA | No Area even when its Project has one. | Preserve through Project moves/deletion; never collapse into INHERIT merely because areaId is null. |

Centralize one effective-Area contract across repository SQL, lists, search/filter projections, counts, mode filters, Notes/Task selectors and Area/Project dashboards. An in-memory helper alone is insufficient if DAO SQL still uses direct `areaId`. Resolve only against the same consistent snapshot; avoid recursive parent inference beyond the approved Project-to-Task rule.

**Legacy ambiguity:** existing null areaId cannot distinguish omitted assignment from an intentional choice of no Area. Project-bound Task nulls may default to inheritance, but that is a migration interpretation, not recovered user intent. Preserve raw assignments and IDs; produce before/after membership impact and conflict information before conversion. Do not backfill on read, silently replace non-null overrides, or infer NO_AREA from old nulls. The exact preview/provenance mechanism belongs to the reviewed migration plan; no migration runs now.

**Project deletion:** in the deletion transaction, resolve every surviving Task's effective Area **before** removing the Project or its relationships. For inherited Tasks whose effective Area still exists, persist EXPLICIT_AREA plus that Area ID, then detach the Project/parent link. Preserve explicit overrides and NO_AREA exactly. For inherited Tasks with no valid effective Area, detach without manufacturing an Area reference; any normalization to NO_AREA must be specified in the migration/delete contract. Never cascade-delete children. Apply all pointer/derived-edge changes atomically.

Current `deleteNode` detaches pointers but does not capture an inherited effective Area. Keep F07/F08 open for this refinement, despite the earlier child-preservation fix.

Acceptance cases: Project move across Areas; explicit same/different Area; explicit no Area; null legacy assignments; absent/archived/missing references; Project deletion for each mode; unrelated graph memberships; mixed Task/Note children; continuously observed lists/counts; rollback on a late failure; reassignment without cloning canonical items. Define archived-Project visibility separately from physical deletion rather than silently hiding inherited membership.

## D06 — recurrence contracts and separate policies

Persist an original anchor, recurrence rule and appropriate timezone before computing successors. Proposed scheduling vocabulary is below; it is a design, not new persisted fields.

| Policy | Authoritative representation | Occurrence rules |
| --- | --- | --- |
| APP_CALENDAR / DATE_ONLY | Original LocalDate anchor and daily/weekly/monthly rule; no invented UTC midnight. | Calendar dates remain dates; no DST conversion. Clamp short-month occurrence dates while retaining original anchor day. |
| APP_CALENDAR / ZONED | Original LocalDateTime anchor, timezone ID and calendar rule. | Preserve wall-clock/calendar intent. Shift nonexistent time forward by the actual transition gap duration. Choose the first occurrence in an overlap; generate one event. |
| LEGACY_ELAPSED / explicit duration | Original instant/elapsed definition and existing policy provenance. | Keep existing fixed intervals distinct. Current DAILY/WEEKLY/MONTHLY names mean 1/7/30-day additions; do not silently relabel their stored meaning as calendar recurrence. |
| IMPORTED_RFC5545 | Preserve DTSTART value kind/zone semantics and original recurrence set, including RRULE/RDATE/EXDATE/RECURRENCE-ID and required timezone definitions. | Apply imported RFC semantics separately. Invalid recurrence dates and nonexistent recurrence instances are skipped rather than applying local clamp/gap-shift policy. Retain floating times where supplied; do not silently assign a profile timezone. |

Compute each occurrence from the **original anchor plus occurrence index/rule**, not from the previously clamped or shifted result. January 31 → February 28 → March 31 in a non-leap year; leap February gives the 29th while March still gives the 31st. A DST adjustment of one occurrence must not become the next occurrence's new anchor. An overlap chooses the earliest instant representing that local time; stable series/occurrence identity prevents a second event.

For a one-hour gap, 02:30 becomes 03:30, not the gap boundary 03:00. The policy must also work for non-one-hour transitions. A new local date-only occurrence must not move to a different date just because the device timezone changes. Item timezone and Profile timezone are different fields; changing the latter must not rewrite established zoned series.

The imported distinction is required by [RFC 5545 §3.3.10](https://www.rfc-editor.org/rfc/rfc5545.html#section-3.3.10), which excludes invalid-date/nonexistent recurrence instances. Repeated local DATE-TIME values refer to the first occurrence under [§3.3.5](https://www.rfc-editor.org/rfc/rfc5545.html#section-3.3.5). Local app policies must not be described as universally RFC-equivalent.

**Current source limitation:** [IcsEventBuilder.processLine](../../shared/src/commonMain/kotlin/com/tajemniktv/tajos/calendar/IcsCalendarProvider.kt) recognizes UID, SUMMARY, DESCRIPTION, LOCATION, DTSTART and DTEND. It does not retain/expand RRULE/RDATE/EXDATE/RECURRENCE-ID. RFC-compliant imported recurrence is a future requirement, not a current capability being preserved by tests. Document this under F06; do not pass unsupported imported rules through the local clamp engine.

Acceptance cases: January 31/non-leap and leap February/March; weekly wall-clock retention; spring gap duration and autumn overlap with one occurrence; date-only across device-zone changes; non-hour gaps; explicit elapsed legacy results unchanged; imported invalid date skipped; exclusions/overrides/count bounds; unknown timezone/raw rule preservation; no duplicate successors on repeated completion or restore. Converting a legacy rule requires explicit opt-in/provenance, not a schema default.

## D07 — observations, edits and daily projections

Keep every timestamped check-in and canonical check-in ID. Add an explicit edit-by-ID operation; creating a check-in and editing one must be distinct UI/application actions. Preserve observation time independently from creation/edit bookkeeping. An ordinary correction changes updatedAt, not observedAt; changing when a measurement occurred is an explicit user action.

Represent each metric as a presence-aware observation:

| Input | Meaning for storage/edit | Daily projection |
| --- | --- | --- |
| OMITTED | This operation did not observe/edit this metric. | Does not participate or erase another observation. On edit, preserve prior state of that field in the selected check-in. |
| VALUE(x) | Explicit observation at observedAt. | Latest observed value participates. Zero, false and empty text can be real values only where the metric contract allows them. |
| CLEARED | Explicit clearing observation, distinct from omitted/null defaults. | Latest clear is a barrier: result is explicitly cleared, not fallback to an older value. Clearing an individual earlier observation must not reorder later observations. |

For each metric independently, select the latest non-omitted observation by **observedAt**, never by last modification time. Propose a stable observation/check-in ID tie-breaker for equal timestamps, documented and deterministic; this tie policy remains a review detail, not an excuse to discard equal-time records. A backdated new check-in or an edited old check-in cannot outrank a later observation just because it was saved now. Daily summaries are derived and not another writable record.

Store the local observation-day/zone context needed for daily grouping so a device timezone change does not silently repartition history. The exact recorded-zone versus chosen reporting-zone presentation is still a review detail; preserve recorded context so both can be supported without losing evidence.

**Medication observations:** propose stable medication definition/revision identity, stable dose/occurrence identity and explicit recorded states such as TAKEN, NOT_TAKEN, SKIPPED and UNKNOWN. No observation is not a recorded UNKNOWN or NOT_TAKEN. Edits refer to the dose identity and observation ID; a catalog rename, dosage change or schedule edit must not rewrite historical doses. Retire or version referenced definitions instead of deleting their meaning. The exact state vocabulary and dose identity schema require review before persistence changes.

Current joins are keyed only by check-in ID plus medication ID and have one Boolean. Medication dosage/hour are mutable catalog fields. Preserve these raw rows as legacy evidence; do not manufacture exact historical dose identities/states that were never captured. Sparse Review check-ins may add mood/energy observations but must not emit clears or absence-as-false medication observations. Current `tookMeds=false` defaults cannot be assumed to be explicit negative reports for every historical row.

Acceptance cases: latest values drawn from different check-ins; omitted metrics; explicit clear; meaningful zero/false; old edit after a newer observation; explicit observation-time correction; equal timestamps; backdated entry; sparse Review and preexisting medication evidence; multiple doses of one medication; regimen edits/retirement; retry/transaction rollback; restart/backup history preservation. No same-day automatic deduplication.

## D10 — review gate

The [actual field-owner matrix](FIELD-OWNERSHIP.md) covers persisted fields, current writers/readers, mirrors, compatibility and migration implications. Its proposed transitions are for review. **Do not implement authority changes or migrations before that review.**

Preserve canonical IDs, specialist routes/workflows and unknown metadata. Keep specialized fields on their current owner until a reviewed replacement and compatibility path exist. Neither enum normalization nor table count is a reason to rewrite the model. This pass does not approve a new repository, a parallel implementation, or all proposed facets.

## D02/D13 — versioned archive design before portability

Current schema-4 export remains **private, scoped database recovery**. It includes Room rows/references, not complete profile portability, attachment bytes or device permissions. Token redaction does not sanitize private feed URLs, descriptions, health records, arbitrary metadata, local paths or other credential-bearing content. Separate sanitized sharing needs its own selection/redaction/provenance contract; it must not be a renamed recovery export.

### Proposed manifest contract

Version the archive independently from the Room schema and the database-recovery payload. This example illustrates proposed responsibilities; it is not an implemented format or an encryption decision.

```json
{
  "archiveFormat": "tajsos-private-archive",
  "manifestVersion": 1,
  "purpose": "private_recovery",
  "sourceDatasetId": "opaque-source-dataset-id",
  "exportedAt": "2026-10-19T12:00:00Z",
  "database": {
    "path": "database/recovery.json",
    "payloadSchemaVersion": 4,
    "roomSchemaVersion": 35,
    "byteLength": 12345,
    "sha256": "<sha256-of-database-payload>"
  },
  "assets": [
    {
      "assetId": "opaque-asset-id",
      "owner": {"table": "attachments", "id": 42, "field": "uriOrPath"},
      "status": "included",
      "path": "assets/opaque-asset-id",
      "byteLength": 123,
      "sha256": "<sha256-of-asset-bytes>",
      "mediaType": "application/octet-stream"
    },
    {
      "assetId": "unavailable-asset-id",
      "owner": {"table": "users", "id": 1, "field": "avatarRef"},
      "status": "unavailable",
      "reason": "source_permission_unavailable"
    }
  ],
  "portablePreferences": {
    "version": 1,
    "values": {"reduce_motion": true}
  },
  "restoreContract": {
    "identityMode": "same_dataset_recovery",
    "arbitraryDatasetMergeSupported": false,
    "requiresReauthorization": ["calendar_sources", "platform_file_access"],
    "excluded": ["device_tokens", "uri_grants", "entitlements", "window_geometry"]
  }
}
```

- **Integrity:** include length and digest for database, settings payloads if external, and every materialized asset. Verify before mutation; retain owner/reference mappings. Checksums detect corruption, not malicious replacement or sender identity. Authentication/encryption remains D14 work.
- **Assets:** discover attachment references and other declared asset fields such as avatarRef. Materialize accessible local content once per asset/blob identity, preserve reference mapping, and record unavailable content explicitly. Do not automatically fetch arbitrary URLs from notes/metadata, copy private URL secrets into public filenames, or claim a complete archive when bytes are missing.
- **Portable settings:** use a versioned allowlist from the matrix, distinguishing meaningful user intent from device placement, authorization and entitlements. Mode/layout customization already in Room must remain exact. Enabled packs are intent constrained by actual target access; owned packs cannot grant entitlement. Profile/schedule timezone meanings stay separate.
- **Restore boundaries:** validate versions, size limits, archive-relative paths, hashes, ownership references and declared omissions before applying changes. Reject path escapes/unsafe links and unsupported required fields. Stage safely and define rollback across Room and file updates; do not leave imported attachment references pointing at failed copies.
- **Identity:** existing import upserts by numeric IDs and can retain unrelated roots; that is not an arbitrary cross-database merge algorithm. A future same-dataset identifier may establish provenance but cannot retrospectively prove old unrelated IDs equivalent. Define mismatch handling and legacy opt-in; do not invent stable global identities or remap arbitrary graphs silently.
- **Platform access:** Android URI grants, provider tokens, biometric enrollment and sandbox permissions are not portable. Restore target-managed file references where possible; otherwise retain an explicit unavailable/reconnect state. Matching local calendar authorization follows existing exact source identity protections; new/changed sources need reauthorization.
- **Encryption/key recovery:** final architecture is undecided. This design selects neither E2EE nor archive password/KDF/key escrow/recovery policy. Do not describe proposed archive hashes as encryption or privacy protection. Decide confidentiality, authenticity and key recovery together before production promises.

Before implementing the archive: specify required/optional manifest fields, supported version range, integrity/asset completeness failure behavior, legacy export compatibility, settings opt-in, provider identity mismatch, interrupted restore rollback and target-platform reauthorization. Test complete, partial, corrupt, missing-file, unsupported-version and mismatched-dataset cases. Until then, keep current recovery scope explicit.

## D19 — new-profile experiment, no adoption yet

Experiment only for **confirmed newly created local Profiles**. Preserve every existing mode preference/layout/customization, including legacy lists, versioned JSON, raw nulls and currently unsupported values. An empty Nodes table is not proof of a new Profile: bootstrap currently reseeds example nodes when empty. Missing/invalid layout JSON or a newly seeded mode is also not a safe experiment enrollment signal.

Propose an explicit first-creation/cohort marker attached to actual Profile provisioning, recorded atomically with initial preferences. Do not change global fallback block lists to roll out a new-profile experiment: existing users with absent/unsupported preferences may consume the same fallback. Cohort/version, activation and revert rules need definition before rollout; no experiment flag/default changes are made here.

Candidate calmer first-run order: capture, next actions, upcoming commitments; retain routes and full customization to reach everything else. This is a candidate, not a new default. D19 does not authorize removing blocks, mode functionality or navigation based on count.

| Evaluation | Narrow (proposed 360×800) | Wide (proposed 1440×900) | Adoption evidence |
| --- | --- | --- | --- |
| Capture | Quick Inbox and direct Task/Note creation discoverable without forced triage. | Same paths; keyboard/focus progression remains usable. | Record completion, navigation steps, errors and task identity/provenance; no fabricated usability scores. |
| Find next action | Identify a real actionable item without noise hiding it. | Priority/order remains understandable across columns. | Check blockers/completed items, Project/Area membership and explicit Today intent; compare existing and candidate layouts. |
| Upcoming commitments | Dates and next commitments remain reachable/readable. | Correct date/time meaning with suitable scan order. | Check overdue/empty/dense states, date-only versus timed display, and navigation to the canonical item. |
| Customization preservation | Existing profile's serialized settings and actions unchanged. | Existing desktop layout and modes unchanged. | Compare before/after stored values, reload/restart, unknown/legacy JSON and opt-out/revert. |

Exercise touch, keyboard/mouse, focus, large text and collapsed-sidebar navigation on actual supported targets. Measure task outcomes before adopting the candidate; source block counts and successful compilation are not usability evidence. **Evaluation has not been performed in this pass.**
