package com.example.domain

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.ArchivedBatchRecord
import com.example.model.ChecklistStep
import com.example.model.DefaultGmpData
import com.example.model.GmpAppState
import com.example.model.GmpStrings
import com.example.model.PrintMode
import com.example.model.StepCheckEntry

object GmpPrintExport {

    private var activePrintWebView: WebView? = null

    private fun esc(value: String?): String {
        return value.orEmpty()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }

    fun printViaAndroidPrintManager(
        context: Context,
        state: GmpAppState,
        snapshot: ArchivedBatchRecord?,
        mode: PrintMode,
        onError: (String) -> Unit
    ) {
        try {
            val html = buildPrintableHtml(state, snapshot, mode)
            val cfg = GmpLogic.getEffectiveLineConfig(state, snapshot)
            val lotSlug = cfg.lotNumber.ifBlank { "Line${cfg.line}" }
            val jobName = "GummyTracker_${mode.key}_${lotSlug}_${state.batchMeta.date}"

            val webView = WebView(context)
            activePrintWebView = webView
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager == null || view == null) {
                        onError("Android Print Service unavailable on this device.")
                        activePrintWebView = null
                        return
                    }
                    val adapter = view.createPrintDocumentAdapter(jobName)
                    val attrs = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.NA_LETTER)
                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                        .build()
                    printManager.print(jobName, adapter, attrs)
                }
            }
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            onError(e.message ?: "Unable to launch Print / PDF spooler.")
        }
    }

    fun buildAuditHistoryCsv(history: List<ArchivedBatchRecord>): String {
        val sb = StringBuilder()
        sb.appendLine(
            listOf(
                "Batch Date", "Archived At", "Line #", "Lot #", "Recipe", "Pots",
                "Completion %", "Primary Worker", "Checker", "P1 Lead Sig", "P1 QA Sig",
                "P2 Lead Sig", "P2 QA Sig", "Deviation Flagged", "What Happened",
                "Corrective Action", "QA Disposition"
            ).joinToString(",") { csvCell(it) }
        )
        for (rec in history) {
            sb.appendLine(
                listOf(
                    rec.date, rec.archivedAt, rec.lineNumber.toString(), rec.lotNumber,
                    rec.recipeName, rec.pots.toString(), "${rec.completionPct}%",
                    rec.operator, rec.checker, rec.sigP1Lead, rec.sigP1Qa,
                    rec.sigP2Lead, rec.sigP2Qa, if (rec.hasDeviation) "YES" else "NO",
                    rec.devWhat, rec.devAction, rec.devQaStatus
                ).joinToString(",") { csvCell(it) }
            )
        }
        return sb.toString()
    }

    private fun csvCell(v: String): String {
        val escaped = v.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun buildPrintableHtml(
        state: GmpAppState,
        snapshot: ArchivedBatchRecord?,
        mode: PrintMode
    ): String {
        val lang = state.lang
        val cfg = GmpLogic.getEffectiveLineConfig(state, snapshot)
        val recipe = GmpLogic.getEffectiveRecipe(state, snapshot)
        val checks = GmpLogic.getEffectiveChecks(state, snapshot)
        val pots = cfg.pots.coerceIn(1, 20)
        val dateStr = snapshot?.date ?: state.batchMeta.date
        val lotStr = cfg.lotNumber.ifBlank { "____________" }

        fun t(k: String) = GmpStrings.t(lang, k)

        val body = StringBuilder()

        fun renderSingleSection(title: String, desc: String, steps: List<ChecklistStep>, f1: String, f2: String, accentHex: String) {
            body.append("""<div class="sec-bar" style="border-left:4px solid $accentHex;"><strong>${esc(title)}</strong><div class="sub">${esc(desc)}</div></div>""")
            body.append("""<table><thead><tr><th>Step / Requirement</th><th>Target</th><th>${esc(f1)}</th><th>${esc(f2)}</th><th>${esc(t("workerCheck"))}</th><th>${esc(t("checkerCheck"))}</th></tr></thead><tbody>""")
            for (s in steps) {
                val e = checks[s.id] ?: StepCheckEntry()
                val ccp = if (s.isCCP) """<span class="ccp">CCP</span> """ else ""
                val wMark = if (e.workerDone) "☑ ${esc(e.workerInit)} ${esc(DefaultGmpData.formatShortDateTime(e.workerAt))}" else "☐ ________"
                val cMark = if (e.checkerDone) "☑ ${esc(e.checkerInit)} ${esc(DefaultGmpData.formatShortDateTime(e.checkerAt))}" else "☐ ________"
                body.append("""<tr><td>$ccp<strong>${esc(GmpStrings.localizedTitle(lang, s.title))}</strong><div class="sub">${esc(s.target)}</div></td><td>${esc(s.targetWt)}</td><td>${esc(e.lotOrTime)}</td><td>${esc(e.actualOrTemp)}</td><td>$wMark</td><td>$cMark</td></tr>""")
            }
            body.append("</tbody></table>")
        }

        fun renderPerPotSection(title: String, desc: String, steps: List<ChecklistStep>, f1: String, f2: String, accentHex: String) {
            body.append("""<div class="sec-bar" style="border-left:4px solid $accentHex;"><strong>${esc(title)}</strong><div class="sub">${esc(desc)}</div></div>""")
            val groups = GmpLogic.groupStepsByContainer(steps)
            for (grp in groups) {
                if (grp.groupName.isNotBlank()) {
                    val perPotComb = GmpLogic.calculateCombinedWeights(grp.items, 1)
                    val shiftComb = GmpLogic.calculateCombinedWeights(grp.items, pots)
                    body.append("""<div class="group-head">📦 ${esc(grp.groupName)} &nbsp;|&nbsp; ${esc(t("combinedPerPotLabel"))} <strong>${esc(perPotComb)}</strong> &nbsp;|&nbsp; ${esc(t("combinedShiftTotalLabel"))} <strong>${esc(shiftComb)}</strong></div>""")
                }
                for (s in grp.items) {
                    val e = checks[s.id]
                    val ccp = if (s.isCCP) """<span class="ccp">CCP</span> """ else ""
                    val shiftWt = GmpLogic.formatSingleShiftTotal(s.targetWt, pots)
                    body.append("""<div class="ing-head">$ccp<strong>${esc(GmpStrings.localizedTitle(lang, s.title))}</strong> — Target: <strong>${esc(s.targetWt)}</strong>${if (shiftWt.isNotBlank()) " (${esc(t("shiftTotalsTotal"))}: $shiftWt)" else ""}<div class="sub">${esc(s.target)}</div></div>""")
                    body.append("""<table><thead><tr><th>Pot</th><th>${esc(f1)}</th><th>${esc(f2)}</th><th>${esc(t("workerCheck"))} (Init &amp; Time)</th><th>${esc(t("checkerCheck"))} (Init &amp; Time)</th></tr></thead><tbody>""")
                    for (p in 1..pots) {
                        val pe = GmpLogic.getPotEntry(e, p)
                        val wStr = if (pe.workerDone) "☑ ${esc(pe.workerInit)} ${esc(DefaultGmpData.formatShortDateTime(pe.workerAt))}" else "☐ ________"
                        val cStr = if (pe.checkerDone) "☑ ${esc(pe.checkerInit)} ${esc(DefaultGmpData.formatShortDateTime(pe.checkerAt))}" else "☐ ________"
                        body.append("""<tr><td><strong>#${p}</strong></td><td>${esc(pe.lotOrTime)}</td><td>${esc(pe.actualOrTemp)}</td><td>$wStr</td><td>$cStr</td></tr>""")
                    }
                    body.append("</tbody></table>")
                }
            }
        }

        if (mode == PrintMode.TEAM1 || mode == PrintMode.BOTH) {
            body.append("""<section class="sheet"><div class="banner" style="background:#312e81;"><div>${esc(t("p1Kicker"))}</div><h2>${esc(recipe.packet1Title)}</h2><div class="meta">Line ${cfg.line} &nbsp;|&nbsp; Lot #: ${esc(lotStr)} &nbsp;|&nbsp; Date: ${esc(dateStr)} &nbsp;|&nbsp; Pots: $pots</div></div>""")
            renderSingleSection(t("sec1ATitle"), t("sec1ADesc"), state.preStartSteps, t("fScaleCal"), t("fResultNotes"), "#d97706")
            renderPerPotSection(t("sec1BTitle"), t("sec1BDesc"), recipe.bulkSteps, t("fRawLot"), t("fActualWt"), "#4338ca")
            renderPerPotSection(t("sec1CTitle"), t("sec1CDesc"), recipe.activesSteps, t("fRawLot"), t("fActualWt"), "#0891b2")
            renderSingleSection(t("sec1DTitle"), t("sec1DDesc"), state.mixingCleaningSteps, t("fTimeDone"), t("fSanNotes"), "#475569")
            body.append("""<div class="sigs"><div><strong>${esc(t("sigP1Lead"))}:</strong> ${esc(cfg.sigP1Lead.ifBlank { "________________________" })}</div><div><strong>${esc(t("sigP1Qa"))}:</strong> ${esc(cfg.sigP1Qa.ifBlank { "________________________" })}</div></div></section>""")
        }

        if (mode == PrintMode.TEAM2 || mode == PrintMode.BOTH) {
            body.append("""<section class="sheet"><div class="banner" style="background:#0f766e;"><div>${esc(t("p2Kicker"))}</div><h2>${esc(recipe.packet2Title)}</h2><div class="meta">Line ${cfg.line} &nbsp;|&nbsp; Lot #: ${esc(lotStr)} &nbsp;|&nbsp; Date: ${esc(dateStr)} &nbsp;|&nbsp; Pots: $pots</div></div>""")
            renderPerPotSection(t("sec2ATitle"), t("sec2ADesc"), recipe.kettleSteps, t("fExactTime"), t("fExactTemp"), "#0d9488")
            renderSingleSection(t("sec2BTitle"), t("sec2BDesc"), recipe.operatorSteps, t("fSampleTime"), t("fActualTempWt"), "#2563eb")
            renderSingleSection(t("sec2CTitle"), t("sec2CDesc"), recipe.catcherSteps, t("fDryRmRacks"), t("fCoatNotes"), "#059669")
            renderSingleSection(t("sec2DTitle"), t("sec2DDesc"), state.lineCleaningSteps, t("fTimeDone"), t("fSanNotes"), "#475569")
            if (cfg.hasDeviation) {
                body.append("""<div class="dev-box"><strong>⚠ ${esc(t("deviationTitle"))}</strong><div><strong>What:</strong> ${esc(cfg.devWhat)}</div><div><strong>Action:</strong> ${esc(cfg.devAction)}</div><div><strong>${esc(t("qaDispLabel"))}</strong> ${esc(cfg.devQaStatus)}</div></div>""")
            }
            body.append("""<div class="sigs"><div><strong>${esc(t("sigP2Lead"))}:</strong> ${esc(cfg.sigP2Lead.ifBlank { "________________________" })}</div><div><strong>${esc(t("sigP2Qa"))}:</strong> ${esc(cfg.sigP2Qa.ifBlank { "________________________" })}</div></div></section>""")
        }

        if (mode == PrintMode.LEDGER || mode == PrintMode.BOTH) {
            body.append("""<section class="sheet"><div class="banner" style="background:#0f172a;"><div>${esc(t("ledgerKicker"))}</div><h2>${esc(t("ledgerTitle"))}</h2></div>""")
            body.append("""<div class="note-box">${esc(t("penRulesBanner"))}</div>""")
            body.append("""<table><thead><tr><th>Date</th><th>Lot #</th><th>Formula</th><th>Lines/Pots</th><th>P1</th><th>P2</th><th>Stickers</th><th>Dry Rm</th><th>Yield</th><th>QA</th></tr></thead><tbody>""")
            for (r in state.ledgerRows) {
                body.append("""<tr><td>${esc(r.date)}</td><td><strong>${esc(r.lot)}</strong></td><td>${esc(r.formula)}</td><td>${esc(r.linesPots)}</td><td>${if (r.p1) "☑" else "☐"}</td><td>${if (r.p2) "☑" else "☐"}</td><td>${if (r.stickers) "☑" else "☐"}</td><td>${esc(r.dryRm)}</td><td>${esc(r.yield)}</td><td>${esc(r.qa)}</td></tr>""")
            }
            body.append("</tbody></table>")
            body.append("""<h3>${esc(t("abbrevKeyTitle"))}</h3><div class="grid-3">""")
            for (ab in GmpStrings.floorAbbreviations(lang)) {
                body.append("""<div class="card"><strong>${esc(ab.code)}:</strong> ${esc(ab.meaning)}</div>""")
            }
            body.append("</div></section>")
        }

        if (mode == PrintMode.STICKERS) {
            body.append("""<section class="sheet"><div class="banner" style="background:#b45309;"><div>${esc(t("stickersSub"))}</div><h2>${esc(t("stickersTitle"))} — Line ${cfg.line} · Lot ${esc(lotStr)}</h2></div>""")
            body.append("""<div class="note-box">${esc(t("stickersRuleNote"))}</div><div class="grid-2">""")
            val allGroups = GmpLogic.groupStepsByContainer(recipe.bulkSteps) + GmpLogic.groupStepsByContainer(recipe.activesSteps)
            for (grp in allGroups) {
                val labelTitle = grp.groupName.ifBlank { GmpStrings.localizedTitle(lang, grp.items.first().title) }
                val netWt = GmpLogic.calculateCombinedWeights(grp.items, 1).ifBlank { grp.items.first().targetWt }
                val hasCcp = grp.items.any { it.isCCP }
                val contents = grp.items.joinToString(" + ") { "${GmpStrings.localizedTitle(lang, it.title)} (${it.targetWt})" }
                body.append("""<div class="sticker">
                    <div class="st-top"><strong>${esc(labelTitle)}</strong>${if (hasCcp) """<span class="ccp">CCP</span>""" else ""}</div>
                    <div class="sub">${esc(recipe.name)} · Line ${cfg.line}</div>
                    <div><strong>Lot #:</strong> ${esc(lotStr)} &nbsp;|&nbsp; <strong>Date:</strong> ${esc(dateStr)}</div>
                    <div><strong>${esc(t("combinedNetWt"))}</strong> ${esc(netWt)} &nbsp;|&nbsp; <strong>Pot #:</strong> ____ / $pots</div>
                    <div class="sub">${esc(contents)}</div>
                    <div class="st-sig">Weigher: ______ &nbsp; Checker: ______ &nbsp; Raw Lot: _________</div>
                </div>""")
            }
            body.append("</div></section>")
        }

        if (mode == PrintMode.GUIDE) {
            body.append("""<section class="sheet"><div class="banner" style="background:#1e1b4b;"><div>${esc(t("wallGuideKicker"))}</div><h2>${esc(t("wallGuideTitle"))}</h2></div><div class="grid-2">""")
            for (job in GmpStrings.wallGuideJobs(lang)) {
                body.append("""<div class="card"><div><span class="badge">${esc(job.badge)}</span> <span class="sub">${esc(job.packetRef)}</span></div><h3>${esc(job.title)}</h3><ul>""")
                for (b in job.bullets) body.append("<li>${esc(b)}</li>")
                body.append("""</ul><div class="rule">${esc(job.ruleCallout)}</div></div>""")
            }
            body.append("</div></section>")
        }

        return """<!DOCTYPE html><html lang="$lang"><head><meta charset="UTF-8"><title>Gummy Tracker cGMP Print</title>
        <style>
            body{font-family:system-ui,-apple-system,Segoe UI,Roboto,sans-serif;color:#0f172a;background:#fff;margin:16px;font-size:11px;line-height:1.4;}
            .sheet{page-break-after:always;margin-bottom:20px;}
            .sheet:last-child{page-break-after:auto;}
            .banner{color:#fff;padding:12px 14px;border-radius:10px;margin-bottom:10px;}
            .banner h2{margin:3px 0;font-size:15px;}
            .meta{font-size:11px;opacity:0.95;font-weight:700;}
            .sec-bar{background:#f1f5f9;padding:6px 10px;border-radius:6px;margin:10px 0 6px;}
            .group-head{background:#e0e7ff;color:#1e1b4b;padding:5px 8px;border-radius:6px;margin-top:8px;font-size:11px;}
            .ing-head{margin:6px 0 3px;padding:4px 6px;background:#f8fafc;border:1px solid #e2e8f0;border-radius:6px;}
            .sub{font-size:10px;color:#475569;}
            table{width:100%;border-collapse:collapse;margin-bottom:8px;}
            th,td{border:1px solid #cbd5e1;padding:4px 6px;text-align:left;vertical-align:top;font-size:10px;}
            th{background:#f1f5f9;font-weight:800;}
            .ccp{background:#dc2626;color:#fff;padding:1px 5px;border-radius:4px;font-size:9px;font-weight:800;}
            .badge{background:#4338ca;color:#fff;padding:2px 6px;border-radius:4px;font-size:9px;font-weight:800;}
            .sigs{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:10px;}
            .sigs div{border:1px solid #cbd5e1;padding:8px;border-radius:6px;}
            .note-box{background:#fef3c7;border:1px solid #f59e0b;padding:8px;border-radius:8px;margin-bottom:10px;font-weight:600;}
            .dev-box{background:#fee2e2;border:1px solid #dc2626;padding:8px;border-radius:8px;margin-top:8px;}
            .grid-2{display:grid;grid-template-columns:1fr 1fr;gap:10px;}
            .grid-3{display:grid;grid-template-columns:1fr 1fr 1fr;gap:8px;}
            .card{border:1px solid #cbd5e1;border-radius:8px;padding:8px;break-inside:avoid;}
            .sticker{border:2px dashed #475569;border-radius:8px;padding:8px;break-inside:avoid;}
            .st-top{display:flex;justify-content:space-between;align-items:center;font-size:12px;}
            .st-sig{margin-top:6px;padding-top:4px;border-top:1px solid #cbd5e1;font-weight:700;font-size:10px;}
            .rule{margin-top:6px;background:#fef3c7;padding:5px 7px;border-radius:6px;font-weight:700;font-size:10px;}
            ul{margin:6px 0;padding-left:16px;}
        </style></head><body>$body</body></html>"""
    }
}
