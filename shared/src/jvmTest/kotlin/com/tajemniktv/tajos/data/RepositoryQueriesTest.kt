package com.tajemniktv.tajos.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class RepositoryQueriesTest {
    private val today = LocalDate(2026, 10, 31)
    private suspend fun database(block: suspend (AppDatabase, AppRepository) -> Unit) {
        val db = Room.inMemoryDatabaseBuilder<AppDatabase>(factory = AppDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver()).build()
        try { block(db, AppRepository(db, localDates = MutableStateFlow(today))) }
        finally { db.close() }
    }

    @Test fun todayFiltersLifecycleAndDateAndUsesPinPosition() = runBlocking {
        database { db, repo ->
            listOf(
                NodeEntity(id = 1, title = "Second", type = "task"),
                NodeEntity(id = 2, title = "Done", type = "task", status = "done"),
                NodeEntity(id = 3, title = "Archived", type = "task", status = "archived"),
                NodeEntity(id = 4, title = "Another date", type = "task"),
                NodeEntity(id = 5, title = "First", type = "task"),
            ).forEach { repo.insertNode(it) }
            for ((id, date, position) in listOf(
                Triple(1L, today.toString(), 5), Triple(2L, today.toString(), 0),
                Triple(3L, today.toString(), 1), Triple(4L, "2026-10-30", 0), Triple(5L, today.toString(), 2),
            )) db.nodeDao().pinToToday(TodayPinEntity(nodeId = id, date = date, position = position))
            assertEquals(listOf(5L, 1L), repo.getTodayNodes().first().map { it.id })
        }
    }

    @Test fun typeQueryExcludesArchivedAndOtherTypesButKeepsDoneRows() = runBlocking {
        database { _, repo ->
            listOf(
                NodeEntity(id = 1, title = "Active", type = "note"),
                NodeEntity(id = 2, title = "Done", type = "note", status = "done"),
                NodeEntity(id = 3, title = "Archived", type = "note", status = "archived"),
                NodeEntity(id = 4, title = "Other kind", type = "task"),
            ).forEach { repo.insertNode(it) }
            assertEquals(setOf(1L, 2L), repo.getNodesByType("note").first().map { it.id }.toSet())
        }
    }

    @Test fun projectAndAreaQueriesFilterScopeAndOrderByCreationDescending() = runBlocking {
        database { _, repo ->
            listOf(
                NodeEntity(id = 100, title = "Project", type = "project", createdAt = 0),
                NodeEntity(id = 200, title = "Area", type = "area", createdAt = 0),
                NodeEntity(id = 1, title = "Older", type = "task", projectId = 100, areaId = 200, createdAt = 20),
                NodeEntity(id = 2, title = "Newer", type = "task", projectId = 100, areaId = 200, createdAt = 50),
                NodeEntity(id = 3, title = "Archived", type = "task", projectId = 100, areaId = 200, createdAt = 100, status = "archived"),
                NodeEntity(id = 4, title = "Other scope", type = "task", createdAt = 500),
                NodeEntity(id = 5, title = "Area project", type = "project", areaId = 200, createdAt = 25),
            ).forEach { repo.insertNode(it) }
            assertEquals(listOf(2L, 1L), repo.getNodesByProject(100).first().map { it.id })
            assertEquals(listOf(2L, 1L), repo.getNodesByProjectWithPins(100).first().map { it.node.id })
            assertEquals(listOf(2L, 5L, 1L), repo.getNodesByArea(200).first().map { it.id })
            assertEquals(listOf(2L, 5L, 1L), repo.getNodesByAreaWithPins(200).first().map { it.node.id })
            assertEquals(listOf(5L), repo.getProjectsByArea(200).first().map { it.id })
        }
    }
}
