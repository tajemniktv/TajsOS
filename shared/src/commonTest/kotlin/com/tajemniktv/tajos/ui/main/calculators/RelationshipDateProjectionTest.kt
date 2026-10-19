/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.main.calculators

import com.tajemniktv.tajos.data.*
import kotlin.test.*

class RelationshipDateProjectionTest {
    @Test fun importantDatesAndFollowUpsUseSeparateOwnersAndIgnoreAmbiguousLegacyDate() {
        val day = 86_400_000L
        val now = 100 * day
        val person = NodeEntity(id = 1, type = "person", title = "Person", dueAt = now)
            .withPersonImportantDate(now + 5 * day)
        val followUp = NodeEntity(id = 2, type = "task", title = "Contact", dueAt = now + 2 * day,
            openLoopType = "follow_up")
        val relations = listOf(RelationEntity(fromNodeId = 1, toNodeId = 2, relationType = "FOLLOW_UP"))
        fun snapshot(task: NodeEntity) = calculateRelationshipSnapshot(
            listOf(NodeWithPin(person, null), NodeWithPin(task, null)), relations, now)
        val active = snapshot(followUp)
        assertEquals(2, active.people.single().followUpDueInDays)
        assertEquals(5, active.upcomingImportantDates.single().importantDateDueInDays)
        assertEquals(1, active.followUpNeeded.size)
        val completed = snapshot(followUp.copy(status = "done"))
        assertNull(completed.people.single().followUpDueInDays)
        assertEquals(5, completed.upcomingImportantDates.single().importantDateDueInDays)
        val legacyOnly = calculateRelationshipSnapshot(listOf(NodeWithPin(person.copy(metadataJson = null), null)), emptyList(), now)
        assertNull(legacyOnly.people.single().followUpDueInDays)
        assertTrue(legacyOnly.upcomingImportantDates.isEmpty())
    }
}
