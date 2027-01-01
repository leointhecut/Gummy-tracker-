package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChecklistStep
import com.example.model.GmpStrings
import com.example.model.StepSectionKind
import com.example.ui.components.CcpBadge
import com.example.ui.theme.MonoValueStyle
import com.example.viewmodel.GmpUiState
import com.example.viewmodel.GmpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeEditorScreen(
    uiState: GmpUiState,
    viewModel: GmpViewModel,
    onExportBackupJson: () -> Unit,
    onRestoreBackupJson: () -> Unit
) {
    val state = uiState.appState
    val lang = state.lang

    if (!uiState.isManagerUnlocked) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(16.dp)
                            .size(32.dp)
                    )
                }
                Text(
                    text = GmpStrings.t(lang, "editorLockedTitle"),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = GmpStrings.t(lang, "editorLockedSub"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { viewModel.openPinDialog(null) },
                    modifier = Modifier.testTag("unlock_editor_btn")
                ) {
                    Text(GmpStrings.t(lang, "unlockEditorBtn"))
                }
            }
        }
        return
    }

    val activeRecipe = state.recipes.find { it.id == state.editorRecipeId } ?: state.recipes.first()
    var recipeDropdownExpanded by remember { mutableStateOf(false) }

    val existingContainerGroups = remember(state.recipes) {
        state.recipes
            .flatMap { it.bulkSteps + it.activesSteps }
            .map { it.containerGroup.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                        Text(GmpStrings.t(lang, "editorTitle"), style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = GmpStrings.t(lang, "editorSub"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = viewModel::lockManagerMode,
                        modifier = Modifier.testTag("lock_editor_btn")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(GmpStrings.t(lang, "lockNowBtn"), style = MaterialTheme.typography.labelMedium)
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = recipeDropdownExpanded,
                    onExpandedChange = { recipeDropdownExpanded = !recipeDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = activeRecipe.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(GmpStrings.t(lang, "recipeLabel")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = recipeDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = recipeDropdownExpanded,
                        onDismissRequest = { recipeDropdownExpanded = false }
                    ) {
                        state.recipes.forEach { rec ->
                            DropdownMenuItem(
                                text = { Text(rec.name) },
                                onClick = {
                                    viewModel.selectEditorRecipe(rec.id)
                                    recipeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::createNewRecipe,
                        modifier = Modifier.testTag("new_recipe_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(GmpStrings.t(lang, "newRecipeBtn"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = viewModel::duplicateEditorRecipe) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(GmpStrings.t(lang, "dupRecipeBtn"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = viewModel::requestDeleteEditorRecipe,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(GmpStrings.t(lang, "delRecipeBtn"), style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onExportBackupJson,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.testTag("export_backup_json_btn")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(GmpStrings.t(lang, "exportFullBackupBtn"), style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onRestoreBackupJson,
                        modifier = Modifier.testTag("restore_backup_json_btn")
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(GmpStrings.t(lang, "importJsonBtn"), style = MaterialTheme.typography.labelMedium)
                    }
                }

                OutlinedTextField(
                    value = activeRecipe.name,
                    onValueChange = { viewModel.updateEditorRecipeMeta(name = it) },
                    label = { Text("Formula Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = activeRecipe.packet1Title,
                    onValueChange = { viewModel.updateEditorRecipeMeta(p1Title = it) },
                    label = { Text("Packet 1 Header Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = activeRecipe.packet2Title,
                    onValueChange = { viewModel.updateEditorRecipeMeta(p2Title = it) },
                    label = { Text("Packet 2 Header Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Editable Checklist Sections
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec1BTitle"),
            steps = activeRecipe.bulkSteps,
            section = StepSectionKind.BULK,
            showContainerGroup = true,
            containerSuggestions = existingContainerGroups,
            ingredientSuggestions = state.ingredientLibrary,
            lang = lang,
            initiallyExpanded = true,
            viewModel = viewModel
        )
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec1CTitle"),
            steps = activeRecipe.activesSteps,
            section = StepSectionKind.ACTIVES,
            showContainerGroup = true,
            containerSuggestions = existingContainerGroups,
            ingredientSuggestions = state.ingredientLibrary,
            lang = lang,
            initiallyExpanded = false,
            viewModel = viewModel
        )
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec2ATitle"),
            steps = activeRecipe.kettleSteps,
            section = StepSectionKind.KETTLE,
            showContainerGroup = false,
            containerSuggestions = emptyList(),
            ingredientSuggestions = emptyList(),
            lang = lang,
            initiallyExpanded = false,
            viewModel = viewModel
        )
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec2BTitle"),
            steps = activeRecipe.operatorSteps,
            section = StepSectionKind.OPERATOR,
            showContainerGroup = false,
            containerSuggestions = emptyList(),
            ingredientSuggestions = emptyList(),
            lang = lang,
            initiallyExpanded = false,
            viewModel = viewModel
        )
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec2CTitle"),
            steps = activeRecipe.catcherSteps,
            section = StepSectionKind.CATCHER,
            showContainerGroup = false,
            containerSuggestions = emptyList(),
            ingredientSuggestions = emptyList(),
            lang = lang,
            initiallyExpanded = false,
            viewModel = viewModel
        )
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec1ATitle"),
            steps = state.preStartSteps,
            section = StepSectionKind.PRE_START,
            showContainerGroup = false,
            containerSuggestions = emptyList(),
            ingredientSuggestions = emptyList(),
            lang = lang,
            initiallyExpanded = false,
            viewModel = viewModel
        )
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec1DTitle"),
            steps = state.mixingCleaningSteps,
            section = StepSectionKind.MIX_CLEAN,
            showContainerGroup = false,
            containerSuggestions = emptyList(),
            ingredientSuggestions = emptyList(),
            lang = lang,
            initiallyExpanded = false,
            viewModel = viewModel
        )
        EditableStepSectionCard(
            title = GmpStrings.t(lang, "sec2DTitle"),
            steps = state.lineCleaningSteps,
            section = StepSectionKind.LINE_CLEAN,
            showContainerGroup = false,
            containerSuggestions = emptyList(),
            ingredientSuggestions = emptyList(),
            lang = lang,
            initiallyExpanded = false,
            viewModel = viewModel
        )
    }
}

@Composable
private fun EditableStepSectionCard(
    title: String,
    steps: List<ChecklistStep>,
    section: StepSectionKind,
    showContainerGroup: Boolean,
    containerSuggestions: List<String>,
    ingredientSuggestions: List<String>,
    lang: String,
    initiallyExpanded: Boolean,
    viewModel: GmpViewModel
) {
    var expanded by rememberSaveable(section.name) { mutableStateOf(initiallyExpanded) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${steps.size} items",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (showContainerGroup) {
                        Text(
                            text = GmpStrings.t(lang, "containerGroupTip"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    steps.forEachIndexed { idx, step ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("#${idx + 1}", style = MaterialTheme.typography.labelLarge)
                                        if (step.isCCP) CcpBadge(GmpStrings.t(lang, "keyCheck"))
                                    }
                                    Row {
                                        IconButton(
                                            onClick = { viewModel.moveSectionStep(section, idx, -1) },
                                            enabled = idx > 0
                                        ) {
                                            Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(R.string.cd_move_up))
                                        }
                                        IconButton(
                                            onClick = { viewModel.moveSectionStep(section, idx, 1) },
                                            enabled = idx < steps.lastIndex
                                        ) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = stringResource(R.string.cd_move_down))
                                        }
                                        IconButton(onClick = { viewModel.deleteSectionStep(section, step.id) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = stringResource(R.string.cd_delete_item),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = step.title,
                                    onValueChange = { v -> viewModel.updateSectionStep(section, step.id) { it.copy(title = v) } },
                                    label = { Text("Ingredient / Step Title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = step.targetWt,
                                        onValueChange = { v -> viewModel.updateSectionStep(section, step.id) { it.copy(targetWt = v) } },
                                        label = { Text("Target Wt / Spec") },
                                        singleLine = true,
                                        textStyle = MonoValueStyle,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("CCP", style = MaterialTheme.typography.labelSmall)
                                        Switch(
                                            checked = step.isCCP,
                                            onCheckedChange = { c ->
                                                viewModel.updateSectionStep(section, step.id) { it.copy(isCCP = c) }
                                            }
                                        )
                                    }
                                }

                                if (showContainerGroup) {
                                    OutlinedTextField(
                                        value = step.containerGroup,
                                        onValueChange = { v ->
                                            viewModel.updateSectionStep(section, step.id) { it.copy(containerGroup = v) }
                                        },
                                        label = { Text(GmpStrings.t(lang, "containerGroupLabel")) },
                                        placeholder = { Text(GmpStrings.t(lang, "containerGroupPh")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (containerSuggestions.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            containerSuggestions.forEach { groupName ->
                                                AssistChip(
                                                    onClick = {
                                                        viewModel.updateSectionStep(section, step.id) {
                                                            it.copy(containerGroup = groupName)
                                                        }
                                                    },
                                                    label = { Text(groupName, style = MaterialTheme.typography.labelSmall) }
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = step.target,
                                    onValueChange = { v -> viewModel.updateSectionStep(section, step.id) { it.copy(target = v) } },
                                    label = { Text("Operator Instructions") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.addSectionStep(section) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_step_btn_${section.name}")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Item")
                    }
                }
            }
        }
    }
}
