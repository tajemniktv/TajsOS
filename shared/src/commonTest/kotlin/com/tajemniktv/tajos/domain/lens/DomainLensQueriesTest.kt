package com.tajemniktv.tajos.domain.lens

import com.tajemniktv.tajos.data.*
import com.tajemniktv.tajos.ui.MaintenanceSnapshot
import com.tajemniktv.tajos.ui.MaintenanceStatusItem
import kotlin.test.*

class DomainLensQueriesTest {
    private fun assertDomainQueryResult(expectedIds: List<Long>, result: List<NodeWithPin>) {
        assertEquals(expectedIds.sorted(), result.map { it.node.id }.sorted())
    }

    @Test
    fun financeQueries_include_actions_knowledge_deadlines_and_maintenance_without_resource_types() {
        val financeTask = createTestNode(id = 10, type = "task", title = "Pay rent", dueAt = 2_000L, tags = listOf("finance"))
        val financeNote = createTestNode(id = 11, type = "note", title = "Insurance policy reference", noteType = "reference", updatedAt = 2_000L, tags = listOf("insurance"))
        val financeDeadline = createTestNode(id = 12, type = "note", title = "Tax filing deadline", dueAt = 1_000L, updatedAt = 1_000L)
        val unrelatedRecord = createTestNode(id = 13, type = "record", title = "Therapy reflection")

        val maintenanceItem =
            MaintenanceStatusItem(
                node = createTestNode(id = 14, type = "maintenance", title = "Renew bank card", maintenanceType = "renewal"),
                urgency = "medium",
                isRecurring = true,
            )

        val allNodes = listOf(financeTask, financeNote, financeDeadline, unrelatedRecord)
        val snapshot =
            MaintenanceSnapshot(
                active = listOf(maintenanceItem),
                recurring = listOf(maintenanceItem),
                overdue = listOf(maintenanceItem),
            )

        assertEquals(listOf(financeTask.node.id), DomainLensQueries.financeActionItems(allNodes).map { it.node.id })
        assertEquals(listOf(financeNote.node.id, financeDeadline.node.id), DomainLensQueries.financeKnowledgeItems(allNodes).map { it.node.id })
        assertEquals(listOf(financeDeadline.node.id, financeTask.node.id), DomainLensQueries.financeDeadlineItems(allNodes).map { it.node.id })
        assertEquals(listOf(maintenanceItem.node.node.id), DomainLensQueries.financeMaintenanceItems(snapshot).map { it.node.node.id })
        assertEquals(listOf(maintenanceItem.node.node.id), DomainLensQueries.financeRecurringItems(snapshot).map { it.node.node.id })
        assertEquals(listOf(maintenanceItem.node.node.id), DomainLensQueries.financeOverdueItems(snapshot).map { it.node.node.id })
    }

    @Test
    fun healthQueries_include_actions_knowledge_and_maintenance_without_special_domain_types() {
        val healthTask = createTestNode(id = 1, type = "task", title = "Book doctor appointment", tags = listOf("health"))
        val healthRecord = createTestNode(id = 2, type = "record", title = "Symptom log", updatedAt = 2_000L, tags = listOf("symptom"))
        val unrelatedNote = createTestNode(id = 3, type = "note", title = "Design references")

        val maintenanceItem =
            MaintenanceStatusItem(
                node = createTestNode(id = 4, type = "maintenance", title = "Refill prescription", maintenanceType = "prescription"),
                urgency = "high",
                isRecurring = true,
            )

        val allNodes = listOf(healthTask, healthRecord, unrelatedNote)
        val snapshot = MaintenanceSnapshot(active = listOf(maintenanceItem), overdue = listOf(maintenanceItem))

        assertEquals(listOf(healthTask.node.id), DomainLensQueries.healthActionItems(allNodes).map { it.node.id })
        assertEquals(listOf(healthRecord.node.id), DomainLensQueries.healthKnowledgeItems(allNodes).map { it.node.id })
        assertEquals(listOf(maintenanceItem.node.node.id), DomainLensQueries.healthMaintenanceItems(snapshot).map { it.node.node.id })
        assertEquals(listOf(maintenanceItem.node.node.id), DomainLensQueries.healthOverdueItems(snapshot).map { it.node.node.id })
    }

    @Test
    fun financeQueries_heuristics_edge_cases() {
        val titleMatch = createTestNode(id = 1, type = "task", title = "Update monthly budget")
        val contentMatch = createTestNode(id = 2, type = "task", title = "Task", updatedAt = 1_000L).copy(node = NodeEntity(id = 2, type = "task", title = "Task", content = "Got my paycheck today", updatedAt = 1_000L))
        val refNoteTitleMatch = createTestNode(id = 3, type = "note", title = "budget", noteType = "reference", updatedAt = 1_000L)
        val refNoteTagMatch = createTestNode(id = 4, type = "note", title = "Ref", noteType = "reference", tags = listOf("finance"), updatedAt = 1_000L)
        val nonMatchingRefNote = createTestNode(id = 5, type = "note", title = "General Info", noteType = "reference")
        val unrelatedTask = createTestNode(id = 6, type = "task", title = "Walk the dog")

        val allNodes = listOf(titleMatch, contentMatch, refNoteTitleMatch, refNoteTagMatch, nonMatchingRefNote, unrelatedTask)
        val actionItems = DomainLensQueries.financeActionItems(allNodes).map { it.node.id }
        assertEquals(listOf(1L, 2L), actionItems)
        val knowledgeItems = DomainLensQueries.financeKnowledgeItems(allNodes).map { it.node.id }
        assertEquals(listOf(3L, 4L), knowledgeItems.sorted()) // using sorted for stable assertion if updated_at is same
    }

    @Test
    fun healthQueries_heuristics_edge_cases() {
        val titleMatch = createTestNode(id = 1, type = "task", title = "See the doctor")
        val contentMatch = createTestNode(id = 2, type = "task", title = "Task", updatedAt = 1_000L).copy(node = NodeEntity(id = 2, type = "task", title = "Task", content = "Feeling a symptom", updatedAt = 1_000L))
        val reflectionNote = createTestNode(id = 3, type = "note", title = "Daily", noteType = "reflection", updatedAt = 1_000L)
        val journalNote = createTestNode(id = 4, type = "note", title = "Log", noteType = "journal", updatedAt = 1_000L)
        val unrelatedTask = createTestNode(id = 5, type = "task", title = "Buy groceries")

        val allNodes = listOf(titleMatch, contentMatch, reflectionNote, journalNote, unrelatedTask)

        val actionItems = DomainLensQueries.healthActionItems(allNodes).map { it.node.id }
        assertEquals(listOf(1L, 2L), actionItems)

        val knowledgeItems = DomainLensQueries.healthKnowledgeItems(allNodes).map { it.node.id }
        assertEquals(listOf(3L, 4L), knowledgeItems.sorted())
    }

    @Test
    fun financeActionItems_matches_by_content_keyword() {
        val financeTask = createTestNode(1, "Unrelated Title", "need to pay the invoice today")
        val nonFinanceTask = createTestNode(2, "Another Title", "just normal work")
        val allNodes = listOf(financeTask, nonFinanceTask)

        val result = DomainLensQueries.financeActionItems(allNodes)
        assertEquals(1, result.size)
        assertEquals(1L, result.first().node.id)
    }

    @Test
    fun healthActionItems_matches_by_content_and_title_keywords() {
        val healthTaskTitle = createTestNode(1, "Doctor appointment", "just checkup")
        val healthTaskContent = createTestNode(2, "Generic Task", "medical follow-up")
        val unrelatedTask = createTestNode(3, "Work", "writing code")

        val result = DomainLensQueries.healthActionItems(listOf(healthTaskTitle, healthTaskContent, unrelatedTask))
        assertEquals(2, result.size)
        assertEquals(setOf(1L, 2L), result.map { it.node.id }.toSet())
    }

    @Test
    fun financeActionItems_signals_and_case_insensitivity() {
        val nodeTitle = createTestNode(1, "my budget is tight")
        val nodeContent = createTestNode(2, "some task", "need to pay tax")
        val nodeTag = createTestNode(3, "some task", tags = listOf("money"))
        val nodeMaintenance = createTestNode(4, "some task", maintenanceType = "bill")
        val nodeReference = createTestNode(5, "some budget", type = "note", noteType = "reference")
        val nodeNone = createTestNode(6, "unrelated")
        val nodeTitleCase = createTestNode(7, "MY BUDGET")
        val nodeContentCase = createTestNode(8, "some task", "PAY TAX")
        val nodeTagCase = createTestNode(9, "some task", tags = listOf("MONEY"))

        val result = DomainLensQueries.financeActionItems(listOf(nodeTitle, nodeContent, nodeTag, nodeMaintenance, nodeReference, nodeNone, nodeTitleCase, nodeContentCase, nodeTagCase))
        assertDomainQueryResult(listOf(1L, 2L, 3L, 4L, 7L, 8L, 9L), result)
    }

    @Test
    fun financeKnowledgeItems_includes_reference_notes() {
        val nodeReferenceMatch = createTestNode(1, "some budget", type = "note", noteType = "reference")
        val nodeReferenceTagMatch = createTestNode(2, "some doc", type = "note", noteType = "reference", tags = listOf("finance"))
        val nodeReferenceNoMatch = createTestNode(3, "some doc", type = "note", noteType = "reference")

        val result = DomainLensQueries.financeKnowledgeItems(listOf(nodeReferenceMatch, nodeReferenceTagMatch, nodeReferenceNoMatch))
        assertDomainQueryResult(listOf(1L, 2L), result)
    }

    @Test
    fun healthActionItems_signals_and_case_insensitivity() {
        val nodeTitle = createTestNode(1, "see doctor")
        val nodeContent = createTestNode(2, "some task", "pick up medication")
        val nodeTag = createTestNode(3, "some task", tags = listOf("medical"))
        val nodeMaintenance = createTestNode(4, "some task", maintenanceType = "appointment")
        val nodeReflection = createTestNode(5, "feeling better", type = "note", noteType = "reflection")
        val nodeNone = createTestNode(6, "unrelated")
        val nodeTitleCase = createTestNode(7, "SEE DOCTOR")
        val nodeContentCase = createTestNode(8, "some task", "PICK UP MEDICATION")
        val nodeTagCase = createTestNode(9, "some task", tags = listOf("MEDICAL"))

        val result = DomainLensQueries.healthActionItems(listOf(nodeTitle, nodeContent, nodeTag, nodeMaintenance, nodeReflection, nodeNone, nodeTitleCase, nodeContentCase, nodeTagCase))
        assertDomainQueryResult(listOf(1L, 2L, 3L, 4L, 7L, 8L, 9L), result)
    }

    @Test
    fun healthKnowledgeItems_includes_health_notes() {
        val nodeReflection = createTestNode(1, "my health", type = "note", noteType = "reflection")
        val nodeJournal = createTestNode(2, "my thoughts", type = "note", noteType = "journal")
        val nodeOtherNote = createTestNode(3, "some text", type = "note")

        val result = DomainLensQueries.healthKnowledgeItems(listOf(nodeReflection, nodeJournal, nodeOtherNote))
        assertDomainQueryResult(listOf(1L, 2L), result)
    }

    @Test
    fun knowledgeItems_implicit_and_tag_matches() {
        val nodeFinanceRef = createTestNode(1, "some unrelated title", type = "note", noteType = "reference", tags = listOf("finance"))
        val nodeJournal = createTestNode(2, "random thought", type = "note", noteType = "journal")
        val nodeReflection = createTestNode(3, "another thought", type = "note", noteType = "reflection")

        val financeResult = DomainLensQueries.financeKnowledgeItems(listOf(nodeFinanceRef))
        val healthResult = DomainLensQueries.healthKnowledgeItems(listOf(nodeJournal, nodeReflection))

        assertEquals(1, financeResult.size)
        assertEquals(2, healthResult.size)
    }

    @Test
    fun edge_cases_and_exclusions() {
        val nodeReference = createTestNode(1, "some unrelated title", type = "note", noteType = "reference")
        val nodeNote = createTestNode(2, "random thought", type = "note")
        val nodeEmpty = createTestNode(3, "")

        val financeKnowledge = DomainLensQueries.financeKnowledgeItems(listOf(nodeReference))
        val healthKnowledge = DomainLensQueries.healthKnowledgeItems(listOf(nodeNote))
        val financeAction = DomainLensQueries.financeActionItems(listOf(nodeEmpty))
        val healthAction = DomainLensQueries.healthActionItems(listOf(nodeEmpty))

        assertEquals(0, financeKnowledge.size)
        assertEquals(0, healthKnowledge.size)
        assertEquals(0, financeAction.size)
        assertEquals(0, healthAction.size)
    }

    @Test
    fun negative_cases_and_substring_boundaries() {
        val nodeBillboard = createTestNode(1, "buy billboard space")
        val nodeTaxation = createTestNode(2, "taxation is high")
        val nodeUnrelated = createTestNode(3, "just a normal day")
        val nodeEmpty = createTestNode(4, "", "")

        val result = DomainLensQueries.financeActionItems(listOf(nodeBillboard, nodeTaxation, nodeUnrelated, nodeEmpty))
        assertDomainQueryResult(listOf(1L, 2L), result)
    }

    @Test
    fun referenceNoteCanMatchFinanceThroughContentAlone() {

        val nodeRefContentOnly = createTestNode(1, "normal title", content = "budget", type = "note", noteType = "reference")

        val result = DomainLensQueries.financeKnowledgeItems(listOf(nodeRefContentOnly))
        assertDomainQueryResult(listOf(1L), result)
    }

    @Test
    fun journalAndReflectionKindsInferHealthWithoutKeywords() {
        val nodeJournalOnly = createTestNode(1, "Daily Entry", "just thoughts", type = "note", noteType = "journal")
        val nodeReflectionOnly = createTestNode(2, "End of day", "reflecting", type = "note", noteType = "reflection")
        val result = DomainLensQueries.healthKnowledgeItems(listOf(nodeJournalOnly, nodeReflectionOnly))
        assertDomainQueryResult(listOf(1L, 2L), result)
    }

    @Test
    fun financeActionItems_matches_maintenance_or_content_separately() {
        val node1 = createTestNode(1, "title", "content bill text", "task")
        val node2 = createTestNode(2, "title", "content", "task", maintenanceType = "subscription")

        val result = DomainLensQueries.financeActionItems(listOf(node1, node2))
        assertDomainQueryResult(listOf(1L, 2L), result)
    }

    @Test
    fun healthActionItems_matches_maintenance_or_content_separately() {
        val node1 = createTestNode(1, "title", "content prescription here", "task")
        val node2 = createTestNode(2, "title", "content", "task", maintenanceType = "med_refill")

        val result = DomainLensQueries.healthActionItems(listOf(node1, node2))
        assertDomainQueryResult(listOf(1L, 2L), result)
    }

    @Test
    fun financeDeadlineItems_includes_only_items_with_due_date_and_sorts_correctly() {
        val noteNoDate = createTestNode(1, "Tax stuff", type = "note", dueAt = null, tags = listOf("finance"))
        val taskNoDate = createTestNode(2, "Pay bills", type = "task", dueAt = null, tags = listOf("finance"))
        val recordNoDate = createTestNode(3, "Budget record", type = "record", dueAt = null, tags = listOf("finance"))

        val taskLater = createTestNode(4, "Pay more bills", type = "task", dueAt = 5000L, tags = listOf("finance"))
        val taskEarlier = createTestNode(5, "Urgent tax", type = "task", dueAt = 1000L, tags = listOf("finance"))
        val noteMiddle = createTestNode(6, "Important finance note", type = "note", dueAt = 3000L, tags = listOf("finance"))

        val unrelatedTask = createTestNode(7, "Grocery list", type = "task", dueAt = 1000L) // No finance signal
        val archived = createTestNode(8, "Tax archive", status = "archived", dueAt = 500L, tags = listOf("finance"))
        val completed = createTestNode(9, "Tax paid", status = "done", dueAt = 500L, tags = listOf("finance"))

        val allNodes = listOf(noteNoDate, taskNoDate, recordNoDate, taskLater, taskEarlier, noteMiddle, unrelatedTask, archived, completed)

        val result = DomainLensQueries.financeDeadlineItems(allNodes)
        assertEquals(3, result.size)
        val resultIds = result.map { it.node.id }
        assertTrue(!resultIds.contains(1L))
        assertTrue(!resultIds.contains(2L))
        assertTrue(!resultIds.contains(3L))
        assertTrue(!resultIds.contains(7L))
        assertEquals(listOf(5L, 6L, 4L), resultIds)
    }

    @Test fun actionQueriesApplyLifecycleAndTaskKindBeforeReturningDomainMatches() {
        for ((label, title, query) in listOf(
            Triple("finance", "Pay tax", DomainLensQueries::financeActionItems),
            Triple("health", "See doctor", DomainLensQueries::healthActionItems),
        )) {
            for ((type, expected) in listOf("task" to true, "open_loop" to true, "note" to false, "record" to false, "project" to false)) {
                val rows = listOf(createTestNode(1, title, type = type), createTestNode(2, "Normal work"))
                assertEquals(if (expected) listOf(1L) else emptyList(), query(rows).map { it.node.id }, "$label type=$type")
            }
            for (status in listOf("active", "done", "completed", "archived", "someday")) {
                val rows = listOf(createTestNode(1, title, status = status))
                assertEquals(if (status == "active") listOf(1L) else emptyList(), query(rows).map { it.node.id }, "$label status=$status")
            }
            assertEquals(emptyList(), query(emptyList()), label)
        }
    }

    @Test fun knowledgeQueriesKeepActiveKnowledgeAndRejectTasksAndArchivedRows() {
        for ((label, title, query) in listOf(
            Triple("finance", "Finance reference", DomainLensQueries::financeKnowledgeItems),
            Triple("health", "Health log", DomainLensQueries::healthKnowledgeItems),
        )) {
            val rows = listOf(createTestNode(1, title, type = "note"), createTestNode(2, title, type = "record"),
                createTestNode(3, title, type = "note", status = "archived"), createTestNode(4, title, type = "task"),
                createTestNode(5, "Unrelated reference", type = "note", noteType = "reference"))
            assertEquals(setOf(1L, 2L), query(rows).map { it.node.id }.toSet(), label)
        }
    }

    @Test fun actionsSortByDeadlineWithNullsLastAndKnowledgeSortsNewestFirst() {
        for ((label, action, knowledge) in listOf(
            Triple("Finance", DomainLensQueries::financeActionItems, DomainLensQueries::financeKnowledgeItems),
            Triple("Health", DomainLensQueries::healthActionItems, DomainLensQueries::healthKnowledgeItems),
        )) {
            val tasks = listOf(createTestNode(1, label), createTestNode(2, label, dueAt = 3000),
                createTestNode(3, label, dueAt = 1000), createTestNode(4, label, dueAt = 2000))
            assertEquals(listOf(3L, 4L, 2L, 1L), action(tasks).map { it.node.id }, label)
            val notes = listOf(createTestNode(1, label, type = "note", updatedAt = 100),
                createTestNode(2, label, type = "note", updatedAt = 300), createTestNode(3, label, type = "note", updatedAt = 200))
            assertEquals(listOf(2L, 3L, 1L), knowledge(notes).map { it.node.id }, label)
        }
    }

    @Test fun blankAndEmptyInputsDoNotInventDomainMembership() {
        for (text in listOf("", "   ")) {
            for (type in listOf("task", "note")) {
                val rows = listOf(createTestNode(1, text, text, type = type))
                assertTrue(DomainLensQueries.financeActionItems(rows).isEmpty(), "$type '$text'")
                assertTrue(DomainLensQueries.healthActionItems(rows).isEmpty(), "$type '$text'")
                assertTrue(DomainLensQueries.financeKnowledgeItems(rows).isEmpty(), "$type '$text'")
                assertTrue(DomainLensQueries.healthKnowledgeItems(rows).isEmpty(), "$type '$text'")
            }
        }
    }
}
