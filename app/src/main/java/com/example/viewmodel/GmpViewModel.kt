package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GmpDatabase
import com.example.data.GmpRepository
import com.example.domain.GmpLogic
import com.example.model.ArchivedBatchRecord
import com.example.model.BatchMeta
import com.example.model.ChecklistStep
import com.example.model.DefaultGmpData
import com.example.model.GmpAppState
import com.example.model.GmpStrings
import com.example.model.GummyRecipe
import com.example.model.LedgerRow
import com.example.model.LineConfig
import com.example.model.PotCheckEntry
import com.example.model.SheetPage
import com.example.model.StepCheckEntry
import com.example.model.StepSectionKind
import com.example.model.TrackerFilter
import com.example.model.WorkflowTab
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ConfirmDialogSpec(
    val title: String,
    val message: String,
    val onConfirm: () -> Unit
)

data class GmpUiState(
    val appState: GmpAppState = DefaultGmpData.createDefaultState(),
    val currentTab: WorkflowTab = WorkflowTab.SHEETS,
    val currentSheetPage: SheetPage = SheetPage.SETUP,
    val currentTrackerFilter: TrackerFilter = TrackerFilter.ALL,
    val activeWalkthroughStage: Int = 0,
    val isManagerUnlocked: Boolean = false,
    val activeSnapshot: ArchivedBatchRecord? = null,
    val lastSavedTime: String = "",
    val showPinDialog: Boolean = false,
    val confirmDialog: ConfirmDialogSpec? = null,
    val isLoaded: Boolean = false
)

class GmpViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GmpRepository(GmpDatabase.getInstance(application).gmpStateDao())

    private val _uiState = MutableStateFlow(GmpUiState())
    val uiState: StateFlow<GmpUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var pendingPinAction: (() -> Unit)? = null
    private var saveJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = repository.loadInitialState()
            _uiState.update {
                it.copy(
                    appState = loaded,
                    lastSavedTime = DefaultGmpData.nowShortTime(),
                    isLoaded = true
                )
            }
        }
    }

    private fun t(key: String): String = GmpStrings.t(_uiState.value.appState.lang, key)

    private fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    private fun guardReadOnly(): Boolean {
        if (_uiState.value.activeSnapshot != null) {
            emitMessage(t("readOnlyToast"))
            return true
        }
        return false
    }

    private fun mutateState(transform: (GmpAppState) -> GmpAppState) {
        if (guardReadOnly()) return
        val updated = transform(_uiState.value.appState)
        _uiState.update {
            it.copy(
                appState = updated,
                lastSavedTime = DefaultGmpData.nowShortTime()
            )
        }
        schedulePersist(updated)
    }

    private fun mutatePreferences(transform: (GmpAppState) -> GmpAppState) {
        val updated = transform(_uiState.value.appState)
        _uiState.update {
            it.copy(
                appState = updated,
                lastSavedTime = DefaultGmpData.nowShortTime()
            )
        }
        schedulePersist(updated)
    }

    private fun schedulePersist(state: GmpAppState) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(180)
            repository.saveState(state)
        }
    }

    // Navigation & View Controls
    fun selectTab(tab: WorkflowTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectSheetPage(page: SheetPage) {
        _uiState.update { it.copy(currentSheetPage = page) }
    }

    fun stepSheetPage(delta: Int) {
        val pages = SheetPage.entries
        val idx = pages.indexOf(_uiState.value.currentSheetPage)
        val next = (idx + delta).coerceIn(0, pages.lastIndex)
        selectSheetPage(pages[next])
    }

    fun setTrackerFilter(filter: TrackerFilter) {
        _uiState.update { it.copy(currentTrackerFilter = filter) }
    }

    fun selectWalkthroughStage(index: Int) {
        _uiState.update { it.copy(activeWalkthroughStage = index.coerceIn(0, 3)) }
    }

    fun setLanguage(lang: String) {
        val safe = if (lang in listOf("en", "es", "zh")) lang else "en"
        mutatePreferences { it.copy(lang = safe) }
    }

    fun toggleTheme() {
        mutatePreferences {
            it.copy(theme = if (it.theme == "dark") "light" else "dark")
        }
    }

    fun selectLine(lineNum: Int) {
        mutatePreferences { it.copy(selectedLine = lineNum.coerceIn(1, 4)) }
    }

    // Manager PIN & Confirm Modals
    fun handleManagerLockClick() {
        if (_uiState.value.isManagerUnlocked) {
            lockManagerMode()
        } else {
            openPinDialog(null)
        }
    }

    fun openPinDialog(onUnlocked: (() -> Unit)? = null) {
        pendingPinAction = onUnlocked
        _uiState.update { it.copy(showPinDialog = true) }
    }

    fun dismissPinDialog() {
        pendingPinAction = null
        _uiState.update { it.copy(showPinDialog = false) }
    }

    fun submitPin(pin: String): Boolean {
        if (pin.trim() != DefaultGmpData.MANAGER_PIN) {
            emitMessage("Incorrect Manager PIN (default: 4321).")
            return false
        }
        val action = pendingPinAction
        pendingPinAction = null
        _uiState.update { it.copy(isManagerUnlocked = true, showPinDialog = false) }
        emitMessage("Manager Mode Unlocked")
        action?.invoke()
        return true
    }

    fun lockManagerMode() {
        _uiState.update { it.copy(isManagerUnlocked = false) }
        emitMessage("Manager Mode Locked")
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(confirmDialog = null) }
    }

    fun proceedConfirmDialog() {
        val action = _uiState.value.confirmDialog?.onConfirm
        _uiState.update { it.copy(confirmDialog = null) }
        action?.invoke()
    }

    // Snapshot Viewing
    fun openArchivedSnapshot(record: ArchivedBatchRecord) {
        _uiState.update {
            it.copy(
                activeSnapshot = record,
                currentTab = WorkflowTab.SHEETS,
                currentSheetPage = SheetPage.TEAM1
            )
        }
    }

    fun exitSnapshotView() {
        _uiState.update { it.copy(activeSnapshot = null) }
    }

    // Shift Setup & Line Updates
    fun updateBatchDate(date: String) {
        mutateState { it.copy(batchMeta = BatchMeta(date = date)) }
    }

    fun updateLineConfig(lineNum: Int, transform: (LineConfig) -> LineConfig) {
        mutateState { state ->
            state.copy(
                lineSchedule = state.lineSchedule.map { cfg ->
                    if (cfg.line == lineNum) transform(cfg) else cfg
                }
            )
        }
    }

    fun updateSelectedLineConfig(transform: (LineConfig) -> LineConfig) {
        updateLineConfig(_uiState.value.appState.selectedLine, transform)
    }

    // Check Entries (Single & Per-Pot)
    private fun updateStepEntry(stepId: String, transform: (StepCheckEntry) -> StepCheckEntry) {
        val lineKey = _uiState.value.appState.selectedLine.toString()
        mutateState { state ->
            val lineChecks = state.activeChecksByLine[lineKey].orEmpty().toMutableMap()
            val current = lineChecks[stepId] ?: StepCheckEntry()
            lineChecks[stepId] = transform(current)
            val allChecks = state.activeChecksByLine.toMutableMap()
            allChecks[lineKey] = lineChecks
            state.copy(activeChecksByLine = allChecks)
        }
    }

    fun toggleSingleWorkerCheck(stepId: String, checked: Boolean) {
        val defaultInit = GmpLogic.getEffectiveLineConfig(_uiState.value.appState, null).operator
        updateStepEntry(stepId) { entry ->
            entry.copy(
                workerDone = checked,
                workerInit = if (checked && entry.workerInit.isBlank()) defaultInit else entry.workerInit,
                workerAt = if (checked) DefaultGmpData.nowIsoTimestamp() else ""
            )
        }
    }

    fun toggleSingleCheckerCheck(stepId: String, checked: Boolean) {
        val defaultInit = GmpLogic.getEffectiveLineConfig(_uiState.value.appState, null).checker
        updateStepEntry(stepId) { entry ->
            entry.copy(
                checkerDone = checked,
                checkerInit = if (checked && entry.checkerInit.isBlank()) defaultInit else entry.checkerInit,
                checkerAt = if (checked) DefaultGmpData.nowIsoTimestamp() else ""
            )
        }
    }

    fun updateSingleStepField(
        stepId: String,
        lotOrTime: String? = null,
        actualOrTemp: String? = null,
        workerInit: String? = null,
        checkerInit: String? = null
    ) {
        updateStepEntry(stepId) { entry ->
            entry.copy(
                lotOrTime = lotOrTime ?: entry.lotOrTime,
                actualOrTemp = actualOrTemp ?: entry.actualOrTemp,
                workerInit = workerInit ?: entry.workerInit,
                checkerInit = checkerInit ?: entry.checkerInit
            )
        }
    }

    private fun updatePotEntry(stepId: String, potNum: Int, transform: (PotCheckEntry) -> PotCheckEntry) {
        updateStepEntry(stepId) { entry ->
            val potsMap = entry.pots.toMutableMap()
            val curPot = potsMap[potNum.toString()] ?: PotCheckEntry()
            potsMap[potNum.toString()] = transform(curPot)
            entry.copy(pots = potsMap)
        }
    }

    fun togglePotWorkerCheck(stepId: String, potNum: Int, checked: Boolean) {
        val defaultInit = GmpLogic.getEffectiveLineConfig(_uiState.value.appState, null).operator
        updatePotEntry(stepId, potNum) { pot ->
            pot.copy(
                workerDone = checked,
                workerInit = if (checked && pot.workerInit.isBlank()) defaultInit else pot.workerInit,
                workerAt = if (checked) DefaultGmpData.nowIsoTimestamp() else ""
            )
        }
    }

    fun togglePotCheckerCheck(stepId: String, potNum: Int, checked: Boolean) {
        val defaultInit = GmpLogic.getEffectiveLineConfig(_uiState.value.appState, null).checker
        updatePotEntry(stepId, potNum) { pot ->
            pot.copy(
                checkerDone = checked,
                checkerInit = if (checked && pot.checkerInit.isBlank()) defaultInit else pot.checkerInit,
                checkerAt = if (checked) DefaultGmpData.nowIsoTimestamp() else ""
            )
        }
    }

    fun updatePotField(
        stepId: String,
        potNum: Int,
        lotOrTime: String? = null,
        actualOrTemp: String? = null,
        workerInit: String? = null,
        checkerInit: String? = null
    ) {
        updatePotEntry(stepId, potNum) { pot ->
            pot.copy(
                lotOrTime = lotOrTime ?: pot.lotOrTime,
                actualOrTemp = actualOrTemp ?: pot.actualOrTemp,
                workerInit = workerInit ?: pot.workerInit,
                checkerInit = checkerInit ?: pot.checkerInit
            )
        }
    }

    fun fillBlankPotsWithRawLot(stepId: String, rawLot: String) {
        val trimmed = rawLot.trim()
        if (trimmed.isEmpty()) return
        val pots = GmpLogic.getEffectiveLineConfig(_uiState.value.appState, null).pots.coerceIn(1, 20)
        updateStepEntry(stepId) { entry ->
            val potsMap = entry.pots.toMutableMap()
            for (p in 1..pots) {
                val cur = potsMap[p.toString()] ?: PotCheckEntry()
                if (cur.lotOrTime.isBlank()) {
                    potsMap[p.toString()] = cur.copy(lotOrTime = trimmed)
                }
            }
            entry.copy(pots = potsMap)
        }
        emitMessage("Filled blank pots with Raw Lot # $trimmed")
    }

    // Ledger Operations
    fun syncActiveLinesToLedger() {
        if (guardReadOnly()) return
        val state = _uiState.value.appState
        val activeLines = state.lineSchedule.filter { it.active }
        if (activeLines.isEmpty()) {
            emitMessage("No active lines toggled ON.")
            return
        }
        mutateState { cur ->
            val cleaned = cur.ledgerRows.filterNot {
                it.date.isBlank() && it.lot.isBlank() && it.formula.isBlank() && it.linesPots.isBlank()
            }.toMutableList()
            for (lineCfg in activeLines) {
                val rec = cur.recipes.find { it.id == lineCfg.recipeId }
                cleaned.add(
                    LedgerRow(
                        id = "row-${UUID.randomUUID().toString().take(8)}",
                        date = cur.batchMeta.date,
                        lot = lineCfg.lotNumber,
                        formula = rec?.name ?: "",
                        linesPots = "L${lineCfg.line} · ${lineCfg.pots} Pots",
                        p1 = false,
                        p2 = false,
                        stickers = false,
                        dryRm = "",
                        yield = "",
                        notes = lineCfg.handoffNote.take(40),
                        qa = lineCfg.sigP1Qa.ifBlank { lineCfg.sigP2Qa }
                    )
                )
            }
            cur.copy(ledgerRows = cleaned)
        }
        emitMessage(t("toastSyncedLedger"))
        selectSheetPage(SheetPage.LEDGER)
    }

    fun addLedgerRow() {
        mutateState { cur ->
            cur.copy(ledgerRows = cur.ledgerRows + DefaultGmpData.createEmptyLedgerRow().copy(date = cur.batchMeta.date))
        }
        emitMessage(t("toastAddedRow"))
    }

    fun updateLedgerRow(rowId: String, transform: (LedgerRow) -> LedgerRow) {
        mutateState { cur ->
            cur.copy(ledgerRows = cur.ledgerRows.map { if (it.id == rowId) transform(it) else it })
        }
    }

    fun deleteLedgerRow(rowId: String) {
        mutateState { cur ->
            val filtered = cur.ledgerRows.filterNot { it.id == rowId }
            cur.copy(ledgerRows = filtered.ifEmpty { listOf(DefaultGmpData.createEmptyLedgerRow()) })
        }
    }

    // Walkthrough Demo
    fun loadSampleDemoBatch() {
        if (guardReadOnly()) return
        mutateState { DefaultGmpData.applySampleDemoBatch(it) }
        emitMessage("Loaded 2-Line Demo Batch (Line 1 Elderberry + Line 2 Melatonin)!")
        selectTab(WorkflowTab.TRACKER)
    }

    // Archive & Clear Line
    fun completeAndArchiveBatch() {
        if (guardReadOnly()) return
        val state = _uiState.value.appState
        val cfg = GmpLogic.getEffectiveLineConfig(state, null)
        if (cfg.lotNumber.isBlank()) {
            emitMessage("Please enter a Batch / Lot # before archiving.")
            return
        }
        val recipe = GmpLogic.getEffectiveRecipe(state, null)
        val checks = GmpLogic.getEffectiveChecks(state, null)
        val pct = GmpLogic.calculateCompletionPct(state)
        val record = ArchivedBatchRecord(
            id = "arch-${UUID.randomUUID().toString().take(8)}",
            archivedAt = DefaultGmpData.nowIsoTimestamp(),
            date = state.batchMeta.date,
            lineNumber = cfg.line,
            lotNumber = cfg.lotNumber.trim(),
            recipeId = recipe.id,
            recipeName = recipe.name,
            pots = cfg.pots,
            completionPct = pct,
            operator = cfg.operator,
            checker = cfg.checker,
            sigP1Lead = cfg.sigP1Lead,
            sigP1Qa = cfg.sigP1Qa,
            sigP2Lead = cfg.sigP2Lead,
            sigP2Qa = cfg.sigP2Qa,
            hasDeviation = cfg.hasDeviation,
            devWhat = cfg.devWhat,
            devAction = cfg.devAction,
            devQaStatus = cfg.devQaStatus,
            lineConfigSnapshot = cfg,
            recipeSnapshot = recipe,
            activeChecks = checks
        )
        mutateState { cur -> cur.copy(history = listOf(record) + cur.history) }
        emitMessage("Saved Line ${cfg.line} (${record.lotNumber}) to Audit History!")
        selectTab(WorkflowTab.HISTORY)
    }

    fun requestClearLineChecks() {
        if (guardReadOnly()) return
        val perform = {
            val line = _uiState.value.appState.selectedLine
            _uiState.update {
                it.copy(
                    confirmDialog = ConfirmDialogSpec(
                        title = "Clear Line $line Checks?",
                        message = "This will reset all checkmarks, timestamps, and per-pot readings on Line $line. Archived history is unaffected.",
                        onConfirm = {
                            mutateState { cur ->
                                val map = cur.activeChecksByLine.toMutableMap()
                                map[line.toString()] = emptyMap()
                                cur.copy(activeChecksByLine = map)
                            }
                            emitMessage("Cleared checks for Line $line.")
                        }
                    )
                )
            }
        }
        if (_uiState.value.isManagerUnlocked) perform() else openPinDialog(perform)
    }

    fun requestDeleteHistoryRecord(record: ArchivedBatchRecord) {
        val perform = {
            _uiState.update {
                it.copy(
                    confirmDialog = ConfirmDialogSpec(
                        title = "Delete Archived Batch?",
                        message = "Permanently remove ${record.lotNumber} (${record.recipeName}) from Audit History?",
                        onConfirm = {
                            if (_uiState.value.activeSnapshot?.id == record.id) {
                                _uiState.update { s -> s.copy(activeSnapshot = null) }
                            }
                            mutatePreferences { cur ->
                                cur.copy(history = cur.history.filterNot { it.id == record.id })
                            }
                            emitMessage("Deleted archived batch ${record.lotNumber}.")
                        }
                    )
                )
            }
        }
        if (_uiState.value.isManagerUnlocked) perform() else openPinDialog(perform)
    }

    // Recipe Editor (PIN Protected)
    fun selectEditorRecipe(recipeId: String) {
        mutatePreferences { it.copy(editorRecipeId = recipeId) }
    }

    fun createNewRecipe() {
        val id = "rec-${UUID.randomUUID().toString().take(8)}"
        val newRecipe = GummyRecipe(
            id = id,
            name = "New Custom Gummy Formula",
            packet1Title = "Packet 1 — Weigh & Mixing (Custom)",
            packet2Title = "Packet 2 — Production Line (Custom)",
            bulkSteps = listOf(
                ChecklistStep("b-${UUID.randomUUID().toString().take(6)}", "High-Methoxyl Pectin", "5.00 kg / pot", "", "Weigh solo per pot.", true)
            ),
            activesSteps = listOf(
                ChecklistStep("a-${UUID.randomUUID().toString().take(6)}", "Active Ingredient", "0.50 kg / pot", "", "Weigh on verified micro-scale.", true)
            ),
            kettleSteps = listOf(
                ChecklistStep("k-${UUID.randomUUID().toString().take(6)}", "Hydrate Base & Cook", "106–110°C", "", "Log exact time & final temp.", true)
            ),
            operatorSteps = listOf(
                ChecklistStep("op-${UUID.randomUUID().toString().take(6)}", "10-Gummy Piece Weight Check", "40.0 g ± 2.0 g", "", "Weigh 10 random gummies every 30 min.", true)
            ),
            catcherSteps = listOf(
                ChecklistStep("ca-${UUID.randomUUID().toString().take(6)}", "Drying Rack Lot Tag & Room Log", "20–24°C / 25–35% RH", "", "Tag every rack with Lot #.", true)
            )
        )
        mutateState { cur ->
            cur.copy(recipes = cur.recipes + newRecipe, editorRecipeId = id)
        }
        emitMessage("Created new recipe!")
    }

    fun duplicateEditorRecipe() {
        val curRec = _uiState.value.appState.recipes.find { it.id == _uiState.value.appState.editorRecipeId } ?: return
        val newId = "rec-${UUID.randomUUID().toString().take(8)}"
        fun cloneSteps(list: List<ChecklistStep>) = list.map {
            it.copy(id = "st-${UUID.randomUUID().toString().take(6)}")
        }
        val copy = curRec.copy(
            id = newId,
            name = "${curRec.name} (Copy)",
            packet1Title = "${curRec.packet1Title} (Copy)",
            packet2Title = "${curRec.packet2Title} (Copy)",
            bulkSteps = cloneSteps(curRec.bulkSteps),
            activesSteps = cloneSteps(curRec.activesSteps),
            kettleSteps = cloneSteps(curRec.kettleSteps),
            operatorSteps = cloneSteps(curRec.operatorSteps),
            catcherSteps = cloneSteps(curRec.catcherSteps)
        )
        mutateState { cur ->
            cur.copy(recipes = cur.recipes + copy, editorRecipeId = newId)
        }
        emitMessage("Duplicated recipe!")
    }

    fun requestDeleteEditorRecipe() {
        val state = _uiState.value.appState
        if (state.recipes.size <= 1) {
            emitMessage("At least one recipe must remain.")
            return
        }
        val target = state.recipes.find { it.id == state.editorRecipeId } ?: return
        _uiState.update {
            it.copy(
                confirmDialog = ConfirmDialogSpec(
                    title = "Delete Recipe?",
                    message = "Delete '${target.name}'? Any line using it will switch to the first remaining recipe.",
                    onConfirm = {
                        mutateState { cur ->
                            val remaining = cur.recipes.filterNot { it.id == target.id }
                            val fallbackId = remaining.first().id
                            cur.copy(
                                recipes = remaining,
                                editorRecipeId = fallbackId,
                                lineSchedule = cur.lineSchedule.map { line ->
                                    if (line.recipeId == target.id) line.copy(recipeId = fallbackId) else line
                                }
                            )
                        }
                        emitMessage("Deleted recipe '${target.name}'.")
                    }
                )
            )
        }
    }

    fun updateEditorRecipeMeta(name: String? = null, p1Title: String? = null, p2Title: String? = null) {
        val id = _uiState.value.appState.editorRecipeId
        mutateState { cur ->
            cur.copy(
                recipes = cur.recipes.map { r ->
                    if (r.id == id) r.copy(
                        name = name ?: r.name,
                        packet1Title = p1Title ?: r.packet1Title,
                        packet2Title = p2Title ?: r.packet2Title
                    ) else r
                }
            )
        }
    }

    fun updateSectionStep(section: StepSectionKind, stepId: String, transform: (ChecklistStep) -> ChecklistStep) {
        mutateSectionSteps(section) { list ->
            list.map { if (it.id == stepId) transform(it) else it }
        }
    }

    fun addSectionStep(section: StepSectionKind) {
        val newStep = ChecklistStep(
            id = "st-${UUID.randomUUID().toString().take(8)}",
            title = "New Step / Ingredient",
            targetWt = if (section == StepSectionKind.BULK || section == StepSectionKind.ACTIVES) "1.00 kg / pot" else "Pass",
            containerGroup = "",
            target = "Enter operator instructions.",
            isCCP = false
        )
        mutateSectionSteps(section) { it + newStep }
    }

    fun deleteSectionStep(section: StepSectionKind, stepId: String) {
        mutateSectionSteps(section) { list -> list.filterNot { it.id == stepId } }
    }

    fun moveSectionStep(section: StepSectionKind, index: Int, delta: Int) {
        mutateSectionSteps(section) { list ->
            val targetIdx = index + delta
            if (index !in list.indices || targetIdx !in list.indices) return@mutateSectionSteps list
            val mut = list.toMutableList()
            val item = mut.removeAt(index)
            mut.add(targetIdx, item)
            mut
        }
    }

    private fun mutateSectionSteps(section: StepSectionKind, transform: (List<ChecklistStep>) -> List<ChecklistStep>) {
        val recId = _uiState.value.appState.editorRecipeId
        mutateState { cur ->
            when (section) {
                StepSectionKind.PRE_START -> cur.copy(preStartSteps = transform(cur.preStartSteps))
                StepSectionKind.MIX_CLEAN -> cur.copy(mixingCleaningSteps = transform(cur.mixingCleaningSteps))
                StepSectionKind.LINE_CLEAN -> cur.copy(lineCleaningSteps = transform(cur.lineCleaningSteps))
                else -> cur.copy(
                    recipes = cur.recipes.map { r ->
                        if (r.id != recId) r else when (section) {
                            StepSectionKind.BULK -> r.copy(bulkSteps = transform(r.bulkSteps))
                            StepSectionKind.ACTIVES -> r.copy(activesSteps = transform(r.activesSteps))
                            StepSectionKind.KETTLE -> r.copy(kettleSteps = transform(r.kettleSteps))
                            StepSectionKind.OPERATOR -> r.copy(operatorSteps = transform(r.operatorSteps))
                            StepSectionKind.CATCHER -> r.copy(catcherSteps = transform(r.catcherSteps))
                            else -> r
                        }
                    }
                )
            }
        }
    }

    // Full JSON Backup & Restore
    fun buildFullBackupJson(): String {
        return repository.serializeState(_uiState.value.appState)
    }

    fun restoreFromBackupJson(json: String) {
        val res = repository.deserializeBackupJson(json)
        res.onSuccess { restored ->
            _uiState.update {
                it.copy(
                    appState = restored,
                    activeSnapshot = null,
                    lastSavedTime = DefaultGmpData.nowShortTime()
                )
            }
            schedulePersist(restored)
            emitMessage("Restored full backup JSON successfully!")
        }.onFailure { err ->
            emitMessage("Invalid JSON backup: ${err.message}")
        }
    }

    fun notifyMessage(msg: String) = emitMessage(msg)
}
