package com.tajemniktv.tajos.ui.screens.dashboard

import com.tajemniktv.tajos.data.NodeEntity
import kotlin.test.*

class AtlasSnapshotTest {
    @Test fun membershipsMatchDirectAssignmentsAndNeverCloneProjectChildren() {
        val area = NodeEntity(id = 1, type = "area", title = "Work")
        val project = NodeEntity(id = 2, type = "project", title = "Project", areaId = 1)
        val inherited = NodeEntity(id = 3, type = "task", title = "Legacy null area", projectId = 2)
        val direct = NodeEntity(id = 4, type = "note", title = "Note", projectId = 2, areaId = 1)
        val archived = NodeEntity(id = 5, type = "note", title = "Archived", areaId = 1, status = "archived")
        val deleted = NodeEntity(id = 6, type = "note", title = "Deleted", areaId = 1, deletedAt = 1)
        val result = buildAtlasSnapshot(listOf(area, project, inherited, direct, archived, deleted))
        assertEquals(listOf(2L), result.areas.single().projects.map { it.id })
        assertEquals(listOf(4L), result.areas.single().directItems.map { it.id })
        assertEquals(listOf(4L), result.recent.map { it.id })
        assertNull(inherited.areaId)
    }

    @Test fun horizonIsDeadlineOrderedAndExcludesCompletedOrUndatedTasks() {
        val rows = listOf(
            NodeEntity(id = 1, type = "task", title = "Later", dueAt = 200),
            NodeEntity(id = 2, type = "task", title = "Earlier", dueAt = 100),
            NodeEntity(id = 3, type = "task", title = "Done", dueAt = 50, status = "done"),
            NodeEntity(id = 4, type = "task", title = "Chosen without deadline"),
            NodeEntity(id = 5, type = "note", title = "Note with date", dueAt = 1),
        )
        assertEquals(listOf(2L, 1L), buildAtlasSnapshot(rows).upcoming.map { it.id })
    }
}
