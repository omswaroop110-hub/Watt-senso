package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.ReportPeriod
import com.example.ui.WattSenseUiState
import com.example.ui.components.BadgeTone
import com.example.ui.components.KpiTile
import com.example.ui.components.MonthlySavingsBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.WattCard
import com.example.ui.theme.MonoTextStyles
import java.util.Locale

@Composable
fun ReportsScreen(
    state: WattSenseUiState,
    onSelectPeriod: (ReportPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val categoryTotals = remember(state.auditLogs) {
        val grouped = state.auditLogs.groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.costSaved } }
        val total = grouped.values.sum().coerceAtLeast(0.01)
        listOf(
            Triple("HVAC & AC", grouped["HVAC"] ?: 0.0, total),
            Triple("Lab PCs & Carts", grouped["COMPUTING"] ?: 0.0, total),
            Triple("Lighting & Fans", grouped["LIGHTING"] ?: 0.0, total),
            Triple("Projectors & Patrol", (grouped["DISPLAY"] ?: 0.0) + (grouped["PATROL"] ?: 0.0), total),
        ).sortedByDescending { it.second }
    }

    val chargedLaptops = (state.savedMtdKwh / 0.065).toInt()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reports_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Usage & savings report",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Verified kWh recovered and campus carbon cut",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Period Selector
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        ReportPeriod.entries.forEach { period ->
                            val selected = state.selectedReportPeriod == period
                            Surface(
                                color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(6.dp),
                                border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onSelectPeriod(period) }
                                    .testTag("period_${period.name}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = period.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val summary = buildString {
                            appendLine("WattSense Classroom Energy Report (${state.selectedReportPeriod.label})")
                            appendLine("Campus: ${state.settings.schoolName}")
                            appendLine("Tariff: $${String.format(Locale.US, "%.2f", state.settings.tariffRatePerKwh)}/kWh")
                            appendLine()
                            appendLine("Energy Saved: ${String.format(Locale.US, "%.1f kWh", state.savedMtdKwh)}")
                            appendLine("Cost Recovered: $${String.format(Locale.US, "%.2f", state.savedMtdCost)}")
                            appendLine("CO2 Avoided: ${String.format(Locale.US, "%.1f kg", state.co2AvoidedKg)}")
                            appendLine("Open Alerts: ${state.openAlertCount}")
                            appendLine()
                            appendLine("Recent Actions:")
                            state.auditLogs.take(5).forEach { log ->
                                appendLine("- [${log.dateLabel}] ${log.classroomLabel}: ${log.actionTaken} (+$${String.format(Locale.US, "%.2f", log.costSaved)})")
                            }
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "WattSense Classroom Audit (${state.selectedReportPeriod.label})")
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Audit Summary"))
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_report_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Audit Summary", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // KPI Summary Row
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiTile(
                        label = "Energy saved",
                        value = String.format(Locale.US, "%.0f kWh", state.savedMtdKwh),
                        subtitle = state.selectedReportPeriod.label,
                        valueColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    KpiTile(
                        label = "Cost recovered",
                        value = String.format(Locale.US, "$%.2f", state.savedMtdCost),
                        subtitle = String.format(Locale.US, "@ $%.2f/kWh", state.settings.tariffRatePerKwh),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
                WattCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CO₂ avoided",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f kg CO₂", state.co2AvoidedKg),
                                style = MonoTextStyles.Large,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = "Enough juice to charge ~$chargedLaptops student laptops!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }
        }

        // 6-Month Bar Chart
        item {
            WattCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                SectionHeader(
                    title = "6-month waste vs. savings trend",
                    subtitle = "Tap any month bar to inspect dollars saved",
                )
                Spacer(modifier = Modifier.height(12.dp))
                MonthlySavingsBarChart(currentMonthSaved = state.savedMtdCost)
            }
        }

        // Savings by Category Breakdown
        item {
            WattCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                SectionHeader(
                    title = "Savings by equipment type",
                    subtitle = "Where your classroom patrols made the biggest dent",
                )
                Spacer(modifier = Modifier.height(14.dp))
                val colors: List<Color> = listOf(
                    MaterialTheme.colorScheme.secondary,
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.outline,
                )
                categoryTotals.forEachIndexed { idx, (label, amount, total) ->
                    val ratio = (amount / total).toFloat().coerceIn(0.04f, 1f)
                    val pct = ((amount / total) * 100).toInt()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = String.format(Locale.US, "$%.2f (%d%%)", amount, pct),
                                style = MonoTextStyles.Small,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = colors[idx % colors.size],
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }
            }
        }

        // Verified Optimization Ledger
        item {
            SectionHeader(
                title = "Verified optimization ledger",
                subtitle = "${state.auditLogs.size} logged classroom wins",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            )
        }

        items(state.auditLogs, key = { it.id }) { log ->
            WattCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "${log.dateLabel} • ${log.classroomLabel}",
                            style = MonoTextStyles.Small,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = log.actionTaken,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = String.format(Locale.US, "+$%.2f", log.costSaved),
                            style = MonoTextStyles.Medium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        StatusBadge(text = "+${log.xpEarned} XP", tone = BadgeTone.SUCCESS)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = String.format(Locale.US, "%.1f kWh saved • %s", log.kwhSaved, log.category),
                    style = MonoTextStyles.Small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
