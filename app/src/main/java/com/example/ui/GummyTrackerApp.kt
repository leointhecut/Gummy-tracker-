package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.GmpLogic
import com.example.domain.GmpPrintExport
import com.example.model.GmpStrings
import com.example.model.PrintMode
import com.example.model.SheetPage
import com.example.model.WorkflowTab
import com.example.ui.components.ArchivedSnapshotBanner
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.PinEntryDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LiveTrackerScreen
import com.example.ui.screens.RecipeEditorScreen
import com.example.ui.screens.SheetsScreen
import com.example.ui.screens.WalkthroughScreen
import com.example.ui.theme.GummyTrackerTheme
import com.example.ui.theme.LocalGmpColors
import com.example.viewmodel.GmpViewModel

private data class NavDestination(
    val tab: WorkflowTab,
    val labelKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun GummyTrackerApp(viewModel: GmpViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state = uiState.appState
    val lang = state.lang
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Pending SAF export payloads
    var pendingHtmlPayload by remember { mutableStateOf<String?>(null) }
    var pendingJsonPayload by remember { mutableStateOf<String?>(null) }
    var pendingCsvPayload by remember { mutableStateOf<String?>(null) }

    val createHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri: Uri? ->
        val data = pendingHtmlPayload
        pendingHtmlPayload = null
        if (uri != null && data != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray(Charsets.UTF_8)) }
            }.onSuccess {
                viewModel.notifyMessage("Exported printable HTML file!")
            }.onFailure {
                viewModel.notifyMessage("Export failed: ${it.message}")
            }
        }
    }

    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val data = pendingJsonPayload
        pendingJsonPayload = null
        if (uri != null && data != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray(Charsets.UTF_8)) }
            }.onSuccess {
                viewModel.notifyMessage(GmpStrings.t(lang, "toastFullBackupExported"))
            }.onFailure {
                viewModel.notifyMessage("Backup failed: ${it.message}")
            }
        }
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        val data = pendingCsvPayload
        pendingCsvPayload = null
        if (uri != null && data != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray(Charsets.UTF_8)) }
            }.onSuccess {
                viewModel.notifyMessage("Exported Audit History CSV!")
            }.onFailure {
                viewModel.notifyMessage("CSV export failed: ${it.message}")
            }
        }
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) viewModel.restoreFromBackupJson(text)
            }.onFailure {
                viewModel.notifyMessage("Failed to read backup file: ${it.message}")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Predictive & standard Back navigation for custom tab/subpage state
    BackHandler(
        enabled = uiState.activeSnapshot != null ||
            uiState.currentTab != WorkflowTab.SHEETS ||
            uiState.currentSheetPage != SheetPage.SETUP
    ) {
        when {
            uiState.activeSnapshot != null -> viewModel.exitSnapshotView()
            uiState.currentTab != WorkflowTab.SHEETS -> viewModel.selectTab(WorkflowTab.SHEETS)
            uiState.currentSheetPage != SheetPage.SETUP -> viewModel.selectSheetPage(SheetPage.SETUP)
        }
    }

    val completionPct = remember(state, uiState.activeSnapshot) {
        GmpLogic.calculateCompletionPct(state, uiState.activeSnapshot)
    }

    val destinations = remember {
        listOf(
            NavDestination(WorkflowTab.SHEETS, "tab1", Icons.Filled.Description, Icons.Outlined.Description),
            NavDestination(WorkflowTab.WALKTHROUGH, "tab2", Icons.Filled.School, Icons.Outlined.School),
            NavDestination(WorkflowTab.TRACKER, "tab3", Icons.Filled.Checklist, Icons.Outlined.Checklist),
            NavDestination(WorkflowTab.RECIPES, "tab4", Icons.Filled.Tune, Icons.Outlined.Tune),
            NavDestination(WorkflowTab.HISTORY, "tab5", Icons.Filled.History, Icons.Outlined.History)
        )
    }

    val triggerPrint: (PrintMode) -> Unit = { mode ->
        GmpPrintExport.printViaAndroidPrintManager(
            context = context,
            state = state,
            snapshot = uiState.activeSnapshot,
            mode = mode,
            onError = { err -> viewModel.notifyMessage(err) }
        )
    }

    val triggerExportHtml: (PrintMode) -> Unit = { mode ->
        val html = GmpPrintExport.buildPrintableHtml(state, uiState.activeSnapshot, mode)
        pendingHtmlPayload = html
        val cfg = GmpLogic.getEffectiveLineConfig(state, uiState.activeSnapshot)
        val slug = cfg.lotNumber.ifBlank { "Line${cfg.line}" }
        createHtmlLauncher.launch("GummyTracker_${mode.key}_${slug}_${state.batchMeta.date}.html")
    }

    val triggerExportBackupJson: () -> Unit = {
        pendingJsonPayload = viewModel.buildFullBackupJson()
        createJsonLauncher.launch("GummyTracker_FullBackup_${state.batchMeta.date}.json")
    }

    val triggerExportCsv: () -> Unit = {
        if (state.history.isEmpty()) {
            viewModel.notifyMessage(GmpStrings.t(lang, "toastNoHistoryCsv"))
        } else {
            pendingCsvPayload = GmpPrintExport.buildAuditHistoryCsv(state.history)
            createCsvLauncher.launch("GummyTracker_AuditHistory_${state.batchMeta.date}.csv")
        }
    }

    GummyTrackerTheme(darkTheme = state.theme == "dark") {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 700.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    GmpTopBar(
                        lang = lang,
                        savedTime = uiState.lastSavedTime,
                        isDark = state.theme == "dark",
                        isManagerUnlocked = uiState.isManagerUnlocked,
                        onSelectLang = viewModel::setLanguage,
                        onToggleLock = viewModel::handleManagerLockClick,
                        onToggleTheme = viewModel::toggleTheme
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 2.dp
                        ) {
                            destinations.forEach { dest ->
                                val selected = uiState.currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    modifier = Modifier.testTag("nav_tab_${dest.tab.index}"),
                                    icon = {
                                        NavBadgeIcon(
                                            dest = dest,
                                            selected = selected,
                                            completionPct = completionPct,
                                            historyCount = state.history.size
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = GmpStrings.t(lang, dest.labelKey),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.height(8.dp))
                            destinations.forEach { dest ->
                                val selected = uiState.currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    modifier = Modifier.testTag("nav_rail_${dest.tab.index}"),
                                    icon = {
                                        NavBadgeIcon(
                                            dest = dest,
                                            selected = selected,
                                            completionPct = completionPct,
                                            historyCount = state.history.size
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = GmpStrings.t(lang, dest.labelKey),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                    }

                    val scrollState = rememberScrollState()
                    LaunchedEffect(uiState.currentTab, uiState.currentSheetPage) {
                        scrollState.scrollTo(0)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 820.dp)
                                .verticalScroll(scrollState)
                                .padding(PaddingValues(horizontal = 14.dp, vertical = 12.dp)),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            uiState.activeSnapshot?.let { snapshot ->
                                ArchivedSnapshotBanner(
                                    lang = lang,
                                    snapshot = snapshot,
                                    onExit = viewModel::exitSnapshotView
                                )
                            }

                            when (uiState.currentTab) {
                                WorkflowTab.SHEETS -> SheetsScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onPrint = triggerPrint,
                                    onExportHtml = triggerExportHtml
                                )

                                WorkflowTab.WALKTHROUGH -> WalkthroughScreen(
                                    uiState = uiState,
                                    onSelectStage = viewModel::selectWalkthroughStage,
                                    onLoadDemoBatch = viewModel::loadSampleDemoBatch,
                                    onNavigateToTarget = { tab, page ->
                                        viewModel.selectTab(tab)
                                        if (page != null) viewModel.selectSheetPage(page)
                                    }
                                )

                                WorkflowTab.TRACKER -> LiveTrackerScreen(
                                    uiState = uiState,
                                    viewModel = viewModel
                                )

                                WorkflowTab.RECIPES -> RecipeEditorScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onExportBackupJson = triggerExportBackupJson,
                                    onRestoreBackupJson = { openJsonLauncher.launch(arrayOf("application/json", "*/*")) }
                                )

                                WorkflowTab.HISTORY -> HistoryScreen(
                                    uiState = uiState,
                                    onExportCsv = triggerExportCsv,
                                    onReopenSnapshot = viewModel::openArchivedSnapshot,
                                    onDeleteRecord = viewModel::requestDeleteHistoryRecord
                                )
                            }

                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }

            if (uiState.showPinDialog) {
                PinEntryDialog(
                    lang = lang,
                    onDismiss = viewModel::dismissPinDialog,
                    onSubmit = { viewModel.submitPin(it) }
                )
            }

            uiState.confirmDialog?.let { spec ->
                ConfirmActionDialog(
                    lang = lang,
                    spec = spec,
                    onDismiss = viewModel::dismissConfirmDialog,
                    onConfirm = viewModel::proceedConfirmDialog
                )
            }
        }
    }
}

@Composable
private fun NavBadgeIcon(
    dest: NavDestination,
    selected: Boolean,
    completionPct: Int,
    historyCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    when (dest.tab) {
        WorkflowTab.TRACKER -> BadgedBox(
            badge = {
                Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                    Text("$completionPct%", style = MaterialTheme.typography.labelSmall)
                }
            }
        ) {
            Icon(icon, contentDescription = null)
        }

        WorkflowTab.HISTORY -> if (historyCount > 0) {
            BadgedBox(
                badge = {
                    Badge { Text("$historyCount", style = MaterialTheme.typography.labelSmall) }
                }
            ) {
                Icon(icon, contentDescription = null)
            }
        } else {
            Icon(icon, contentDescription = null)
        }

        else -> Icon(icon, contentDescription = null)
    }
}

@Composable
private fun GmpTopBar(
    lang: String,
    savedTime: String,
    isDark: Boolean,
    isManagerUnlocked: Boolean,
    onSelectLang: (String) -> Unit,
    onToggleLock: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val gmpColors = LocalGmpColors.current

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Mark + Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = GmpStrings.t(lang, "appTitle"),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(gmpColors.success)
                            )
                            Text(
                                text = buildString {
                                    append(GmpStrings.t(lang, "savedAuto"))
                                    if (savedTime.isNotBlank()) append(" · $savedTime")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Controls: Lock + Theme
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onToggleLock,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isManagerUnlocked) gmpColors.successContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isManagerUnlocked) gmpColors.success else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("top_pin_lock_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isManagerUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = stringResource(R.string.cd_lock_status),
                                tint = if (isManagerUnlocked) gmpColors.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = GmpStrings.t(lang, if (isManagerUnlocked) "unlocked" else "locked"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isManagerUnlocked) gmpColors.onSuccessContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("top_theme_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = stringResource(R.string.cd_theme_toggle)
                        )
                    }
                }
            }

            // Compact Language Bar (EN / ES / 中文)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("en" to "EN", "es" to "ES", "zh" to "中文").forEach { (code, label) ->
                    val active = lang == code
                    Surface(
                        onClick = { onSelectLang(code) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.testTag("lang_btn_$code")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
