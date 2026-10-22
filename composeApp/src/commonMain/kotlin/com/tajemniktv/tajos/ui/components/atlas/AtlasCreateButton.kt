package com.tajemniktv.tajos.ui.components.atlas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.tajemniktv.tajos.ui.MainViewModel
import com.tajemniktv.tajos.ui.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import tajsos.composeapp.generated.resources.*

/** Creation within a home uses the existing awaited command, preserving context and text on failure. */
@Composable
fun AtlasCreateButton(viewModel: MainViewModel, kind: String, projectId: Long? = null, areaId: Long? = null, onNavigate: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val label = stringResource(when (kind) { "project" -> Res.string.atlas_create_project; "task" -> Res.string.atlas_add_task; else -> Res.string.atlas_add_note })
    val inputFocus = remember { FocusRequester() }
    val submit: () -> Unit = {
        if (title.isNotBlank() && !saving) {
            saving = true
            scope.launch {
                try {
                    val id = viewModel.addNodeForResult(title.trim(), type = kind, projectId = projectId, areaId = areaId, inboxState = false)
                    open = false; title = ""
                    val target = when (kind) { "project" -> Screen.ProjectDetail.route.replace("{${Screen.PARAM_PROJECT_ID}}", id.toString()); "task" -> Screen.TaskDetail.route.replace("{${Screen.PARAM_TASK_ID}}", id.toString()); else -> Screen.NoteDetail.route.replace("{${Screen.PARAM_NOTE_ID}}", id.toString()) }
                    onNavigate(target)
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) { failed = true }
                finally { saving = false }
            }
        }
    }
    LaunchedEffect(open) { if (open) inputFocus.requestFocus() }
    OutlinedButton(onClick = { open = true }) { Text(label) }
    if (open) AlertDialog(onDismissRequest = { if (!saving) open = false }, title = { Text(label) },
        text = { Column {
            OutlinedTextField(value = title, onValueChange = { title = it; failed = false }, enabled = !saving, singleLine = true,
                modifier = Modifier.focusRequester(inputFocus),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                label = { Text(stringResource(if (kind == "project") Res.string.atlas_project_name else Res.string.atlas_item_title)) })
            if (failed) Text(stringResource(Res.string.atlas_create_failed), color = MaterialTheme.colorScheme.error)
        } }, confirmButton = { TextButton(enabled = title.isNotBlank() && !saving, onClick = {
            submit()

        }) { Text(stringResource(Res.string.atlas_create)) } }, dismissButton = { TextButton(enabled = !saving, onClick = { open = false }) { Text(stringResource(Res.string.atlas_cancel)) } })
}
