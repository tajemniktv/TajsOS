package com.tajemniktv.tajos.ui

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.tajemniktv.tajos.data.*
import com.tajemniktv.tajos.ui.main.actions.buildTestRepository
import com.tajemniktv.tajos.ui.main.state.ExportData
import io.ktor.client.engine.mock.respond
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import kotlinx.serialization.json.Json
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    @BeforeTest fun setup() { Dispatchers.setMain(testDispatcher) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    class FakeDataStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = flowOf(emptyPreferences())
        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences = transform(emptyPreferences())
    }

    @Test
    fun exportDataJson_readsRepositoryBeforeInitialUiEmission() = runTest {
        val expected = exportFixtureNodes()
        val pendingUiEmission = CompletableDeferred<Unit>()
        var firstSubscription = true
        val nodesFlow = flow {
            if (firstSubscription) {
                firstSubscription = false
                pendingUiEmission.await()
            }
            emit(expected)
        }
        val repository = exportRepository(nodesFlow)
        val client = io.ktor.client.HttpClient(io.ktor.client.engine.mock.MockEngine {
            respond("", io.ktor.http.HttpStatusCode.OK)
        })
        val store = androidx.lifecycle.ViewModelStore()
        try {
            val viewModel = MainViewModel(repository, PreferencesRepository(FakeDataStore()),
                com.tajemniktv.tajos.calendar.CalendarManager(repository, client))
            store.put("export", viewModel)
            assertTrue(viewModel.allNodes.value.isEmpty(), "The initial UI emission is deliberately delayed")
            val exportJson = viewModel.exportDataJson()
            assertTrue(exportJson.isNotEmpty(), "Export JSON should not be empty")
            val parsed = Json.decodeFromString<ExportData>(exportJson)
            assertEquals(com.tajemniktv.tajos.data.LEGACY_EXPORT_VERSION, parsed.version)
            assertEquals(expected.map { it.node }, parsed.nodes)
        } finally {
            pendingUiEmission.complete(Unit)
            store.clear()
            client.close()
        }
    }

    /** Stable timestamps keep full-row comparisons independent of serializer default evaluation. */
    private fun exportFixtureNodes(): List<NodeWithPin> = listOf(
        NodeWithPin(NodeEntity(id = 1, type = "task", title = "Task 1", content = "Content 1",
            inboxState = false, createdAt = 1, updatedAt = 1), pin = null),
        NodeWithPin(NodeEntity(id = 2, type = "note", title = "Note 1", content = "Content 2",
            status = "archived", createdAt = 1, updatedAt = 1), pin = null),
    )

    private fun exportRepository(nodes: Flow<List<NodeWithPin>>): AppRepository = buildTestRepository(
        nodeDao = object : NodeDao by FakeNodeDao() {
            override fun getAllNodesWithPins() = nodes
        },
    )
}
