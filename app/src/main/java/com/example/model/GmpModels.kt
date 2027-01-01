package com.example.model

import com.squareup.moshi.JsonClass

enum class WorkflowTab(val index: Int) {
    SHEETS(1),
    WALKTHROUGH(2),
    TRACKER(3),
    RECIPES(4),
    HISTORY(5)
}

enum class SheetPage(val key: String, val pageNumber: Int) {
    SETUP("setup", 1),
    TEAM1("team1", 2),
    TEAM2("team2", 3),
    LEDGER("ledger", 4),
    STICKERS("stickers", 5),
    GUIDE("guide", 6)
}

enum class TrackerFilter(val key: String) {
    ALL("all"),
    PRESTART("prestart"),
    BULK("bulk"),
    ACTIVES("actives"),
    CLEAN1("clean1"),
    KETTLES("kettles"),
    LINE("line")
}

enum class PrintMode(val key: String) {
    TEAM1("team1"),
    TEAM2("team2"),
    BOTH("both"),
    LEDGER("ledger"),
    STICKERS("stickers"),
    GUIDE("guide")
}

enum class StepSectionKind {
    PRE_START,
    BULK,
    ACTIVES,
    MIX_CLEAN,
    KETTLE,
    OPERATOR,
    CATCHER,
    LINE_CLEAN
}

@JsonClass(generateAdapter = true)
data class ChecklistStep(
    val id: String,
    val title: String,
    val targetWt: String = "",
    val containerGroup: String = "",
    val target: String = "",
    val isCCP: Boolean = false
)

@JsonClass(generateAdapter = true)
data class GummyRecipe(
    val id: String,
    val name: String,
    val packet1Title: String,
    val packet2Title: String,
    val bulkSteps: List<ChecklistStep> = emptyList(),
    val activesSteps: List<ChecklistStep> = emptyList(),
    val kettleSteps: List<ChecklistStep> = emptyList(),
    val operatorSteps: List<ChecklistStep> = emptyList(),
    val catcherSteps: List<ChecklistStep> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LineConfig(
    val line: Int,
    val active: Boolean = false,
    val pots: Int = 10,
    val recipeId: String = "",
    val lotNumber: String = "",
    val operator: String = "",
    val checker: String = "",
    val sigP1Lead: String = "",
    val sigP1Qa: String = "",
    val sigP2Lead: String = "",
    val sigP2Qa: String = "",
    val handoffNote: String = "",
    val hasDeviation: Boolean = false,
    val devWhat: String = "",
    val devAction: String = "",
    val devQaStatus: String = "Pending"
)

@JsonClass(generateAdapter = true)
data class PotCheckEntry(
    val workerDone: Boolean = false,
    val workerInit: String = "",
    val workerAt: String = "",
    val checkerDone: Boolean = false,
    val checkerInit: String = "",
    val checkerAt: String = "",
    val lotOrTime: String = "",
    val actualOrTemp: String = ""
)

@JsonClass(generateAdapter = true)
data class StepCheckEntry(
    val pots: Map<String, PotCheckEntry> = emptyMap(),
    val workerDone: Boolean = false,
    val checkerDone: Boolean = false,
    val workerAt: String = "",
    val checkerAt: String = "",
    val lotOrTime: String = "",
    val actualOrTemp: String = "",
    val workerInit: String = "",
    val checkerInit: String = ""
)

@JsonClass(generateAdapter = true)
data class BatchMeta(
    val date: String = ""
)

@JsonClass(generateAdapter = true)
data class LedgerRow(
    val id: String = "",
    val date: String = "",
    val lot: String = "",
    val formula: String = "",
    val linesPots: String = "",
    val p1: Boolean = false,
    val p2: Boolean = false,
    val stickers: Boolean = false,
    val dryRm: String = "",
    val yield: String = "",
    val notes: String = "",
    val qa: String = ""
)

@JsonClass(generateAdapter = true)
data class ArchivedBatchRecord(
    val id: String,
    val archivedAt: String,
    val date: String,
    val lineNumber: Int,
    val lotNumber: String,
    val recipeId: String,
    val recipeName: String,
    val pots: Int,
    val completionPct: Int,
    val operator: String = "",
    val checker: String = "",
    val sigP1Lead: String = "",
    val sigP1Qa: String = "",
    val sigP2Lead: String = "",
    val sigP2Qa: String = "",
    val hasDeviation: Boolean = false,
    val devWhat: String = "",
    val devAction: String = "",
    val devQaStatus: String = "Pending",
    val lineConfigSnapshot: LineConfig,
    val recipeSnapshot: GummyRecipe,
    val activeChecks: Map<String, StepCheckEntry> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class GmpAppState(
    val lang: String = "en",
    val theme: String = "light",
    val selectedLine: Int = 1,
    val editorRecipeId: String = "rec-elderberry-pectin",
    val batchMeta: BatchMeta = BatchMeta(),
    val lineSchedule: List<LineConfig> = emptyList(),
    val recipes: List<GummyRecipe> = emptyList(),
    val preStartSteps: List<ChecklistStep> = emptyList(),
    val mixingCleaningSteps: List<ChecklistStep> = emptyList(),
    val lineCleaningSteps: List<ChecklistStep> = emptyList(),
    val ingredientLibrary: List<String> = emptyList(),
    val activeChecksByLine: Map<String, Map<String, StepCheckEntry>> = emptyMap(),
    val ledgerRows: List<LedgerRow> = emptyList(),
    val history: List<ArchivedBatchRecord> = emptyList()
)

data class ContainerStepGroup(
    val groupName: String,
    val items: List<ChecklistStep>
)

data class ParsedWeight(
    val amount: Double,
    val unit: String
)

data class NextIncompleteInfo(
    val sectionFilter: TrackerFilter,
    val sectionLabel: String,
    val stepTitle: String,
    val potNumber: Int? = null
)

data class WarehouseIngredientTotal(
    val ingredientName: String,
    val totalFormatted: String,
    val breakdown: String
)
