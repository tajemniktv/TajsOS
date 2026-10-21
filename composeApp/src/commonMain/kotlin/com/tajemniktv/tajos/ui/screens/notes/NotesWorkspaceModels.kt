/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.screens.notes

import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.data.NodeWithPin
import com.tajemniktv.tajos.data.RelationEntity
import com.tajemniktv.tajos.data.isTaskItem
import com.tajemniktv.tajos.domain.DomainKind
import com.tajemniktv.tajos.domain.lens.DomainLensQueries

/**
 * Local domain grouping used by the Notes workspace left-rail filters.
 */
enum class NotesDomain {
    PERSONAL,
    STUDY,
    WORK,
    HEALTH,
    FINANCES,
    RELATIONSHIPS,
}

/**
 * Left-rail filter buckets for shaping the notes list.
 */
enum class NotesListFilter {
    ALL,
    PINNED,
    RECENT,
    FAVORITES,
    ARCHIVE,
}

/**
 * Left-rail sorting options for notes.
 */
enum class NotesSortOrder {
    UPDATED,
    CREATED,
    ALPHABETICAL,
}

/**
 * UI-facing note item used by the Notes workspace.
 *
 * This model intentionally keeps note-centric attributes local to the screen, allowing gradual
 * backend alignment without overloading core entities.
 */
data class NotesWorkspaceItem(
    val id: Long,
    val title: String,
    val content: String,
    val preview: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isPinned: Boolean,
    val isFavorite: Boolean,
    val isArchived: Boolean,
    val domains: Set<NotesDomain>,
    val isDomainInferred: Boolean,
    val tags: List<String>,
    val linkedTaskIds: List<Long>,
    val attachmentsSummary: List<String>,
    val source: NodeEntity,
)

/**
 * Maps a note node from storage into a workspace UI item.
 */
fun NodeWithPin.toNotesWorkspaceItem(
    linkedTaskIds: List<Long>,
): NotesWorkspaceItem =
    NotesWorkspaceItem(
        id = node.id,
        title = node.title,
        content = node.content,
        preview =
            node.content
                .trim()
                .replace('\n', ' ')
                .take(120),
        createdAt = node.createdAt,
        updatedAt = node.updatedAt,
        isPinned = node.isSticky || isPinnedToToday,
        isFavorite = node.isPinned,
        isArchived = node.status == "archived",
        domains = notesDomains(this),
        isDomainInferred = domainAssignments.isEmpty(),
        tags = tags.map { it.name },
        linkedTaskIds = linkedTaskIds,
        attachmentsSummary = emptyList(),
        source = node,
    )

/**
 * First-class memberships share the lens resolver. Personal/Work remain local workspace
 * buckets, used only when no first-class domain applies; they are never persisted as domains.
 * Multiple explicit memberships remain independently filterable.
 */
fun notesDomains(node: NodeWithPin): Set<NotesDomain> {
    val membership = DomainLensQueries.membership(node)
    val domains = membership.domains.map { domain ->
        when (domain) {
            DomainKind.EDUCATION -> NotesDomain.STUDY
            DomainKind.HEALTH -> NotesDomain.HEALTH
            DomainKind.FINANCES -> NotesDomain.FINANCES
            DomainKind.RELATIONSHIPS -> NotesDomain.RELATIONSHIPS
        }
    }.toSet()
    if (membership.isExplicit || domains.isNotEmpty()) return domains

    val searchable = buildString {
        append(node.node.title)
        append(' ')
        append(node.node.content.take(180))
        append(' ')
        append(node.tags.joinToString(" ") { it.name })
    }.lowercase()
    return setOf(when {
        searchable.contains("study") || searchable.contains("exam") || searchable.contains("course") -> NotesDomain.STUDY
        searchable.contains("work") || searchable.contains("client") || searchable.contains("meeting") -> NotesDomain.WORK
        else -> NotesDomain.PERSONAL
    })
}

/**
 * Builds an index of linked task IDs for each node based on relation edges.
 */
fun buildLinkedTaskIndex(
    relations: List<RelationEntity>,
    nodesById: Map<Long, NodeEntity>,
): Map<Long, List<Long>> {
    val linked = mutableMapOf<Long, MutableSet<Long>>()
    relations.forEach { relation ->
        val from = relation.fromNodeId
        val to = relation.toNodeId
        if (nodesById[to]?.isTaskItem() == true) {
            linked.getOrPut(from) { mutableSetOf() }.add(to)
        }
        if (nodesById[from]?.isTaskItem() == true) {
            linked.getOrPut(to) { mutableSetOf() }.add(from)
        }
    }
    return linked.mapValues { it.value.toList() }
}
