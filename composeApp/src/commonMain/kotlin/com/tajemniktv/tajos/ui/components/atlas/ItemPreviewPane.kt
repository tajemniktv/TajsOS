package com.tajemniktv.tajos.ui.components.atlas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import com.tajemniktv.tajos.data.NodeEntity
import com.tajemniktv.tajos.data.isNoteItem
import com.tajemniktv.tajos.ui.Screen
import com.tajemniktv.tajos.ui.screens.notes.MarkdownNotePreview
import com.tajemniktv.tajos.ui.theme.TajsOSTheme
import org.jetbrains.compose.resources.stringResource
import tajsos.composeapp.generated.resources.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemPreviewPane(node: NodeEntity, area: NodeEntity?, project: NodeEntity?, onClose: () -> Unit, onEdit: () -> Unit,
    onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
    if (androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner.current != null) {
        androidx.navigationevent.compose.NavigationBackHandler(
            state = androidx.navigationevent.compose.rememberNavigationEventState(androidx.navigationevent.NavigationEventInfo.None),
            onBackCompleted = onClose,
        )
    }
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(node.id) { closeFocus.requestFocus() }
    Surface(modifier.onPreviewKeyEvent { event ->
        if (event.key == Key.Escape && event.type == KeyEventType.KeyDown) { onClose(); true } else false
    }, color = TajsOSTheme.Surface, tonalElevation = 0.dp, shadowElevation = 8.dp) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(Res.string.atlas_preview), style = MaterialTheme.typography.labelLarge, color = TajsOSTheme.Muted)
                IconButton(onClick = onClose, modifier = Modifier.focusRequester(closeFocus)) { Icon(Icons.Default.Close, stringResource(Res.string.atlas_close_preview)) }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text(node.title, style = MaterialTheme.typography.headlineMedium, color = TajsOSTheme.Text)
                FlowRow {
                    atlasBreadcrumbs(area, project, onNavigate).forEach { crumb -> TextButton(onClick = { crumb.onClick?.invoke() }) { Text(crumb.label) } }
                }
                Text(stringResource(Res.string.atlas_updated, atlasDate(node.updatedAt)), style = MaterialTheme.typography.bodySmall, color = TajsOSTheme.Muted)
                HorizontalDivider(color = TajsOSTheme.GhostBorder)
                MarkdownNotePreview(node.content)
            }
            Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (node.isNoteItem()) Res.string.atlas_edit_note else Res.string.atlas_open_details)) }
        }
    }
}
