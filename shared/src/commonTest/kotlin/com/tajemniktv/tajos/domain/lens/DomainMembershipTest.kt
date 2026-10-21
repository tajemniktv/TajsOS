package com.tajemniktv.tajos.domain.lens

import com.tajemniktv.tajos.data.ItemDomainEntity
import com.tajemniktv.tajos.data.NodeWithPin
import com.tajemniktv.tajos.data.withAssociatedDomain
import com.tajemniktv.tajos.domain.DomainKind
import com.tajemniktv.tajos.ui.MaintenanceSnapshot
import com.tajemniktv.tajos.ui.MaintenanceStatusItem
import com.tajemniktv.tajos.ui.main.calculators.calculateVaultsSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DomainMembershipTest {
    private fun NodeWithPin.assigned(vararg domains: DomainKind): NodeWithPin = copy(
        domainAssignments = domains.mapIndexed { index, domain ->
            ItemDomainEntity(node.id, domain.name, isPrimary = index == 0)
        },
    )

    @Test
    fun explicitEducationSuppressesEveryFinanceAndHealthSignal() {
        val node = createTestNode(
            1, "Doctor invoice", content = "Health budget", tags = listOf("finance", "health"),
            maintenanceType = "bill", noteType = "journal", dueAt = 100,
        ).assigned(DomainKind.EDUCATION)
        assertEquals(setOf(DomainKind.EDUCATION), DomainLensQueries.membership(node).domains)
        assertTrue(DomainLensQueries.membership(node).isExplicit)
        assertFalse(DomainLensQueries.membership(node).isInferred)
        assertTrue(DomainLensQueries.financeActionItems(listOf(node)).isEmpty())
        assertTrue(DomainLensQueries.healthActionItems(listOf(node)).isEmpty())
        assertTrue(DomainLensQueries.financeDeadlineItems(listOf(node)).isEmpty())
        val note = node.copy(node = node.node.copy(type = "note"))
        assertTrue(DomainLensQueries.financeKnowledgeItems(listOf(note)).isEmpty())
        assertTrue(DomainLensQueries.healthKnowledgeItems(listOf(note)).isEmpty())
    }

    @Test
    fun multipleAssignmentsIncludeNonPrimaryDomainsWithoutKeywords() {
        val node = createTestNode(1, "Plain", dueAt = 100)
            .assigned(DomainKind.RELATIONSHIPS, DomainKind.FINANCES, DomainKind.HEALTH)
        assertEquals(setOf(DomainKind.RELATIONSHIPS, DomainKind.FINANCES, DomainKind.HEALTH), DomainLensQueries.membership(node).domains)
        assertEquals(listOf(node), DomainLensQueries.financeActionItems(listOf(node)))
        assertEquals(listOf(node), DomainLensQueries.healthActionItems(listOf(node)))
        assertEquals(listOf(node), DomainLensQueries.financeDeadlineItems(listOf(node)))
        val note = node.copy(node = node.node.copy(type = "note"))
        assertEquals(listOf(note), DomainLensQueries.financeKnowledgeItems(listOf(note)))
        assertEquals(listOf(note), DomainLensQueries.healthKnowledgeItems(listOf(note)))
    }

    @Test
    fun emptyAssignmentsRetainAllInferredMembershipsAndUnmatchedItemsStayUnclassified() {
        val node = createTestNode(1, "Doctor invoice")
        assertEquals(setOf(DomainKind.FINANCES, DomainKind.HEALTH), DomainLensQueries.membership(node).domains)
        assertTrue(DomainLensQueries.membership(node).isInferred)
        val unmatched = DomainLensQueries.membership(createTestNode(2, "Plain"))
        assertTrue(unmatched.domains.isEmpty())
        assertFalse(unmatched.isExplicit)
        assertFalse(unmatched.isInferred)
    }

    @Test
    fun maintenanceBucketsAndTheirCountsUseTheSameMembershipAsOtherLenses() {
        val nodes = listOf(
            createTestNode(1, "Plain", type = "maintenance").assigned(DomainKind.FINANCES, DomainKind.HEALTH),
            createTestNode(2, "Doctor invoice", type = "maintenance", maintenanceType = "bill").assigned(DomainKind.EDUCATION),
            createTestNode(3, "Plain", type = "maintenance", maintenanceType = "prescription").assigned(DomainKind.FINANCES),
            createTestNode(4, "Doctor invoice", type = "maintenance"),
        )
        val items = nodes.map { MaintenanceStatusItem(node = it, urgency = "high", isRecurring = true) }
        val snapshot = MaintenanceSnapshot(active = items, recurring = items, overdue = items)
        val finance = listOf(1L, 3L, 4L)
        val health = listOf(1L, 4L)
        listOf(DomainLensQueries.financeMaintenanceItems(snapshot), DomainLensQueries.financeRecurringItems(snapshot), DomainLensQueries.financeOverdueItems(snapshot))
            .forEach { assertEquals(finance, it.map { item -> item.node.node.id }) }
        listOf(DomainLensQueries.healthMaintenanceItems(snapshot), DomainLensQueries.healthRecurringItems(snapshot), DomainLensQueries.healthOverdueItems(snapshot))
            .forEach { assertEquals(health, it.map { item -> item.node.node.id }) }
        assertEquals(finance.size, nodes.count { DomainLensQueries.belongsTo(it, DomainKind.FINANCES) })
        assertEquals(health.size, nodes.count { DomainLensQueries.belongsTo(it, DomainKind.HEALTH) })
    }

    @Test
    fun explicitMembershipPreservesLifecycleAndSortRules() {
        val late = createTestNode(1, "Plain", dueAt = 200).assigned(DomainKind.HEALTH, DomainKind.FINANCES)
        val early = createTestNode(2, "Plain", dueAt = 100).assigned(DomainKind.HEALTH, DomainKind.FINANCES)
        val archived = early.copy(node = early.node.copy(id = 3, status = "archived"))
        val done = late.copy(node = late.node.copy(id = 4, status = "done"))
        assertEquals(listOf(early, late), DomainLensQueries.financeActionItems(listOf(late, archived, done, early)))
        assertEquals(listOf(early, late), DomainLensQueries.healthActionItems(listOf(late, archived, done, early)))
    }

    @Test
    fun unknownPersistedKeysDoNotTriggerInferenceOrHideOtherKnownAssignments() {
        val node = createTestNode(1, "Doctor invoice").copy(domainAssignments = listOf(ItemDomainEntity(1, "FUTURE_DOMAIN")))
        assertTrue(DomainLensQueries.membership(node).isExplicit)
        assertTrue(DomainLensQueries.membership(node).domains.isEmpty())
        assertEquals(setOf(DomainKind.EDUCATION), DomainLensQueries.membership(node.copy(
            domainAssignments = node.domainAssignments + ItemDomainEntity(1, DomainKind.EDUCATION.name),
        )).domains)
    }

    @Test
    fun metadataMirrorDoesNotMergeWithOrResurrectTableAssignments() {
        val node = createTestNode(1, "Plain").let { it.copy(node = it.node.withAssociatedDomain(DomainKind.HEALTH)) }
        assertEquals(setOf(DomainKind.EDUCATION), DomainLensQueries.membership(node.assigned(DomainKind.EDUCATION)).domains)
        assertTrue(DomainLensQueries.membership(node).domains.isEmpty())
    }

    @Test
    fun vaultHealthReferenceAndItsCountShareLensMembershipAndRetainLegacyFallback() {
        val nodes = listOf(
            createTestNode(1, "Plain", type = "note").assigned(DomainKind.HEALTH),
            createTestNode(2, "Doctor", type = "note", tags = listOf("vault_medical")).assigned(DomainKind.EDUCATION),
            createTestNode(3, "Plain", type = "note", tags = listOf("health_reference")),
            createTestNode(4, "Plain", type = "note", tags = listOf("vault_medical")),
            createTestNode(5, "Insurance", type = "note"),
            createTestNode(6, "Doctor", type = "note", status = "archived"),
            createTestNode(7, "Doctor", type = "task"),
        )
        val snapshot = calculateVaultsSnapshot(nodes)
        assertEquals(listOf(1L, 3L, 4L, 5L), snapshot.healthReference.map { it.node.id })
        assertEquals(DomainLensQueries.healthKnowledgeItems(nodes), snapshot.healthReference)
        assertEquals(4, snapshot.healthReference.size)
    }
}
