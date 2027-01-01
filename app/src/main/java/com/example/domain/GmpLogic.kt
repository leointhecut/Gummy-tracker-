package com.example.domain

import com.example.model.ArchivedBatchRecord
import com.example.model.ChecklistStep
import com.example.model.ContainerStepGroup
import com.example.model.GmpAppState
import com.example.model.GmpStrings
import com.example.model.GummyRecipe
import com.example.model.LineConfig
import com.example.model.NextIncompleteInfo
import com.example.model.ParsedWeight
import com.example.model.PotCheckEntry
import com.example.model.StepCheckEntry
import com.example.model.TrackerFilter
import com.example.model.WarehouseIngredientTotal
import java.util.Locale

object GmpLogic {

    private val numberRegex = Regex("""-?\d+(?:\.\d+)?""")
    private val rangeRegex = Regex("""(\d+(?:\.\d+)?)\s*[–-]\s*(\d+(?:\.\d+)?)""")
    private val plusMinusRegex = Regex("""(\d+(?:\.\d+)?)\s*(?:g|kg|°C)?\s*±\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val weightRegex = Regex("""(\d+(?:\.\d+)?)\s*(kg|g|lb|lbs|L|mL)\s*(?:/\s*pot)?""", RegexOption.IGNORE_CASE)

    fun checkSamePersonInitials(workerInit: String?, checkerInit: String?): Boolean {
        val w = workerInit.orEmpty().trim().lowercase(Locale.US)
        val c = checkerInit.orEmpty().trim().lowercase(Locale.US)
        return w.isNotEmpty() && c.isNotEmpty() && w == c
    }

    fun checkOutOfSpec(targetStr: String?, actualStr: String?): Boolean {
        val actualMatch = numberRegex.find(actualStr.orEmpty()) ?: return false
        val value = actualMatch.value.toDoubleOrNull() ?: return false
        val target = targetStr.orEmpty()

        val rangeMatch = rangeRegex.find(target)
        if (rangeMatch != null) {
            val lo = rangeMatch.groupValues[1].toDoubleOrNull() ?: return false
            val hi = rangeMatch.groupValues[2].toDoubleOrNull() ?: return false
            return value < lo || value > hi
        }

        val pmMatch = plusMinusRegex.find(target)
        if (pmMatch != null) {
            val mid = pmMatch.groupValues[1].toDoubleOrNull() ?: return false
            val tol = pmMatch.groupValues[2].toDoubleOrNull() ?: return false
            return value < (mid - tol) || value > (mid + tol)
        }
        return false
    }

    fun parsePerPotWeight(str: String?): ParsedWeight? {
        val m = weightRegex.find(str.orEmpty()) ?: return null
        val amt = m.groupValues[1].toDoubleOrNull() ?: return null
        if (amt <= 0.0) return null
        return ParsedWeight(amt, m.groupValues[2])
    }

    fun calculateCombinedWeights(steps: List<ChecklistStep>, mult: Int = 1): String {
        val parsedList = steps.mapNotNull { parsePerPotWeight(it.targetWt) }
        if (parsedList.isEmpty()) return ""
        val hasKg = parsedList.any { it.unit.equals("kg", ignoreCase = true) }
        val hasL = parsedList.any { it.unit == "L" }
        val totals = linkedMapOf<String, Double>()
        for (p in parsedList) {
            var amt = p.amount * mult
            var unit = p.unit
            if (hasKg && unit.equals("g", ignoreCase = true)) {
                amt /= 1000.0
                unit = "kg"
            } else if (hasL && unit.equals("ml", ignoreCase = true)) {
                amt /= 1000.0
                unit = "L"
            } else if (unit.equals("lbs", ignoreCase = true)) {
                unit = "lb"
            }
            totals[unit] = (totals[unit] ?: 0.0) + amt
        }
        return totals.entries.joinToString(" + ") { (u, v) ->
            String.format(Locale.US, "%.2f %s", v, u)
        }
    }

    fun formatSingleShiftTotal(targetWt: String, pots: Int): String {
        val parsed = parsePerPotWeight(targetWt) ?: return ""
        val total = parsed.amount * pots
        val unit = if (parsed.unit.equals("lbs", ignoreCase = true)) "lb" else parsed.unit
        return String.format(Locale.US, "%.2f %s", total, unit)
    }

    fun groupStepsByContainer(steps: List<ChecklistStep>): List<ContainerStepGroup> {
        val groups = mutableListOf<ContainerStepGroup>()
        val groupMap = mutableMapOf<String, MutableList<ChecklistStep>>()
        for (step in steps) {
            val g = step.containerGroup.trim()
            if (g.isNotEmpty()) {
                val list = groupMap[g]
                if (list == null) {
                    val newList = mutableListOf(step)
                    groupMap[g] = newList
                    groups.add(ContainerStepGroup(g, newList))
                } else {
                    list.add(step)
                }
            } else {
                groups.add(ContainerStepGroup("", listOf(step)))
            }
        }
        return groups.map { ContainerStepGroup(it.groupName, it.items.toList()) }
    }

    fun getEffectiveLineConfig(state: GmpAppState, snapshot: ArchivedBatchRecord?): LineConfig {
        if (snapshot != null) return snapshot.lineConfigSnapshot
        return state.lineSchedule.find { it.line == state.selectedLine }
            ?: state.lineSchedule.firstOrNull()
            ?: LineConfig(line = 1, active = true, pots = 10)
    }

    fun getEffectiveRecipe(state: GmpAppState, snapshot: ArchivedBatchRecord?): GummyRecipe {
        if (snapshot != null) return snapshot.recipeSnapshot
        val cfg = getEffectiveLineConfig(state, null)
        return state.recipes.find { it.id == cfg.recipeId } ?: state.recipes.first()
    }

    fun getEffectiveChecks(state: GmpAppState, snapshot: ArchivedBatchRecord?): Map<String, StepCheckEntry> {
        if (snapshot != null) return snapshot.activeChecks
        return state.activeChecksByLine[state.selectedLine.toString()] ?: emptyMap()
    }

    fun getPotEntry(entry: StepCheckEntry?, potNum: Int): PotCheckEntry {
        return entry?.pots?.get(potNum.toString()) ?: PotCheckEntry()
    }

    fun countCompletedPots(entry: StepCheckEntry?, totalPots: Int): Int {
        var done = 0
        for (p in 1..totalPots) {
            val pe = getPotEntry(entry, p)
            if (pe.workerDone && pe.checkerDone) done++
        }
        return done
    }

    fun calculateCompletionPct(
        state: GmpAppState,
        snapshot: ArchivedBatchRecord? = null,
        overrideLine: Int? = null
    ): Int {
        val lineCfg = when {
            snapshot != null -> snapshot.lineConfigSnapshot
            overrideLine != null -> state.lineSchedule.find { it.line == overrideLine } ?: getEffectiveLineConfig(state, null)
            else -> getEffectiveLineConfig(state, null)
        }
        val recipe = if (snapshot != null) {
            snapshot.recipeSnapshot
        } else {
            state.recipes.find { it.id == lineCfg.recipeId } ?: state.recipes.first()
        }
        val checks = when {
            snapshot != null -> snapshot.activeChecks
            overrideLine != null -> state.activeChecksByLine[overrideLine.toString()] ?: emptyMap()
            else -> getEffectiveChecks(state, null)
        }
        val pots = lineCfg.pots.coerceIn(1, 20)

        var totalUnits = 0
        var doneUnits = 0

        val singleSteps = state.preStartSteps + state.mixingCleaningSteps + recipe.operatorSteps + recipe.catcherSteps + state.lineCleaningSteps
        for (s in singleSteps) {
            totalUnits += 2
            val e = checks[s.id]
            if (e?.workerDone == true) doneUnits++
            if (e?.checkerDone == true) doneUnits++
        }

        val perPotSteps = recipe.bulkSteps + recipe.activesSteps + recipe.kettleSteps
        for (s in perPotSteps) {
            totalUnits += pots * 2
            val e = checks[s.id]
            for (p in 1..pots) {
                val pe = getPotEntry(e, p)
                if (pe.workerDone) doneUnits++
                if (pe.checkerDone) doneUnits++
            }
        }

        if (totalUnits == 0) return 0
        return ((doneUnits.toDouble() / totalUnits.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    }

    fun findNextIncompleteStep(
        state: GmpAppState,
        snapshot: ArchivedBatchRecord?
    ): NextIncompleteInfo? {
        val cfg = getEffectiveLineConfig(state, snapshot)
        val recipe = getEffectiveRecipe(state, snapshot)
        val checks = getEffectiveChecks(state, snapshot)
        val pots = cfg.pots.coerceIn(1, 20)
        val lang = state.lang

        fun checkSingleList(steps: List<ChecklistStep>, filter: TrackerFilter, sectionKey: String): NextIncompleteInfo? {
            for (s in steps) {
                val e = checks[s.id]
                if (e == null || !e.workerDone || !e.checkerDone) {
                    return NextIncompleteInfo(
                        sectionFilter = filter,
                        sectionLabel = GmpStrings.t(lang, sectionKey),
                        stepTitle = GmpStrings.localizedTitle(lang, s.title),
                        potNumber = null
                    )
                }
            }
            return null
        }

        fun checkPerPotList(steps: List<ChecklistStep>, filter: TrackerFilter, sectionKey: String): NextIncompleteInfo? {
            for (s in steps) {
                val e = checks[s.id]
                for (p in 1..pots) {
                    val pe = getPotEntry(e, p)
                    if (!pe.workerDone || !pe.checkerDone) {
                        return NextIncompleteInfo(
                            sectionFilter = filter,
                            sectionLabel = GmpStrings.t(lang, sectionKey),
                            stepTitle = GmpStrings.localizedTitle(lang, s.title),
                            potNumber = p
                        )
                    }
                }
            }
            return null
        }

        return checkSingleList(state.preStartSteps, TrackerFilter.PRESTART, "sec1ATitle")
            ?: checkPerPotList(recipe.bulkSteps, TrackerFilter.BULK, "sec1BTitle")
            ?: checkPerPotList(recipe.activesSteps, TrackerFilter.ACTIVES, "sec1CTitle")
            ?: checkSingleList(state.mixingCleaningSteps, TrackerFilter.CLEAN1, "sec1DTitle")
            ?: checkPerPotList(recipe.kettleSteps, TrackerFilter.KETTLES, "sec2ATitle")
            ?: checkSingleList(recipe.operatorSteps, TrackerFilter.LINE, "sec2BTitle")
            ?: checkSingleList(recipe.catcherSteps, TrackerFilter.LINE, "sec2CTitle")
            ?: checkSingleList(state.lineCleaningSteps, TrackerFilter.LINE, "sec2DTitle")
    }

    fun calculateWarehouseShiftTotals(state: GmpAppState): List<WarehouseIngredientTotal> {
        val activeLines = state.lineSchedule.filter { it.active }
        if (activeLines.isEmpty()) return emptyList()

        data class Acc(
            val unitTotals: MutableMap<String, Double> = linkedMapOf(),
            val lines: MutableList<String> = mutableListOf()
        )

        val map = linkedMapOf<String, Acc>()
        for (lineCfg in activeLines) {
            val recipe = state.recipes.find { it.id == lineCfg.recipeId } ?: continue
            val pots = lineCfg.pots.coerceIn(1, 20)
            val allIngredients = recipe.bulkSteps + recipe.activesSteps
            for (step in allIngredients) {
                val parsed = parsePerPotWeight(step.targetWt) ?: continue
                val acc = map.getOrPut(step.title) { Acc() }
                val unitNorm = when {
                    parsed.unit.equals("lbs", ignoreCase = true) -> "lb"
                    else -> parsed.unit
                }
                val subtotal = parsed.amount * pots
                acc.unitTotals[unitNorm] = (acc.unitTotals[unitNorm] ?: 0.0) + subtotal
                acc.lines.add("L${lineCfg.line}: ${String.format(Locale.US, "%.2f", subtotal)} $unitNorm")
            }
        }

        return map.entries.map { (name, acc) ->
            val hasKg = acc.unitTotals.keys.any { it.equals("kg", ignoreCase = true) }
            val merged = linkedMapOf<String, Double>()
            for ((u, v) in acc.unitTotals) {
                if (hasKg && u.equals("g", ignoreCase = true)) {
                    merged["kg"] = (merged["kg"] ?: 0.0) + (v / 1000.0)
                } else {
                    merged[u] = (merged[u] ?: 0.0) + v
                }
            }
            val totalFmt = merged.entries.joinToString(" + ") { (u, v) ->
                String.format(Locale.US, "%.2f %s", v, u)
            }
            WarehouseIngredientTotal(
                ingredientName = GmpStrings.localizedTitle(state.lang, name),
                totalFormatted = totalFmt,
                breakdown = acc.lines.joinToString(" · ")
            )
        }
    }
}
