/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.data

import androidx.room.Room
import androidx.room.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class AgreedDecisionPersistenceTest {
    private suspend fun database(block: suspend (AppDatabase, AppRepository) -> Unit) {
        val db = Room.inMemoryDatabaseBuilder<AppDatabase>(factory = AppDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver()).build()
        try { block(db, AppRepository(db)) } finally { db.close() }
    }

    @Test fun deletionPreservesAndDetachesAllChildRolesIncludingArchivedRows() = runBlocking {
        database { _, repo ->
            for (type in listOf("project", "area", "note")) {
                val parent = repo.insertNode(NodeEntity(type = type, title = "Parent"))
                val other = repo.insertNode(NodeEntity(type = "area", title = "Other"))
                val child = repo.insertNode(NodeEntity(type = "task", title = "Preserve", content = "Body",
                    projectId = parent, parentNodeId = parent, areaId = other, status = "archived"))
                val areaChild = repo.insertNode(NodeEntity(type = "project", title = "Project", areaId = parent))
                repo.deleteNode(assertNotNull(repo.getNodeById(parent)))
                val saved = assertNotNull(repo.getNodeById(child))
                assertNull(saved.projectId)
                assertNull(saved.parentNodeId)
                assertEquals(other, saved.areaId)
                assertEquals("archived", saved.status)
                assertEquals("Body", saved.content)
                assertNull(assertNotNull(repo.getNodeById(areaChild)).areaId)
                assertTrue(repo.getAllRelations().first().none { it.fromNodeId == parent || it.toNodeId == parent })
                repo.patchNode(child) { it.copy(projectId = areaChild) }
                assertEquals(areaChild, repo.getNodeById(child)?.projectId)
            }
        }
    }

    @Test fun failedDeletionRollsBackChildDetachmentAndRelations() = runBlocking {
        database { db, repo ->
            val parent = repo.insertNode(NodeEntity(type = "project", title = "Parent"))
            repo.insertNode(NodeEntity(type = "task", title = "Child", projectId = parent))
            val before = repo.buildExportBundle().copy(exportedAt = 0)
            db.useWriterConnection { connection ->
                connection.usePrepared("CREATE TRIGGER reject_delete BEFORE DELETE ON nodes BEGIN SELECT RAISE(ABORT, 'injected'); END") { it.step() }
            }
            assertFailsWith<Exception> { repo.deleteNode(assertNotNull(repo.getNodeById(parent))) }
            assertEquals(before, repo.buildExportBundle().copy(exportedAt = 0))
        }
    }

    @Test fun membershipChangesPreserveUnrelatedBelongsToEdges() = runBlocking {
        database { _, repo ->
            val old = repo.insertNode(NodeEntity(type = "project", title = "Old"))
            val next = repo.insertNode(NodeEntity(type = "project", title = "Next"))
            val independent = repo.insertNode(NodeEntity(type = "note", title = "Graph group"))
            val task = repo.insertNode(NodeEntity(type = "task", title = "Task", projectId = old))
            repo.insertRelation(RelationEntity(fromNodeId = task, toNodeId = independent, relationType = "BELONGS_TO"))
            repo.patchNode(task) { it.copy(projectId = next) }
            assertEquals(setOf(next, independent), repo.getRelationsForNode(task).first().map { it.toNodeId }.toSet())
            repo.deleteNode(assertNotNull(repo.getNodeById(next)))
            assertEquals(listOf(independent), repo.getRelationsForNode(task).first().map { it.toNodeId })
        }
    }

    @Test fun personDatesAreIndependentAndLegacyDateIsNeverReinterpreted() = runBlocking {
        database { _, repo ->
            for (importantFirst in listOf(true, false)) {
                val person = repo.insertNode(NodeEntity(type = "person", title = "Person", dueAt = 99,
                    metadataJson = """{"future":{"keep":true},"people":{"futurePerson":"keep"}}"""))
                suspend fun important() = repo.patchNode(person) { it.withPersonImportantDate(100) }
                if (importantFirst) important()
                repo.setPersonFollowUp(person, 200, "Localized follow-up")
                if (!importantFirst) important()
                repo.setPersonFollowUp(person, 300, "Do not duplicate")
                val saved = assertNotNull(repo.getNodeById(person))
                assertEquals(99L, saved.dueAt)
                assertEquals(100L, saved.metadataEnvelopeOrNull()?.people?.importantDateEpochMs)
                assertTrue(saved.metadataJson!!.contains("futurePerson"))
                assertTrue(saved.metadataJson!!.contains("\"keep\":true"))
                val taskId = repo.getRelationsForNode(person).first().single { it.relationType == "FOLLOW_UP" }.toNodeId
                assertEquals(300L, repo.getNodeById(taskId)?.dueAt)
                assertEquals("Localized follow-up", repo.getNodeById(taskId)?.title)
                repo.patchNode(person) { it.withPersonImportantDate(null) }
                assertEquals(300L, repo.getNodeById(taskId)?.dueAt)
                repo.setPersonFollowUp(person, null, "Unused")
                assertEquals("archived", repo.getNodeById(taskId)?.status)
                assertEquals(99L, repo.getNodeById(person)?.dueAt)
                repo.setPersonFollowUp(person, 400, "Next follow-up")
                assertEquals(2, repo.getRelationsForNode(person).first().count { it.relationType == "FOLLOW_UP" })
            }
        }
    }

    @Test fun followUpTaskAndLinkRollBackTogether() = runBlocking {
        database { db, repo ->
            val person = repo.insertNode(NodeEntity(type = "person", title = "Person"))
            val before = repo.buildExportBundle().copy(exportedAt = 0)
            db.useWriterConnection { connection ->
                connection.usePrepared("CREATE TRIGGER reject_link BEFORE INSERT ON relations BEGIN SELECT RAISE(ABORT, 'injected'); END") { it.step() }
            }
            assertFailsWith<Exception> { repo.setPersonFollowUp(person, 200, "Follow-up") }
            assertEquals(before, repo.buildExportBundle().copy(exportedAt = 0))
        }
    }

    @Test fun protocolNotesUpdateOnlyTheirExactRunAndSurviveBackupRoundTrip() = runBlocking {
        database { _, repo ->
            val protocol = repo.insertNode(NodeEntity(type = "protocol", title = "Routine"))
            val first = repo.insertProtocolHistory(ProtocolHistoryEntity(protocolNodeId = protocol, completed = false))
            val second = repo.insertProtocolHistory(ProtocolHistoryEntity(protocolNodeId = protocol, notes = "Other run"))
            repo.saveProtocolSession(first, "My notes", true)
            assertFailsWith<IllegalStateException> { repo.saveProtocolSession(Long.MAX_VALUE, "No fallback", true) }
            val bundle = repo.buildExportBundle()
            val runs = bundle.protocolHistory.associateBy { it.id }
            assertEquals("My notes", runs[first]?.notes)
            assertTrue(runs[first]!!.completed)
            assertEquals("Other run", runs[second]?.notes)
            database { _, restored ->
                restored.importBundle(bundle)
                assertEquals(runs, restored.getAllProtocolHistory().first().associateBy { it.id })
            }
        }
    }
}
