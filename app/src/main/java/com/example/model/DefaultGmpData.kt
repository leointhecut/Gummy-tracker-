package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object DefaultGmpData {
    const val MANAGER_PIN = "4321"

    fun todayIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun nowIsoTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        return sdf.format(Date())
    }

    fun nowShortTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.US)
        return sdf.format(Date())
    }

    fun formatShortDateTime(iso: String): String {
        if (iso.isBlank()) return ""
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val parsed = parser.parse(iso.take(19)) ?: return iso.take(16)
            SimpleDateFormat("MM/dd HH:mm", Locale.US).format(parsed)
        } catch (_: Exception) {
            iso.take(16)
        }
    }

    val defaultPreStartSteps = listOf(
        ChecklistStep(
            id = "pre-1",
            title = "QC Raw Material Green-Light & FIFO Check",
            targetWt = "Approved Lots Only",
            target = "Confirm every raw ingredient drum/bag has a green QC Released tag and oldest lot is used first.",
            isCCP = true
        ),
        ChecklistStep(
            id = "pre-2",
            title = "Scale Calibration & Test Weight Verification",
            targetWt = "Pass ± 0.1%",
            target = "Verify bulk scale and micro-active scale with certified test weights before weighing.",
            isCCP = true
        ),
        ChecklistStep(
            id = "pre-3",
            title = "Line Clearance & Clean Room Check",
            targetWt = "Zero Previous Lot",
            target = "Confirm benches, scoops, and pitchers are sanitized with zero leftover labels or materials.",
            isCCP = true
        )
    )

    val defaultMixingCleaningSteps = listOf(
        ChecklistStep(
            id = "cln1-1",
            title = "Sanitize Bulk & Micro Scales, Scoops & Benches",
            targetWt = "Pass",
            target = "Wash, sanitize, and dry all weighing utensils; verify zero powder residue.",
            isCCP = false
        ),
        ChecklistStep(
            id = "cln1-2",
            title = "Reseal & Return Unused Raw Materials to Warehouse",
            targetWt = "Sealed & Labeled",
            target = "Confirm all open bags/drums are sealed, lot-labeled, and returned to approved storage.",
            isCCP = false
        )
    )

    val defaultLineCleaningSteps = listOf(
        ChecklistStep(
            id = "cln2-1",
            title = "Kettle, Depositor Hopper & Nozzle Washdown",
            targetWt = "Pass",
            target = "Flush depositor manifolds with hot water, clean kettles, and inspect nozzles.",
            isCCP = false
        ),
        ChecklistStep(
            id = "cln2-2",
            title = "Rollers, Coating Drum & Floor Sanitation",
            targetWt = "Pass",
            target = "Clean coating drums, demolding rollers, and return Packet 2 to Quality Binder.",
            isCCP = false
        )
    )

    val defaultRecipes = listOf(
        GummyRecipe(
            id = "rec-elderberry-pectin",
            name = "Elderberry + Zinc Pectin Gummy",
            packet1Title = "Packet 1 — Weigh & Mixing (Elderberry + Zinc)",
            packet2Title = "Packet 2 — Production Line (Elderberry + Zinc)",
            bulkSteps = listOf(
                ChecklistStep("eb-b1", "High-Methoxyl Pectin", "9.00 kg / pot", "Dry Blend Tumbler", "Weigh 9.00 kg solo per pot, sign off with Checker, then tumble with Dry Blend Sugar.", true),
                ChecklistStep("eb-b2", "Granulated Sugar (Dry Blend)", "14.00 kg / pot", "Dry Blend Tumbler", "Weigh 14.00 kg solo per pot, sign off with Checker, then tumble with Pectin.", false),
                ChecklistStep("eb-b3", "Hot Water (85°C)", "32.00 kg / pot", "", "Meter hot water at 82–88°C into kettle staging tank.", false),
                ChecklistStep("eb-b4", "Glucose Syrup", "54.00 kg / pot", "", "Weigh into bulk syrup drum/kettle tote. Apply verification sticker.", false),
                ChecklistStep("eb-b5", "Granulated Sugar (Main Cook)", "40.00 kg / pot", "", "Weigh main cook sugar separately. Apply verification sticker.", false),
                ChecklistStep("eb-b6", "Sodium Citrate Buffer", "0.45 kg / pot", "", "Weigh buffer solo into labeled small container. Apply verification sticker.", true),
                ChecklistStep("eb-b7", "Citric Acid Solution (50%)", "2.10 kg / pot", "", "Weigh acid solution into labeled pitcher. Apply verification sticker.", true)
            ),
            activesSteps = listOf(
                ChecklistStep("eb-a1", "Elderberry Extract", "1.20 kg / pot", "Active Premix Bucket", "Weigh exact active on verified micro-scale. Sign off per pot before combining.", true),
                ChecklistStep("eb-a2", "Zinc Citrate", "0.32 kg / pot", "Active Premix Bucket", "Weigh exact active separately. Double-check weight & sign off per pot.", true),
                ChecklistStep("eb-a3", "Natural Berry Flavor (Pitcher)", "0.85 kg / pot", "", "Weigh into clean labeled flavor pitcher. Apply verification sticker.", false),
                ChecklistStep("eb-a4", "Purple Carrot Color (Pitcher)", "0.40 kg / pot", "", "Weigh into clean labeled color pitcher. Apply verification sticker.", false)
            ),
            kettleSteps = listOf(
                ChecklistStep("eb-k1", "Hydrate High-Methoxyl Pectin + Dry Sugar", "82–88°C", "", "Verify stickers. Disperse slowly under high shear until lump-free.", true),
                ChecklistStep("eb-k2", "Add Sodium Citrate Buffer", "85–90°C", "", "Verify sticker & log exact time and temp.", false),
                ChecklistStep("eb-k3", "Add Glucose Syrup & Main Sugar — Cook to Brix", "106–110°C", "", "Cook to 78–80° Brix. Log exact time & final cook temperature.", true),
                ChecklistStep("eb-k4", "Add Elderberry Extract", "82–85°C", "", "Cool slurry to 82–85°C first. Verify sticker, add & mix 2 min.", true),
                ChecklistStep("eb-k5", "Add Zinc Citrate", "82–85°C", "", "Verify sticker, add evenly & mix thoroughly.", true),
                ChecklistStep("eb-k6", "Add Natural Berry Flavor & Purple Carrot Color", "80–84°C", "", "Verify pitcher stickers, pour clean & blend uniformly.", false),
                ChecklistStep("eb-k7", "Add Citric Acid Solution (50%) Last", "78–82°C", "", "Verify sticker, add right before transfer to depositor hopper.", true)
            ),
            operatorSteps = listOf(
                ChecklistStep("eb-op1", "Depositor Hopper Temperature Check", "80–86°C", "", "Confirm jacketed hopper temp stays steady to prevent premature gelling.", true),
                ChecklistStep("eb-op2", "10-Gummy Piece Weight Check", "40.0 g ± 2.0 g", "", "Weigh 10 random gummies every 30 min (target 4.0 g each).", true)
            ),
            catcherSteps = listOf(
                ChecklistStep("eb-ca1", "Coating / Oiling & Tray Spreading Check", "Even Coat", "", "Verify thin even oil/coating, no clumping, and clean mold release.", false),
                ChecklistStep("eb-ca2", "Drying Rack Lot Tag & Drying Room Log", "20–24°C / 25–35% RH", "", "Attach Lot # tag to every rack and record Drying Room & Rack #s.", true)
            )
        ),
        GummyRecipe(
            id = "rec-melatonin-sleep",
            name = "Melatonin + L-Theanine Sleep Gummy",
            packet1Title = "Packet 1 — Weigh & Mixing (Melatonin Sleep)",
            packet2Title = "Packet 2 — Production Line (Melatonin Sleep)",
            bulkSteps = listOf(
                ChecklistStep("ml-b1", "High-Methoxyl Pectin", "3.40 kg / pot", "Dry Blend Tumbler", "Weigh solo per pot, sign off with Checker, then tumble with Dry Blend Sugar.", true),
                ChecklistStep("ml-b2", "Granulated Sugar (Dry Blend)", "17.00 kg / pot", "Dry Blend Tumbler", "Weigh separately per pot, sign off with Checker, then tumble with Pectin.", false),
                ChecklistStep("ml-b3", "Hot Water (85°C)", "30.00 kg / pot", "", "Meter hot water at 82–88°C into kettle staging tank.", false),
                ChecklistStep("ml-b4", "Glucose Syrup", "52.00 kg / pot", "", "Weigh into bulk syrup tote. Apply verification sticker.", false),
                ChecklistStep("ml-b5", "Granulated Sugar (Main Cook)", "38.00 kg / pot", "", "Weigh main cook sugar separately. Apply verification sticker.", false),
                ChecklistStep("ml-b6", "Citric Acid Solution (50%)", "1.90 kg / pot", "", "Weigh acid solution into labeled pitcher. Apply verification sticker.", true)
            ),
            activesSteps = listOf(
                ChecklistStep("ml-a1", "Melatonin Premix", "0.25 kg / pot", "Sleep Active Bucket", "CRITICAL POTENCY: Weigh on micro-scale with 2-person per-pot check.", true),
                ChecklistStep("ml-a2", "L-Theanine", "0.90 kg / pot", "Sleep Active Bucket", "Weigh separately on verified scale with 2-person per-pot check.", true),
                ChecklistStep("ml-a3", "Natural Blackberry Flavor (Pitcher)", "0.80 kg / pot", "", "Weigh into clean labeled flavor pitcher. Apply verification sticker.", false),
                ChecklistStep("ml-a4", "Spirulina Blue Color (Pitcher)", "0.35 kg / pot", "", "Weigh into clean labeled color pitcher. Apply verification sticker.", false)
            ),
            kettleSteps = listOf(
                ChecklistStep("ml-k1", "Hydrate High-Methoxyl Pectin + Dry Sugar", "82–88°C", "", "Verify stickers. Disperse under shear until completely dissolved.", true),
                ChecklistStep("ml-k2", "Add Glucose Syrup & Main Sugar — Cook to Brix", "106–110°C", "", "Cook to 78–80° Brix. Log exact time & temp.", true),
                ChecklistStep("ml-k3", "Add Melatonin Premix", "80–84°C", "", "Verify sticker, add slowly at 80–84°C and mix 3 full minutes.", true),
                ChecklistStep("ml-k4", "Add L-Theanine", "80–84°C", "", "Verify sticker, add evenly & blend completely.", true),
                ChecklistStep("ml-k5", "Add Natural Blackberry Flavor & Spirulina Color", "78–83°C", "", "Verify pitcher stickers, pour & mix until uniform.", false),
                ChecklistStep("ml-k6", "Add Citric Acid Solution (50%) Last", "78–82°C", "", "Verify sticker, blend 60 sec and transfer immediately to hopper.", true)
            ),
            operatorSteps = listOf(
                ChecklistStep("ml-op1", "Depositor Hopper Temperature Check", "79–85°C", "", "Verify hopper jacket temp and smooth nozzle deposit.", true),
                ChecklistStep("ml-op2", "10-Gummy Piece Weight Check", "35.0 g ± 1.8 g", "", "Weigh 10 random gummies every 30 min (target 3.5 g each).", true)
            ),
            catcherSteps = listOf(
                ChecklistStep("ml-ca1", "Coating / Oiling & Tray Spreading Check", "Even Coat", "", "Confirm clean demolding and even coating.", false),
                ChecklistStep("ml-ca2", "Drying Rack Lot Tag & Drying Room Log", "20–24°C / 25–35% RH", "", "Tag every rack with Lot # and record Drying Room & Rack #s.", true)
            )
        )
    )

    val defaultIngredientLibrary = listOf(
        "High-Methoxyl Pectin",
        "Granulated Sugar (Dry Blend)",
        "Granulated Sugar (Main Cook)",
        "Hot Water (85°C)",
        "Glucose Syrup",
        "Sodium Citrate Buffer",
        "Citric Acid Solution (50%)",
        "Elderberry Extract",
        "Zinc Citrate",
        "Natural Berry Flavor (Pitcher)",
        "Purple Carrot Color (Pitcher)",
        "Melatonin Premix",
        "L-Theanine",
        "Natural Blackberry Flavor (Pitcher)",
        "Spirulina Blue Color (Pitcher)"
    )

    fun createDefaultLineSchedule(): List<LineConfig> = listOf(
        LineConfig(line = 1, active = true, pots = 10, recipeId = defaultRecipes[0].id),
        LineConfig(line = 2, active = false, pots = 10, recipeId = defaultRecipes[1].id),
        LineConfig(line = 3, active = false, pots = 10, recipeId = defaultRecipes[0].id),
        LineConfig(line = 4, active = false, pots = 10, recipeId = defaultRecipes[0].id)
    )

    fun createEmptyLedgerRow(): LedgerRow = LedgerRow(
        id = "row-${UUID.randomUUID().toString().take(8)}"
    )

    fun createDefaultState(): GmpAppState = GmpAppState(
        lang = "en",
        theme = "light",
        selectedLine = 1,
        editorRecipeId = defaultRecipes[0].id,
        batchMeta = BatchMeta(date = todayIsoDate()),
        lineSchedule = createDefaultLineSchedule(),
        recipes = defaultRecipes,
        preStartSteps = defaultPreStartSteps,
        mixingCleaningSteps = defaultMixingCleaningSteps,
        lineCleaningSteps = defaultLineCleaningSteps,
        ingredientLibrary = defaultIngredientLibrary,
        activeChecksByLine = mapOf(
            "1" to emptyMap(),
            "2" to emptyMap(),
            "3" to emptyMap(),
            "4" to emptyMap()
        ),
        ledgerRows = listOf(createEmptyLedgerRow()),
        history = emptyList()
    )

    fun applySampleDemoBatch(current: GmpAppState): GmpAppState {
        val today = todayIsoDate()
        val now = nowIsoTimestamp()
        val rec1Id = current.recipes.firstOrNull()?.id ?: defaultRecipes[0].id
        val rec2Id = current.recipes.getOrNull(1)?.id ?: rec1Id

        val demoSchedule = listOf(
            LineConfig(
                line = 1,
                active = true,
                pots = 4,
                recipeId = rec1Id,
                lotNumber = "PEC-26-084A",
                operator = "JD",
                checker = "SP",
                sigP1Lead = "J. Doe $today",
                sigP1Qa = "",
                sigP2Lead = "M. Chen $today",
                sigP2Qa = "",
                handoffNote = "Pots 1–2 weighed, tumbled, and staged on Bench 2; Pot 3 pectin ready for Checker."
            ),
            LineConfig(
                line = 2,
                active = true,
                pots = 3,
                recipeId = rec2Id,
                lotNumber = "MEL-26-019B",
                operator = "AR",
                checker = "KL",
                handoffNote = "Pre-start scale calibration passed. Ready to weigh Melatonin Premix on micro-scale."
            ),
            LineConfig(line = 3, active = false, pots = 10, recipeId = rec1Id),
            LineConfig(line = 4, active = false, pots = 10, recipeId = rec1Id)
        )

        val line1Checks = mapOf(
            "pre-1" to StepCheckEntry(
                workerDone = true, checkerDone = true,
                workerInit = "JD", checkerInit = "SP",
                workerAt = now, checkerAt = now,
                lotOrTime = "QC-REL-441", actualOrTemp = "FIFO Verified"
            ),
            "pre-2" to StepCheckEntry(
                workerDone = true, checkerDone = true,
                workerInit = "JD", checkerInit = "SP",
                workerAt = now, checkerAt = now,
                lotOrTime = "SC-01 / SC-04", actualOrTemp = "Pass 0.00% err"
            ),
            "pre-3" to StepCheckEntry(
                workerDone = true, checkerDone = true,
                workerInit = "JD", checkerInit = "SP",
                workerAt = now, checkerAt = now,
                lotOrTime = "Rm-A Clean", actualOrTemp = "Zero prev lot"
            ),
            "eb-b1" to StepCheckEntry(
                pots = mapOf(
                    "1" to PotCheckEntry(true, "JD", now, true, "SP", now, "RM-PEC-901", "9.00 kg"),
                    "2" to PotCheckEntry(true, "JD", now, true, "SP", now, "RM-PEC-901", "9.01 kg"),
                    "3" to PotCheckEntry(true, "JD", now, false, "", "", "RM-PEC-901", "9.00 kg")
                )
            ),
            "eb-b2" to StepCheckEntry(
                pots = mapOf(
                    "1" to PotCheckEntry(true, "JD", now, true, "SP", now, "RM-SUG-214", "14.00 kg"),
                    "2" to PotCheckEntry(true, "JD", now, true, "SP", now, "RM-SUG-214", "14.00 kg")
                )
            ),
            "eb-a1" to StepCheckEntry(
                pots = mapOf(
                    "1" to PotCheckEntry(true, "JD", now, true, "SP", now, "RM-ELD-558", "1.20 kg"),
                    "2" to PotCheckEntry(true, "JD", now, true, "SP", now, "RM-ELD-558", "1.20 kg")
                )
            ),
            "eb-k1" to StepCheckEntry(
                pots = mapOf(
                    "1" to PotCheckEntry(true, "MC", now, true, "SP", now, "08:15", "85.0°C")
                )
            ),
            "eb-op1" to StepCheckEntry(
                workerDone = true, checkerDone = true,
                workerInit = "MC", checkerInit = "SP",
                workerAt = now, checkerAt = now,
                lotOrTime = "09:00", actualOrTemp = "83.2°C"
            ),
            "eb-op2" to StepCheckEntry(
                workerDone = true, checkerDone = true,
                workerInit = "MC", checkerInit = "SP",
                workerAt = now, checkerAt = now,
                lotOrTime = "09:15", actualOrTemp = "40.2 g"
            )
        )

        val line2Checks = mapOf(
            "pre-1" to StepCheckEntry(
                workerDone = true, checkerDone = true,
                workerInit = "AR", checkerInit = "KL",
                workerAt = now, checkerAt = now,
                lotOrTime = "QC-REL-449", actualOrTemp = "FIFO OK"
            ),
            "pre-2" to StepCheckEntry(
                workerDone = true, checkerDone = true,
                workerInit = "AR", checkerInit = "KL",
                workerAt = now, checkerAt = now,
                lotOrTime = "SC-02 / SC-05", actualOrTemp = "Pass ±0.05%"
            )
        )

        val rec1Name = current.recipes.find { it.id == rec1Id }?.name ?: defaultRecipes[0].name
        val rec2Name = current.recipes.find { it.id == rec2Id }?.name ?: defaultRecipes[1].name

        val demoLedger = listOf(
            LedgerRow(
                id = "demo-row-1",
                date = today,
                lot = "PEC-26-084A",
                formula = rec1Name,
                linesPots = "L1 · 4 Pots",
                p1 = true,
                p2 = false,
                stickers = true,
                dryRm = "Rm 2 / R1-4",
                yield = "In Progress",
                notes = "Pots 1-2 complete",
                qa = "SP"
            ),
            LedgerRow(
                id = "demo-row-2",
                date = today,
                lot = "MEL-26-019B",
                formula = rec2Name,
                linesPots = "L2 · 3 Pots",
                p1 = false,
                p2 = false,
                stickers = true,
                dryRm = "Rm 3 / TBD",
                yield = "Staged",
                notes = "Pre-start cleared",
                qa = "KL"
            )
        )

        return current.copy(
            selectedLine = 1,
            batchMeta = BatchMeta(date = today),
            lineSchedule = demoSchedule,
            activeChecksByLine = mapOf(
                "1" to line1Checks,
                "2" to line2Checks,
                "3" to emptyMap(),
                "4" to emptyMap()
            ),
            ledgerRows = demoLedger
        )
    }
}
