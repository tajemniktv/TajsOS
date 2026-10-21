package com.tajemniktv.tajos.ui.screens.notes

import com.tajemniktv.tajos.data.ItemDomainEntity
import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.data.NodeWithPin
import com.tajemniktv.tajos.domain.DomainKind
import com.tajemniktv.tajos.domain.lens.DomainLensQueries
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotesDomainMembershipTest {
    @Test
    fun explicitEducationOverridesHealthKeywordsInNotesAndLens() {
        val node = note("Medical course", DomainKind.EDUCATION)
        val item = node.toNotesWorkspaceItem(emptyList())
        assertEquals(setOf(NotesDomain.STUDY), item.domains)
        assertFalse(item.isDomainInferred)
        assertTrue(DomainLensQueries.healthKnowledgeItems(listOf(node)).isEmpty())
    }

    @Test
    fun allExplicitDomainsRemainFilterableEvenWithoutSignals() {
        val node = note("Plain", *DomainKind.entries.toTypedArray())
        assertEquals(setOf(NotesDomain.STUDY, NotesDomain.HEALTH, NotesDomain.FINANCES, NotesDomain.RELATIONSHIPS), notesDomains(node))
        assertEquals(listOf(node), DomainLensQueries.financeKnowledgeItems(listOf(node)))
        assertEquals(listOf(node), DomainLensQueries.healthKnowledgeItems(listOf(node)))
    }

    @Test
    fun automaticFinanceAndHealthMembershipMatchesLensResults() {
        val node = note("Doctor invoice")
        assertEquals(setOf(NotesDomain.FINANCES, NotesDomain.HEALTH), notesDomains(node))
        assertTrue(node.toNotesWorkspaceItem(emptyList()).isDomainInferred)
        assertEquals(listOf(node), DomainLensQueries.financeKnowledgeItems(listOf(node)))
        assertEquals(listOf(node), DomainLensQueries.healthKnowledgeItems(listOf(node)))
    }

    @Test
    fun localWorkspaceBucketsRemainAvailableForUnclassifiedNotes() {
        assertEquals(setOf(NotesDomain.STUDY), notesDomains(note("Course outline")))
        assertEquals(setOf(NotesDomain.WORK), notesDomains(note("Client meeting")))
        assertEquals(setOf(NotesDomain.PERSONAL), notesDomains(note("Plain")))
        assertEquals(setOf(NotesDomain.RELATIONSHIPS), notesDomains(note("Client meeting", DomainKind.RELATIONSHIPS)))
    }

    private fun note(title: String, vararg domains: DomainKind) = NodeWithPin(
        node = NodeEntity(id = 1, type = "note", title = title), pin = null,
        domainAssignments = domains.map { ItemDomainEntity(1, it.name) },
    )
}
