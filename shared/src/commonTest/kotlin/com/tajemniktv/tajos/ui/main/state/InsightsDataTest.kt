package com.tajemniktv.tajos.ui.main.state

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InsightsDataTest {
    @Test
    fun emptyStateHasZeroMetricsAndUsesMinusOneForMissingFocusHour() {
        val data = InsightsData()
        assertEquals(0, data.weeklyCaptures)
        assertEquals(0, data.weeklyCompletions)
        assertEquals(0.0, data.weeklyFocusHours)
        assertEquals(-1, data.bestFocusHour)
        assertEquals(0.0, data.avgMood)
        assertEquals(0.0, data.avgEnergy)
        assertEquals(0.0, data.avgFocus)
        assertTrue(data.neglectedProjects.isEmpty())
        assertEquals(0, data.inboxGrowth)
        assertEquals(0.0, data.archiveRate)
        assertTrue(data.completionsByArea.isEmpty())
        assertTrue(data.completionsByProject.isEmpty())
    }
}
