package com.tajemniktv.tajos.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class PreferencesRepositoryDesktopWindowPlacementTest {
    private suspend fun withFile(block: suspend (File) -> Unit) {
        val file = Files.createTempFile("tajsos-prefs-test", ".preferences_pb").toFile()
        try { block(file) } finally { check(file.delete()) }
    }

    private suspend fun withStore(file: File, block: suspend (PreferencesRepository) -> Unit) {
        val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job), produceFile = { file })
        try { block(PreferencesRepository(store)) } finally { job.cancelAndJoin() }
    }

    @Test fun newFileUsesRestoreLastWithoutGeometry() = runTest {
        withFile { file -> withStore(file) { repo ->
            assertEquals(DesktopWindowStartupMode.RESTORE_LAST, repo.desktopWindowStartupMode.first())
            assertEquals(PreferencesRepository.DesktopWindowPlacement(null, null, null, null, false), repo.desktopWindowPlacement.first())
        } }
    }

    @Test fun placementMinimumSizeAndStartupModeSurviveClosingAndReopening() = runTest {
        withFile { file ->
            withStore(file) { repo ->
                repo.updateDesktopWindowPlacement(PreferencesRepository.DesktopWindowPlacement(140, 72, 300, 220, true))
                repo.updateDesktopWindowStartupMode(DesktopWindowStartupMode.ALWAYS_MAXIMIZED)
            }
            withStore(file) { repo ->
                assertEquals(PreferencesRepository.DesktopWindowPlacement(140, 72, 640, 480, true), repo.desktopWindowPlacement.first())
                assertEquals(DesktopWindowStartupMode.ALWAYS_MAXIMIZED, repo.desktopWindowStartupMode.first())
            }
        }
    }

    @Test fun clearingPreviouslyStoredGeometrySurvivesReopening() = runTest {
        withFile { file ->
            withStore(file) { repo -> repo.updateDesktopWindowPlacement(PreferencesRepository.DesktopWindowPlacement(10, 20, 1000, 800, true)) }
            withStore(file) { repo ->
                assertEquals(10, repo.desktopWindowPlacement.first().xDp)
                repo.updateDesktopWindowPlacement(PreferencesRepository.DesktopWindowPlacement(null, null, null, null, false))
            }
            withStore(file) { repo ->
                assertEquals(PreferencesRepository.DesktopWindowPlacement(null, null, null, null, false), repo.desktopWindowPlacement.first())
            }
        }
    }
}
