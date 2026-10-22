package com.tajemniktv.tajos.ui.screens.notes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.tajemniktv.tajos.ui.theme.TajsOSTheme
import org.jetbrains.compose.resources.stringResource
import tajsos.composeapp.generated.resources.*

/** Source stays plain Markdown; formatting changes only the selected text, never metadata. */
fun insertMarkdown(value: TextFieldValue, prefix: String, suffix: String = ""): TextFieldValue {
    val start = value.selection.min
    val end = value.selection.max
    if (prefix in setOf("## ", "- ", "> ")) {
        val lineStart = value.text.substring(0, start).lastIndexOf('\n') + 1
        val selectedLines = value.text.substring(lineStart, end)
        val formatted = selectedLines.lineSequence().joinToString("\n") { prefix + it }
        return TextFieldValue(value.text.replaceRange(lineStart, end, formatted),
            TextRange(start + prefix.length, end + formatted.length - selectedLines.length))
    }
    val selected = value.text.substring(start, end)
    val text = value.text.replaceRange(start, end, prefix + selected + suffix)
    return TextFieldValue(text, TextRange(start + prefix.length, end + prefix.length))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarkdownNoteEditor(content: String, onContentChange: (String) -> Unit, modifier: Modifier = Modifier) {
    var value by remember { mutableStateOf(TextFieldValue(content)) }
    val editorFocus = remember { FocusRequester() }
    var preview by remember { mutableStateOf(false) }
    // External acknowledgement must not reset the local cursor on every keystroke.
    LaunchedEffect(content) { if (value.text != content) value = TextFieldValue(content, TextRange(value.selection.end.coerceAtMost(content.length))) }
    val contentLabel = stringResource(Res.string.atlas_note_content)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !preview, onClick = { preview = false }, label = { Text(stringResource(Res.string.atlas_edit)) })
            FilterChip(selected = preview, onClick = { preview = true }, label = { Text(stringResource(Res.string.atlas_preview)) })
            if (!preview) {
                listOf(Triple(Res.string.atlas_format_heading, "## ", ""), Triple(Res.string.atlas_format_bold, "**", "**"),
                    Triple(Res.string.atlas_format_list, "- ", ""), Triple(Res.string.atlas_format_quote, "> ", ""),
                    Triple(Res.string.atlas_format_code, "\n```\n", "\n```\n")).forEach { (label, prefix, suffix) ->
                    TextButton(onClick = { value = insertMarkdown(value, prefix, suffix); onContentChange(value.text); editorFocus.requestFocus() }) { Text(stringResource(label)) }
                }
            }
        }
        if (preview) MarkdownNotePreview(content, Modifier.fillMaxWidth().heightIn(min = 300.dp))
        else BasicTextField(value = value, onValueChange = { value = it; onContentChange(it.text) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 340.dp).focusRequester(editorFocus).semantics { contentDescription = contentLabel }.padding(8.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TajsOSTheme.Text), cursorBrush = SolidColor(TajsOSTheme.Primary),
            decorationBox = { field -> Box { if (value.text.isEmpty()) Text(stringResource(Res.string.detail_start_writing), color = TajsOSTheme.Muted); field() } })
        Text(stringResource(Res.string.atlas_markdown_hint), style = MaterialTheme.typography.bodySmall, color = TajsOSTheme.Muted)
    }
}

/** Bounded Markdown display: headings, bold, lists, quotes and fences. No HTML execution or rewriting. */
@Composable
fun MarkdownNotePreview(content: String, modifier: Modifier = Modifier) {
    SelectionContainer {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (content.isBlank()) Text(stringResource(Res.string.atlas_no_content), color = TajsOSTheme.Muted)
            var code = false
            content.lines().forEach { line ->
                if (line.startsWith("```")) code = !code
                else if (line.isBlank()) Spacer(Modifier.height(6.dp))
                else {
                    val heading = if (!code) line.takeWhile { it == '#' }.length.takeIf { it in 1..6 && line.getOrNull(it) == ' ' } ?: 0 else 0
                    val raw = if (heading > 0) line.drop(heading + 1) else if (!code && line.startsWith("- ")) "• ${line.drop(2)}" else if (!code && line.startsWith("> ")) line.drop(2) else line
                    val formatted = buildAnnotatedString {
                        if (code) append(raw) else raw.split("**").forEachIndexed { index, part ->
                            if (index % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(part) } else append(part)
                        }
                    }
                    Text(formatted, style = when { code -> MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace); heading == 1 -> MaterialTheme.typography.headlineMedium; heading > 0 -> MaterialTheme.typography.titleLarge; else -> MaterialTheme.typography.bodyLarge }, color = TajsOSTheme.Text)
                }
            }
        }
    }
}
