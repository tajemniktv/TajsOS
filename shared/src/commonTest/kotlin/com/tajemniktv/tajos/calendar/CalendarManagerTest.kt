package com.tajemniktv.tajos.calendar

import com.tajemniktv.tajos.data.*
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.time.Instant

class CalendarManagerTest {
    private val clients = mutableListOf<HttpClient>()
    @AfterTest fun closeClients() { clients.forEach { it.close() }; clients.clear() }
    @Test
    fun failedRefreshesPreserveCachedEventsAndLastSuccess() = runTest {
        val provider = CalendarProviderEntity(
            id = 1, name = "ICS", type = "ICS",
            url = "https://example.com/calendar.ics", lastSyncedAt = 42,
        )
        val cached = CalendarEventEntity(
            id = 99, providerId = 1, title = "Cached", startAt = 0, endAt = 1,
        )
        fakeCalendarProviderDao.providers.add(provider)
        fakeCalendarEventDao.events.add(cached)
        val engines = listOf(
            MockEngine { respond("unavailable", HttpStatusCode.ServiceUnavailable) },
            MockEngine { throw IllegalStateException("network unavailable") },
            MockEngine { respond("<html>not a calendar</html>", HttpStatusCode.OK) },
        )
        for (engine in engines) {
            val client = HttpClient(engine)
            try {
                CalendarManager(repository, client).syncAll()
                assertEquals(listOf(cached), fakeCalendarEventDao.events)
                assertEquals(42, fakeCalendarProviderDao.providers.single().lastSyncedAt)
            } finally {
                client.close()
            }
        }
    }

    @Test
    fun successfulEmptyRefreshClearsEventsAndAdvancesLastSuccess() = runTest {
        fakeCalendarProviderDao.providers.add(CalendarProviderEntity(
            id = 1, name = "ICS", type = "ICS",
            url = "https://example.com/calendar.ics", lastSyncedAt = 42,
        ))
        fakeCalendarEventDao.events.add(CalendarEventEntity(
            id = 99, providerId = 1, title = "Old", startAt = 0, endAt = 1,
        ))
        val client = HttpClient(MockEngine {
            respond("BEGIN:VCALENDAR\nVERSION:2.0\nEND:VCALENDAR", HttpStatusCode.OK)
        })
        try {
            CalendarManager(repository, client).syncAll()
            assertTrue(fakeCalendarEventDao.events.isEmpty())
            assertTrue(fakeCalendarProviderDao.providers.single().lastSyncedAt!! > 42)
        } finally {
            client.close()
        }
    }

    @Test
    fun cancellationIsNotConvertedIntoSuccessfulEmptyRefresh() = runTest {
        val provider = CalendarProviderEntity(
            id = 1, name = "ICS", type = "ICS", url = "https://example.com/calendar.ics",
        )
        val client = HttpClient(MockEngine {
            throw kotlin.coroutines.cancellation.CancellationException("cancelled")
        })
        try {
            kotlin.test.assertFailsWith<kotlin.coroutines.cancellation.CancellationException> {
                IcsCalendarProvider(client).sync(provider, Instant.fromEpochMilliseconds(0), Instant.fromEpochMilliseconds(1))
            }
        } finally {
            client.close()
        }
    }

    private val fakeNodeDao = FakeNodeDao()
    private val fakeFocusSessionDao = FakeFocusSessionDao()
    private val fakeTrackDao = FakeTrackDao()
    private val fakeRelationDao = FakeRelationDao()
    private val fakeTagDao = FakeTagDao()
    private val fakeEventLogDao = FakeEventLogDao()
    private val fakeAttachmentDao = FakeAttachmentDao()
    private val fakeTemplateDao = FakeTemplateDao()
    private val fakeNodeSnapshotDao = FakeNodeSnapshotDao()
    private val fakeReviewDao = FakeReviewDao()
    private val fakeCalendarProviderDao = object : CalendarProviderDao {
        val providers = mutableListOf<CalendarProviderEntity>()
        override fun getAllProviders() = kotlinx.coroutines.flow.MutableStateFlow(providers)
        override suspend fun insertProvider(provider: CalendarProviderEntity): Long {
            val id = (providers.maxOfOrNull { it.id } ?: 0L) + 1L
            providers.add(provider.copy(id = id))
            return id
        }
        override suspend fun insertProviders(providers: List<CalendarProviderEntity>) {}
        override suspend fun updateProvider(provider: CalendarProviderEntity) {
            val idx = providers.indexOfFirst { it.id == provider.id }
            if (idx != -1) providers[idx] = provider
        }
        override suspend fun deleteProvider(provider: CalendarProviderEntity) {
            providers.removeAll { it.id == provider.id }
        }
        override suspend fun getProviderById(id: Long) = providers.find { it.id == id }
    }
    private val fakeCalendarEventDao = object : CalendarEventDao {
        val events = mutableListOf<CalendarEventEntity>()
        override fun getEventsInRange(from: Long, to: Long) = kotlinx.coroutines.flow.MutableStateFlow(
            events.filter { it.startAt >= from && it.startAt <= to }
        )
        override suspend fun insertEvents(events: List<CalendarEventEntity>) {
            this.events.addAll(events)
        }
        override suspend fun deleteEventsByProvider(providerId: Long) {
            events.removeAll { it.providerId == providerId }
        }
        override suspend fun insertEvent(event: CalendarEventEntity): Long {
            val id = (events.maxOfOrNull { it.id } ?: 0L) + 1L
            events.add(event.copy(id = id))
            return id
        }
        override suspend fun updateEvent(event: CalendarEventEntity) {
            val idx = events.indexOfFirst { it.id == event.id }
            if (idx != -1) events[idx] = event
        }
        override suspend fun deleteEvent(event: CalendarEventEntity) {
            events.removeAll { it.id == event.id }
        }
    }
    private val fakeModeDao = FakeModeDao()
    private val fakeProtocolDao = FakeProtocolDao()
    private val fakeDecisionDao = FakeDecisionDao()
    private val fakeUserDao = FakeUserDao()
    private val fakeMedicationDao = FakeMedicationDao()

    private val repository = AppRepository(
        nodeDao = fakeNodeDao,
        focusSessionDao = fakeFocusSessionDao,
        trackDao = fakeTrackDao,
        relationDao = fakeRelationDao,
        tagDao = fakeTagDao,
        eventLogDao = fakeEventLogDao,
        attachmentDao = fakeAttachmentDao,
        templateDao = fakeTemplateDao,
        nodeSnapshotDao = fakeNodeSnapshotDao,
        reviewDao = fakeReviewDao,
        calendarProviderDao = fakeCalendarProviderDao,
        calendarEventDao = fakeCalendarEventDao,
        modeDao = fakeModeDao,
        protocolDao = fakeProtocolDao,
        decisionDao = fakeDecisionDao,
        userDao = fakeUserDao,
        medicationDao = fakeMedicationDao
    )

    @Test
    fun syncAll_withFakeProvider_deduplicatesByExternalIdAndFallsBackToTitleStartAt() = runTest {
        val providerEntity = CalendarProviderEntity(
            id = 1,
            name = "Test FAKE",
            type = "FAKE",
            isEnabled = true
        )
        fakeCalendarProviderDao.providers.add(providerEntity)

        val fakeProvider = object : CalendarProvider {
            override val type: String = "FAKE"
            override suspend fun fetchEvents(provider: CalendarProviderEntity, from: kotlin.time.Instant, to: kotlin.time.Instant): List<CalendarEventEntity> {
                return listOf(
                    CalendarEventEntity(providerId = 1, externalId = "uid1", title = "Event 1", startAt = 100, endAt = 200),
                    CalendarEventEntity(providerId = 1, externalId = "uid1", title = "Event 1 Duplicate", startAt = 100, endAt = 200),
                    CalendarEventEntity(providerId = 1, externalId = null, title = "Event 2", startAt = 300, endAt = 400),
                    CalendarEventEntity(providerId = 1, externalId = null, title = "Event 2", startAt = 300, endAt = 400),
                )
            }
        }

        val mockEngine = MockEngine { respond("", HttpStatusCode.OK) }
        val httpClient = HttpClient(mockEngine).also { clients += it }
        val manager = CalendarManager(repository, httpClient, listOf(fakeProvider))

        manager.syncAll()

        val events = fakeCalendarEventDao.events
        assertEquals(2, events.size)
        assertTrue(events.any { it.externalId == "uid1" && it.title == "Event 1" })
        assertTrue(events.any { it.externalId == null && it.title == "Event 2" })
    }

    @Test
    fun syncAll_clearsOldEventsAndInsertsNewOnesAndUpdatesSyncedAt() = runTest {
        val providerEntity = CalendarProviderEntity(
            id = 1,
            name = "Test FAKE",
            type = "FAKE",
            isEnabled = true
        )
        fakeCalendarProviderDao.providers.add(providerEntity)

        fakeCalendarEventDao.events.add(CalendarEventEntity(id = 99, providerId = 1, title = "Old Event", startAt = 0, endAt = 0))

        val fakeProvider = object : CalendarProvider {
            override val type: String = "FAKE"
            override suspend fun fetchEvents(provider: CalendarProviderEntity, from: kotlin.time.Instant, to: kotlin.time.Instant): List<CalendarEventEntity> {
                return listOf(
                    CalendarEventEntity(providerId = 1, externalId = "new1", title = "New Event", startAt = 100, endAt = 200)
                )
            }
        }

        val mockEngine = MockEngine { respond("", HttpStatusCode.OK) }
        val httpClient = HttpClient(mockEngine).also { clients += it }
        val manager = CalendarManager(repository, httpClient, listOf(fakeProvider))

        manager.syncAll()

        val events = fakeCalendarEventDao.events
        assertEquals(1, events.size)
        assertEquals("New Event", events.first().title)

        val updatedProvider = fakeCalendarProviderDao.providers.first()
        assertNotNull(updatedProvider.lastSyncedAt)
    }

    @Test
    fun syncAll_skipsDisabledProviders() = runTest {
        fakeCalendarProviderDao.providers.add(
            CalendarProviderEntity(
                id = 1,
                name = "Disabled ICS",
                type = "ICS",
                url = "https://example.com/calendar.ics",
                isEnabled = false,
                color = 0xFF0000
            )
        )

        var engineCalled = false
        val mockEngine = MockEngine { request ->
            engineCalled = true
            respond(
                content = "",
                status = HttpStatusCode.OK
            )
        }
        val httpClient = HttpClient(mockEngine).also { clients += it }

        val manager = CalendarManager(repository, httpClient)
        manager.syncAll()

        assertFalse(engineCalled, "Should not make HTTP requests for disabled providers")
        assertEquals(0, fakeCalendarEventDao.events.size)
    }

    @Test fun fixedWindowImportsExactEventsAndDeduplicatesByUid() = runTest {
        val now = Instant.parse("2026-10-31T12:00:00Z")
        fakeCalendarProviderDao.providers.add(CalendarProviderEntity(id = 1, name = "ICS", type = "ICS", url = "https://example.com/calendar.ics"))
        val ics = "BEGIN:VCALENDAR\nVERSION:2.0\n" + listOf(
            Triple("duplicate", "First wins", "20261031T100000Z"),
            Triple("duplicate", "Duplicate", "20261031T100000Z"),
            Triple("inside", "Another event", "20261101T100000Z"),
            Triple("outside", "Too old", "20200101T100000Z"),
        ).joinToString("") { (uid, title, date) -> "BEGIN:VEVENT\nUID:$uid\nSUMMARY:$title\nDTSTART:$date\nEND:VEVENT\n" } + "END:VCALENDAR"
        val client = HttpClient(MockEngine { respond(ics, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/calendar")) })
        try {
            CalendarManager(repository, client, currentInstant = { now }).syncAll()
            assertEquals(listOf("duplicate", "inside"), fakeCalendarEventDao.events.map { it.externalId })
            assertEquals(listOf("First wins", "Another event"), fakeCalendarEventDao.events.map { it.title })
            assertEquals(Instant.parse("2026-10-31T10:00:00Z").toEpochMilliseconds(), fakeCalendarEventDao.events.first().startAt)
            assertEquals(now.toEpochMilliseconds(), fakeCalendarProviderDao.providers.single().lastSyncedAt)
        } finally { client.close() }
    }
}
