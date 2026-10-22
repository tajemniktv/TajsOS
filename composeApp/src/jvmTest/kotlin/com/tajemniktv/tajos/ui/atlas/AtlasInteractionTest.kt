package com.tajemniktv.tajos.ui.atlas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.ui.Screen
import com.tajemniktv.tajos.ui.components.atlas.ItemPreviewPane
import com.tajemniktv.tajos.ui.screens.dashboard.*
import com.tajemniktv.tajos.ui.screens.notes.MarkdownNoteEditor
import com.tajemniktv.tajos.ui.theme.TajsOSTheme
import org.jetbrains.skia.Image
import org.junit.Rule
import org.junit.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AtlasInteractionTest {
    @get:Rule val rule = createComposeRule()
    private val area = NodeEntity(id = 1, type = "area", title = "Work & university")
    private val project = NodeEntity(id = 2, type = "project", title = "Website refresh", areaId = 1)
    private val note = NodeEntity(id = 3, type = "note", title = "Research notes", areaId = 1, projectId = 2, content = "## What people need\nVisitors need **clear navigation**.\n- Relevant examples\n- A way to get in touch")

    @Test fun overviewOpensCanonicalAreaAndNoteAndKeepsNarrowActionsReachable() {
        val destinations = mutableListOf<String>()
        val opened = mutableListOf<Long>()
        rule.setContent {
            TajsOSTheme {
                Box(Modifier.size(360.dp, 800.dp)) {
                    AtlasDashboardContent(buildAtlasSnapshot(listOf(area, project, note)), 0, { destinations += it }, { opened += it }, {})
                }
            }
        }
        rule.onNodeWithText("1 project · 1 item").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(area.title).performScrollTo().performClick()
        rule.runOnIdle { assertEquals(Screen.AreaDetail.route.replace("{${Screen.PARAM_AREA_ID}}", "1"), destinations.single()) }
        rule.onNodeWithText(note.title).performScrollTo().performClick()
        rule.runOnIdle { assertEquals(listOf(3L), opened) }
        rule.onNodeWithText("Capture").performScrollTo().assertIsDisplayed()
        save("atlas-narrow")
    }

    @Test fun overviewRendersDesktopFixture() {
        rule.setContent {
            TajsOSTheme { Box(Modifier.size(1280.dp, 850.dp).background(TajsOSTheme.Background).padding(32.dp)) {
                AtlasDashboardContent(buildAtlasSnapshot(listOf(area, project, note,
                    NodeEntity(id=4,type="area",title="Home"), NodeEntity(id=5,type="area",title="Health"),
                    NodeEntity(id=6,type="task",title="Review the prototype",dueAt=1792778400000))), 1792700000000, {}, {}, {})
            } }
        }
        rule.onNodeWithText("Life overview").assertIsDisplayed()
        rule.onNodeWithText("Research notes").assertIsDisplayed()
        save("atlas-desktop")
    }

    @Test fun previewKeepsContextAndOffersEditorWithEscapeDismissal() {
        var edits = 0
        var closes = 0
        rule.setContent {
            TajsOSTheme { Box(Modifier.size(420.dp, 800.dp)) {
                ItemPreviewPane(note, area, project, { closes++ }, { edits++ }, {})
            } }
        }
        rule.onNodeWithText(project.title).assertIsDisplayed()
        rule.onNodeWithText("Open note editor").performClick()
        rule.runOnIdle { assertEquals(1, edits) }
        save("note-preview")
        rule.onNodeWithContentDescription("Close preview").performKeyInput { pressKey(Key.Escape) }
        rule.runOnIdle { assertEquals(1, closes) }
    }

    @Test fun markdownWritingAndPreviewRetainSourceAtLargeText() {
        var source by mutableStateOf("")
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 1.3f)) {
                TajsOSTheme { Box(Modifier.size(360.dp,800.dp).background(TajsOSTheme.Background).verticalScroll(rememberScrollState())) {
                    MarkdownNoteEditor(source, { source = it })
                } }
            }
        }
        rule.onNodeWithContentDescription("Note content").performTextInput("## A real note\nKeep **important context** together.")
        rule.onNodeWithText("Preview").performScrollTo().performClick()
        rule.onNodeWithText("A real note").assertIsDisplayed()
        rule.runOnIdle { assertTrue(source.startsWith("## A real note")); assertTrue(source.contains("**important context**")) }
        save("note-editor-large-text")
        rule.onNodeWithText("Write").performClick()
        rule.onNodeWithContentDescription("Note content").assertTextContains("## A real note\nKeep **important context** together.")
    }

    private fun save(name: String) {
        val file = File("build/reports/atlas/$name.png")
        file.parentFile.mkdirs()
        Image.makeFromBitmap(rule.onRoot().captureToImage().asSkiaBitmap()).use { image -> image.encodeToData()!!.use { file.writeBytes(it.bytes) } }
    }
}
