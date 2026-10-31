package com.tajemniktv.tajos.domain.lens

import com.tajemniktv.tajos.ui.MaintenanceSnapshot
import com.tajemniktv.tajos.ui.MaintenanceStatusItem
import kotlin.test.Test
import kotlin.test.assertEquals

class DomainLensMaintenanceQueriesTest {
    private fun rows(offset: Long, recurring: Boolean = false) =
        listOf("bill", "subscription", "appointment", "prescription", "unknown_type", null).mapIndexed { index, type ->
            MaintenanceStatusItem(createTestNode(offset + index + 1, "Test item", type = "maintenance", maintenanceType = type), "high", recurring)
        }
    private fun snapshot() = MaintenanceSnapshot(active = rows(0), recurring = rows(10, true), overdue = rows(20))

    @Test fun financeQueriesUseTheirOwnBucketAndOnlyFinancialTypes() {
        val snapshot = snapshot()
        assertEquals(listOf(1L, 2L), DomainLensQueries.financeMaintenanceItems(snapshot).map { it.node.node.id })
        assertEquals(listOf(11L, 12L), DomainLensQueries.financeRecurringItems(snapshot).map { it.node.node.id })
        assertEquals(listOf(21L, 22L), DomainLensQueries.financeOverdueItems(snapshot).map { it.node.node.id })
    }

    @Test fun healthQueriesUseTheirOwnBucketAndOnlyMedicalTypes() {
        val snapshot = snapshot()
        assertEquals(listOf(3L, 4L), DomainLensQueries.healthMaintenanceItems(snapshot).map { it.node.node.id })
        assertEquals(listOf(13L, 14L), DomainLensQueries.healthRecurringItems(snapshot).map { it.node.node.id })
        assertEquals(listOf(23L, 24L), DomainLensQueries.healthOverdueItems(snapshot).map { it.node.node.id })
    }
}
