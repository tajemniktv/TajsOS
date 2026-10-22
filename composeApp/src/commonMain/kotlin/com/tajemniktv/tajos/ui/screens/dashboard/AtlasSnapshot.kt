package com.tajemniktv.tajos.ui.screens.dashboard

import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.data.isNoteItem
import com.tajemniktv.tajos.data.isRecordItem
import com.tajemniktv.tajos.data.isTaskItem

data class AtlasArea(val area: NodeEntity, val projects: List<NodeEntity>, val directItems: List<NodeEntity>)
data class AtlasSnapshot(val areas: List<AtlasArea>, val upcoming: List<NodeEntity>, val recent: List<NodeEntity>)

/** Read projection only. Direct Area membership matches the current DAO; no inferred reassignment. */
fun buildAtlasSnapshot(nodes: List<NodeEntity>): AtlasSnapshot {
    val visible = nodes.filter { it.status != "archived" && it.deletedAt == null }
    val byArea = visible.groupBy { it.areaId }
    return AtlasSnapshot(
        areas = visible.filter { it.type == "area" }.sortedBy { it.title.lowercase() }.map { area ->
            val contents = byArea[area.id].orEmpty().filter { it.id != area.id }
            AtlasArea(area, contents.filter { it.type == "project" }, contents.filter { it.type != "project" && it.type != "area" })
        },
        upcoming = visible.filter { it.isTaskItem() && it.status != "done" && it.dueAt != null }.sortedBy { it.dueAt },
        recent = visible.filter { it.isNoteItem() || it.isRecordItem() }.sortedByDescending { it.updatedAt },
    )
}
