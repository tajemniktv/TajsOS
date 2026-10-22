package com.tajemniktv.tajos.ui.screens.notes

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import kotlin.test.*

class MarkdownEditingTest {
    @Test fun headingStartsAtTheBeginningOfTheCurrentLine() {
        val result = insertMarkdown(TextFieldValue("before\nword after", TextRange(11)), "## ")
        assertEquals("before\n## word after", result.text)
        assertEquals(TextRange(14), result.selection)
    }
    @Test fun listFormatsEachSelectedLine() {
        val result = insertMarkdown(TextFieldValue("one\ntwo", TextRange(0, 7)), "- ")
        assertEquals("- one\n- two", result.text)
        assertEquals(TextRange(2, 11), result.selection)
    }
    @Test fun formattingPreservesUnselectedTextAndSelection() {
        val result = insertMarkdown(TextFieldValue("before word after", TextRange(11, 7)), "**", "**")
        assertEquals("before **word** after", result.text)
        assertEquals(TextRange(9, 13), result.selection)
    }
    @Test fun emptySelectionLeavesCursorBetweenMarkers() {
        val result = insertMarkdown(TextFieldValue("abc", TextRange(3)), "**", "**")
        assertEquals("abc****", result.text)
        assertEquals(TextRange(5), result.selection)
    }
}
