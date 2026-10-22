package com.tajemniktv.tajos.ui.atlas

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.tajemniktv.tajos.App
import com.tajemniktv.tajos.calendar.CalendarManager
import com.tajemniktv.tajos.data.*
import com.tajemniktv.tajos.ui.MainViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.skia.Image
import org.junit.Test
import java.io.File
import kotlin.test.assertEquals

/** Runs the real shell/routes/save path against an isolated Room database; never the user's profile. */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class, ExperimentalTestApi::class)
class AtlasAppFlowTest {
    private lateinit var rule: ComposeUiTest
    private var evidenceSuffix = ""

    @Test fun wideSpaceToProjectToPreviewToEditorPersistsSameNote() = runFlow(1440, 900)
    @Test fun narrowSpaceToProjectToPreviewToEditorPersistsSameNote() = runFlow(1024, 768)

    private fun runFlow(width: Int, height: Int) = runDesktopComposeUiTest(width = width, height = height) {
        rule = this
        evidenceSuffix = if (width < 1200) "-narrow" else ""
        runBlocking {
        // The headless Compose test dispatches input on its test thread, not Swing's EDT.
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val database = Room.inMemoryDatabaseBuilder<AppDatabase>(factory = AppDatabaseConstructor::initialize).setDriver(BundledSQLiteDriver()).build()
        val repository = AppRepository(database)
        val store = object : DataStore<Preferences> {
            override val data = MutableStateFlow(emptyPreferences())
            private val mutex = Mutex()
            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences = mutex.withLock { transform(data.value).also { data.value = it } }
        }
        val http = HttpClient(MockEngine { error("The Atlas UI test must not make network requests") })
        val viewModels = ViewModelStore()
        val area = NodeEntity(id = 1001, type = "area", title = "Atlas test area", inboxState = false)
        val project = NodeEntity(id = 1002, type = "project", title = "Atlas test project", areaId = area.id, inboxState = false)
        val note = NodeEntity(id = 1003, type = "note", title = "Atlas test note", content = "## Existing context", projectId = project.id, areaId = area.id, inboxState = false)
        listOf(area, project, note).forEach { repository.insertNode(it) }
        val viewModel = MainViewModel(repository, PreferencesRepository(store), CalendarManager(repository, http))
        viewModels.put("atlas-test", viewModel)
        try {
            rule.setContent { App(viewModel, modifier = Modifier.size(width.dp, height.dp)) }
            rule.waitUntil(timeoutMillis = 20_000) { rule.onAllNodesWithText(area.title).fetchSemanticsNodes().isNotEmpty() }
            save("space-home-app")
            rule.onNodeWithText("Dashboard modules").performClick()
            rule.onNodeWithText("Back to life overview").performClick()
            rule.onNodeWithText(area.title).assertExists()
            rule.onNode(hasText(area.title) and hasClickAction()).performScrollTo().performClick()
            rule.waitUntil(timeoutMillis = 10_000) { rule.onAllNodesWithText(project.title).fetchSemanticsNodes().isNotEmpty() }
            rule.onNode(hasText(project.title) and hasClickAction()).performScrollTo().performClick()
            rule.waitUntil(timeoutMillis = 10_000) { rule.onAllNodesWithText(note.title).fetchSemanticsNodes().isNotEmpty() }
            save("project-home-app")
            rule.onNode(hasText(note.title) and hasClickAction()).performScrollTo().performClick()
            rule.onNodeWithText("Open note editor").assertIsDisplayed()
            if (width >= 1200) rule.onNodeWithText("Add note").assertIsDisplayed()
            save("project-preview-app")
            rule.onNodeWithText("Open note editor").performClick()
            rule.waitUntil(timeoutMillis = 10_000) { rule.onAllNodesWithContentDescription("Note content").fetchSemanticsNodes().isNotEmpty() }
            rule.onNodeWithContentDescription("Note content").performScrollTo().performTextReplacement("## Revised context\nA note in its project.")
            rule.waitUntil(timeoutMillis = 10_000) { runBlocking { repository.getNodeById(note.id)?.content == "## Revised context\nA note in its project." } }
            val saved = repository.getNodeById(note.id)!!
            assertEquals(note.areaId, saved.areaId)
            assertEquals(note.projectId, saved.projectId)
            assertEquals(note.title, saved.title)
            rule.onNodeWithText("Preview", useUnmergedTree = true).performScrollTo().performClick()
            rule.onNodeWithText("Revised context").assertIsDisplayed()
            save("note-editor-app")
            rule.onNode(hasText(project.title) and hasClickAction()).performClick()
            rule.onNodeWithText("Add note").performClick()
            rule.onNode(hasSetTextAction()).performTextInput("Created inside project")
            rule.onNode(hasSetTextAction()).performImeAction()
            rule.waitUntil(timeoutMillis = 10_000) { rule.onAllNodesWithContentDescription("Note content").fetchSemanticsNodes().isNotEmpty() }
            val created = viewModel.allNodes.value.single { it.node.title == "Created inside project" }.node
            assertEquals(project.id, created.projectId)
            assertEquals(area.id, created.areaId)
            assertEquals(false, created.inboxState)
        } finally {
            rule.setContent { }
            viewModels.clear()
            http.close()
            database.close()
            Dispatchers.resetMain()
        }
    }

    }

    private fun save(name: String) {
        val file = File("build/reports/atlas/$name$evidenceSuffix.png")
        file.parentFile.mkdirs()
        Image.makeFromBitmap(rule.onRoot().captureToImage().asSkiaBitmap()).use { image -> image.encodeToData()!!.use { file.writeBytes(it.bytes) } }
    }
}
