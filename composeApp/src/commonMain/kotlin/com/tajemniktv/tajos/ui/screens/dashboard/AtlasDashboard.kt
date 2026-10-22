package com.tajemniktv.tajos.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.ui.MainViewModel
import com.tajemniktv.tajos.ui.Screen
import com.tajemniktv.tajos.ui.components.atlas.*
import com.tajemniktv.tajos.ui.components.screen.*
import com.tajemniktv.tajos.ui.theme.TajsOSTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.pluralStringResource
import tajsos.composeapp.generated.resources.*
import kotlin.time.Clock

@Composable
fun AtlasDashboardRoute(viewModel: MainViewModel, onNavigate: (String) -> Unit, onOpen: (Long) -> Unit, onCapture: () -> Unit, onOpenModules: () -> Unit) {
    val nodes by viewModel.allNodes.collectAsState()
    val snapshot = remember(nodes) { buildAtlasSnapshot(nodes.map { it.node }) }
    var now by remember { mutableLongStateOf(Clock.System.now().toEpochMilliseconds()) }
    LaunchedEffect(Unit) { while (true) { delay(60_000); now = Clock.System.now().toEpochMilliseconds() } }
    ScreenScaffold(screen = Screen.Dashboard, onNavigate = onNavigate,
        screenHeader = ScreenHeaderModel(title = stringResource(Res.string.atlas_space), actions = {
            TextButton(onClick = onOpenModules) { Text(stringResource(Res.string.atlas_modules)) }
        }),
        scrollBehavior = ScreenScrollBehavior.None) {
        AtlasDashboardContent(snapshot, now, onNavigate, onOpen, onCapture)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AtlasDashboardContent(snapshot: AtlasSnapshot, now: Long, onNavigate: (String) -> Unit, onOpen: (Long) -> Unit, onCapture: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(TajsOSTheme.Background)) {
        val wide = maxWidth >= 880.dp
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(28.dp)) {
            Text(atlasDate(now), style = MaterialTheme.typography.labelLarge, color = TajsOSTheme.Muted)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f).widthIn(min = 220.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(Res.string.atlas_overview), style = MaterialTheme.typography.headlineLarge, color = TajsOSTheme.Text)
                    Text(stringResource(Res.string.atlas_intro), style = MaterialTheme.typography.bodyLarge, color = TajsOSTheme.Muted)
                }
                OutlinedButton(onClick = { onNavigate(Screen.Search.route) }) { Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp)); Text(stringResource(Res.string.atlas_search)) }
                Button(onClick = onCapture) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text(stringResource(Res.string.atlas_capture)) }
            }
            if (wide) Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column(Modifier.weight(1f)) { AtlasAreas(snapshot, onNavigate) }
                Column(Modifier.width(300.dp), verticalArrangement = Arrangement.spacedBy(28.dp)) { AtlasAside(snapshot, now, onNavigate, onOpen) }
            } else Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
                AtlasAreas(snapshot, onNavigate)
                AtlasAside(snapshot, now, onNavigate, onOpen)
            }
            Spacer(Modifier.height(72.dp))
        }
    }
}

@Composable
private fun AtlasAreas(snapshot: AtlasSnapshot, onNavigate: (String) -> Unit) {
    AtlasSection(stringResource(Res.string.atlas_areas), stringResource(Res.string.atlas_manage_areas), { onNavigate(Screen.Areas.route) }) {
        Surface(color = TajsOSTheme.Surface, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(8.dp)) {
                if (snapshot.areas.isEmpty()) Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(Res.string.atlas_no_areas), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(Res.string.atlas_no_areas_hint), color = TajsOSTheme.Muted)
                    Button(onClick = { onNavigate(Screen.Areas.route) }) { Text(stringResource(Res.string.atlas_manage_areas)) }
                }
                snapshot.areas.forEach { summary ->
                    val latest = (summary.projects + summary.directItems).maxByOrNull { it.updatedAt }
                    val count = stringResource(Res.string.atlas_area_contents,
                        pluralStringResource(Res.plurals.atlas_project_count, summary.projects.size, summary.projects.size),
                        pluralStringResource(Res.plurals.atlas_item_count, summary.directItems.size, summary.directItems.size))
                    AtlasItemRow(summary.area, latest?.let { stringResource(Res.string.atlas_latest_item, it.title, atlasDate(it.updatedAt)) }
                        ?: summary.area.content.takeIf { it.isNotBlank() } ?: stringResource(Res.string.atlas_area_empty), {
                        onNavigate(Screen.AreaDetail.route.replace("{${Screen.PARAM_AREA_ID}}", summary.area.id.toString()))
                    }, metadata = count)
                }
            }
        }
    }
}

@Composable
private fun AtlasAside(snapshot: AtlasSnapshot, now: Long, onNavigate: (String) -> Unit, onOpen: (Long) -> Unit) {
    AtlasSection(stringResource(Res.string.atlas_horizon), stringResource(Res.string.atlas_view_all), { onNavigate(Screen.Tasks.route) }) {
        if (snapshot.upcoming.isEmpty()) Text(stringResource(Res.string.atlas_no_deadlines), color = TajsOSTheme.Muted)
        snapshot.upcoming.take(4).forEach { item ->
            AtlasItemRow(item, stringResource(if (item.dueAt!! < now) Res.string.atlas_overdue else Res.string.atlas_due, atlasDate(item.dueAt!!)), { onOpen(item.id) })
        }
    }
    AtlasSection(stringResource(Res.string.atlas_recent), stringResource(Res.string.atlas_view_all), { onNavigate(Screen.Notes.route) }) {
        if (snapshot.recent.isEmpty()) Text(stringResource(Res.string.atlas_no_recent), color = TajsOSTheme.Muted)
        snapshot.recent.take(4).forEach { item -> AtlasItemRow(item, stringResource(Res.string.atlas_updated, atlasDate(item.updatedAt)), { onOpen(item.id) }) }
    }
}
