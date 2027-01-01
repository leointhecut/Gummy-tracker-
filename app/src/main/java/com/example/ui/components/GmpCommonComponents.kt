package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GmpLogic
import com.example.model.ArchivedBatchRecord
import com.example.model.ChecklistStep
import com.example.model.DefaultGmpData
import com.example.model.GmpStrings
import com.example.model.LineConfig
import com.example.model.StepCheckEntry
import com.example.ui.theme.LocalGmpColors
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoValueStyle
import com.example.viewmodel.ConfirmDialogSpec

@Composable
fun StationSectionBanner(
    title: String,
    subtitle: String,
    accentColor: Color,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(64.dp)
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun CcpBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun GuardrailAlertBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

@Composable
fun LineSwitcherRow(
    lang: String,
    lineSchedule: List<LineConfig>,
    selectedLine: Int,
    onSelectLine: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        lineSchedule.forEach { cfg ->
            val selected = cfg.line == selectedLine
            FilterChip(
                selected = selected,
                onClick = { onSelectLine(cfg.line) },
                modifier = Modifier.testTag("line_chip_${cfg.line}"),
                label = {
                    val statusDot = if (cfg.active) GmpStrings.t(lang, "onWord") else GmpStrings.t(lang, "offWord")
                    Text(
                        text = "${GmpStrings.t(lang, "lineWord")} ${cfg.line} · $statusDot",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                leadingIcon = if (cfg.active) {
                    {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else LocalGmpColors.current.success
                                )
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
fun ArchivedSnapshotBanner(
    lang: String,
    snapshot: ArchivedBatchRecord,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = GmpStrings.t(lang, "snapshotBannerTitle"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Text(
                    text = "${snapshot.lotNumber} · ${snapshot.recipeName} · Line ${snapshot.lineNumber} (${snapshot.date})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onExit,
                modifier = Modifier.testTag("exit_snapshot_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Text(GmpStrings.t(lang, "exitSnapshotBtn"), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun PacketHeaderBanner(
    kicker: String,
    title: String,
    gradientStart: Color,
    gradientEnd: Color,
    lineNum: Int,
    lotNumber: String,
    date: String,
    pots: Int,
    lang: String,
    onPrint: () -> Unit,
    onExportHtml: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(gradientStart, gradientEnd)))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = kicker.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetaCell("${GmpStrings.t(lang, "lineWord")}", "#$lineNum")
                    MetaCell("Lot #", lotNumber.ifBlank { "—" })
                    MetaCell(GmpStrings.t(lang, "prodDateLabel"), date.ifBlank { "—" })
                    MetaCell(GmpStrings.t(lang, "potsWord"), "$pots")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPrint,
                    modifier = Modifier.testTag("packet_print_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.22f),
                        contentColor = Color.White
                    )
                ) {
                    Text(GmpStrings.t(lang, "printThisPacket"), style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onExportHtml,
                    modifier = Modifier.testTag("packet_export_html_button"),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text(GmpStrings.t(lang, "downloadThis"), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun MetaCell(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
        Text(value, style = MonoBadgeStyle, color = Color.White)
    }
}

@Composable
fun SingleStepCheckCard(
    step: ChecklistStep,
    entry: StepCheckEntry,
    lang: String,
    field1Label: String,
    field2Label: String,
    readOnly: Boolean,
    showTimeStampAction: Boolean = false,
    onToggleWorker: (Boolean) -> Unit,
    onToggleChecker: (Boolean) -> Unit,
    onUpdateField1: (String) -> Unit,
    onUpdateField2: (String) -> Unit,
    onUpdateWorkerInit: (String) -> Unit,
    onUpdateCheckerInit: (String) -> Unit
) {
    val gmpColors = LocalGmpColors.current
    val isDone = entry.workerDone && entry.checkerDone
    val samePerson = GmpLogic.checkSamePersonInitials(entry.workerInit, entry.checkerInit)
    val outOfSpec = GmpLogic.checkOutOfSpec(step.targetWt, entry.actualOrTemp)

    val borderColor = when {
        samePerson || outOfSpec -> MaterialTheme.colorScheme.error
        isDone -> gmpColors.success
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("single_step_card_${step.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) gmpColors.successContainer.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(if (samePerson || outOfSpec || isDone) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (step.isCCP) CcpBadge(GmpStrings.t(lang, "keyCheck"))
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = gmpColors.success,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = GmpStrings.localizedTitle(lang, step.title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (step.target.isNotBlank()) {
                        Text(
                            text = step.target,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (step.targetWt.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = step.targetWt,
                            style = MonoBadgeStyle,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (outOfSpec) GuardrailAlertBanner(GmpStrings.t(lang, "outOfSpecWarn"))
            if (samePerson) GuardrailAlertBanner(GmpStrings.t(lang, "samePersonWarn"))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = entry.lotOrTime,
                    onValueChange = { if (!readOnly) onUpdateField1(it) },
                    label = { Text(field1Label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    enabled = !readOnly,
                    singleLine = true,
                    textStyle = MonoValueStyle,
                    trailingIcon = if (showTimeStampAction && !readOnly) {
                        {
                            IconButton(onClick = { onUpdateField1(DefaultGmpData.nowShortTime()) }) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = stringResource(R.string.cd_stamp_time),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = entry.actualOrTemp,
                    onValueChange = { if (!readOnly) onUpdateField2(it) },
                    label = { Text(field2Label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    enabled = !readOnly,
                    singleLine = true,
                    isError = outOfSpec,
                    textStyle = MonoValueStyle,
                    modifier = Modifier.weight(1f)
                )
            }

            DualSignOffRow(
                lang = lang,
                workerRoleLabel = GmpStrings.t(lang, "workerCheck"),
                workerDone = entry.workerDone,
                workerInit = entry.workerInit,
                workerAt = entry.workerAt,
                checkerDone = entry.checkerDone,
                checkerInit = entry.checkerInit,
                checkerAt = entry.checkerAt,
                samePersonError = samePerson,
                readOnly = readOnly,
                testTagPrefix = "single_${step.id}",
                onToggleWorker = onToggleWorker,
                onToggleChecker = onToggleChecker,
                onWorkerInitChange = onUpdateWorkerInit,
                onCheckerInitChange = onUpdateCheckerInit
            )
        }
    }
}

@Composable
fun DualSignOffRow(
    lang: String,
    workerRoleLabel: String,
    workerDone: Boolean,
    workerInit: String,
    workerAt: String,
    checkerDone: Boolean,
    checkerInit: String,
    checkerAt: String,
    samePersonError: Boolean,
    readOnly: Boolean,
    testTagPrefix: String,
    onToggleWorker: (Boolean) -> Unit,
    onToggleChecker: (Boolean) -> Unit,
    onWorkerInitChange: (String) -> Unit,
    onCheckerInitChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SignOffBox(
            label = workerRoleLabel,
            initialsPlaceholder = GmpStrings.t(lang, "workerInitials"),
            checked = workerDone,
            initials = workerInit,
            timestamp = DefaultGmpData.formatShortDateTime(workerAt),
            isError = samePersonError,
            readOnly = readOnly,
            checkboxTag = "${testTagPrefix}_worker_cb",
            onCheckedChange = onToggleWorker,
            onInitialsChange = onWorkerInitChange,
            modifier = Modifier.weight(1f)
        )
        SignOffBox(
            label = GmpStrings.t(lang, "checkerCheck"),
            initialsPlaceholder = GmpStrings.t(lang, "checkerInitials"),
            checked = checkerDone,
            initials = checkerInit,
            timestamp = DefaultGmpData.formatShortDateTime(checkerAt),
            isError = samePersonError,
            readOnly = readOnly,
            checkboxTag = "${testTagPrefix}_checker_cb",
            onCheckedChange = onToggleChecker,
            onInitialsChange = onCheckerInitChange,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SignOffBox(
    label: String,
    initialsPlaceholder: String,
    checked: Boolean,
    initials: String,
    timestamp: String,
    isError: Boolean,
    readOnly: Boolean,
    checkboxTag: String,
    onCheckedChange: (Boolean) -> Unit,
    onInitialsChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val gmpColors = LocalGmpColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = when {
            isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
            checked -> gmpColors.successContainer.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            1.dp,
            if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !readOnly) { onCheckedChange(!checked) }
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { if (!readOnly) onCheckedChange(it) },
                    enabled = !readOnly,
                    colors = CheckboxDefaults.colors(checkedColor = gmpColors.success),
                    modifier = Modifier
                        .size(36.dp)
                        .testTag(checkboxTag)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (timestamp.isNotBlank()) {
                        Text(
                            text = timestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            OutlinedTextField(
                value = initials,
                onValueChange = { if (!readOnly) onInitialsChange(it) },
                placeholder = { Text(initialsPlaceholder, style = MaterialTheme.typography.bodySmall) },
                enabled = !readOnly,
                singleLine = true,
                isError = isError,
                textStyle = MonoBadgeStyle,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun PerPotGroupedSection(
    steps: List<ChecklistStep>,
    checksMap: Map<String, StepCheckEntry>,
    totalPots: Int,
    lang: String,
    field1Label: String,
    field2Label: String,
    workerRoleLabel: String,
    showDefaultLotQuickFill: Boolean,
    showTimeStampAction: Boolean,
    readOnly: Boolean,
    onTogglePotWorker: (String, Int, Boolean) -> Unit,
    onTogglePotChecker: (String, Int, Boolean) -> Unit,
    onUpdatePotField: (String, Int, String?, String?, String?, String?) -> Unit,
    onFillBlankPotsLot: (String, String) -> Unit
) {
    if (steps.isEmpty()) {
        Text(
            text = GmpStrings.t(lang, "noIngredientsYet"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(8.dp)
        )
        return
    }

    val groups = remember(steps) { GmpLogic.groupStepsByContainer(steps) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        groups.forEach { grp ->
            if (grp.groupName.isNotBlank()) {
                val combinedPerPot = GmpLogic.calculateCombinedWeights(grp.items, 1)
                val combinedShift = GmpLogic.calculateCombinedWeights(grp.items, totalPots)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${GmpStrings.t(lang, "combinedContainerBadge")}: ${grp.groupName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${GmpStrings.t(lang, "combinedPerPotLabel")} $combinedPerPot  ·  ${GmpStrings.t(lang, "combinedShiftTotalLabel")} $combinedShift",
                                    style = MonoBadgeStyle,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Text(
                            text = GmpStrings.t(lang, "individualSignoffNote"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        grp.items.forEach { step ->
                            PerPotIngredientCard(
                                step = step,
                                entry = checksMap[step.id],
                                totalPots = totalPots,
                                lang = lang,
                                field1Label = field1Label,
                                field2Label = field2Label,
                                workerRoleLabel = workerRoleLabel,
                                showDefaultLotQuickFill = showDefaultLotQuickFill,
                                showTimeStampAction = showTimeStampAction,
                                readOnly = readOnly,
                                onTogglePotWorker = onTogglePotWorker,
                                onTogglePotChecker = onTogglePotChecker,
                                onUpdatePotField = onUpdatePotField,
                                onFillBlankPotsLot = onFillBlankPotsLot
                            )
                        }
                    }
                }
            } else {
                grp.items.forEach { step ->
                    PerPotIngredientCard(
                        step = step,
                        entry = checksMap[step.id],
                        totalPots = totalPots,
                        lang = lang,
                        field1Label = field1Label,
                        field2Label = field2Label,
                        workerRoleLabel = workerRoleLabel,
                        showDefaultLotQuickFill = showDefaultLotQuickFill,
                        showTimeStampAction = showTimeStampAction,
                        readOnly = readOnly,
                        onTogglePotWorker = onTogglePotWorker,
                        onTogglePotChecker = onTogglePotChecker,
                        onUpdatePotField = onUpdatePotField,
                        onFillBlankPotsLot = onFillBlankPotsLot
                    )
                }
            }
        }
    }
}

@Composable
private fun PerPotIngredientCard(
    step: ChecklistStep,
    entry: StepCheckEntry?,
    totalPots: Int,
    lang: String,
    field1Label: String,
    field2Label: String,
    workerRoleLabel: String,
    showDefaultLotQuickFill: Boolean,
    showTimeStampAction: Boolean,
    readOnly: Boolean,
    onTogglePotWorker: (String, Int, Boolean) -> Unit,
    onTogglePotChecker: (String, Int, Boolean) -> Unit,
    onUpdatePotField: (String, Int, String?, String?, String?, String?) -> Unit,
    onFillBlankPotsLot: (String, String) -> Unit
) {
    val gmpColors = LocalGmpColors.current
    val completedPots = GmpLogic.countCompletedPots(entry, totalPots)
    val allDone = completedPots == totalPots
    var expanded by rememberSaveable(step.id) { mutableStateOf(false) }
    var defaultLotDraft by rememberSaveable("lot_${step.id}") { mutableStateOf("") }
    val shiftTotal = GmpLogic.formatSingleShiftTotal(step.targetWt, totalPots)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("per_pot_card_${step.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (allDone) gmpColors.successContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, if (allDone) gmpColors.success else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .testTag("expand_pots_${step.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (step.isCCP) CcpBadge(GmpStrings.t(lang, "keyCheck"))
                        Text(
                            text = GmpStrings.localizedTitle(lang, step.title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = buildString {
                            append("${GmpStrings.t(lang, "targetLabel")} ${step.targetWt}")
                            if (shiftTotal.isNotBlank()) {
                                append("  ·  ${GmpStrings.t(lang, "shiftTotalsTotal")}: $shiftTotal")
                            }
                        },
                        style = MonoBadgeStyle,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (step.target.isNotBlank()) {
                        Text(
                            text = step.target,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (allDone) gmpColors.success else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "$completedPots/$totalPots ${GmpStrings.t(lang, "potsWord")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (allDone) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider()

                    if (showDefaultLotQuickFill && !readOnly) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = defaultLotDraft,
                                onValueChange = { defaultLotDraft = it },
                                label = { Text(GmpStrings.t(lang, "defaultLotLabel")) },
                                singleLine = true,
                                textStyle = MonoValueStyle,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onFillBlankPotsLot(step.id, defaultLotDraft) },
                                modifier = Modifier.testTag("fill_lot_btn_${step.id}")
                            ) {
                                Text(GmpStrings.t(lang, "applyLotAllBtn"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    for (potNum in 1..totalPots) {
                        val pe = GmpLogic.getPotEntry(entry, potNum)
                        val samePerson = GmpLogic.checkSamePersonInitials(pe.workerInit, pe.checkerInit)
                        val outOfSpec = GmpLogic.checkOutOfSpec(step.targetWt, pe.actualOrTemp)
                        val potDone = pe.workerDone && pe.checkerDone

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (potDone) gmpColors.successContainer.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    samePerson || outOfSpec -> MaterialTheme.colorScheme.error
                                    potDone -> gmpColors.success
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${GmpStrings.t(lang, "potWord")} #$potNum",
                                        style = MonoBadgeStyle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (potDone) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = gmpColors.success,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                if (outOfSpec) GuardrailAlertBanner(GmpStrings.t(lang, "outOfSpecWarn"))
                                if (samePerson) GuardrailAlertBanner(GmpStrings.t(lang, "samePersonWarn"))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = pe.lotOrTime,
                                        onValueChange = { if (!readOnly) onUpdatePotField(step.id, potNum, it, null, null, null) },
                                        label = { Text(field1Label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        enabled = !readOnly,
                                        singleLine = true,
                                        textStyle = MonoValueStyle,
                                        trailingIcon = if (showTimeStampAction && !readOnly) {
                                            {
                                                IconButton(onClick = {
                                                    onUpdatePotField(step.id, potNum, DefaultGmpData.nowShortTime(), null, null, null)
                                                }) {
                                                    Icon(
                                                        imageVector = Icons.Default.AccessTime,
                                                        contentDescription = stringResource(R.string.cd_stamp_time),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        } else null,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = pe.actualOrTemp,
                                        onValueChange = { if (!readOnly) onUpdatePotField(step.id, potNum, null, it, null, null) },
                                        label = { Text(field2Label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        enabled = !readOnly,
                                        singleLine = true,
                                        isError = outOfSpec,
                                        textStyle = MonoValueStyle,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                DualSignOffRow(
                                    lang = lang,
                                    workerRoleLabel = workerRoleLabel,
                                    workerDone = pe.workerDone,
                                    workerInit = pe.workerInit,
                                    workerAt = pe.workerAt,
                                    checkerDone = pe.checkerDone,
                                    checkerInit = pe.checkerInit,
                                    checkerAt = pe.checkerAt,
                                    samePersonError = samePerson,
                                    readOnly = readOnly,
                                    testTagPrefix = "pot_${step.id}_$potNum",
                                    onToggleWorker = { onTogglePotWorker(step.id, potNum, it) },
                                    onToggleChecker = { onTogglePotChecker(step.id, potNum, it) },
                                    onWorkerInitChange = { onUpdatePotField(step.id, potNum, null, null, it, null) },
                                    onCheckerInitChange = { onUpdatePotField(step.id, potNum, null, null, null, it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeviationLogCard(
    lang: String,
    cfg: LineConfig,
    readOnly: Boolean,
    onToggleDeviation: (Boolean) -> Unit,
    onUpdateWhat: (String) -> Unit,
    onUpdateAction: (String) -> Unit,
    onUpdateQaStatus: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (cfg.hasDeviation) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
        else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            if (cfg.hasDeviation) 1.5.dp else 1.dp,
            if (cfg.hasDeviation) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.ReportProblem,
                        contentDescription = null,
                        tint = if (cfg.hasDeviation) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column {
                        Text(
                            text = GmpStrings.t(lang, "deviationTitle"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = GmpStrings.t(lang, "deviationToggle"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = cfg.hasDeviation,
                    onCheckedChange = { if (!readOnly) onToggleDeviation(it) },
                    enabled = !readOnly,
                    modifier = Modifier.testTag("deviation_switch")
                )
            }

            AnimatedVisibility(visible = cfg.hasDeviation) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cfg.devWhat,
                        onValueChange = { if (!readOnly) onUpdateWhat(it) },
                        label = { Text(GmpStrings.t(lang, "deviationWhatPh")) },
                        enabled = !readOnly,
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cfg.devAction,
                        onValueChange = { if (!readOnly) onUpdateAction(it) },
                        label = { Text(GmpStrings.t(lang, "deviationActionPh")) },
                        enabled = !readOnly,
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = GmpStrings.t(lang, "qaDispLabel"),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(
                            "Pending" to GmpStrings.t(lang, "qaPending"),
                            "Released" to GmpStrings.t(lang, "qaRelease"),
                            "HOLD" to GmpStrings.t(lang, "qaHold")
                        )
                        options.forEach { (code, label) ->
                            FilterChip(
                                selected = cfg.devQaStatus == code,
                                onClick = { if (!readOnly) onUpdateQaStatus(code) },
                                enabled = !readOnly,
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SignatureBlockRow(
    leadLabel: String,
    leadValue: String,
    onLeadChange: (String) -> Unit,
    qaLabel: String,
    qaValue: String,
    onQaChange: (String) -> Unit,
    readOnly: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = leadValue,
            onValueChange = { if (!readOnly) onLeadChange(it) },
            label = { Text(leadLabel) },
            placeholder = { Text("e.g. J. Doe 12/06") },
            enabled = !readOnly,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = qaValue,
            onValueChange = { if (!readOnly) onQaChange(it) },
            label = { Text(qaLabel) },
            placeholder = { Text("e.g. S. Patel 12/06") },
            enabled = !readOnly,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PinEntryDialog(
    lang: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Lock, contentDescription = null) },
        title = { Text(GmpStrings.t(lang, "pinModalTitle")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = GmpStrings.t(lang, "pinModalDesc"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it.filter(Char::isDigit) },
                    placeholder = { Text("••••") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit(pin) }),
                    singleLine = true,
                    textStyle = MonoValueStyle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_input_field")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(pin) },
                modifier = Modifier.testTag("pin_submit_button")
            ) {
                Text(GmpStrings.t(lang, "unlockBtn"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(GmpStrings.t(lang, "cancelBtn"))
            }
        }
    )
}

@Composable
fun ConfirmActionDialog(
    lang: String,
    spec: ConfirmDialogSpec,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(spec.title) },
        text = { Text(spec.message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_dialog_proceed")
            ) {
                Text(GmpStrings.t(lang, "confirmBtn"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(GmpStrings.t(lang, "cancelBtn"))
            }
        }
    )
}
