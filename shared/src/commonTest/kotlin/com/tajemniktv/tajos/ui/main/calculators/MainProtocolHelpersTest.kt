package com.tajemniktv.tajos.ui.main.calculators

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days

import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import com.tajemniktv.tajos.data.ModeEntity
import com.tajemniktv.tajos.data.TrackEntryEntity

class MainProtocolHelpersTest {

    @Test
    fun testNormalizeProtocolLabel() {
        assertEquals("hello world", normalizeProtocolLabel("Hello World!"))
        assertEquals("hello world", normalizeProtocolLabel("  Hello... World  "))
        assertEquals("hello 123", normalizeProtocolLabel("Hello 123"))
        assertEquals("", normalizeProtocolLabel("   !!!   "))
    }

    @Test
    fun testBuildPlaybookRelationshipContext() {
        assertEquals("playbook", buildPlaybookRelationshipContext(null))
        assertEquals("playbook", buildPlaybookRelationshipContext(""))
        assertEquals("playbook", buildPlaybookRelationshipContext("   "))
        assertEquals("playbook|mode=WORK", buildPlaybookRelationshipContext("work"))
        assertEquals("playbook|mode=WORK", buildPlaybookRelationshipContext(" WORK "))
    }

    @Test
    fun testParsePlaybookModeKey() {
        assertNull(parsePlaybookModeKey(null))
        assertNull(parsePlaybookModeKey(""))
        assertNull(parsePlaybookModeKey("playbook"))
        assertNull(parsePlaybookModeKey("playbook|mode="))
        assertNull(parsePlaybookModeKey("playbook|mode=   "))

        assertEquals("WORK", parsePlaybookModeKey("playbook|mode=work"))
        assertEquals("WORK", parsePlaybookModeKey("playbook|mode=WORK"))
        assertEquals("WORK", parsePlaybookModeKey("playbook|mode= WORK "))
    }

    @Test
    fun testProtocolChecklistProgress() {
        val emptyContent = ""
        val (emptyDone, emptyTotal) = protocolChecklistProgress(emptyContent)
        assertEquals(0, emptyDone)
        assertEquals(0, emptyTotal)

        val oneDone = "- [x] task"
        val (oneD, oneT) = protocolChecklistProgress(oneDone)
        assertEquals(1, oneD)
        assertEquals(1, oneT)

        val multiple = """
            ## Checklist
            - [ ] Task 1
            - [x] Task 2
            - [ ] Task 3
            Some text
        """.trimIndent()
        val (multiDone, multiTotal) = protocolChecklistProgress(multiple)
        assertEquals(1, multiDone)
        assertEquals(3, multiTotal)
    }

    @Test
    fun testCalculateNextRecurringDate() {
        val epochMs = 1704067200000L // 2024-01-01 00:00:00 UTC

        // 1 day = 86400000 ms
        assertEquals(epochMs + 86400000L, calculateNextRecurringDate(epochMs, "daily"))
        assertEquals(epochMs + 86400000L, calculateNextRecurringDate(epochMs, "DAILY"))

        // 7 days = 604800000 ms
        assertEquals(epochMs + 604800000L, calculateNextRecurringDate(epochMs, "weekly"))

        // 30 days = 2592000000 ms
        assertEquals(epochMs + 2592000000L, calculateNextRecurringDate(epochMs, "monthly"))

        // fallback
        assertEquals(epochMs + 86400000L, calculateNextRecurringDate(epochMs, "unknown"))
    }

    @Test
    fun testFindProtocolTemplate() {
        val t1 = com.tajemniktv.tajos.ui.main.state.TransitionProtocolTemplate("morning_startup", "Morning Startup", emptyList())
        val t2 = com.tajemniktv.tajos.ui.main.state.TransitionProtocolTemplate("before_sleep", "Before Sleep", emptyList())
        val templates = listOf(t1, t2)

        // Find by exact label match
        assertEquals(t1, findProtocolTemplate(templates, "Morning Startup"))

        // Find by label with different case/spaces
        assertEquals(t1, findProtocolTemplate(templates, "  morning startup  "))

        // Find by key
        assertEquals(t2, findProtocolTemplate(templates, "before_sleep"))

        // Not found
        assertNull(findProtocolTemplate(templates, "unknown"))
    }

    @Test
    fun testFindPlaybookTemplate() {
        val t1 = com.tajemniktv.tajos.ui.main.state.PlaybookTemplate("exam_prep", "Exam Prep", emptyList())
        val t2 = com.tajemniktv.tajos.ui.main.state.PlaybookTemplate("project_kickoff", "Project Kickoff", emptyList())
        val templates = listOf(t1, t2)

        // Find by exact label match
        assertEquals(t1, findPlaybookTemplate(templates, "Exam Prep"))

        // Find by label with different case/spaces
        assertEquals(t1, findPlaybookTemplate(templates, "  exam prep  "))

        // Find by key
        assertEquals(t2, findPlaybookTemplate(templates, "project_kickoff"))

        // Not found
        assertNull(findPlaybookTemplate(templates, "unknown"))
    }

    @Test
    fun testBuildProtocolChecklistContent() {
        val template = com.tajemniktv.tajos.ui.main.state.TransitionProtocolTemplate(
            key = "test",
            label = "Test Protocol",
            checklist = listOf("Step 1", "Step 2", "Step 3")
        )

        val content = buildProtocolChecklistContent(template)
        val expected = """
            ## TRANSITION CHECKLIST
            - [ ] Step 1
            - [ ] Step 2
            - [ ] Step 3
        """.trimIndent().trimEnd()

        assertEquals(expected, content)
    }

    @Test fun protocolRecommendationsCoverEveryHourAndUseTheProvidedZone() {
        val templates = listOf("morning_startup", "before_class", "deep_work_entry", "work_to_rest", "before_sleep")
            .map { com.tajemniktv.tajos.ui.main.state.TransitionProtocolTemplate(it, it, emptyList()) }
        val expected = List(5) { "before_sleep" } + List(5) { "morning_startup" } +
            List(5) { "before_class" } + List(4) { "deep_work_entry" } + List(3) { "work_to_rest" } + List(2) { "before_sleep" }
        expected.forEachIndexed { hour, label ->
            val now = Instant.parse("2026-10-13T${hour.toString().padStart(2, '0')}:00:00Z")
            assertEquals(label, recommendProtocolLabel(templates, now, TimeZone.UTC), "hour=$hour")
            assertNull(recommendProtocolLabel(templates.filter { it.key != label }, now, TimeZone.UTC), "missing $label at $hour")
        }
        assertEquals("morning_startup", recommendProtocolLabel(templates, Instant.parse("2026-10-13T10:00:00Z"), TimeZone.of("America/New_York")))
        assertNull(recommendProtocolLabel(emptyList(), Instant.parse("2026-10-13T12:00:00Z"), TimeZone.UTC))
    }

    @Test fun playbookSuggestionsUseLatestEntryOnTheExplicitLocalDateAndModeFallbacks() {
        // During the autumn overlap, an elapsed 24 hours need not mean the previous local date.
        val now = Instant.parse("2026-10-25T22:30:00Z")
        val zone = TimeZone.of("Europe/Warsaw")
        val calm = TrackEntryEntity(id = 1, date = "2026-10-25", createdAt = 1, anxietyScore = 1, energyScore = 5)
        val anxious = calm.copy(id = 2, createdAt = 2, anxietyScore = 4)
        val latestCalm = calm.copy(id = 3, createdAt = 3)
        fun suggest(mode: ModeEntity?, entries: List<TrackEntryEntity>) = suggestPlaybookLabel(mode, entries, now, zone)
        assertNull(suggest(null, emptyList()))
        assertNull(suggest(null, listOf(anxious.copy(date = "2026-10-24"))))
        assertNull(suggest(null, listOf(latestCalm, anxious, calm)))
        assertEquals("Panic-ish day protocol", suggest(null, listOf(anxious, calm)))
        assertEquals("Panic-ish day protocol", suggest(null, listOf(anxious.copy(energyScore = 1))))
        assertEquals("Low energy but must function protocol", suggest(null, listOf(calm.copy(energyScore = 2))))
        for ((key, label) in listOf("STUDY" to "Can't start studying protocol", "ERRAND" to "Need to leave house protocol",
            "SOCIAL" to "Need to reply to everyone protocol", "RECOVERY" to "Bad day protocol",
            "LOW_BATTERY" to "Bad day protocol", "CANT_THINK" to "Bad day protocol")) {
            assertEquals(label, suggest(ModeEntity(id = 1, key = key, name = key), emptyList()), key)
        }
    }
}
