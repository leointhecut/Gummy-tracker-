package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GmpLogic
import com.example.model.GmpStrings
import com.example.model.StepCheckEntry
import com.example.model.TrackerFilter
import com.example.ui.components.DeviationLogCard
import com.example.ui.components.GuardrailAlertBanner
import com.example.ui.components.LineSwitcherRow
import com.example.ui.components.PerPotGroupedSection
import com.example.ui.components.SingleStepCheckCard
import com.example.ui.components.StationSectionBanner
import com.example.ui.theme.LocalGmpColors
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoValueStyle
import com.example.viewmodel.GmpUiState
import com.example.viewmodel.GmpViewModel

@Composable
fun LiveTrackerScreen(
    uiState: GmpUiState,
    viewModel: GmpViewModel
) {
    val state = uiState.appState
    val lang = state.lang
    val readOnly = uiState.activeSnapshot != null
    val cfg = GmpLogic.getEffectiveLineConfig(state, uiState.activeSnapshot)
    val recipe = GmpLogic.getEffectiveRecipe(state, uiState.activeSnapshot)
    val checks = GmpLogic.getEffectiveChecks(state, uiState.activeSnapshot)
    val completionPct = remember(state, uiState.activeSnapshot) {
        GmpLogic.calculateCompletionPct(state, uiState.activeSnapshot)
    }
    val nextIncomplete = remember(state, uiState.activeSnapshot) {
        GmpLogic.findNextIncompleteStep(state, uiState.activeSnapshot)
    }
    val sameLinePeople = GmpLogic.checkSamePersonInitials(cfg.operator, cfg.checker)
    val gmpColors = LocalGmpColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Shift Handoff Assistant Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            text = GmpStrings.t(lang, "handoffTitle"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = GmpStrings.t(lang, "handoffSubtitle"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (nextIncomplete != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = GmpStrings.t(lang, "handoffNextStep"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = buildString {
                                        append(nextIncomplete.stepTitle)
                                        if (nextIncomplete.potNumber != null) {
                                            append(" (${GmpStrings.t(lang, "potWord")} #${nextIncomplete.potNumber})")
                                        }
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = nextIncomplete.sectionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.setTrackerFilter(nextIncomplete.sectionFilter) },
                                modifier = Modifier.testTag("jump_next_step_btn")
                            ) {
                                Text(GmpStrings.t(lang, "jumpNextBtn"), style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = gmpColors.successContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = gmpColors.success)
                            Text(
                                text = GmpStrings.t(lang, "handoffAllDone"),
                                style = MaterialTheme.typography.labelMedium,
                                color = gmpColors.onSuccessContainer
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = cfg.handoffNote,
                    onValueChange = { v -> if (!readOnly) viewModel.updateSelectedLineConfig { it.copy(handoffNote = v) } },
                    label = { Text(GmpStrings.t(lang, "handoffNoteLabel")) },
                    placeholder = { Text(GmpStrings.t(lang, "handoffNotePh")) },
                    enabled = !readOnly,
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("handoff_note_input")
                )
            }
        }

        // Tracker Header, Progress, Metadata & Filter Tabs
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(GmpStrings.t(lang, "trackerTitle"), style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${GmpStrings.t(lang, "lineWord")} ${cfg.line} · ${recipe.name} · ${cfg.pots} ${GmpStrings.t(lang, "potsWord")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (completionPct == 100) gmpColors.success else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "$completionPct%",
                            style = MonoBadgeStyle,
                            color = if (completionPct == 100) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                if (!readOnly) {
                    LineSwitcherRow(
                        lang = lang,
                        lineSchedule = state.lineSchedule,
                        selectedLine = state.selectedLine,
                        onSelectLine = viewModel::selectLine
                    )
                }

                LinearProgressIndicator(
                    progress = { completionPct / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = if (completionPct == 100) gmpColors.success else MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                if (sameLinePeople) {
                    GuardrailAlertBanner(GmpStrings.t(lang, "samePersonWarn"))
                }

                OutlinedTextField(
                    value = cfg.lotNumber,
                    onValueChange = { v -> if (!readOnly) viewModel.updateSelectedLineConfig { it.copy(lotNumber = v) } },
                    label = { Text(GmpStrings.t(lang, "lotNumLabel")) },
                    placeholder = { Text("e.g. PEC-26-084A") },
                    enabled = !readOnly,
                    singleLine = true,
                    textStyle = MonoValueStyle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tracker_lot_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cfg.operator,
                        onValueChange = { v -> if (!readOnly) viewModel.updateSelectedLineConfig { it.copy(operator = v) } },
                        label = { Text(GmpStrings.t(lang, "primaryWorkerLabel")) },
                        placeholder = { Text("JD") },
                        enabled = !readOnly,
                        singleLine = true,
                        isError = sameLinePeople,
                        textStyle = MonoValueStyle,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tracker_worker_input")
                    )
                    OutlinedTextField(
                        value = cfg.checker,
                        onValueChange = { v -> if (!readOnly) viewModel.updateSelectedLineConfig { it.copy(checker = v) } },
                        label = { Text(GmpStrings.t(lang, "indCheckerLabel")) },
                        placeholder = { Text("SP") },
                        enabled = !readOnly,
                        singleLine = true,
                        isError = sameLinePeople,
                        textStyle = MonoValueStyle,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tracker_checker_input")
                    )
                }

                if (!readOnly) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = viewModel::completeAndArchiveBatch,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = gmpColors.success,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("archive_line_btn")
                        ) {
                            Icon(Icons.Default.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(GmpStrings.t(lang, "archiveBtn"), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = viewModel::requestClearLineChecks,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("clear_line_btn")
                        ) {
                            Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(GmpStrings.t(lang, "clearLineBtn"), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                HorizontalDivider()

                // Tracker Section Filter Bar
                val filters = listOf(
                    TrackerFilter.ALL to "All Steps",
                    TrackerFilter.PRESTART to "1A Pre-Start",
                    TrackerFilter.BULK to "1B Bulk",
                    TrackerFilter.ACTIVES to "1C Actives",
                    TrackerFilter.CLEAN1 to "1D Mix Clean",
                    TrackerFilter.KETTLES to "2A Kettles",
                    TrackerFilter.LINE to "2B–D Line & QA"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filters.forEach { (flt, lbl) ->
                        FilterChip(
                            selected = uiState.currentTrackerFilter == flt,
                            onClick = { viewModel.setTrackerFilter(flt) },
                            label = { Text(lbl, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("tracker_filter_${flt.key}")
                        )
                    }
                }
            }
        }

        val activeFilter = uiState.currentTrackerFilter

        if (activeFilter == TrackerFilter.ALL || activeFilter == TrackerFilter.PRESTART) {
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
        }

        if (activeFilter == TrackerFilter.ALL || activeFilter == TrackerFilter.BULK) {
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
        }

        if (activeFilter == TrackerFilter.ALL || activeFilter == TrackerFilter.ACTIVES) {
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
        }

        if (activeFilter == TrackerFilter.ALL || activeFilter == TrackerFilter.CLEAN1) {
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
        }

        if (activeFilter == TrackerFilter.ALL || activeFilter == TrackerFilter.KETTLES) {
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
        }

        if (activeFilter == TrackerFilter.ALL || activeFilter == TrackerFilter.LINE) {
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
        }
    }
}
