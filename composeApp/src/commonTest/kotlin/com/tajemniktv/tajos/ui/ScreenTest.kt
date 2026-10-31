/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@Suppress("TestMethodWithoutAssertion")
class ScreenTest {
    private val allScreens get() = Screen.allScreens.distinct()

    @Test
    fun graphScreen_doesExistInScreenList() {
        val routes = allScreens.map { it.route }
        assertTrue(routes.contains("graph"), "Graph route should exist")
    }

    @Test
    fun notes_hasSinglePathAndNoChildTabs() {
        assertEquals("notes", Screen.Notes.route)
        assertTrue(Screen.Notes.children.isEmpty())
        assertEquals(Screen.Notes, Screen.fromRoute("notes?tab=workspace"))
        assertEquals(Screen.Notes, Screen.fromRoute("notes?tab=recent"))
    }

    @Test
    fun studyLegacy_mapsToEducation() {
        assertEquals(Screen.Education, Screen.fromRoute("study"))
    }

    @Test
    fun allRoutesMustBeUnique() {
        val routes = allScreens.map { it.route }
        val uniqueRoutes = routes.toSet()
        assertEquals(routes.size, uniqueRoutes.size, "All screen routes must be unique")
    }

    // --- Screen.Briefing tests ---

    @Test
    fun briefing_isRootScreen() {
        assertTrue(Screen.Briefing.isRoot, "Briefing should be a root screen")
    }

    @Test
    fun briefing_hasNoChildren() {
        assertTrue(Screen.Briefing.children.isEmpty(), "Briefing should have no child screens")
    }

    @Test
    fun briefing_isResolvedFromExactRoute() {
        assertEquals(Screen.Briefing, Screen.fromRoute("briefing"))
    }

    @Test
    fun briefing_isResolvedFromRouteWithQueryParams() {
        // fromRoute should still resolve to Briefing when query params are appended
        assertEquals(Screen.Briefing, Screen.fromRoute("briefing?tab=overview"))
    }

    @Test
    fun briefing_isInCoreNavigationGroup() {
        val coreGroup = Screen.groupedItems.firstOrNull { (_, screens) ->
            screens.contains(Screen.Briefing)
        }
        val nonNullCoreGroup = assertNotNull(coreGroup, "Briefing should appear in one of the navigation groups")
        assertTrue(
            nonNullCoreGroup.second.contains(Screen.Dashboard),
            "Briefing's navigation group should also contain Dashboard (nav_core)",
        )
    }

    @Test
    fun spaceAndItsContentsLeadCoreNavigationGroup() {
        val coreScreens = Screen.groupedItems
            .map { it.second }
            .firstOrNull { it.contains(Screen.Briefing) }
        assertEquals(listOf(Screen.Dashboard, Screen.Areas, Screen.Projects, Screen.Notes), coreScreens?.take(4))
        assertTrue(coreScreens.orEmpty().contains(Screen.Briefing), "Briefing remains reachable")
    }

    @Test
    fun briefing_doesNotConflictWithAnyOtherRoute() {
        val otherScreenRoutes = allScreens.filter { it != Screen.Briefing }.map { it.route }
        assertTrue(
            !otherScreenRoutes.contains("briefing"),
            "No other screen should use the 'briefing' route",
        )
    }

    @Test
    fun fromRoute_returnsNull_forNullInput() {
        assertEquals(null, Screen.fromRoute(null))
    }

    @Test
    fun fromRoute_returnsNull_forUnknownRoute() {
        assertEquals(null, Screen.fromRoute("totally_unknown_route_xyz"))
    }

    @Test fun canonicalRouteStringsRemainCompatible() {
        for ((expected, screen) in listOf(
            "dashboard" to Screen.Dashboard,
            "archive" to Screen.Archive,
            "settings" to Screen.Settings,
            "settings_appearance" to Screen.SettingsAppearance,
            "insights" to Screen.Insights,
            "note/{noteId}" to Screen.NoteDetail,
            "project/{projectId}" to Screen.ProjectDetail,
            "area/{areaId}" to Screen.AreaDetail,
            "today" to Screen.Today,
            "tasks" to Screen.Tasks,
            "notes" to Screen.Notes,
            "focus" to Screen.Focus,
            "track" to Screen.Track,
            "projects" to Screen.Projects,
            "areas" to Screen.Areas,
            "finances" to Screen.Finances,
            "open_loops" to Screen.OpenLoops,
            "protocols" to Screen.Protocols,
            "time_architecture" to Screen.TimeArchitecture,
            "relationships" to Screen.Relationships,
            "health" to Screen.Health,
            "education" to Screen.Education,
            "briefing" to Screen.Briefing
        )) assertEquals(expected, screen.route, screen.toString())
    }

    @Test fun everyRegisteredDestinationResolvesIncludingChildrenAndConcreteIds() {
        for (screen in allScreens) assertEquals(screen, Screen.fromRoute(screen.route), screen.route)
        for ((route, expected) in listOf("note/42" to Screen.NoteDetail, "task/42" to Screen.TaskDetail,
            "record/42" to Screen.RecordDetail, "project/42" to Screen.ProjectDetail, "area/42" to Screen.AreaDetail)) {
            assertEquals(expected, Screen.fromRoute(route), route)
        }
    }

    @Test fun areaRouteBuilderAlwaysTargetsTheCanonicalDetail() {
        assertEquals("area/42", com.tajemniktv.tajos.ui.screens.areas.routeForAreaDetail(42))
    }
}
