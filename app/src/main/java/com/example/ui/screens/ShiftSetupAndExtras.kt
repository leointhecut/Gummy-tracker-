package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GmpLogic
import com.example.model.GmpAppState
import com.example.model.GmpStrings
import com.example.model.GummyRecipe
import com.example.model.LedgerRow
import com.example.model.LineConfig
import com.example.model.PrintMode
import com.example.model.WorkflowTab
import com.example.ui.components.CcpBadge
import com.example.ui.theme.LocalGmpColors
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.MonoValueStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftSetupPage(
    state: GmpAppState,
    readOnly: Boolean,
    onUpdateDate: (String) -> Unit,
    onUpdateLine: (Int, (LineConfig) -> LineConfig) -> Unit,
    onSelectLine: (Int) -> Unit,
    onPrint: (PrintMode) -> Unit,
    onExportHtml: (PrintMode) -> Unit,
    onSyncLedger: () -> Unit,
    onGoToRecipes: () -> Unit
) {
    val lang = state.lang
    val warehouseTotals = remember(state.lineSchedule, state.recipes, state.lang) {
        GmpLogic.calculateWarehouseShiftTotals(state)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = GmpStrings.t(lang, "setupTitle"),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = GmpStrings.t(lang, "setupSubtitle"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = state.batchMeta.date,
                    onValueChange = { if (!readOnly) onUpdateDate(it) },
                    label = { Text(GmpStrings.t(lang, "prodDateLabel")) },
                    placeholder = { Text("YYYY-MM-DD") },
                    enabled = !readOnly,
                    singleLine = true,
                    textStyle = MonoValueStyle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("batch_date_input")
                )
            }
        }

        state.lineSchedule.forEach { lineCfg ->
            LineScheduleCard(
                lang = lang,
                cfg = lineCfg,
                recipes = state.recipes,
                isViewing = state.selectedLine == lineCfg.line,
                readOnly = readOnly,
                onUpdate = { transform -> onUpdateLine(lineCfg.line, transform) },
                onViewLine = { onSelectLine(lineCfg.line) }
            )
        }

        // Warehouse Staging & Auto-Calculated Shift Totals
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warehouse,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = GmpStrings.t(lang, "shiftTotalsTitle"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                if (warehouseTotals.isEmpty()) {
                    Text(
                        text = "Toggle at least one Line ON to calculate warehouse staging weights.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    warehouseTotals.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.ingredientName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.breakdown,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = item.totalFormatted,
                                    style = MonoBadgeStyle,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Setup Action Buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onPrint(PrintMode.BOTH) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setup_print_both_btn")
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(GmpStrings.t(lang, "printBothBtn"))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onExportHtml(PrintMode.BOTH) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("setup_export_html_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(GmpStrings.t(lang, "downloadFileBtn"), style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = onSyncLedger,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("setup_sync_ledger_btn")
                ) {
                    Icon(Icons.Default.PlaylistAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(GmpStrings.t(lang, "syncLedgerBtn"), style = MaterialTheme.typography.labelMedium)
                }
            }
            OutlinedButton(
                onClick = onGoToRecipes,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setup_edit_weights_btn")
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(GmpStrings.t(lang, "editWeightsBtn"))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LineScheduleCard(
    lang: String,
    cfg: LineConfig,
    recipes: List<GummyRecipe>,
    isViewing: Boolean,
    readOnly: Boolean,
    onUpdate: ((LineConfig) -> LineConfig) -> Unit,
    onViewLine: () -> Unit
) {
    val gmpColors = LocalGmpColors.current
    var recipeMenuExpanded by remember { mutableStateOf(false) }
    val selectedRecipe = recipes.find { it.id == cfg.recipeId } ?: recipes.firstOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("line_setup_card_${cfg.line}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (cfg.active) MaterialTheme.colorScheme.surfaceContainerLowest
            else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f)
        ),
        border = BorderStroke(
            if (isViewing) 2.dp else 1.dp,
            if (isViewing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (cfg.active) gmpColors.success else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${GmpStrings.t(lang, "lineWord")} ${cfg.line}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (cfg.active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (isViewing) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = GmpStrings.t(lang, "viewingWord"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onViewLine,
                            modifier = Modifier.testTag("select_view_line_${cfg.line}")
                        ) {
                            Text(GmpStrings.t(lang, "viewingWord"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (cfg.active) GmpStrings.t(lang, "onWord") else GmpStrings.t(lang, "offWord"),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (cfg.active) gmpColors.success else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = cfg.active,
                        onCheckedChange = { checked -> if (!readOnly) onUpdate { it.copy(active = checked) } },
                        enabled = !readOnly,
                        modifier = Modifier.testTag("line_active_switch_${cfg.line}")
                    )
                }
            }

            ExposedDropdownMenuBox(
                expanded = recipeMenuExpanded && !readOnly,
                onExpandedChange = { if (!readOnly) recipeMenuExpanded = !recipeMenuExpanded }
            ) {
                OutlinedTextField(
                    value = selectedRecipe?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    enabled = !readOnly,
                    label = { Text(GmpStrings.t(lang, "recipeLabel")) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = recipeMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = recipeMenuExpanded,
                    onDismissRequest = { recipeMenuExpanded = false }
                ) {
                    recipes.forEach { rec ->
                        DropdownMenuItem(
                            text = { Text(rec.name) },
                            onClick = {
                                onUpdate { it.copy(recipeId = rec.id) }
                                recipeMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = cfg.lotNumber,
                    onValueChange = { v -> if (!readOnly) onUpdate { it.copy(lotNumber = v) } },
                    label = { Text(GmpStrings.t(lang, "lotPlaceholder")) },
                    enabled = !readOnly,
                    singleLine = true,
                    textStyle = MonoValueStyle,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (!readOnly && cfg.pots > 1) onUpdate { it.copy(pots = it.pots - 1) } },
                            enabled = !readOnly && cfg.pots > 1
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease pots")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${cfg.pots}", style = MonoBadgeStyle)
                            Text(GmpStrings.t(lang, "potsWord"), style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(
                            onClick = { if (!readOnly && cfg.pots < 20) onUpdate { it.copy(pots = it.pots + 1) } },
                            enabled = !readOnly && cfg.pots < 20
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase pots")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LedgerPage(
    state: GmpAppState,
    readOnly: Boolean,
    onAddRow: () -> Unit,
    onUpdateRow: (String, (LedgerRow) -> LedgerRow) -> Unit,
    onDeleteRow: (String) -> Unit,
    onPrint: () -> Unit,
    onExportHtml: () -> Unit
) {
    val lang = state.lang
    val gmpColors = LocalGmpColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(gmpColors.headerDarkStart, Color(0xFF334155))))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = GmpStrings.t(lang, "ledgerKicker").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Text(
                    text = GmpStrings.t(lang, "ledgerTitle"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAddRow,
                        enabled = !readOnly,
                        colors = ButtonDefaults.buttonColors(containerColor = gmpColors.success),
                        modifier = Modifier.testTag("ledger_add_row_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(GmpStrings.t(lang, "addLedgerRowBtn"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onPrint,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(GmpStrings.t(lang, "printThisPacket"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onExportHtml,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(GmpStrings.t(lang, "downloadThis"), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
        ) {
            Text(
                text = GmpStrings.t(lang, "penRulesBanner"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(12.dp)
            )
        }

        state.ledgerRows.forEachIndexed { idx, row ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Batch Log #${idx + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        if (!readOnly) {
                            IconButton(onClick = { onDeleteRow(row.id) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.cd_delete_item),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = row.date,
                            onValueChange = { v -> onUpdateRow(row.id) { it.copy(date = v) } },
                            label = { Text(GmpStrings.t(lang, "prodDateLabel")) },
                            enabled = !readOnly,
                            singleLine = true,
                            textStyle = MonoValueStyle,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = row.lot,
                            onValueChange = { v -> onUpdateRow(row.id) { it.copy(lot = v) } },
                            label = { Text("Lot #") },
                            enabled = !readOnly,
                            singleLine = true,
                            textStyle = MonoValueStyle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = row.formula,
                            onValueChange = { v -> onUpdateRow(row.id) { it.copy(formula = v) } },
                            label = { Text(GmpStrings.t(lang, "recipeLabel")) },
                            enabled = !readOnly,
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = row.linesPots,
                            onValueChange = { v -> onUpdateRow(row.id) { it.copy(linesPots = v) } },
                            label = { Text("Line / Pots") },
                            enabled = !readOnly,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LedgerCheckPill("P1", row.p1, !readOnly) { v -> onUpdateRow(row.id) { it.copy(p1 = v) } }
                        LedgerCheckPill("P2", row.p2, !readOnly) { v -> onUpdateRow(row.id) { it.copy(p2 = v) } }
                        LedgerCheckPill("Stickers", row.stickers, !readOnly) { v -> onUpdateRow(row.id) { it.copy(stickers = v) } }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = row.dryRm,
                            onValueChange = { v -> onUpdateRow(row.id) { it.copy(dryRm = v) } },
                            label = { Text(GmpStrings.t(lang, "fDryRmRacks")) },
                            enabled = !readOnly,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = row.yield,
                            onValueChange = { v -> onUpdateRow(row.id) { it.copy(yield = v) } },
                            label = { Text("Yield") },
                            enabled = !readOnly,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = row.qa,
                            onValueChange = { v -> onUpdateRow(row.id) { it.copy(qa = v) } },
                            label = { Text("QA") },
                            enabled = !readOnly,
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                }
            }
        }

        // Floor Abbreviation Key
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(GmpStrings.t(lang, "abbrevKeyTitle"), style = MaterialTheme.typography.titleSmall)
                GmpStrings.floorAbbreviations(lang).forEach { ab ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = ab.code,
                                style = MonoBadgeStyle,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = ab.meaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerCheckPill(label: String, checked: Boolean, enabled: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun StickersPage(
    state: GmpAppState,
    cfg: LineConfig,
    recipe: GummyRecipe,
    dateStr: String,
    onPrint: () -> Unit,
    onExportHtml: () -> Unit
) {
    val lang = state.lang
    val gmpColors = LocalGmpColors.current
    val allGroups = remember(recipe) {
        GmpLogic.groupStepsByContainer(recipe.bulkSteps) + GmpLogic.groupStepsByContainer(recipe.activesSteps)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(gmpColors.headerDarkStart, gmpColors.headerAmberEnd)))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = GmpStrings.t(lang, "stickersSub").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = GmpStrings.t(lang, "stickersTitle"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPrint,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.testTag("stickers_print_btn")
                    ) {
                        Text(GmpStrings.t(lang, "printThisPacket"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onExportHtml,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(GmpStrings.t(lang, "downloadThis"), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
        ) {
            Text(
                text = GmpStrings.t(lang, "stickersRuleNote"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(12.dp)
            )
        }

        allGroups.forEach { grp ->
            val labelTitle = grp.groupName.ifBlank { GmpStrings.localizedTitle(lang, grp.items.first().title) }
            val netWt = GmpLogic.calculateCombinedWeights(grp.items, 1).ifBlank { grp.items.first().targetWt }
            val hasCcp = grp.items.any { it.isCCP }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(2.dp, if (hasCcp) MaterialTheme.colorScheme.error.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Label, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            Text(labelTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        if (hasCcp) CcpBadge(GmpStrings.t(lang, "keyCheck"))
                    }
                    Text(
                        text = "${recipe.name} · ${GmpStrings.t(lang, "lineWord")} ${cfg.line}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lot #: ${cfg.lotNumber.ifBlank { "________" }}", style = MonoBadgeStyle)
                        Text("${GmpStrings.t(lang, "prodDateLabel")}: $dateStr", style = MonoBadgeStyle)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${GmpStrings.t(lang, "combinedNetWt")} $netWt", style = MonoBadgeStyle, color = MaterialTheme.colorScheme.primary)
                        Text("${GmpStrings.t(lang, "potWord")} #: ___ / ${cfg.pots}", style = MonoBadgeStyle)
                    }
                    HorizontalDivider()
                    grp.items.forEach { step ->
                        Text(
                            text = "• ${GmpStrings.localizedTitle(lang, step.title)} — ${step.targetWt}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = "Weigher: ______   Checker: ______   Raw Lot: ___________",
                            style = MonoBadgeStyle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WallGuidePage(
    lang: String,
    onPrint: () -> Unit,
    onExportHtml: () -> Unit
) {
    val gmpColors = LocalGmpColors.current
    val jobs = remember(lang) { GmpStrings.wallGuideJobs(lang) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.horizontalGradient(listOf(gmpColors.headerIndigoEnd, gmpColors.headerDarkStart)))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = GmpStrings.t(lang, "wallGuideKicker").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = GmpStrings.t(lang, "wallGuideTitle"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPrint,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.testTag("guide_print_btn")
                    ) {
                        Text(GmpStrings.t(lang, "printThisPacket"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onExportHtml,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(GmpStrings.t(lang, "downloadThis"), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        jobs.forEachIndexed { idx, job ->
            val accent = when (idx) {
                0 -> MaterialTheme.colorScheme.primary
                1 -> MaterialTheme.colorScheme.secondary
                2 -> gmpColors.blueAccent
                else -> gmpColors.success
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = accent) {
                            Text(
                                text = job.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = job.packetRef,
                            style = MonoBadgeStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = job.title, style = MaterialTheme.typography.titleMedium)
                    job.bullets.forEach { bullet ->
                        Text("• $bullet", style = MaterialTheme.typography.bodyMedium)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = job.ruleCallout,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
