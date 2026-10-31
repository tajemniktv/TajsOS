package com.tajemniktv.tajos.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NodeEntityTest {
    @Test
    fun newTaskDefaultsToActiveInboxWithoutSchedulingOrHistory() {
        val node = NodeEntity(type = "task", title = "New task")
        assertEquals("active", node.status)
        assertTrue(node.inboxState)
        assertFalse(node.isRecurring)
        assertFalse(node.isPinned)
        assertNull(node.recurringInterval)
        assertNull(node.reminderAt)
        assertNull(node.archivedAt)
        assertNull(node.completedAt)
        assertNull(node.projectId)
        assertNull(node.areaId)
    }

    @Test
    fun nodeWithPin_isPinnedToToday_isTrueWhenPinIsNotNull() {
        val node = NodeEntity(type = "task", title = "Pinned")
        val pin = TodayPinEntity(nodeId = node.id, date = "2026-01-01", position = 0)
        val nodeWithPin = NodeWithPin(node = node, pin = pin)
        assertTrue(nodeWithPin.isPinnedToToday)
    }

    @Test
    fun nodeWithPin_isPinnedToToday_isFalseWhenPinIsNull() {
        val node = NodeEntity(type = "task", title = "Not Pinned")
        val nodeWithPin = NodeWithPin(node = node, pin = null)
        assertFalse(nodeWithPin.isPinnedToToday)
    }
}
