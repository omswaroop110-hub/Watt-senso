package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WattSenseRepository(private val dao: WattSenseDao) {
    val classrooms: Flow<List<ClassroomEntity>> = dao.observeClassrooms()
    val circuits: Flow<List<CircuitEntity>> = dao.observeCircuits()
    val alerts: Flow<List<WasteAlertEntity>> = dao.observeAlerts()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()
    val settings: Flow<SchoolSettingsEntity?> = dao.observeSettings()

    suspend fun ensureSeeded() {
        if (dao.classroomCount() > 0 && dao.getSettings() != null) return
        seedSampleCampus()
    }

    suspend fun resetToSampleCampus() {
        dao.clearClassrooms()
        dao.clearAlerts()
        dao.clearAuditLogs()
        seedSampleCampus()
    }

    private suspend fun seedSampleCampus() {
        dao.upsertSettings(
            SchoolSettingsEntity(
                id = 1,
                schoolName = "Oakridge High • North Wing",
                tariffRatePerKwh = 0.16,
                ecoXp = 240,
                patrolStreakDays = 5,
                darkModeMode = 0,
            )
        )

        val r101 = dao.insertClassroom(
            ClassroomEntity(
                code = "101",
                name = "Math & Stats",
                wing = "North Wing",
                roomType = "Standard",
                isOccupied = false,
                baselineOccupiedKw = 1.2,
                baselineEmptyKw = 0.12,
                floorAreaSqFt = 780,
                mascotTag = "Lunch Break Drift",
            )
        )
        val r204 = dao.insertClassroom(
            ClassroomEntity(
                code = "204",
                name = "Bio Lab",
                wing = "Science Wing",
                roomType = "Lab",
                isOccupied = false,
                baselineOccupiedKw = 1.85,
                baselineEmptyKw = 0.22,
                floorAreaSqFt = 1120,
                mascotTag = "Power Gremlin",
            )
        )
        val r110 = dao.insertClassroom(
            ClassroomEntity(
                code = "110",
                name = "Computer Lab",
                wing = "North Wing",
                roomType = "Lab",
                isOccupied = false,
                baselineOccupiedKw = 2.8,
                baselineEmptyKw = 0.28,
                floorAreaSqFt = 1050,
                mascotTag = "Vampire Cluster",
            )
        )
        val r302 = dao.insertClassroom(
            ClassroomEntity(
                code = "302",
                name = "AV & Media Studio",
                wing = "Arts Wing",
                roomType = "Studio",
                isOccupied = true,
                baselineOccupiedKw = 1.75,
                baselineEmptyKw = 0.16,
                floorAreaSqFt = 920,
                mascotTag = "On Air",
            )
        )
        val rLib = dao.insertClassroom(
            ClassroomEntity(
                code = "LIB",
                name = "Reading Hall",
                wing = "Central Hall",
                roomType = "Hall",
                isOccupied = true,
                baselineOccupiedKw = 2.1,
                baselineEmptyKw = 0.18,
                floorAreaSqFt = 2100,
                mascotTag = "Volt Legend",
            )
        )

        val c101Proj = dao.insertCircuit(
            CircuitEntity(
                classroomId = r101,
                name = "Ceiling Projector",
                category = "DISPLAY",
                watts = 280,
                standbyWatts = 22,
                isOn = true,
                isEssentialWhenEmpty = false,
                quirkyNote = "Projecting a blue screen to 28 empty chairs.",
            )
        )
        val c101Lights = dao.insertCircuit(
            CircuitEntity(
                classroomId = r101,
                name = "Overhead LED Banks",
                category = "LIGHTING",
                watts = 320,
                standbyWatts = 0,
                isOn = true,
                isEssentialWhenEmpty = false,
                quirkyNote = "South windows are bright enough right now.",
            )
        )
        dao.insertCircuits(
            listOf(
                CircuitEntity(
                    classroomId = r101,
                    name = "Ceiling Fans (×4)",
                    category = "HVAC",
                    watts = 260,
                    standbyWatts = 0,
                    isOn = false,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Already spinning down cleanly.",
                ),
                CircuitEntity(
                    classroomId = r101,
                    name = "Smartboard Standby",
                    category = "DISPLAY",
                    watts = 45,
                    standbyWatts = 45,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Quiet vampire sip while asleep.",
                ),
            )
        )

        val c204Ac = dao.insertCircuit(
            CircuitEntity(
                classroomId = r204,
                name = "Split AC Unit",
                category = "HVAC",
                watts = 2200,
                standbyWatts = 15,
                isOn = true,
                isEssentialWhenEmpty = false,
                quirkyNote = "Freezing empty petri dishes since 11:45.",
            )
        )
        val c204Exhaust = dao.insertCircuit(
            CircuitEntity(
                classroomId = r204,
                name = "Fume Hood Fan",
                category = "HVAC",
                watts = 380,
                standbyWatts = 0,
                isOn = true,
                isEssentialWhenEmpty = false,
                quirkyNote = "Left on after morning titration lab.",
            )
        )
        dao.insertCircuits(
            listOf(
                CircuitEntity(
                    classroomId = r204,
                    name = "Fluorescent Lab Lights",
                    category = "LIGHTING",
                    watts = 440,
                    standbyWatts = 0,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Full brightness with zero humans inside.",
                ),
                CircuitEntity(
                    classroomId = r204,
                    name = "Specimen Fridge",
                    category = "APPLIANCE",
                    watts = 160,
                    standbyWatts = 160,
                    isOn = true,
                    isEssentialWhenEmpty = true,
                    quirkyNote = "Essential — keep the cultures cool!",
                ),
            )
        )

        val c110Pcs = dao.insertCircuit(
            CircuitEntity(
                classroomId = r110,
                name = "Desktop PC Row (×18)",
                category = "COMPUTING",
                watts = 1480,
                standbyWatts = 120,
                isOn = true,
                isEssentialWhenEmpty = false,
                quirkyNote = "18 towers humming wallpapers with no logins.",
            )
        )
        dao.insertCircuits(
            listOf(
                CircuitEntity(
                    classroomId = r110,
                    name = "Lab Split AC",
                    category = "HVAC",
                    watts = 1950,
                    standbyWatts = 15,
                    isOn = false,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Resting peacefully between periods.",
                ),
                CircuitEntity(
                    classroomId = r110,
                    name = "Chromebook Cart",
                    category = "COMPUTING",
                    watts = 310,
                    standbyWatts = 35,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Fully charged since 09:30, still sipping.",
                ),
                CircuitEntity(
                    classroomId = r110,
                    name = "LED Track Lights",
                    category = "LIGHTING",
                    watts = 340,
                    standbyWatts = 0,
                    isOn = false,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Switched off at break bell.",
                ),
            )
        )

        dao.insertCircuits(
            listOf(
                CircuitEntity(
                    classroomId = r302,
                    name = "Studio Split AC",
                    category = "HVAC",
                    watts = 1600,
                    standbyWatts = 15,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Keeping the edit bay comfortable during class.",
                ),
                CircuitEntity(
                    classroomId = r302,
                    name = "Smart Display & Rig",
                    category = "DISPLAY",
                    watts = 380,
                    standbyWatts = 28,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Active filming session in progress.",
                ),
                CircuitEntity(
                    classroomId = r302,
                    name = "Softbox Lighting",
                    category = "LIGHTING",
                    watts = 240,
                    standbyWatts = 0,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "LED panels dimmed to 60%.",
                ),
            )
        )

        dao.insertCircuits(
            listOf(
                CircuitEntity(
                    classroomId = rLib,
                    name = "Daylight-Dimmed LEDs",
                    category = "LIGHTING",
                    watts = 280,
                    standbyWatts = 0,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Auto-dimming with skylight sunshine.",
                ),
                CircuitEntity(
                    classroomId = rLib,
                    name = "Ceiling Fans (×6)",
                    category = "HVAC",
                    watts = 360,
                    standbyWatts = 0,
                    isOn = true,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Low breeze instead of blasting AC.",
                ),
                CircuitEntity(
                    classroomId = rLib,
                    name = "Water Cooler",
                    category = "APPLIANCE",
                    watts = 140,
                    standbyWatts = 140,
                    isOn = true,
                    isEssentialWhenEmpty = true,
                    quirkyNote = "Hydration hero — keep running during school hours.",
                ),
            )
        )

        dao.insertAlerts(
            listOf(
                WasteAlertEntity(
                    classroomId = r204,
                    circuitId = c204Ac,
                    classroomLabel = "Room 204 • Bio Lab",
                    title = "Split AC chilling an empty lab",
                    description = "AC Unit pulled 2.20 kW for 2.5 hrs after the morning lab dismissed with zero motion detected.",
                    recommendedFix = "Kill the AC circuit now and set the room thermostat to auto-eco after 12:00.",
                    severity = "CRITICAL",
                    status = "OPEN",
                    excessKw = 2.20,
                    hoursRunningDaily = 4.0,
                    detectedTimeLabel = "12:14",
                ),
                WasteAlertEntity(
                    classroomId = r110,
                    circuitId = c110Pcs,
                    classroomLabel = "Room 110 • Computer Lab",
                    title = "18 lab PCs awake on idle screens",
                    description = "Desktop row has stayed at 1.48 kW through lunch break instead of dropping into sleep mode.",
                    recommendedFix = "Shut down idle row now and enable 10-minute OS sleep policy across Row A–C.",
                    severity = "CRITICAL",
                    status = "OPEN",
                    excessKw = 1.48,
                    hoursRunningDaily = 3.5,
                    detectedTimeLabel = "12:08",
                ),
                WasteAlertEntity(
                    classroomId = r204,
                    circuitId = c204Exhaust,
                    classroomLabel = "Room 204 • Bio Lab",
                    title = "Fume hood fan left roaring",
                    description = "Exhaust blower ran steadily for 90 minutes past the scheduled experiment window.",
                    recommendedFix = "Switch off the hood fan once lab cleanup finishes.",
                    severity = "DRIFT",
                    status = "OPEN",
                    excessKw = 0.38,
                    hoursRunningDaily = 3.0,
                    detectedTimeLabel = "11:52",
                ),
                WasteAlertEntity(
                    classroomId = r101,
                    circuitId = c101Proj,
                    classroomLabel = "Room 101 • Math & Stats",
                    title = "Projector idling on blue screen",
                    description = "Ceiling projector drew 280W with no HDMI signal while the class moved to assembly.",
                    recommendedFix = "Tap power off and turn on the 15-min no-signal auto-shutoff.",
                    severity = "DRIFT",
                    status = "OPEN",
                    excessKw = 0.28,
                    hoursRunningDaily = 2.5,
                    detectedTimeLabel = "12:22",
                ),
                WasteAlertEntity(
                    classroomId = r101,
                    circuitId = c101Lights,
                    classroomLabel = "Room 101 • Math & Stats",
                    title = "Full lights on in sunny room",
                    description = "Overhead LED banks are at 100% while daylight from south windows exceeds 550 lux.",
                    recommendedFix = "Flip off the inner switch bank during bright afternoons.",
                    severity = "DRIFT",
                    status = "OPEN",
                    excessKw = 0.32,
                    hoursRunningDaily = 2.5,
                    detectedTimeLabel = "12:25",
                ),
            )
        )

        val now = System.currentTimeMillis()
        dao.insertAuditLogs(
            listOf(
                AuditLogEntity(
                    classroomLabel = "Library • Reading Hall",
                    category = "LIGHTING",
                    actionTaken = "Daylight dimming schedule verified",
                    kwhSaved = 42.6,
                    costSaved = 6.82,
                    xpEarned = 40,
                    dateLabel = "Dec 19",
                    timestampMillis = now - 86_400_000L,
                ),
                AuditLogEntity(
                    classroomLabel = "Room 302 • AV Studio",
                    category = "HVAC",
                    actionTaken = "Weekend AC setback enabled",
                    kwhSaved = 86.0,
                    costSaved = 13.76,
                    xpEarned = 55,
                    dateLabel = "Dec 17",
                    timestampMillis = now - 3 * 86_400_000L,
                ),
                AuditLogEntity(
                    classroomLabel = "Room 110 • Computer Lab",
                    category = "COMPUTING",
                    actionTaken = "Nightly monitor power-strip cutoff",
                    kwhSaved = 64.5,
                    costSaved = 10.32,
                    xpEarned = 45,
                    dateLabel = "Dec 14",
                    timestampMillis = now - 6 * 86_400_000L,
                ),
                AuditLogEntity(
                    classroomLabel = "Room 101 • Math & Stats",
                    category = "DISPLAY",
                    actionTaken = "Disabled overnight smartboard standby",
                    kwhSaved = 19.2,
                    costSaved = 3.07,
                    xpEarned = 30,
                    dateLabel = "Dec 11",
                    timestampMillis = now - 9 * 86_400_000L,
                ),
            )
        )
    }

    suspend fun toggleCircuit(circuit: CircuitEntity, classroom: ClassroomEntity, tariffRate: Double): CircuitToggleOutcome {
        val turningOff = circuit.isOn
        dao.updateCircuitPower(circuit.id, !turningOff)
        if (turningOff && !classroom.isOccupied && !circuit.isEssentialWhenEmpty) {
            val kwhSaved = (circuit.watts / 1000.0) * 2.5
            val costSaved = kwhSaved * tariffRate
            val xp = if (circuit.watts >= 1000) 35 else 20
            dao.resolveAlertsForCircuit(circuit.id)
            dao.addEcoXp(xp)
            dao.insertAuditLog(
                AuditLogEntity(
                    classroomLabel = "Room ${classroom.code} • ${classroom.name}",
                    category = circuit.category,
                    actionTaken = "Sniped ${circuit.name} in empty room",
                    kwhSaved = kwhSaved,
                    costSaved = costSaved,
                    xpEarned = xp,
                    dateLabel = todayLabel(),
                )
            )
            return CircuitToggleOutcome(
                wasWasteSniped = true,
                savedWatts = circuit.watts,
                xpEarned = xp,
                costPerHour = (circuit.watts / 1000.0) * tariffRate,
            )
        }
        return CircuitToggleOutcome(wasWasteSniped = false, savedWatts = 0, xpEarned = 0, costPerHour = 0.0)
    }

    suspend fun toggleOccupancy(classroom: ClassroomEntity) {
        dao.updateClassroomOccupancy(classroom.id, !classroom.isOccupied)
    }

    suspend fun snipeAllInRoom(classroom: ClassroomEntity, activeWasteWatts: Int, tariffRate: Double): Int {
        if (activeWasteWatts <= 0) return 0
        dao.shutdownNonEssentialInRoom(classroom.id)
        val kwhSaved = (activeWasteWatts / 1000.0) * 3.0
        val costSaved = kwhSaved * tariffRate
        val xp = 45
        dao.addEcoXp(xp)
        dao.insertAuditLog(
            AuditLogEntity(
                classroomLabel = "Room ${classroom.code} • ${classroom.name}",
                category = "HVAC",
                actionTaken = "Full room eco sweep (${activeWasteWatts}W cleared)",
                kwhSaved = kwhSaved,
                costSaved = costSaved,
                xpEarned = xp,
                dateLabel = todayLabel(),
            )
        )
        return xp
    }

    suspend fun resolveAlert(alert: WasteAlertEntity, tariffRate: Double) {
        dao.updateAlertStatus(alert.id, "RESOLVED")
        alert.circuitId?.let { dao.updateCircuitPower(it, false) }
        val kwhSaved = alert.excessKw * alert.hoursRunningDaily
        val costSaved = kwhSaved * tariffRate
        val xp = if (alert.severity == "CRITICAL") 35 else 20
        dao.addEcoXp(xp)
        dao.insertAuditLog(
            AuditLogEntity(
                classroomLabel = alert.classroomLabel,
                category = if (alert.title.contains("AC", true)) "HVAC" else if (alert.title.contains("PC", true)) "COMPUTING" else if (alert.title.contains("light", true)) "LIGHTING" else "DISPLAY",
                actionTaken = "Resolved: ${alert.title}",
                kwhSaved = kwhSaved,
                costSaved = costSaved,
                xpEarned = xp,
                dateLabel = todayLabel(),
            )
        )
    }

    suspend fun snoozeAlert(alertId: Long) {
        dao.updateAlertStatus(alertId, "SNOOZED")
    }

    suspend fun reopenAlert(alertId: Long) {
        dao.updateAlertStatus(alertId, "OPEN")
    }

    suspend fun logPatrolSpot(
        classroom: ClassroomEntity,
        spottedDevices: List<String>,
        note: String,
        tariffRate: Double,
    ): Int {
        val estimatedWatts = spottedDevices.sumOf { label ->
            when (label) {
                "AC / Cooling" -> 2100
                "Projector" -> 280
                "Lights" -> 340
                "Ceiling Fans" -> 260
                "Lab PCs" -> 1200
                "Window Open + AC" -> 900
                else -> 200
            }
        }.coerceAtLeast(200)
        val excessKw = estimatedWatts / 1000.0
        val severity = if (excessKw >= 1.0) "CRITICAL" else "DRIFT"
        val deviceList = spottedDevices.joinToString(", ").ifBlank { "Standby equipment" }
        val summary = if (note.isNotBlank()) "$deviceList — $note" else "Spotted running during patrol: $deviceList"
        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        dao.insertAlert(
            WasteAlertEntity(
                classroomId = classroom.id,
                circuitId = null,
                classroomLabel = "Room ${classroom.code} • ${classroom.name}",
                title = "Patrol catch: $deviceList",
                description = summary,
                recommendedFix = "Check Room ${classroom.code} switches and confirm eco schedule is active.",
                severity = severity,
                status = "OPEN",
                excessKw = excessKw,
                hoursRunningDaily = 2.5,
                detectedTimeLabel = nowTime,
            )
        )
        val xp = 30
        dao.addEcoXp(xp)
        dao.insertAuditLog(
            AuditLogEntity(
                classroomLabel = "Room ${classroom.code} • ${classroom.name}",
                category = "PATROL",
                actionTaken = "Logged patrol spot: $deviceList",
                kwhSaved = excessKw * 1.5,
                costSaved = excessKw * 1.5 * tariffRate,
                xpEarned = xp,
                dateLabel = todayLabel(),
            )
        )
        return xp
    }

    suspend fun addClassroom(code: String, name: String, wing: String, roomType: String) {
        val (occBase, emptyBase, area) = when (roomType) {
            "Lab" -> Triple(2.2, 0.25, 1080)
            "Studio" -> Triple(1.7, 0.16, 880)
            "Hall" -> Triple(2.4, 0.20, 1800)
            else -> Triple(1.2, 0.12, 760)
        }
        val roomId = dao.insertClassroom(
            ClassroomEntity(
                code = code.trim().uppercase(Locale.getDefault()),
                name = name.trim(),
                wing = wing.trim().ifBlank { "Main Wing" },
                roomType = roomType,
                isOccupied = false,
                baselineOccupiedKw = occBase,
                baselineEmptyKw = emptyBase,
                floorAreaSqFt = area,
                mascotTag = "Freshly Wired",
            )
        )
        val defaultCircuits = mutableListOf(
            CircuitEntity(
                classroomId = roomId,
                name = "Overhead LED Banks",
                category = "LIGHTING",
                watts = 320,
                standbyWatts = 0,
                isOn = false,
                isEssentialWhenEmpty = false,
                quirkyNote = "Ready for smart daylight checks.",
            ),
            CircuitEntity(
                classroomId = roomId,
                name = "Classroom Projector",
                category = "DISPLAY",
                watts = 280,
                standbyWatts = 20,
                isOn = false,
                isEssentialWhenEmpty = false,
                quirkyNote = "Auto-off recommended after class.",
            ),
            CircuitEntity(
                classroomId = roomId,
                name = if (roomType == "Lab") "Lab Split AC" else "Split AC Unit",
                category = "HVAC",
                watts = if (roomType == "Lab") 2100 else 1600,
                standbyWatts = 15,
                isOn = false,
                isEssentialWhenEmpty = false,
                quirkyNote = "Biggest energy lever in the room.",
            ),
        )
        if (roomType == "Lab") {
            defaultCircuits.add(
                CircuitEntity(
                    classroomId = roomId,
                    name = "Workstation Row",
                    category = "COMPUTING",
                    watts = 1100,
                    standbyWatts = 90,
                    isOn = false,
                    isEssentialWhenEmpty = false,
                    quirkyNote = "Put towers to sleep at lunch bell.",
                )
            )
        }
        dao.insertCircuits(defaultCircuits)
    }

    suspend fun updateTariffAndSchool(rate: Double, schoolName: String) {
        dao.updateTariffAndSchool(rate.coerceIn(0.04, 1.50), schoolName.trim().ifBlank { "Oakridge High" })
    }

    suspend fun updateDarkMode(mode: Int) {
        dao.updateDarkMode(mode)
    }

    private fun todayLabel(): String = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date())
}

data class CircuitToggleOutcome(
    val wasWasteSniped: Boolean,
    val savedWatts: Int,
    val xpEarned: Int,
    val costPerHour: Double,
)
