package com.tajemniktv.tajos.ui.screens.dashboard

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.data.NodeWithPin
import com.tajemniktv.tajos.ui.DashboardUIState
import com.tajemniktv.tajos.ui.theme.TajsOSTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class DashboardSuggestionsTest {
    @get:Rule val rule = createComposeRule()
    private val opened = mutableListOf<Long>()
    private val task = NodeWithPin(NodeEntity(id = 10, type = "task", title = "Selected task", areaId = 2), null)
    private val other = NodeWithPin(NodeEntity(id = 20, type = "task", title = "Other task", areaId = 3), null)

    @Test
    fun emptyMapDoesNotRenderABatch() {
        render(emptyMap())
        rule.onNodeWithText("BATCH SUGGESTION", substring = true).assertDoesNotExist()
    }

    @Test
    fun allEmptyBatchesAreSkippedWithoutCrashing() {
        render(linkedMapOf(1L to emptyList(), null to emptyList()))
        rule.onNodeWithText("BATCH SUGGESTION", substring = true).assertDoesNotExist()
    }

    @Test
    fun firstEmptyBatchIsSkippedAndSelectedTaskOpensByItsId() {
        render(linkedMapOf(1L to emptyList(), 2L to listOf(task), 3L to listOf(other)))
        rule.onNodeWithText("BATCH SUGGESTION // Work").assertIsDisplayed()
        rule.onNodeWithText("Other task").assertDoesNotExist()
        rule.onNodeWithText("Selected task").performClick()
        rule.runOnIdle { assertEquals(listOf(10L), opened) }
    }

    @Test
    fun firstNonEmptyBatchWinsAndUsesItsFirstTaskArea() {
        render(linkedMapOf(99L to listOf(task, other), 3L to listOf(other)))
        rule.onNodeWithText("BATCH SUGGESTION // Work").assertIsDisplayed()
        rule.onNodeWithText("You have 2 tasks in Work. Batch them?").assertIsDisplayed()
    }

    @Test
    fun missingOrUnassignedAreaUsesGeneral() {
        render(mapOf(null to listOf(task.copy(node = task.node.copy(areaId = null)))))
        rule.onNodeWithText("BATCH SUGGESTION // GENERAL").assertIsDisplayed()
    }

    @Test
    fun unknownAreaUsesGeneralWithoutDroppingTheTask() {
        render(mapOf(99L to listOf(task.copy(node = task.node.copy(areaId = 99)))))
        rule.onNodeWithText("BATCH SUGGESTION // GENERAL").assertIsDisplayed()
        rule.onNodeWithText("Selected task").assertIsDisplayed()
    }

    private fun render(batches: Map<Long?, List<NodeWithPin>>) {
        rule.setContent {
            TajsOSTheme {
                DashboardSuggestions(
                    DashboardUIState(batchableTasks = batches),
                    listOf(NodeEntity(id = 2, type = "area", title = "Work")),
                    null, { opened += it }, {},
                )
            }
        }
    }
}
