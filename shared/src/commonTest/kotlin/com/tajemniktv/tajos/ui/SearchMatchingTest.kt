package com.tajemniktv.tajos.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SearchMatchingTest {
    @Test fun blankAndEmptyHashtagQueriesNeverMatch() {
        val node = buildTestNode(1, "Title", "Content", tags = listOf("MyTag"))
        for (query in listOf("", " ", "   ", "\t\n", "#", "# ", "#  ", "#   ", " # "))
            assertFalse(FilterHelper.matchesQuery(node, query), "query='$query'")
    }

    @Test fun normalQueriesSearchTitleBodyAndPartialTagsWithoutCaseSensitivity() {
        for ((node, query) in listOf(
            buildTestNode(1, "Hello World") to "hello", buildTestNode(2, "Hello World") to "WORLD",
            buildTestNode(3, "", "Some Content") to "some", buildTestNode(4, "FindMe") to "findme",
            buildTestNode(5, "", "findMeHere") to "FINDME", buildTestNode(6, "", tags = listOf("FindMeTag")) to "find",
            buildTestNode(7, "", tags = listOf("urgent", "WORK")) to "work",
            buildTestNode(8, "", tags = listOf("my special tag")) to "special",
        )) {
            assertTrue(FilterHelper.matchesQuery(node, query), "id=${node.node.id} query=$query")
            assertFalse(FilterHelper.matchesQuery(node, "absent-value"), "id=${node.node.id}")
        }
    }

    @Test fun hashtagQueriesOnlySearchTagsAndAllowTrimmedPartialCaseInsensitiveMatches() {
        val node = buildTestNode(1, "keyword", "keyword", tags = listOf("MyTag", "Another", "urgent"))
        for (query in listOf("#mytag", "#MYTAG", "#  mytag  ", "#tag", "#urgent"))
            assertTrue(FilterHelper.matchesQuery(node, query), query)
        for (query in listOf("#keyword", "#notag", "#missing")) assertFalse(FilterHelper.matchesQuery(node, query), query)
    }

    @Test fun emptyFieldsDoNotHideMatchesInOtherFieldsOrCreateMissingMatches() {
        val titleOnly = buildTestNode(1, "my title")
        val contentOnly = buildTestNode(2, "", "my content")
        assertTrue(FilterHelper.matchesQuery(titleOnly, "title"))
        assertFalse(FilterHelper.matchesQuery(titleOnly, "content"))
        assertTrue(FilterHelper.matchesQuery(contentOnly, "content"))
        assertFalse(FilterHelper.matchesQuery(contentOnly, "title"))
        assertFalse(FilterHelper.matchesQuery(buildTestNode(3, ""), "anything"))
    }
}
