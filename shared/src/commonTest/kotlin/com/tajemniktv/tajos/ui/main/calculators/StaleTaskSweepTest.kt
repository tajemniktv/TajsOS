/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.main.calculators

import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.data.TaskState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.time.Duration.Companion.days

@Suppress("TestMethodWithoutAssertion")
class StaleTaskSweepTest {

    @Test
    fun `calculateStaleTasks respects cutoff boundary`() {
        val now = Instant.parse("2026-10-31T12:00:00Z")
        val exactly3DaysAgo = (now - 3.days).toEpochMilliseconds()
        val justUnder3DaysAgo = exactly3DaysAgo + 1000 // 1 second newer
        val justOver3DaysAgo = exactly3DaysAgo - 1000 // 1 second older

        val taskNewer = NodeEntity(title = "test", type = "task", dueAt = justUnder3DaysAgo)
        val taskExactly = NodeEntity(title = "test", type = "task", dueAt = exactly3DaysAgo)
        val taskOlder = NodeEntity(title = "test", type = "task", dueAt = justOver3DaysAgo)

        val result = calculateStaleTasks(listOf(taskNewer, taskExactly, taskOlder), now)

        assertEquals(1, result.size)
        assertEquals(taskOlder, result[0])
    }

    @Test
    fun `calculateStaleTasks includes valid stale tasks`() {
        val now = Instant.parse("2026-10-31T12:00:00Z")
        val staleTime = (now - 5.days).toEpochMilliseconds()

        val validTask = NodeEntity(title = "test", type = "task", dueAt = staleTime)

        val result = calculateStaleTasks(listOf(validTask), now)
        assertEquals(1, result.size)
        assertEquals(validTask, result[0])
    }

    @Test fun eachExclusionIndependentlyProtectsAnOtherwiseEligibleStaleTask() {
        val now = Instant.parse("2026-10-31T12:00:00Z")
        val eligible = NodeEntity(id = 1, title = "Task", type = "task", dueAt = (now - 4.days).toEpochMilliseconds())
        assertEquals(listOf(eligible), calculateStaleTasks(listOf(eligible), now))
        for ((case, node) in listOf("note" to eligible.copy(type = "note"),
            "done" to eligible.copy(status = "done"), "archived" to eligible.copy(status = "archived"),
            "someday" to eligible.copy(status = TaskState.SOMEDAY.storageKey),
            "recurring flag" to eligible.copy(isRecurring = true), "recurring interval" to eligible.copy(recurringInterval = "DAILY"),
            "pinned" to eligible.copy(isPinned = true), "undated" to eligible.copy(dueAt = null))) {
            assertEquals(emptyList(), calculateStaleTasks(listOf(node), now), case)
        }
    }
}
