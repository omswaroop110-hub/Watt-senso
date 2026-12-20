package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CircuitEntity
import com.example.data.ClassroomEntity
import com.example.ui.ClassroomSnapshot
import com.example.ui.RoomHealth
import com.example.ui.TimeWindow
import com.example.ui.WattSenseUiState
import com.example.ui.components.BadgeTone
import com.example.ui.components.KpiTile
import com.example.ui.components.LoadVsBaselineChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.WattCard
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalWattSenseColors
import com.example.ui.theme.MonoTextStyles
import java.util.Locale

@Composable
fun DashboardScreen(
    state: WattSenseUiState,
    onSelectClassroom: (Long?) -> Unit,
    onSelectTimeWindow: (TimeWindow) -> Unit,
    onToggleCircuit: (CircuitEntity, ClassroomEntity) -> Unit,
    onToggleOccupancy: (ClassroomEntity) -> Unit,
    onSnipeAllInRoom: (ClassroomSnapshot) -> Unit,
    onJumpToAlerts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleSnapshots = remember(state.snapshots, state.selectedClassroomId) {
        if (state.selectedClassroomId == null) state.snapshots
        else state.snapshots.filter { it.classroom.id == state.selectedClassroomId }
    }
    var expandedRoomIds by remember {
        mutableStateOf(setOf<Long>())
    }
    var userToggledExpansion by remember { mutableStateOf(false) }
    // Auto-expand the first critical room on initial load so users immediately see live toggles
    val defaultExpandedId = remember(state.snapshots) {
        state.snapshots.firstOrNull { it.moodRank == RoomHealth.CRITICAL }?.classroom?.id
            ?: state.snapshots.firstOrNull()?.classroom?.id
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Hero Banner: Funky Eco Rank + Sample Notice
        item {
            HeroStatusBanner(
                state = state,
                onJumpToAlerts = onJumpToAlerts,
                modifier = Modifier.widthIn(max = 760.dp),
            )
        }

        // Classroom Filter Row
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = state.selectedClassroomId == null,
                        onClick = { onSelectClassroom(null) },
                        label = {
                            Text(
                                text = "All Rooms (${state.snapshots.size})",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("filter_room_all"),
                    )
                    state.snapshots.forEach { snap ->
                        val isSel = state.selectedClassroomId == snap.classroom.id
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectClassroom(snap.classroom.id) },
                            leadingIcon = if (snap.moodRank == RoomHealth.CRITICAL) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Whatshot,
                                        contentDescription = null,
                                        tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            } else null,
                            label = {
                                Text(
                                    text = "${snap.classroom.code} ${snap.classroom.name.substringBefore(" ")}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("filter_room_${snap.classroom.code}"),
                        )
                    }
                }
            }
        }

        // KPI Metric Pair + Full-width Savings Hero Tile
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
                    val isWasting = state.totalWasteKw >= 0.25
                    KpiTile(
                        label = "Active waste",
                        value = String.format(Locale.US, "%.2f kW", state.totalWasteKw),
                        subtitle = String.format(Locale.US, "$%.2f/hr avoidable draw", state.wasteHourlyCost),
                        valueColor = if (isWasting) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        badgeText = if (isWasting) "High" else "Lean",
                        badgeTone = if (isWasting) BadgeTone.ERROR else BadgeTone.SUCCESS,
                        modifier = Modifier.weight(1f),
                    )
                    KpiTile(
                        label = "Avoidable loss",
                        value = String.format(Locale.US, "$%.2f", state.wastedTodayCost),
                        subtitle = String.format(Locale.US, "%.1f kWh (%s)", state.wastedTodayKwh, state.selectedTimeWindow.label),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        badgeText = "${state.openAlertCount} open",
                        badgeTone = if (state.openAlertCount > 0) BadgeTone.WARNING else BadgeTone.SUCCESS,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Savings Strip
                WattCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Verified campus savings (Dec)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = String.format(Locale.US, "$%.2f", state.savedMtdCost),
                                    style = MonoTextStyles.Large,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.0f kWh recovered", state.savedMtdKwh),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 3.dp),
                                )
                            }
                        }
                        StatusBadge(
                            text = String.format(Locale.US, "%.0f kg CO₂", state.co2AvoidedKg),
                            tone = BadgeTone.SUCCESS,
                            icon = Icons.Rounded.Eco,
                        )
                    }
                }
            }
        }

        // Load vs Baseline Chart with Time Window Selector
        item {
            WattCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                SectionHeader(
                    title = "Load vs. expected baseline",
                    subtitle = "Tap any hour to inspect lunch & after-hours spikes",
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Time Window Segmented Pills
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
                        TimeWindow.entries.forEach { window ->
                            val selected = state.selectedTimeWindow == window
                            Surface(
                                color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(6.dp),
                                border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onSelectTimeWindow(window) }
                                    .testTag("window_${window.name}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = window.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                LoadVsBaselineChart(
                    liveWasteKw = state.totalWasteKw,
                    liveBaselineKw = state.totalBaselineKw,
                )
            }
        }

        // Live Classrooms Header
        item {
            SectionHeader(
                title = "Classroom breaker board",
                subtitle = "Flip off idle gear in empty rooms to earn Eco XP",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            )
        }

        // Classroom Cards
        items(visibleSnapshots, key = { it.classroom.id }) { snapshot ->
            val isExpanded = if (!userToggledExpansion && state.selectedClassroomId == null) {
                snapshot.classroom.id == defaultExpandedId
            } else {
                expandedRoomIds.contains(snapshot.classroom.id) || state.selectedClassroomId != null
            }

            ClassroomControlCard(
                snapshot = snapshot,
                tariffRate = state.settings.tariffRatePerKwh,
                expanded = isExpanded,
                onToggleExpand = {
                    val currentSet = if (!userToggledExpansion && defaultExpandedId != null) {
                        setOf(defaultExpandedId)
                    } else {
                        expandedRoomIds
                    }
                    userToggledExpansion = true
                    expandedRoomIds = if (currentSet.contains(snapshot.classroom.id)) {
                        currentSet - snapshot.classroom.id
                    } else {
                        currentSet + snapshot.classroom.id
                    }
                },
                onToggleOccupancy = { onToggleOccupancy(snapshot.classroom) },
                onToggleCircuit = { circuit -> onToggleCircuit(circuit, snapshot.classroom) },
                onSnipeAll = { onSnipeAllInRoom(snapshot) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun HeroStatusBanner(
    state: WattSenseUiState,
    onJumpToAlerts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val baseBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val softGlow = primary.copy(alpha = 0.08f)
    val sageGlow = secondary.copy(alpha = 0.09f)

    Surface(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = baseBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(softGlow, baseBg.copy(alpha = 0f)),
                            center = Offset(size.width * 0.92f, size.height * 0.1f),
                            radius = size.width * 0.7f,
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(sageGlow, baseBg.copy(alpha = 0f)),
                            center = Offset(size.width * 0.05f, size.height * 0.95f),
                            radius = size.width * 0.6f,
                        )
                    )
                }
                .padding(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadge(
                        text = "Sample telemetry • live controls",
                        tone = BadgeTone.NEUTRAL,
                        icon = Icons.Outlined.Sensors,
                    )
                    StatusBadge(
                        text = "LVL ${state.ecoLevel} • ${state.ecoRankTitle}",
                        tone = BadgeTone.SUCCESS,
                        icon = Icons.Rounded.Bolt,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val headline = if (state.totalWasteKw >= 2.0) {
                        "Whoa — ${String.format(Locale.US, "%.1f kW", state.totalWasteKw)} is leaking into empty rooms!"
                    } else if (state.totalWasteKw >= 0.3) {
                        "Almost spotless. Just a few sneaky standby leaks left."
                    } else {
                        "Campus is running crisp & green. Zero power gremlins!"
                    }
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = state.settings.schoolName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // XP Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Eco Patrol XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${state.settings.ecoXp} XP • ${state.settings.patrolStreakDays}-day streak",
                            style = MonoTextStyles.Small,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { state.ecoLevelProgress },
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                }

                if (state.openAlertCount > 0) {
                    Button(
                        onClick = onJumpToAlerts,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("hero_review_alerts_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hunt ${state.openAlertCount} open waste alerts",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassroomControlCard(
    snapshot: ClassroomSnapshot,
    tariffRate: Double,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleOccupancy: () -> Unit,
    onToggleCircuit: (CircuitEntity) -> Unit,
    onSnipeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val room = snapshot.classroom
    val badgeTone = when (snapshot.moodRank) {
        RoomHealth.CRITICAL -> BadgeTone.ERROR
        RoomHealth.DRIFT -> BadgeTone.WARNING
        RoomHealth.OPTIMAL -> BadgeTone.SUCCESS
    }
    val barColor = when (snapshot.moodRank) {
        RoomHealth.CRITICAL -> MaterialTheme.colorScheme.error
        RoomHealth.DRIFT -> LocalWattSenseColors.current.warning
        RoomHealth.OPTIMAL -> MaterialTheme.colorScheme.secondary
    }
    val maxKw = maxOf(snapshot.baselineKw * 2.2, snapshot.liveKw, 2.0)
    val loadFraction = (snapshot.liveKw / maxKw).toFloat().coerceIn(0.03f, 1f)

    WattCard(
        borderColor = if (snapshot.moodRank == RoomHealth.CRITICAL) {
            MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        modifier = modifier.testTag("room_card_${room.code}"),
    ) {
        // Header row (clickable to expand/collapse)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onToggleExpand() }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when (snapshot.moodRank) {
                    RoomHealth.CRITICAL -> MaterialTheme.colorScheme.errorContainer
                    RoomHealth.DRIFT -> LocalWattSenseColors.current.warningContainer
                    RoomHealth.OPTIMAL -> MaterialTheme.colorScheme.secondaryContainer
                },
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = room.code,
                        style = MonoTextStyles.Medium.copy(fontWeight = FontWeight.Bold),
                        color = when (snapshot.moodRank) {
                            RoomHealth.CRITICAL -> MaterialTheme.colorScheme.onErrorContainer
                            RoomHealth.DRIFT -> LocalWattSenseColors.current.onWarningContainer
                            RoomHealth.OPTIMAL -> MaterialTheme.colorScheme.onSecondaryContainer
                        },
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = room.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${room.wing} • ${room.roomType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format(Locale.US, "%.2f kW", snapshot.liveKw),
                    style = MonoTextStyles.Medium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (snapshot.wasteKw >= 0.25) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                )
                StatusBadge(text = snapshot.moodLabel, tone = badgeTone)
            }

            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Collapse room" else "Expand room",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Load bar vs baseline
        LinearProgressIndicator(
            progress = { loadFraction },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Occupancy Toggle + Quick Eco Sweep Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = if (room.isOccupied) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable { onToggleOccupancy() }
                    .testTag("occupancy_toggle_${room.code}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (room.isOccupied) Icons.Outlined.Groups else Icons.Outlined.MeetingRoom,
                        contentDescription = null,
                        tint = if (room.isOccupied) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (room.isOccupied) "In session" else "Empty room",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (room.isOccupied) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            if (snapshot.wasteWatts >= 200 && !room.isOccupied) {
                TextButton(
                    onClick = onSnipeAll,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("snipe_all_${room.code}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CleaningServices,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Eco sweep",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else {
                Text(
                    text = if (snapshot.wasteKw > 0.1) {
                        String.format(Locale.US, "+%.2f kW • $%.2f/d", snapshot.wasteKw, snapshot.dailyWasteCost)
                    } else {
                        String.format(Locale.US, "Base %.2f kW", snapshot.baselineKw)
                    },
                    style = MonoTextStyles.Small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Expandable circuit switches
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                snapshot.circuits.forEachIndexed { idx, circuit ->
                    val isWasteCircuit = circuit.isOn && !room.isOccupied && !circuit.isEssentialWhenEmpty
                    val hourlyCost = (circuit.watts / 1000.0) * tariffRate

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isWasteCircuit) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.surfaceContainerLow
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = categoryIcon(circuit.category),
                                contentDescription = null,
                                tint = if (isWasteCircuit) MaterialTheme.colorScheme.error
                                else if (circuit.isOn) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = circuit.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (circuit.isEssentialWhenEmpty) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = "Essential load",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (isWasteCircuit) {
                                    String.format(Locale.US, "%dW • wasting $%.2f/hr", circuit.watts, hourlyCost)
                                } else if (circuit.isOn) {
                                    "${circuit.watts}W • ${circuit.quirkyNote}"
                                } else {
                                    "Off • ${circuit.watts}W saved"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isWasteCircuit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Switch(
                            checked = circuit.isOn,
                            onCheckedChange = { onToggleCircuit(circuit) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = if (isWasteCircuit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            ),
                            modifier = Modifier.testTag("circuit_switch_${room.code}_${idx}"),
                        )
                    }
                    if (idx < snapshot.circuits.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
                    }
                }

                if (snapshot.circuits.all { !it.isOn || it.isEssentialWhenEmpty }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Clean sweep! Only essential equipment left running.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}
