/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.main.state

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.test.*

@OptIn(ExperimentalCoroutinesApi::class)
class ProtocolSessionControllerTest {
    @Test fun failedEndRetainsRunAndNotesForRetry() = runTest {
        var fail = true
        val saved = mutableListOf<Triple<Long, String, Boolean>>()
        val controller = ProtocolSessionController(this, { _, _ -> 7 }) { id, notes, completed ->
            if (fail) error("Unavailable")
            saved += Triple(id, notes, completed)
        }
        controller.start("Routine", "test")
        runCurrent()
        controller.editNotes("Keep me")
        controller.end()
        runCurrent()
        assertEquals(7L, controller.state.value.historyId)
        assertEquals("Keep me", controller.state.value.notes)
        assertTrue(controller.state.value.saveFailed)
        fail = false
        controller.end()
        runCurrent()
        assertEquals(listOf(Triple(7L, "Keep me", true)), saved)
        assertNull(controller.state.value.historyId)
        assertEquals("", controller.state.value.notes)
    }

    @Test fun switchingRunsSavesPreviousNotesBeforeStartingAnother() = runTest {
        var nextId = 0L
        var fail = false
        val saved = mutableListOf<Triple<Long, String, Boolean>>()
        val controller = ProtocolSessionController(this, { _, _ -> ++nextId }) { id, notes, completed ->
            if (fail) error("Unavailable")
            saved += Triple(id, notes, completed)
        }
        controller.start("First", "test")
        runCurrent()
        controller.editNotes("First notes")
        fail = true
        controller.start("Second", "test")
        runCurrent()
        assertEquals(1L, nextId)
        assertEquals("First notes", controller.state.value.notes)
        fail = false
        controller.start("Second", "test")
        runCurrent()
        assertEquals(listOf(Triple(1L, "First notes", false)), saved)
        assertEquals(2L, controller.state.value.historyId)
        assertEquals("", controller.state.value.notes)
    }

    @Test fun repeatedClicksDuringPersistenceCannotStartOrFinishAnotherRun() = runTest {
        val gate = CompletableDeferred<Unit>()
        var starts = 0
        val controller = ProtocolSessionController(this, { _, _ -> ++starts; gate.await(); 4 }) { _, _, _ -> }
        controller.start("Routine", "test")
        controller.start("Duplicate", "test")
        controller.end()
        runCurrent()
        assertEquals(1, starts)
        assertTrue(controller.state.value.busy)
        gate.complete(Unit)
        runCurrent()
        assertEquals(4L, controller.state.value.historyId)
    }
}
