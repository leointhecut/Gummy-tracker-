package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.GmpLogic
import com.example.model.GmpStrings
import com.example.model.PrintMode
import com.example.model.SheetPage
import com.example.model.StepCheckEntry
import com.example.model.WorkflowTab
import com.example.ui.components.DeviationLogCard
import com.example.ui.components.LineSwitcherRow
import com.example.ui.components.PacketHeaderBanner
import com.example.ui.components.PerPotGroupedSection
import com.example.ui.components.SignatureBlockRow
import com.example.ui.components.SingleStepCheckCard
import com.example.ui.components.StationSectionBanner
import com.example.ui.theme.LocalGmpColors
import com.example.viewmodel.GmpUiState
import com.example.viewmodel.GmpViewModel

@Composable
fun SheetsScreen(
    uiState: GmpUiState,
    viewModel: GmpViewModel,
    onPrint: (PrintMode) -> Unit,
    onExportHtml: (PrintMode) -> Unit
) {
    val state = uiState.appState
    val lang = state.lang
    val readOnly = uiState.activeSnapshot != null
    val cfg = GmpLogic.getEffectiveLineConfig(state, uiState.activeSnapshot)
    val recipe = GmpLogic.getEffectiveRecipe(state, uiState.activeSnapshot)
    val checks = GmpLogic.getEffectiveChecks(state, uiState.activeSnapshot)
    val dateStr = uiState.activeSnapshot?.date ?: state.batchMeta.date
    val gmpColors = LocalGmpColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Quick Print / PDF Bar (Packet 1, Packet 2, Stickers)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onPrint(PrintMode.TEAM1) },
                modifier = Modifier.testTag("quick_print_p1"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(GmpStrings.t(lang, "printP1Btn"), style = MaterialTheme.typography.labelMedium)
            }
            Button(
                onClick = { onPrint(PrintMode.TEAM2) },
                modifier = Modifier.testTag("quick_print_p2"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(GmpStrings.t(lang, "printP2Btn"), style = MaterialTheme.typography.labelMedium)
            }
            Button(
                onClick = { onPrint(PrintMode.STICKERS) },
                modifier = Modifier.testTag("quick_print_stickers"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(GmpStrings.t(lang, "printStickersBtn"), style = MaterialTheme.typography.labelMedium)
            }
        }

        // Clickable 6-Page Navigator & Line Switcher
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = GmpStrings.t(lang, "quickJumpTitle"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!readOnly) {
                    LineSwitcherRow(
                        lang = lang,
                        lineSchedule = state.lineSchedule,
                        selectedLine = state.selectedLine,
                        onSelectLine = viewModel::selectLine
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val navItems = listOf(
                        SheetPage.SETUP to "navSetup",
                        SheetPage.TEAM1 to "navP1",
                        SheetPage.TEAM2 to "navP2",
                        SheetPage.LEDGER to "navLedger",
                        SheetPage.STICKERS to "navStickers",
                        SheetPage.GUIDE to "navGuide"
                    )
                    navItems.forEach { (page, labelKey) ->
                        val active = uiState.currentSheetPage == page
                        Surface(
                            onClick = { viewModel.selectSheetPage(page) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.testTag("sheet_subnav_${page.key}")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Page ${page.pageNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = GmpStrings.t(lang, labelKey),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Page Content
        when (uiState.currentSheetPage) {
            SheetPage.SETUP -> ShiftSetupPage(
                state = state,
                readOnly = readOnly,
                onUpdateDate = viewModel::updateBatchDate,
                onUpdateLine = viewModel::updateLineConfig,
                onSelectLine = viewModel::selectLine,
                onPrint = onPrint,
                onExportHtml = onExportHtml,
                onSyncLedger = viewModel::syncActiveLinesToLedger,
                onGoToRecipes = { viewModel.selectTab(WorkflowTab.RECIPES) }
            )

            SheetPage.TEAM1 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PacketHeaderBanner(
                    kicker = GmpStrings.t(lang, "p1Kicker"),
                    title = recipe.packet1Title,
                    gradientStart = gmpColors.headerDarkStart,
                    gradientEnd = gmpColors.headerVioletEnd,
                    lineNum = cfg.line,
                    lotNumber = cfg.lotNumber,
                    date = dateStr,
                    pots = cfg.pots,
                    lang = lang,
                    onPrint = { onPrint(PrintMode.TEAM1) },
                    onExportHtml = { onExportHtml(PrintMode.TEAM1) }
                )

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec1ATitle"),
                    subtitle = GmpStrings.t(lang, "sec1ADesc"),
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                state.preStartSteps.forEach { step ->
                    SingleStepCheckCard(
                        step = step,
                        entry = checks[step.id] ?: StepCheckEntry(),
                        lang = lang,
                        field1Label = GmpStrings.t(lang, "fScaleCal"),
                        field2Label = GmpStrings.t(lang, "fResultNotes"),
                        readOnly = readOnly,
                        onToggleWorker = { viewModel.toggleSingleWorkerCheck(step.id, it) },
                        onToggleChecker = { viewModel.toggleSingleCheckerCheck(step.id, it) },
                        onUpdateField1 = { viewModel.updateSingleStepField(step.id, lotOrTime = it) },
                        onUpdateField2 = { viewModel.updateSingleStepField(step.id, actualOrTemp = it) },
                        onUpdateWorkerInit = { viewModel.updateSingleStepField(step.id, workerInit = it) },
                        onUpdateCheckerInit = { viewModel.updateSingleStepField(step.id, checkerInit = it) }
                    )
                }

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec1BTitle"),
                    subtitle = GmpStrings.t(lang, "sec1BDesc"),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                PerPotGroupedSection(
                    steps = recipe.bulkSteps,
                    checksMap = checks,
                    totalPots = cfg.pots,
                    lang = lang,
                    field1Label = GmpStrings.t(lang, "fRawLot"),
                    field2Label = GmpStrings.t(lang, "fActualWt"),
                    workerRoleLabel = GmpStrings.t(lang, "weigherRole"),
                    showDefaultLotQuickFill = true,
                    showTimeStampAction = false,
                    readOnly = readOnly,
                    onTogglePotWorker = viewModel::togglePotWorkerCheck,
                    onTogglePotChecker = viewModel::togglePotCheckerCheck,
                    onUpdatePotField = viewModel::updatePotField,
                    onFillBlankPotsLot = viewModel::fillBlankPotsWithRawLot
                )

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec1CTitle"),
                    subtitle = GmpStrings.t(lang, "sec1CDesc"),
                    accentColor = gmpColors.cyanAccent,
                    containerColor = gmpColors.cyanContainer.copy(alpha = 0.45f),
                    contentColor = gmpColors.onCyanContainer
                )
                PerPotGroupedSection(
                    steps = recipe.activesSteps,
                    checksMap = checks,
                    totalPots = cfg.pots,
                    lang = lang,
                    field1Label = GmpStrings.t(lang, "fRawLot"),
                    field2Label = GmpStrings.t(lang, "fActualWt"),
                    workerRoleLabel = GmpStrings.t(lang, "weigherRole"),
                    showDefaultLotQuickFill = true,
                    showTimeStampAction = false,
                    readOnly = readOnly,
                    onTogglePotWorker = viewModel::togglePotWorkerCheck,
                    onTogglePotChecker = viewModel::togglePotCheckerCheck,
                    onUpdatePotField = viewModel::updatePotField,
                    onFillBlankPotsLot = viewModel::fillBlankPotsWithRawLot
                )

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec1DTitle"),
                    subtitle = GmpStrings.t(lang, "sec1DDesc"),
                    accentColor = MaterialTheme.colorScheme.outline,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.mixingCleaningSteps.forEach { step ->
                    SingleStepCheckCard(
                        step = step,
                        entry = checks[step.id] ?: StepCheckEntry(),
                        lang = lang,
                        field1Label = GmpStrings.t(lang, "fTimeDone"),
                        field2Label = GmpStrings.t(lang, "fSanNotes"),
                        readOnly = readOnly,
                        showTimeStampAction = true,
                        onToggleWorker = { viewModel.toggleSingleWorkerCheck(step.id, it) },
                        onToggleChecker = { viewModel.toggleSingleCheckerCheck(step.id, it) },
                        onUpdateField1 = { viewModel.updateSingleStepField(step.id, lotOrTime = it) },
                        onUpdateField2 = { viewModel.updateSingleStepField(step.id, actualOrTemp = it) },
                        onUpdateWorkerInit = { viewModel.updateSingleStepField(step.id, workerInit = it) },
                        onUpdateCheckerInit = { viewModel.updateSingleStepField(step.id, checkerInit = it) }
                    )
                }

                SignatureBlockRow(
                    leadLabel = GmpStrings.t(lang, "sigP1Lead"),
                    leadValue = cfg.sigP1Lead,
                    onLeadChange = { v -> viewModel.updateSelectedLineConfig { it.copy(sigP1Lead = v) } },
                    qaLabel = GmpStrings.t(lang, "sigP1Qa"),
                    qaValue = cfg.sigP1Qa,
                    onQaChange = { v -> viewModel.updateSelectedLineConfig { it.copy(sigP1Qa = v) } },
                    readOnly = readOnly
                )
            }

            SheetPage.TEAM2 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PacketHeaderBanner(
                    kicker = GmpStrings.t(lang, "p2Kicker"),
                    title = recipe.packet2Title,
                    gradientStart = gmpColors.headerDarkStart,
                    gradientEnd = gmpColors.headerTealEnd,
                    lineNum = cfg.line,
                    lotNumber = cfg.lotNumber,
                    date = dateStr,
                    pots = cfg.pots,
                    lang = lang,
                    onPrint = { onPrint(PrintMode.TEAM2) },
                    onExportHtml = { onExportHtml(PrintMode.TEAM2) }
                )

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec2ATitle"),
                    subtitle = GmpStrings.t(lang, "sec2ADesc"),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                PerPotGroupedSection(
                    steps = recipe.kettleSteps,
                    checksMap = checks,
                    totalPots = cfg.pots,
                    lang = lang,
                    field1Label = GmpStrings.t(lang, "fExactTime"),
                    field2Label = GmpStrings.t(lang, "fExactTemp"),
                    workerRoleLabel = GmpStrings.t(lang, "kettleRole"),
                    showDefaultLotQuickFill = false,
                    showTimeStampAction = true,
                    readOnly = readOnly,
                    onTogglePotWorker = viewModel::togglePotWorkerCheck,
                    onTogglePotChecker = viewModel::togglePotCheckerCheck,
                    onUpdatePotField = viewModel::updatePotField,
                    onFillBlankPotsLot = viewModel::fillBlankPotsWithRawLot
                )

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec2BTitle"),
                    subtitle = GmpStrings.t(lang, "sec2BDesc"),
                    accentColor = gmpColors.blueAccent,
                    containerColor = gmpColors.blueContainer.copy(alpha = 0.45f),
                    contentColor = gmpColors.onBlueContainer
                )
                recipe.operatorSteps.forEach { step ->
                    SingleStepCheckCard(
                        step = step,
                        entry = checks[step.id] ?: StepCheckEntry(),
                        lang = lang,
                        field1Label = GmpStrings.t(lang, "fSampleTime"),
                        field2Label = GmpStrings.t(lang, "fActualTempWt"),
                        readOnly = readOnly,
                        showTimeStampAction = true,
                        onToggleWorker = { viewModel.toggleSingleWorkerCheck(step.id, it) },
                        onToggleChecker = { viewModel.toggleSingleCheckerCheck(step.id, it) },
                        onUpdateField1 = { viewModel.updateSingleStepField(step.id, lotOrTime = it) },
                        onUpdateField2 = { viewModel.updateSingleStepField(step.id, actualOrTemp = it) },
                        onUpdateWorkerInit = { viewModel.updateSingleStepField(step.id, workerInit = it) },
                        onUpdateCheckerInit = { viewModel.updateSingleStepField(step.id, checkerInit = it) }
                    )
                }

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec2CTitle"),
                    subtitle = GmpStrings.t(lang, "sec2CDesc"),
                    accentColor = gmpColors.success,
                    containerColor = gmpColors.successContainer.copy(alpha = 0.45f),
                    contentColor = gmpColors.onSuccessContainer
                )
                recipe.catcherSteps.forEach { step ->
                    SingleStepCheckCard(
                        step = step,
                        entry = checks[step.id] ?: StepCheckEntry(),
                        lang = lang,
                        field1Label = GmpStrings.t(lang, "fDryRmRacks"),
                        field2Label = GmpStrings.t(lang, "fCoatNotes"),
                        readOnly = readOnly,
                        onToggleWorker = { viewModel.toggleSingleWorkerCheck(step.id, it) },
                        onToggleChecker = { viewModel.toggleSingleCheckerCheck(step.id, it) },
                        onUpdateField1 = { viewModel.updateSingleStepField(step.id, lotOrTime = it) },
                        onUpdateField2 = { viewModel.updateSingleStepField(step.id, actualOrTemp = it) },
                        onUpdateWorkerInit = { viewModel.updateSingleStepField(step.id, workerInit = it) },
                        onUpdateCheckerInit = { viewModel.updateSingleStepField(step.id, checkerInit = it) }
                    )
                }

                StationSectionBanner(
                    title = GmpStrings.t(lang, "sec2DTitle"),
                    subtitle = GmpStrings.t(lang, "sec2DDesc"),
                    accentColor = MaterialTheme.colorScheme.outline,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.lineCleaningSteps.forEach { step ->
                    SingleStepCheckCard(
                        step = step,
                        entry = checks[step.id] ?: StepCheckEntry(),
                        lang = lang,
                        field1Label = GmpStrings.t(lang, "fTimeDone"),
                        field2Label = GmpStrings.t(lang, "fSanNotes"),
                        readOnly = readOnly,
                        showTimeStampAction = true,
                        onToggleWorker = { viewModel.toggleSingleWorkerCheck(step.id, it) },
                        onToggleChecker = { viewModel.toggleSingleCheckerCheck(step.id, it) },
                        onUpdateField1 = { viewModel.updateSingleStepField(step.id, lotOrTime = it) },
                        onUpdateField2 = { viewModel.updateSingleStepField(step.id, actualOrTemp = it) },
                        onUpdateWorkerInit = { viewModel.updateSingleStepField(step.id, workerInit = it) },
                        onUpdateCheckerInit = { viewModel.updateSingleStepField(step.id, checkerInit = it) }
                    )
                }

                DeviationLogCard(
                    lang = lang,
                    cfg = cfg,
                    readOnly = readOnly,
                    onToggleDeviation = { v -> viewModel.updateSelectedLineConfig { it.copy(hasDeviation = v) } },
                    onUpdateWhat = { v -> viewModel.updateSelectedLineConfig { it.copy(devWhat = v) } },
                    onUpdateAction = { v -> viewModel.updateSelectedLineConfig { it.copy(devAction = v) } },
                    onUpdateQaStatus = { v -> viewModel.updateSelectedLineConfig { it.copy(devQaStatus = v) } }
                )

                SignatureBlockRow(
                    leadLabel = GmpStrings.t(lang, "sigP2Lead"),
                    leadValue = cfg.sigP2Lead,
                    onLeadChange = { v -> viewModel.updateSelectedLineConfig { it.copy(sigP2Lead = v) } },
                    qaLabel = GmpStrings.t(lang, "sigP2Qa"),
                    qaValue = cfg.sigP2Qa,
                    onQaChange = { v -> viewModel.updateSelectedLineConfig { it.copy(sigP2Qa = v) } },
                    readOnly = readOnly
                )
            }

            SheetPage.LEDGER -> LedgerPage(
                state = state,
                readOnly = readOnly,
                onAddRow = viewModel::addLedgerRow,
                onUpdateRow = viewModel::updateLedgerRow,
                onDeleteRow = viewModel::deleteLedgerRow,
                onPrint = { onPrint(PrintMode.LEDGER) },
                onExportHtml = { onExportHtml(PrintMode.LEDGER) }
            )

            SheetPage.STICKERS -> StickersPage(
                state = state,
                cfg = cfg,
                recipe = recipe,
                dateStr = dateStr,
                onPrint = { onPrint(PrintMode.STICKERS) },
                onExportHtml = { onExportHtml(PrintMode.STICKERS) }
            )

            SheetPage.GUIDE -> WallGuidePage(
                lang = lang,
                onPrint = { onPrint(PrintMode.GUIDE) },
                onExportHtml = { onExportHtml(PrintMode.GUIDE) }
            )
        }

        // Bottom Previous / Next Page Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { viewModel.stepSheetPage(-1) },
                enabled = uiState.currentSheetPage.pageNumber > 1,
                modifier = Modifier.testTag("sheet_prev_btn")
            ) {
                Text(GmpStrings.t(lang, "prevPage"), style = MaterialTheme.typography.labelMedium)
            }
            Text(
                text = "${uiState.currentSheetPage.pageNumber} / ${SheetPage.entries.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = { viewModel.stepSheetPage(1) },
                enabled = uiState.currentSheetPage.pageNumber < SheetPage.entries.size,
                modifier = Modifier.testTag("sheet_next_btn")
            ) {
                Text(GmpStrings.t(lang, "nextPage"), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
