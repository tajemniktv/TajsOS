/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.screens.vaults

import com.tajemniktv.tajos.ui.components.TactileOutlinedTextField
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tajemniktv.tajos.data.NodeWithPin
import com.tajemniktv.tajos.ui.MainViewModel
import com.tajemniktv.tajos.ui.Screen
import com.tajemniktv.tajos.ui.components.screen.ScreenScaffold
import com.tajemniktv.tajos.ui.components.screen.ScreenScrollBehavior
import com.tajemniktv.tajos.ui.lens.LensUiContract
import com.tajemniktv.tajos.ui.main.state.VaultsSnapshot
import com.tajemniktv.tajos.ui.screens.GroupedOpenLoopSection
import com.tajemniktv.tajos.ui.lens.domainItemTitle
import com.tajemniktv.tajos.ui.theme.TajsOSTheme
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import tajsos.composeapp.generated.resources.Res
import tajsos.composeapp.generated.resources.dash_module_ready
import tajsos.composeapp.generated.resources.lens_reference_action_mark_retrieved
import tajsos.composeapp.generated.resources.lens_reference_action_open_item
import tajsos.composeapp.generated.resources.lens_reference_app_status
import tajsos.composeapp.generated.resources.lens_reference_app_status_count
import tajsos.composeapp.generated.resources.lens_reference_app_status_desc
import tajsos.composeapp.generated.resources.lens_reference_category_deadlines
import tajsos.composeapp.generated.resources.lens_reference_category_health
import tajsos.composeapp.generated.resources.lens_reference_category_institutional
import tajsos.composeapp.generated.resources.lens_reference_category_links
import tajsos.composeapp.generated.resources.lens_reference_category_process
import tajsos.composeapp.generated.resources.lens_reference_category_reference
import tajsos.composeapp.generated.resources.lens_reference_entry_content
import tajsos.composeapp.generated.resources.lens_reference_entry_title
import tajsos.composeapp.generated.resources.lens_reference_quick_capture
import tajsos.composeapp.generated.resources.lens_reference_save_entry
import tajsos.composeapp.generated.resources.lens_reference_save_status
import tajsos.composeapp.generated.resources.lens_reference_search
import tajsos.composeapp.generated.resources.type_note
import tajsos.composeapp.generated.resources.type_record
import tajsos.composeapp.generated.resources.type_task
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Central vaults entry point that collects system state and coordinates layout.
 *
 * @param viewModel Source of vaults state.
 * @param onEditNode Node edit callback.
 * @param onNavigate Navigation callback.
 */
@Composable
fun VaultsRoute(
    viewModel: MainViewModel,
    onEditNode: (Long) -> Unit,
    onNavigate: (String) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val surface =
            if (maxWidth > 900.dp) VaultsDashboardSurface.DESKTOP else VaultsDashboardSurface.MOBILE
        val plan = remember(surface) { buildVaultsDashboardPlan(surface) }
        val context =
            remember(viewModel, onEditNode) { VaultsDashboardContext(viewModel, onEditNode) }

        VaultsScreen(
            context = context,
            plan = plan,
            onNavigate = onNavigate,
        )
    }
}

/**
 * Stateless vaults screen content.
 *
 * @param context Vaults dashboard context.
 * @param plan Vaults dashboard plan.
 * @param onNavigate Navigation callback.
 */
@Composable
fun VaultsScreen(
    context: VaultsDashboardContext,
    plan: VaultsDashboardPlan,
    onNavigate: (String) -> Unit,
) {
    ScreenScaffold(
        screen = Screen.Vaults,
        onNavigate = onNavigate,
        scrollBehavior = ScreenScrollBehavior.None,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            plan.primary.forEach { block ->
                item(key = block.id) {
                    VaultsDashboardBlocks.resolve(block.id)?.invoke(context)
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun VaultsLayer(
    viewModel: MainViewModel,
    snapshot: VaultsSnapshot,
    onEditNode: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var entryTitle by remember { mutableStateOf("") }
    var entryContent by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("reference") }
    var entryType by remember { mutableStateOf("note") }
    var searchQuery by remember { mutableStateOf("") }

    val categories =
        listOf(
            "reference" to stringResource(Res.string.lens_reference_category_reference),
            "important_links" to stringResource(Res.string.lens_reference_category_links),
            "health_reference" to stringResource(Res.string.lens_reference_category_health),
            "institutional_reference" to stringResource(Res.string.lens_reference_category_institutional),
            "process_tracking" to stringResource(Res.string.lens_reference_category_process),
            "official_deadline" to stringResource(Res.string.lens_reference_category_deadlines),
        )

    val categoryCards =
        remember(snapshot) {
            val nowMillis = Clock.System.now().toEpochMilliseconds()
            listOf(
                VaultCategoryCardData(
                    title = "Reference Library",
                    subtitle = "Durable notes, document-like material, and saved reference.",
                    count = snapshot.referenceLibrary.size,
                    icon = Icons.Default.Folder,
                    stamp = latestRelative(snapshot.referenceLibrary, nowMillis),
                    badge = "READY",
                ),
                VaultCategoryCardData(
                    title = "Important Links",
                    subtitle = "Critical URLs and portal shortcuts.",
                    count = snapshot.importantLinks.size,
                    icon = Icons.Default.Link,
                    stamp = latestRelative(snapshot.importantLinks, nowMillis),
                    badge = "SYNCED",
                ),
                VaultCategoryCardData(
                    title = "Health Reference",
                    subtitle = "Provider details, symptom logs, prescriptions, and health notes.",
                    count = snapshot.healthReference.size,
                    icon = Icons.Default.MedicalInformation,
                    stamp = latestRelative(snapshot.healthReference, nowMillis),
                    badge = "SECURE",
                ),
                VaultCategoryCardData(
                    title = "Institutional Reference",
                    subtitle = "IDs, forms, study/admin reference, and account context.",
                    count = snapshot.institutionalReference.size,
                    icon = Icons.Default.AccountBalance,
                    stamp = latestRelative(snapshot.institutionalReference, nowMillis),
                    badge = "STABLE",
                ),
                VaultCategoryCardData(
                    title = "Process Tracking",
                    subtitle = "Applications, renewals, and outside workflows in motion.",
                    count = snapshot.processTracking.size,
                    icon = Icons.Default.FolderShared,
                    stamp = latestRelative(snapshot.processTracking, nowMillis),
                ),
                VaultCategoryCardData(
                    title = "Official Deadlines",
                    subtitle = "Hard dates that should not get lost.",
                    count = snapshot.officialDeadlines.size,
                    icon = Icons.Default.Description,
                    stamp = latestRelative(snapshot.officialDeadlines, nowMillis),
                ),
                VaultCategoryCardData(
                    title = "Retrieval Queue",
                    subtitle = "Pinned or marked items to find later.",
                    count = snapshot.retrievalQueue.size,
                    icon = Icons.Default.VerifiedUser,
                    stamp = latestRelative(snapshot.retrievalQueue, nowMillis),
                ),
            )
        }

    val totalVaultItems =
        remember(snapshot) {
            listOf(
                snapshot.referenceLibrary,
                snapshot.importantLinks,
                snapshot.healthReference,
                snapshot.institutionalReference,
                snapshot.processTracking,
                snapshot.officialDeadlines,
                snapshot.retrievalQueue,
            ).flatMap { it }.distinctBy { it.node.id }.size
        }
    val latestUpdatedAt =
        remember(snapshot) {
            listOf(
                snapshot.referenceLibrary,
                snapshot.importantLinks,
                snapshot.healthReference,
                snapshot.institutionalReference,
                snapshot.processTracking,
                snapshot.officialDeadlines,
                snapshot.retrievalQueue,
            ).flatMap { it }.maxOfOrNull { it.node.updatedAt }
        }

    val sections = buildSectionModels(snapshot)
    val filteredSections =
        remember(sections, searchQuery) {
            val query = searchQuery.trim()
            sections.filter { section ->
                query.isBlank() ||
                    section.title.contains(query, ignoreCase = true) ||
                    section.items.any { it.contains(query, ignoreCase = true) }
            }
        }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = TajsOSTheme.VaultShell,
            shape = RoundedCornerShape(TajsOSTheme.RadiusXl),
            border = BorderStroke(1.dp, TajsOSTheme.VaultBorder),
        ) {
            BoxWithConstraints {
                val compact = maxWidth < 860.dp
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(
                                brush =
                                    Brush.linearGradient(
                                        colors =
                                            listOf(
                                                TajsOSTheme.VaultGradientStart,
                                                TajsOSTheme.VaultGradientMid,
                                                TajsOSTheme.VaultGradientEnd,
                                            ),
                                    ),
                            ).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    TactileOutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(TajsOSTheme.RadiusLg),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        label = { Text(stringResource(Res.string.lens_reference_search)) },
                    )
                    if (compact) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            VaultHeroPrimary()
                            VaultHeroStats(
                                totalVaultItems = totalVaultItems,
                                latestUpdatedAt = latestUpdatedAt,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            VaultHeroPrimary(modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(12.dp))
                            VaultHeroStats(
                                totalVaultItems = totalVaultItems,
                                latestUpdatedAt = latestUpdatedAt,
                            )
                        }
                    }
                    VaultDashboardCards(
                        cards = categoryCards,
                        applicationProgress = snapshot.processTracking.size,
                        totalTracked = snapshot.processTracking.size + snapshot.officialDeadlines.size,
                    )
                    VaultEntryComposer(
                        entryTitle = entryTitle,
                        onEntryTitleChange = { entryTitle = it },
                        entryContent = entryContent,
                        onEntryContentChange = { entryContent = it },
                        selectedCategory = selectedCategory,
                        onSelectedCategoryChange = { selectedCategory = it },
                        categories = categories,
                        entryType = entryType,
                        onEntryTypeChange = { entryType = it },
                        onSave = {
                            viewModel.addVaultEntry(
                                categoryTag = selectedCategory,
                                title = entryTitle,
                                content = entryContent,
                                asType = entryType,
                            )
                            entryTitle = ""
                            entryContent = ""
                        },
                        onSaveApplicationStatus = {
                            viewModel.createApplicationStatusEntry(
                                title = if (entryTitle.isBlank()) "Application status" else entryTitle,
                                status = if (entryContent.isBlank()) "pending" else entryContent,
                                dueAt =
                                    Clock.System
                                        .now()
                                        .toEpochMilliseconds() +
                                        (14L * 24 * 60 * 60 * 1000),
                            )
                            entryTitle = ""
                            entryContent = ""
                        },
                    )
                }
            }
        }

        filteredSections.forEach { section ->
            GroupedOpenLoopSection(
                section.title,
                section.items,
            )
        }

        snapshot.retrievalQueue.forEach { item ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TajsOSTheme.CardSurface,
                shape = RoundedCornerShape(TajsOSTheme.RadiusMd),
                border = BorderStroke(1.dp, TajsOSTheme.Primary),
            ) {
                Column(
                    modifier = Modifier.padding(TajsOSTheme.SpacingMd),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        item.node.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TajsOSTheme.Text,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Type ${item.node.type.uppercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TajsOSTheme.Muted,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
                        verticalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
                    ) {
                        AssistChip(
                            onClick = { viewModel.markMustFindLater(item.node, false) },
                            label = { Text(stringResource(Res.string.lens_reference_action_mark_retrieved)) },
                        )
                        AssistChip(
                            onClick = { onEditNode(item.node.id) },
                            label = { Text(stringResource(Res.string.lens_reference_action_open_item)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultHeroPrimary(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            color = TajsOSTheme.Primary.copy(alpha = 0.14f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, TajsOSTheme.GhostBorder),
        ) {
            Text(
                stringResource(Res.string.dash_module_ready),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = TajsOSTheme.Primary,
            )
        }
        Text(
            stringResource(LensUiContract.referenceLens.title),
            style = MaterialTheme.typography.displayMedium,
            color = TajsOSTheme.VaultTextStrong,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            stringResource(LensUiContract.referenceLens.subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TajsOSTheme.VaultTextSubtle,
            modifier = Modifier.widthIn(max = 720.dp),
        )
    }
}

@Composable
private fun VaultHeroStats(
    totalVaultItems: Int,
    latestUpdatedAt: Long?,
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            "TOTAL CAPACITY",
            style = MaterialTheme.typography.labelSmall,
            color = TajsOSTheme.VaultTextSubtle,
        )
        Text(
            "$totalVaultItems ITEMS",
            style = MaterialTheme.typography.titleLarge,
            color = TajsOSTheme.VaultTextStrong,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "LAST SYNC ${latestUpdatedAt?.let(::formatLocalTime) ?: "NO DATA"}",
            style = MaterialTheme.typography.labelSmall,
            color = TajsOSTheme.VaultTextAccent,
        )
    }
}

@Composable
private fun VaultDashboardCards(
    cards: List<VaultCategoryCardData>,
    applicationProgress: Int,
    totalTracked: Int,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isDesktop = maxWidth > 980.dp
        val mainCard = cards.firstOrNull()
        val sideCards = cards.drop(1).take(6)
        val accountCard = cards.firstOrNull { it.title == "Accounts & Financials" }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (mainCard != null) {
                        VaultCard(
                            data = mainCard,
                            modifier = Modifier.weight(1.5f).height(214.dp),
                            prominent = true,
                        )
                    }
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        sideCards.forEach { card ->
                            VaultCard(
                                data = card,
                                modifier = Modifier.width(230.dp),
                            )
                        }
                    }
                }
            } else {
                if (mainCard != null) {
                    VaultCard(
                        data = mainCard,
                        modifier = Modifier.fillMaxWidth(),
                        prominent = true,
                    )
                }
                FlowRow(
                    maxItemsInEachRow = 2,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    sideCards.forEach { card ->
                        VaultCard(
                            data = card,
                            modifier = Modifier.fillMaxWidth(0.48f),
                        )
                    }
                }
            }

            ApplicationStatusCard(
                progress = applicationProgress,
                total = totalTracked,
            )

            if (accountCard != null) {
                VaultCard(
                    data = accountCard,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun VaultCard(
    data: VaultCategoryCardData,
    modifier: Modifier = Modifier,
    prominent: Boolean = false,
) {
    Card(
        modifier = modifier,
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (prominent) TajsOSTheme.VaultSoft else TajsOSTheme.VaultShell,
            ),
        shape = RoundedCornerShape(if (prominent) 18.dp else 14.dp),
        border = BorderStroke(1.dp, TajsOSTheme.VaultBorder),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(TajsOSTheme.RadiusMd))
                            .background(TajsOSTheme.Primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(data.icon, contentDescription = null, tint = TajsOSTheme.Primary)
                }
                if (data.badge != null) {
                    Surface(
                        color = TajsOSTheme.CardSurface.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, TajsOSTheme.VaultBorder),
                    ) {
                        Text(
                            data.badge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = TajsOSTheme.VaultTextSubtle,
                        )
                    }
                }
            }
            Text(
                data.title,
                style = MaterialTheme.typography.titleMedium,
                color = TajsOSTheme.VaultTextStrong,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                data.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TajsOSTheme.VaultTextSubtle,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "${data.count} items",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TajsOSTheme.VaultTextStrong,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    data.stamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = TajsOSTheme.VaultTextAccent,
                )
            }
        }
    }
}

@Composable
private fun ApplicationStatusCard(
    progress: Int,
    total: Int,
) {
    val safeTotal = if (total <= 0) 1 else total
    val progressRatio = progress.toFloat() / safeTotal.toFloat()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TajsOSTheme.VaultSoft),
        shape = RoundedCornerShape(TajsOSTheme.RadiusLg),
        border = BorderStroke(1.dp, TajsOSTheme.VaultBorder),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                stringResource(Res.string.lens_reference_app_status),
                style = MaterialTheme.typography.titleMedium,
                color = TajsOSTheme.VaultTextStrong,
            )
            Text(
                stringResource(Res.string.lens_reference_app_status_desc),
                style = MaterialTheme.typography.bodySmall,
                color = TajsOSTheme.VaultTextSubtle,
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(TajsOSTheme.Background.copy(alpha = 0.65f)),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(progressRatio.coerceIn(0f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(TajsOSTheme.Primary),
                )
            }
            Text(
                stringResource(Res.string.lens_reference_app_status_count, progress),
                style = MaterialTheme.typography.labelSmall,
                color = TajsOSTheme.VaultTextSubtle,
            )
        }
    }
}

@Composable
private fun VaultEntryComposer(
    entryTitle: String,
    onEntryTitleChange: (String) -> Unit,
    entryContent: String,
    onEntryContentChange: (String) -> Unit,
    selectedCategory: String,
    onSelectedCategoryChange: (String) -> Unit,
    categories: List<Pair<String, String>>,
    entryType: String,
    onEntryTypeChange: (String) -> Unit,
    onSave: () -> Unit,
    onSaveApplicationStatus: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TajsOSTheme.VaultShell),
        shape = RoundedCornerShape(TajsOSTheme.RadiusLg),
        border = BorderStroke(1.dp, TajsOSTheme.VaultBorder),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                stringResource(Res.string.lens_reference_quick_capture),
                style = MaterialTheme.typography.titleSmall,
                color = TajsOSTheme.VaultTextStrong,
            )
            TactileOutlinedTextField(
                value = entryTitle,
                onValueChange = onEntryTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.lens_reference_entry_title)) },
                singleLine = true,
            )
            TactileOutlinedTextField(
                value = entryContent,
                onValueChange = onEntryContentChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.lens_reference_entry_content)) },
                minLines = 2,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
                verticalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
            ) {
                categories.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedCategory == key,
                        onClick = { onSelectedCategoryChange(key) },
                        label = { Text(label) },
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
                verticalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
            ) {
                listOf("note", "record", "task").forEach { type ->
                    val typeLabel =
                        when (type) {
                            "note" -> stringResource(Res.string.type_note)
                            "record" -> stringResource(Res.string.type_record)
                            "task" -> stringResource(Res.string.type_task)
                            else -> type
                        }
                    FilterChip(
                        selected = entryType == type,
                        onClick = { onEntryTypeChange(type) },
                        label = { Text(typeLabel.uppercase()) },
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
                verticalArrangement = Arrangement.spacedBy(TajsOSTheme.SpacingSm),
            ) {
                AssistChip(
                    onClick = onSave,
                    label = { Text(stringResource(Res.string.lens_reference_save_entry)) },
                )
                AssistChip(
                    onClick = onSaveApplicationStatus,
                    label = { Text(stringResource(Res.string.lens_reference_save_status)) },
                )
            }
        }
    }
}

@Immutable
private data class VaultCategoryCardData(
    val title: String,
    val subtitle: String,
    val count: Int,
    val icon: ImageVector,
    val stamp: String,
    val badge: String? = null,
)

@Immutable
private data class VaultSectionModel(
    val title: String,
    val items: List<String>,
)

@Composable
private fun buildSectionModels(snapshot: VaultsSnapshot): List<VaultSectionModel> =
    listOf(
        VaultSectionModel("REFERENCE LIBRARY", snapshot.referenceLibrary.map { it.node.title }),
        VaultSectionModel("IMPORTANT LINKS", snapshot.importantLinks.map { it.node.title }),
        VaultSectionModel("HEALTH REFERENCE", snapshot.healthReference.map { domainItemTitle(it) }),
        VaultSectionModel(
            "INSTITUTIONAL REFERENCE",
            snapshot.institutionalReference.map { it.node.title },
        ),
        VaultSectionModel("PROCESS TRACKING", snapshot.processTracking.map { it.node.title }),
        VaultSectionModel("OFFICIAL DEADLINES", snapshot.officialDeadlines.map { it.node.title }),
    ).filter { it.items.isNotEmpty() }

private fun latestRelative(
    items: List<NodeWithPin>,
    nowMillis: Long,
): String {
    val latest = items.maxOfOrNull { it.node.updatedAt } ?: return "No updates"
    val diff = (nowMillis - latest).coerceAtLeast(0)
    val hour = 60 * 60 * 1000L
    val day = 24 * hour

    return when {
        diff < hour -> "Today"
        diff < day -> "${diff / hour}h ago"
        diff < day * 7 -> "${diff / day}d ago"
        else -> formatLocalDate(latest)
    }
}

private fun formatLocalDate(timestamp: Long): String {
    val local =
        Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(TimeZone.currentSystemDefault())
    val day = local.day.toString().padStart(2, '0')
    val month = (local.month.ordinal + 1).toString().padStart(2, '0')
    return "$day/$month/${local.year.toString().takeLast(2)}"
}

private fun formatLocalTime(timestamp: Long): String {
    val local =
        Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(TimeZone.currentSystemDefault())
    val hour = local.hour.toString().padStart(2, '0')
    val minute = local.minute.toString().padStart(2, '0')
    return "$hour:$minute"
}
