package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAlert
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.SensorsOff
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ClassroomEntity
import com.example.ui.WattSenseUiState
import com.example.ui.components.BadgeTone
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.WattCard
import com.example.ui.theme.MonoTextStyles
import java.util.Locale

private val spotterDevices = listOf(
    "AC / Cooling",
    "Lights",
    "Projector",
    "Ceiling Fans",
    "Lab PCs",
    "Window Open + AC",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatrolScreen(
    state: WattSenseUiState,
    onLogPatrolSpot: (ClassroomEntity, List<String>, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val lightSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    }

    var luxValue by remember { mutableFloatStateOf(-1f) }
    var sensorActive by remember { mutableStateOf(false) }

    DisposableEffect(sensorManager, lightSensor) {
        if (sensorManager != null && lightSensor != null) {
            sensorActive = true
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event?.values?.firstOrNull()?.let { luxValue = it }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
            onDispose { sensorManager.unregisterListener(listener) }
        } else {
            sensorActive = false
            onDispose { }
        }
    }

    var selectedRoomId by remember(state.snapshots) {
        mutableStateOf(state.snapshots.firstOrNull()?.classroom?.id)
    }
    var selectedDevices by remember { mutableStateOf(setOf("Lights", "Projector")) }
    var note by remember { mutableStateOf("") }

    val selectedRoom = state.snapshots.firstOrNull { it.classroom.id == selectedRoomId }?.classroom
        ?: state.snapshots.firstOrNull()?.classroom

    val leaderboard = remember(state.snapshots) {
        state.snapshots.sortedByDescending { it.ecoScore }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("patrol_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Classroom patrol & spotter",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Check room daylight live, log sneaky energy hogs, and climb the eco leaderboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Real Hardware Ambient Light Sensor Card
        item {
            WattCard(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (sensorActive) Icons.Outlined.WbSunny else Icons.Outlined.SensorsOff,
                            contentDescription = null,
                            tint = if (sensorActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "Daylight Lux Check",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    StatusBadge(
                        text = if (sensorActive) "Live Sensor" else "No Hardware Lux",
                        tone = if (sensorActive) BadgeTone.SUCCESS else BadgeTone.NEUTRAL,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (sensorActive && luxValue >= 0f) {
                    val progress = (luxValue / 800f).coerceIn(0.02f, 1f)
                    val verdict = when {
                        luxValue >= 450f -> "Plenty of natural daylight! Flip overhead lights OFF and save ~320W."
                        luxValue >= 200f -> "Decent ambient glow. Outer window row lights can stay OFF."
                        else -> "Cozy dim room — keep LEDs on only while students are inside."
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.0f lux", luxValue),
                            style = MonoTextStyles.Large,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Target: 450+ lux",
                            style = MonoTextStyles.Small,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (luxValue >= 450f) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = verdict,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = if (sensorActive) {
                            "Waiting for first ambient light reading from your device sensor..."
                        } else {
                            "This device doesn't expose an ambient light sensor. Rule of thumb: if you can read a notebook clearly without squinting near the window, switch off the inner light bank (~320W saved)!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Quick Energy Waste Spotter Form
        item {
            WattCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "Spot & log waste (+30 XP)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Saw gear humming in an empty classroom? Flag it to Alert Center.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Which room?",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.snapshots.forEach { snap ->
                        val isSel = selectedRoom?.id == snap.classroom.id
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedRoomId = snap.classroom.id },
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
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "What was left on?",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    spotterDevices.forEach { device ->
                        val checked = selectedDevices.contains(device)
                        FilterChip(
                            selected = checked,
                            onClick = {
                                selectedDevices = if (checked) selectedDevices - device else selectedDevices + device
                            },
                            label = { Text(device, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                            modifier = Modifier.testTag("spot_device_${device.replace(" ", "_")}"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Quick clue (optional)") },
                    placeholder = { Text("e.g., Back window cracked open while AC ran") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patrol_note_input"),
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        selectedRoom?.let { room ->
                            onLogPatrolSpot(room, selectedDevices.toList(), note.trim())
                            note = ""
                        }
                    },
                    enabled = selectedRoom != null && selectedDevices.isNotEmpty(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("log_patrol_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddAlert,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Log waste alert & claim +30 XP",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        // Eco Leaderboard
        item {
            SectionHeader(
                title = "Classroom eco leaderboard",
                subtitle = "Friendly rivalry: turn off idle circuits to boost a room's score",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            )
        }

        item {
            WattCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
            ) {
                leaderboard.forEachIndexed { idx, snap ->
                    val tone = when {
                        snap.ecoScore >= 85 -> BadgeTone.SUCCESS
                        snap.ecoScore >= 55 -> BadgeTone.WARNING
                        else -> BadgeTone.ERROR
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (idx == 0) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (idx == 0) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "First place",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MonoTextStyles.Small.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Room ${snap.classroom.code} • ${snap.classroom.name}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = snap.ecoBadge,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        StatusBadge(text = "${snap.ecoScore}/100", tone = tone)
                    }
                    if (idx < leaderboard.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
