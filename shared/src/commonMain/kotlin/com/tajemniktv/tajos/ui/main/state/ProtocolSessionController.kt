/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.main.state

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class ProtocolSessionState(
    val historyId: Long? = null,
    val notes: String = "",
    val busy: Boolean = false,
    val saveFailed: Boolean = false,
)

/** Root-owned draft bound to a specific run, retained across navigation and failed saves. */
class ProtocolSessionController(
    private val scope: CoroutineScope,
    private val startRun: suspend (String, String) -> Long,
    private val saveRun: suspend (Long, String, Boolean) -> Unit,
) {
    private val mutableState = MutableStateFlow(ProtocolSessionState())
    val state = mutableState.asStateFlow()

    fun editNotes(notes: String) {
        val current = mutableState.value
        if (current.historyId != null && !current.busy) {
            mutableState.value = current.copy(notes = notes, saveFailed = false)
        }
    }

    fun start(label: String, source: String) = operation {
        val previous = mutableState.value
        previous.historyId?.let { saveRun(it, previous.notes, false) }
        val historyId = startRun(label, source)
        mutableState.value = ProtocolSessionState(historyId = historyId, busy = true)
    }

    fun end() = operation {
        val current = mutableState.value
        val historyId = current.historyId ?: return@operation
        saveRun(historyId, current.notes, true)
        mutableState.value = ProtocolSessionState(busy = true)
    }

    private fun operation(block: suspend () -> Unit) {
        if (mutableState.value.busy) return
        mutableState.value = mutableState.value.copy(busy = true, saveFailed = false)
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                mutableState.value = mutableState.value.copy(saveFailed = true)
            } finally {
                mutableState.value = mutableState.value.copy(busy = false)
            }
        }
    }
}
