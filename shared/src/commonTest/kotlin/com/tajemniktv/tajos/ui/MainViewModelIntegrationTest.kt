/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

@file:Suppress("TestMethodWithoutAssertion")

package com.tajemniktv.tajos.ui

import com.tajemniktv.tajos.data.FakeNodeDao
import com.tajemniktv.tajos.data.NodeDao
import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.data.PreferencesRepository
import io.ktor.client.engine.mock.respond
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelIntegrationTest {
    private val stores = androidx.lifecycle.ViewModelStore()
    private val clients = mutableListOf<io.ktor.client.HttpClient>()
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        stores.clear()
        clients.forEach { it.close() }
        clients.clear()
        Dispatchers.resetMain()
    }

    private fun createViewModel(nodeDao: NodeDao = FakeNodeDao()): MainViewModel {
        val testRepo = com.tajemniktv.tajos.ui.main.actions.buildTestRepository(nodeDao = nodeDao)

        val fakeDataStore = MainViewModelTest.FakeDataStore()
        val testPrefs = PreferencesRepository(fakeDataStore)
        val mockEngine =
            io.ktor.client.engine.mock.MockEngine {
                respond("", io.ktor.http.HttpStatusCode.OK)
            }
        val client = io.ktor.client.HttpClient(mockEngine)
        val calendarManager =
            com.tajemniktv.tajos.calendar
                .CalendarManager(testRepo, client)

        return MainViewModel(testRepo, testPrefs, calendarManager).also {
            clients += client
            stores.put("vm-${clients.size}", it)
        }
    }

    @Test
    fun searchResults_updatesWhenFiltersChange() =
        runTest(testDispatcher) {
            val nodeDao = FakeNodeDao()
            nodeDao.insertNode(NodeEntity(type = "task", title = "Task 1", projectId = 1L))
            nodeDao.insertNode(
                NodeEntity(
                    type = "task",
                    title = "Task 2",
                    status = "done",
                    projectId = 1L,
                ),
            )
            nodeDao.insertNode(NodeEntity(type = "note", title = "Note 1", projectId = 2L))
            nodeDao.insertNode(
                NodeEntity(
                    type = "task",
                    title = "Task 3",
                    status = "archived",
                    projectId = 1L,
                ),
            )

            val viewModel = createViewModel(nodeDao)

            // Wait for `searchResults` to produce a result matching the condition.
            // Instead of collecting, we can just `first()` with a filter:

            viewModel.clearSearchFilters() // Default: status=active

            viewModel.updateSearchTypeFilter("task")
            var results =
                viewModel.searchResults.first {
                    it.size == 1 && it[0].node.title == "Task 1"
                }
            assertEquals(1, results.size, "Should filter by type task and status active")
            assertEquals("Task 1", results.first().node.title)

            viewModel.updateSearchStatusFilter("done")
            results =
                viewModel.searchResults.first {
                    it.size == 1 && it[0].node.title == "Task 2"
                }
            assertEquals(1, results.size, "Should filter by status done and type task")
            assertEquals("Task 2", results.first().node.title)

            viewModel.updateSearchStatusFilter("active")
            viewModel.updateSearchTypeFilter(null)
            viewModel.updateSearchProjectFilter(2L)
            results =
                viewModel.searchResults.first {
                    it.size == 1 && it[0].node.title == "Note 1"
                }
            assertEquals(1, results.size, "Should filter by project 2 and status active")
            assertEquals("Note 1", results.first().node.title)

            viewModel.clearSearchFilters()
            results =
                viewModel.searchResults.first {
                    it.size == 2
                }
            assertEquals(2, results.size, "Should return all active nodes after clear")
        }

    @Test
    fun searchResults_updatesWhenQueryChanges() =
        runTest(testDispatcher) {
            val nodeDao = FakeNodeDao()
            nodeDao.insertNode(NodeEntity(type = "task", title = "Buy groceries"))
            nodeDao.insertNode(NodeEntity(type = "note", title = "Read a book"))

            val viewModel = createViewModel(nodeDao)

            viewModel.clearSearchFilters()

            var results =
                viewModel.searchResults.first {
                    it.size == 2
                }
            assertEquals(2, results.size, "Should show all active nodes when query is empty")

            viewModel.updateSearchQuery("groceries")
            results =
                viewModel.searchResults.first {
                    it.size == 1 && it[0].node.title == "Buy groceries"
                }
            assertEquals(1, results.size, "Should filter down to matched node")
            assertEquals("Buy groceries", results.first().node.title)
        }

    @Test
    fun updateNodeStatus_done_createsRecurringCopy() =
        runTest(testDispatcher) {
            val nodeDao = FakeNodeDao()
            val now =
                kotlin.time.Clock.System
                    .now()
                    .toEpochMilliseconds()

            // A daily recurring task due now
            val recurringNodeId =
                nodeDao.insertNode(
                    NodeEntity(
                        type = "task",
                        title = "Daily Workout",
                        isRecurring = true,
                        recurringInterval = "DAILY",
                        dueAt = now,
                    ),
                )

            val viewModel = createViewModel(nodeDao)

            // Ensure nodes are loaded
            val initialNodes = viewModel.allNodes.first { it.isNotEmpty() }
            assertEquals(1, initialNodes.size)

            val targetNode = initialNodes.first { it.node.id == recurringNodeId }.node

            // Complete the task
            viewModel.updateNodeStatus(targetNode, "done")

            // Expect a new active copy and the old one marked as done
            val finalNodes = viewModel.allNodes.first { it.size == 2 }

            val doneNode = finalNodes.first { it.node.id == recurringNodeId }.node
            val newActiveNode = finalNodes.first { it.node.id != recurringNodeId }.node

            assertEquals("done", doneNode.status)
            assertEquals("active", newActiveNode.status)
            assertEquals("Daily Workout", newActiveNode.title)
            val newDueAt = newActiveNode.dueAt
            assertTrue(newDueAt != null && newDueAt > now)
            assertEquals(false, newActiveNode.inboxState)
        }

    @Test
    fun archiveNode_updatesStatusToArchived() =
        runTest(testDispatcher) {
            val nodeDao = FakeNodeDao()
            val nodeId =
                nodeDao.insertNode(
                    NodeEntity(type = "note", title = "Old Note"),
                )

            val viewModel = createViewModel(nodeDao)
            val targetNode =
                viewModel.allNodes
                    .first { it.isNotEmpty() }
                    .first { it.node.id == nodeId }
                    .node

            viewModel.archiveNode(targetNode)

            val archivedNodes = viewModel.archivedNodes.first { it.isNotEmpty() }
            assertEquals(1, archivedNodes.size)
            assertEquals(nodeId, archivedNodes.first().node.id)
            assertEquals("archived", archivedNodes.first().node.status)
        }

    // ---- splitNote tests ----

    @Test
    fun splitNote_doesNotSplitWhenOnlyOneSection() =
        runTest(testDispatcher) {
            val nodeDao = FakeNodeDao()
            val content = "# Only Section\nSome content here"
            val originalId =
                nodeDao.insertNode(
                    NodeEntity(
                        type = "note",
                        title = "Single Section",
                        content = content,
                    ),
                )

            val viewModel = createViewModel(nodeDao)
            viewModel.splitNote(originalId)

            // Give the coroutine time to execute
            val allNodes = viewModel.allNodes.first { it.isNotEmpty() }
            assertEquals(1, allNodes.size, "No new nodes should be created for a single section")
            assertEquals(
                "active",
                allNodes.first().node.status,
                "Original node should remain active",
            )
        }

    @Test
    fun splitNote_doesNotSplitWhenNodeHasNoContent() =
        runTest(testDispatcher) {
            val nodeDao = FakeNodeDao()
            val originalId = nodeDao.insertNode(NodeEntity(type = "note", title = "Empty Note"))

            val viewModel = createViewModel(nodeDao)
            viewModel.splitNote(originalId)

            val allNodes = viewModel.allNodes.first { it.isNotEmpty() }
            assertEquals(1, allNodes.size, "No new nodes should be created for empty content")
            assertEquals(
                "active",
                allNodes.first().node.status,
                "Original node should remain unchanged",
            )
        }

    @Test
    fun splitNotePreservesSectionBodiesMembershipAndArchivedOriginal() = runTest(testDispatcher) {
        val dao = FakeNodeDao()
        val content = "# Alpha\nAlpha body\n# Beta\nBeta body\n# Gamma\nGamma body"
        val original = NodeEntity(type = "note", title = "Combined", content = content, projectId = 10, areaId = 20)
        val id = dao.insertNode(original)
        val vm = createViewModel(dao)
        vm.splitNote(id)
        val rows = vm.allNodes.first { it.count { row -> row.node.status == "active" } == 3 }.map { it.node }
        assertEquals(4, rows.size)
        val archived = rows.single { it.id == id }
        assertEquals("archived", archived.status)
        assertEquals(content, archived.content)
        val children = rows.filter { it.id != id }
        assertEquals(mapOf("Alpha" to "Alpha body", "Beta" to "Beta body", "Gamma" to "Gamma body"), children.associate { it.title to it.content })
        assertTrue(children.all { it.projectId == 10L && it.areaId == 20L && it.type == "note" })
    }
}
