/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.domain.lens

import com.tajemniktv.tajos.data.NodeWithPin
import com.tajemniktv.tajos.data.isKnowledgeItem
import com.tajemniktv.tajos.data.isTaskItem
import com.tajemniktv.tajos.data.toModel
import com.tajemniktv.tajos.domain.DomainKind
import com.tajemniktv.tajos.ui.MaintenanceSnapshot
import com.tajemniktv.tajos.ui.MaintenanceStatusItem

/**
 * Explicit maintenance item types that classify as financial responsibilities.
 * Used in heuristic matching to implicitly map items with these maintenance
 * types into the finance domain without requiring an explicit domain assignment.
 */
private val financeMaintenanceTypes = setOf("bill", "subscription", "renewal")

/**
 * Explicit maintenance item types that classify as health and medical responsibilities.
 * Used in heuristic matching to implicitly map items with these maintenance
 * types into the health domain without requiring an explicit domain assignment.
 */
private val healthMaintenanceTypes = setOf("appointment", "prescription", "med_refill")

/**
 * A set of specific tag strings used to detect if an item relates to finance.
 * Matching tags implicitly associate nodes with the finance domain.
 */
private val financeTagMarkers =
    setOf(
        "finance",
        "money",
        "budget",
        "bill",
        "subscription",
        "renewal",
        "invoice",
        "payment",
        "rent",
        "tax",
        "account",
        "bank",
        "receipt",
        "insurance",
    )

/**
 * Keywords that trigger financial categorization when found in node titles or contents.
 */
private val financeTitleKeywords =
    listOf(
        "finance",
        "budget",
        "bill",
        "subscription",
        "renewal",
        "invoice",
        "payment",
        "rent",
        "tax",
        "account",
        "bank",
        "receipt",
        "insurance",
        "salary",
        "paycheck",
    )

/**
 * A set of specific tag strings used to detect if an item relates to health.
 * Matching tags implicitly associate nodes with the health domain.
 */
private val healthTagMarkers =
    setOf(
        "health",
        "medical",
        "symptom",
        "therapy",
        "doctor",
        "medication",
        "wellbeing",
        "mental_health",
        "health_reference",
        "vault_medical",
    )

/**
 * Keywords that trigger health categorization when found in node titles or contents.
 */
private val healthTitleKeywords =
    listOf(
        "health",
        "medical",
        "symptom",
        "therapy",
        "doctor",
        "prescription",
        "medication",
        "appointment",
        "insurance", // Retains the existing Health Reference fallback.
    )

/** A derived read result. Inference never writes assignments back to storage. */
data class DomainMembership(
    val domains: Set<DomainKind>,
    val isExplicit: Boolean,
) {
    val isInferred: Boolean get() = !isExplicit && domains.isNotEmpty()
}

/**
 * Shared domain membership for lenses, filters and their counts (D05).
 *
 * Any persisted assignment suppresses inference, including assignments to other domains.
 * All explicit domains count equally for membership; isPrimary is presentation metadata.
 * Unknown stored keys are preserved and suppress inference rather than reclassifying an item.
 * With no assignments, existing Finance/Health signals provide zero-configuration membership.
 * Education/Relationships currently have explicit membership only. Area metadata is a legacy
 * writer/mirror of item_domains, not a second read authority or an inheritance rule.
 */
object DomainLensQueries {
    fun membership(node: NodeWithPin): DomainMembership {
        if (node.domainAssignments.isNotEmpty()) {
            return DomainMembership(node.domainAssignments.mapNotNull { it.toModel()?.domain }.toSet(), isExplicit = true)
        }
        val inferred = buildSet {
            if (financeMatcher.matches(node)) add(DomainKind.FINANCES)
            if (healthMatcher.matches(node)) add(DomainKind.HEALTH)
        }
        return DomainMembership(inferred, isExplicit = false)
    }

    fun belongsTo(node: NodeWithPin, domain: DomainKind): Boolean = domain in membership(node).domains

    fun financeMaintenanceItems(snapshot: MaintenanceSnapshot): List<MaintenanceStatusItem> =
        snapshot.active.filter { belongsTo(it.node, DomainKind.FINANCES) }

    fun financeRecurringItems(snapshot: MaintenanceSnapshot): List<MaintenanceStatusItem> =
        snapshot.recurring.filter { belongsTo(it.node, DomainKind.FINANCES) }

    fun financeOverdueItems(snapshot: MaintenanceSnapshot): List<MaintenanceStatusItem> =
        snapshot.overdue.filter { belongsTo(it.node, DomainKind.FINANCES) }

    /** Active task-shaped work, ordered by deadline with undated tasks last. */
    fun financeActionItems(nodes: List<NodeWithPin>): List<NodeWithPin> = actionItems(nodes, DomainKind.FINANCES)

    /** Active knowledge, most recently updated first. */
    fun financeKnowledgeItems(nodes: List<NodeWithPin>): List<NodeWithPin> = knowledgeItems(nodes, DomainKind.FINANCES)

    fun financeDeadlineItems(nodes: List<NodeWithPin>): List<NodeWithPin> =
        nodes
            .filter { it.node.status == "active" && it.node.dueAt != null && belongsTo(it, DomainKind.FINANCES) }
            .sortedBy { it.node.dueAt ?: Long.MAX_VALUE }

    fun healthMaintenanceItems(snapshot: MaintenanceSnapshot): List<MaintenanceStatusItem> =
        snapshot.active.filter { belongsTo(it.node, DomainKind.HEALTH) }

    fun healthRecurringItems(snapshot: MaintenanceSnapshot): List<MaintenanceStatusItem> =
        snapshot.recurring.filter { belongsTo(it.node, DomainKind.HEALTH) }

    fun healthOverdueItems(snapshot: MaintenanceSnapshot): List<MaintenanceStatusItem> =
        snapshot.overdue.filter { belongsTo(it.node, DomainKind.HEALTH) }

    fun healthActionItems(nodes: List<NodeWithPin>): List<NodeWithPin> = actionItems(nodes, DomainKind.HEALTH)

    fun healthKnowledgeItems(nodes: List<NodeWithPin>): List<NodeWithPin> = knowledgeItems(nodes, DomainKind.HEALTH)

    private fun actionItems(nodes: List<NodeWithPin>, domain: DomainKind): List<NodeWithPin> =
        nodes
            .filter { it.node.isTaskItem() && it.node.status == "active" && belongsTo(it, domain) }
            .sortedBy { it.node.dueAt ?: Long.MAX_VALUE }

    private fun knowledgeItems(nodes: List<NodeWithPin>, domain: DomainKind): List<NodeWithPin> =
        nodes
            .filter { it.node.isKnowledgeItem() && it.node.status == "active" && belongsTo(it, domain) }
            .sortedByDescending { it.node.updatedAt }

    /**
     * Configuration class to group matching heuristics. This avoids having functions with many string/collection
     * arguments, which can trigger code health violations.
     *
     * @property maintenanceTypes The set of explicitly recognized maintenance type strings (e.g., "bill", "subscription") that imply this domain.
     * @property tagMarkers The set of specific tags (e.g., "finance", "budget") that imply this domain.
     * @property titleKeywords The list of keywords to look for within the node's title or content.
     * @property validNoteTypes An optional set of specific note types (e.g., "reflection", "journal") that implicitly associate a note with this domain.
     */
    private class DomainMatcher(
        val maintenanceTypes: Set<String>,
        val tagMarkers: Set<String>,
        val titleKeywords: List<String>,
        val validNoteTypes: Set<String> = emptySet(),
    ) {
        /**
         * Evaluates whether the given [node] matches this domain's configuration based on
         * explicit maintenance types, valid note types, tags, or title/content keywords.
         */
        fun matches(node: NodeWithPin): Boolean {
            if (node.node.maintenanceType in maintenanceTypes) return true

            val noteType = node.node.noteType
            if (noteType != null && noteType in validNoteTypes) return true

            if (node.tags.any { it.normalizedName in tagMarkers }) return true

            val title = node.node.title
            if (titleKeywords.any { keyword -> title.contains(keyword, ignoreCase = true) }) return true

            val content = node.node.content
            if (titleKeywords.any { keyword -> content.contains(keyword, ignoreCase = true) }) return true

            return false
        }
    }

    /**
     * Domain matcher configuration for the finance lens, containing hardcoded matching rules.
     */
    private val financeMatcher = DomainMatcher(
        maintenanceTypes = financeMaintenanceTypes,
        tagMarkers = financeTagMarkers,
        titleKeywords = financeTitleKeywords,
    )

    private val healthNoteTypes = setOf("reflection", "journal")

    /**
     * Domain matcher configuration for the health lens, containing hardcoded matching rules.
     */
    private val healthMatcher = DomainMatcher(
        maintenanceTypes = healthMaintenanceTypes,
        tagMarkers = healthTagMarkers,
        titleKeywords = healthTitleKeywords,
        validNoteTypes = healthNoteTypes,
    )
}
