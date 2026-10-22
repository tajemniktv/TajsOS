package com.tajemniktv.tajos.ui.components.atlas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.ui.components.common.mouseClickable
import com.tajemniktv.tajos.ui.components.screen.ScreenHeaderBreadcrumb
import com.tajemniktv.tajos.ui.Screen
import com.tajemniktv.tajos.ui.theme.TajsOSTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource
import tajsos.composeapp.generated.resources.*

fun atlasDate(timestamp: Long): String = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()

@Composable
fun AtlasHomeHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(subtitle, style = MaterialTheme.typography.labelMedium, color = TajsOSTheme.Muted)
        Text(title, style = MaterialTheme.typography.headlineLarge, color = TajsOSTheme.Text)
    }
}

@Composable
fun AtlasDisclosure(title: String, itemId: Long, content: @Composable () -> Unit) {
    var expanded by rememberSaveable(itemId) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = { expanded = !expanded }) {
            Text(title)
            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
        }
        if (expanded) content()
    }
}

@Composable
fun atlasBreadcrumbs(area: NodeEntity?, project: NodeEntity?, onNavigate: (String) -> Unit): List<ScreenHeaderBreadcrumb> = buildList {
    add(ScreenHeaderBreadcrumb(stringResource(Res.string.atlas_space)) { onNavigate(Screen.Dashboard.route) })
    area?.let { add(ScreenHeaderBreadcrumb(it.title) { onNavigate(Screen.AreaDetail.route.replace("{${Screen.PARAM_AREA_ID}}", it.id.toString())) }) }
    project?.let { add(ScreenHeaderBreadcrumb(it.title) { onNavigate(Screen.ProjectDetail.route.replace("{${Screen.PARAM_PROJECT_ID}}", it.id.toString())) }) }
}

@Composable
fun AtlasSection(title: String, action: String? = null, onAction: () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, color = TajsOSTheme.Text)
            if (action != null) TextButton(onClick = onAction) { Text(action) }
        }
        content()
    }
}

@Composable
fun AtlasItemRow(node: NodeEntity, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier, metadata: String? = null) {
    Row(modifier.fillMaxWidth().mouseClickable(onClick = onClick).padding(vertical = 16.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(color = TajsOSTheme.Primary.copy(alpha = .09f), shape = RoundedCornerShape(12.dp)) {
            Icon(when (node.type) { "area" -> Icons.Default.GridView; "project" -> Icons.Default.FolderOpen; "task" -> Icons.Default.CheckCircleOutline; "record" -> Icons.Default.History; else -> Icons.Default.Description },
                null, Modifier.padding(10.dp).size(22.dp), tint = TajsOSTheme.Primary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(node.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, color = TajsOSTheme.Text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TajsOSTheme.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (metadata != null) Text(metadata, style = MaterialTheme.typography.bodySmall, color = TajsOSTheme.Muted)
        }
        Icon(Icons.Default.ChevronRight, null, Modifier.size(18.dp), tint = TajsOSTheme.Muted)
    }
    HorizontalDivider(color = TajsOSTheme.GhostBorder.copy(alpha = .55f))
}
