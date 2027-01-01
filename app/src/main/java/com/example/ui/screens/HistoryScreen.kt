package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ReportProblem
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ArchivedBatchRecord
import com.example.model.DefaultGmpData
import com.example.model.GmpStrings
import com.example.ui.theme.LocalGmpColors
import com.example.ui.theme.MonoBadgeStyle
import com.example.viewmodel.GmpUiState

@Composable
fun HistoryScreen(
    uiState: GmpUiState,
    onExportCsv: () -> Unit,
    onReopenSnapshot: (ArchivedBatchRecord) -> Unit,
    onDeleteRecord: (ArchivedBatchRecord) -> Unit
) {
    val state = uiState.appState
    val lang = state.lang
    val gmpColors = LocalGmpColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(GmpStrings.t(lang, "historyTitle"), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = GmpStrings.t(lang, "historySub"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onExportCsv,
                    colors = ButtonDefaults.buttonColors(containerColor = gmpColors.success, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_audit_csv_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(GmpStrings.t(lang, "exportCsvBtn"))
                }
            }
        }

        if (state.history.isEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = GmpStrings.t(lang, "noHistoryMsg"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            state.history.forEach { rec ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(
                        if (rec.hasDeviation) 1.5.dp else 1.dp,
                        if (rec.hasDeviation) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_card_${rec.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = rec.lotNumber,
                                    style = MonoBadgeStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = rec.recipeName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${GmpStrings.t(lang, "lineWord")} ${rec.lineNumber} · ${rec.pots} ${GmpStrings.t(lang, "potsWord")} · ${rec.date} (${DefaultGmpData.formatShortDateTime(rec.archivedAt)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (rec.completionPct == 100) gmpColors.success else MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "${rec.completionPct}%",
                                    style = MonoBadgeStyle,
                                    color = if (rec.completionPct == 100) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (rec.operator.isNotBlank() || rec.checker.isNotBlank() || rec.sigP1Lead.isNotBlank() || rec.sigP2Lead.isNotBlank()) {
                            Text(
                                text = listOfNotNull(
                                    rec.operator.takeIf { it.isNotBlank() }?.let { "Worker: $it" },
                                    rec.checker.takeIf { it.isNotBlank() }?.let { "Checker: $it" },
                                    rec.sigP1Lead.takeIf { it.isNotBlank() }?.let { "P1 Lead: $it" },
                                    rec.sigP2Lead.takeIf { it.isNotBlank() }?.let { "P2 Lead: $it" }
                                ).joinToString("  ·  "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (rec.hasDeviation) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.ReportProblem,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Deviation Flagged · QA: ${rec.devQaStatus}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        if (rec.devWhat.isNotBlank()) {
                                            Text(
                                                text = rec.devWhat,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onReopenSnapshot(rec) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reopen_snapshot_${rec.id}")
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(GmpStrings.t(lang, "reopenBtn"), style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onDeleteRecord(rec) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                modifier = Modifier.testTag("delete_history_${rec.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(GmpStrings.t(lang, "deleteBtn"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
