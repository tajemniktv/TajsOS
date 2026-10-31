package com.tajemniktv.tajos.data

import app.cash.turbine.test
import com.tajemniktv.tajos.ui.main.actions.buildTestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class RepositoryDelegationTest {
    private class RecordingDao : NodeDao by FakeNodeDao() {
        val projectPins = MutableStateFlow<List<NodeWithPin>>(emptyList())
        val areaPins = MutableStateFlow<List<NodeWithPin>>(emptyList())
        val projects = MutableStateFlow<List<NodeEntity>>(emptyList())
        var requested: Pair<String, Long>? = null
        override fun getNodesByProjectWithPins(projectId: Long) = projectPins.also { requested = "project-pins" to projectId }
        override fun getNodesByAreaWithPins(areaId: Long) = areaPins.also { requested = "area-pins" to areaId }
        override fun getProjectsByArea(areaId: Long) = projects.also { requested = "projects" to areaId }
        override fun getNodesByProject(projectId: Long) = MutableStateFlow(listOf(NodeEntity(id = 70, type = "task", title = "Project sentinel"))).also { requested = "project" to projectId }
        override fun getNodesByArea(areaId: Long) = MutableStateFlow(listOf(NodeEntity(id = 80, type = "task", title = "Area sentinel"))).also { requested = "area" to areaId }
    }

    @Test fun projectPinProjectionForwardsIdAndAllEmissions() = runTest {
        val dao = RecordingDao()
        val repo = buildTestRepository(nodeDao = dao)
        repo.getNodesByProjectWithPins(42).test {
            assertEquals(emptyList(), awaitItem())
            assertEquals("project-pins" to 42L, dao.requested)
            val rows = listOf(1L, 2L).map { NodeWithPin(NodeEntity(id = it, type = "task", title = "Task $it"), null) }
            dao.projectPins.value = rows
            assertEquals(rows, awaitItem())
            dao.projectPins.value = emptyList()
            assertEquals(emptyList(), awaitItem())
        }
    }

    @Test fun areaPinProjectionForwardsIdAndAllRows() = runTest {
        val dao = RecordingDao()
        val repo = buildTestRepository(nodeDao = dao)
        repo.getNodesByAreaWithPins(55).test {
            assertEquals(emptyList(), awaitItem())
            assertEquals("area-pins" to 55L, dao.requested)
            val rows = listOf(3L, 4L).map { NodeWithPin(NodeEntity(id = it, type = "task", title = "Area task $it"), null) }
            dao.areaPins.value = rows
            assertEquals(rows, awaitItem())
            dao.areaPins.value = emptyList()
            assertEquals(emptyList(), awaitItem())
        }
    }

    @Test fun projectsByAreaForwardsIdAndEmptyAndMultirowResults() = runTest {
        val dao = RecordingDao()
        val repo = buildTestRepository(nodeDao = dao)
        repo.getProjectsByArea(33).test {
            assertEquals(emptyList(), awaitItem())
            assertEquals("projects" to 33L, dao.requested)
            val rows = (1L..3L).map { NodeEntity(id = it, type = "project", title = "Project $it") }
            dao.projects.value = rows
            assertEquals(rows, awaitItem())
        }
    }

    @Test fun plainProjectAndAreaQueriesCannotBeConfusedWithEmptyStubs() = runTest {
        val dao = RecordingDao()
        val repo = buildTestRepository(nodeDao = dao)
        assertEquals(listOf(70L), repo.getNodesByProject(11).first().map { it.id })
        assertEquals("project" to 11L, dao.requested)
        assertEquals(listOf(80L), repo.getNodesByArea(22).first().map { it.id })
        assertEquals("area" to 22L, dao.requested)
    }
}
