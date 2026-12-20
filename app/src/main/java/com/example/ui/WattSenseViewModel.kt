package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AuditLogEntity
import com.example.data.CircuitEntity
import com.example.data.ClassroomEntity
import com.example.data.SchoolSettingsEntity
import com.example.data.WasteAlertEntity
import com.example.data.WattSenseRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

enum class AppTab(val label: String) {
    LIVE("Live"),
    ALERTS("Alerts"),
    PATROL("Patrol"),
    REPORTS("Reports"),
}

enum class AlertFilter(val label: String) {
    ALL("All"),
    CRITICAL("Critical"),
    DRIFT("Idle Drift"),
    RESOLVED("Sniped"),
}

enum class ReportPeriod(val label: String) {
    DEC("Dec 2026"),
    NOV("Nov 2026"),
    SEMESTER("Semester"),
}

enum class TimeWindow(val label: String) {
    HOURS_24("24 Hours"),
    DAYS_7("7 Days"),
    DAYS_30("30 Days"),
}

data class ClassroomSnapshot(
    val classroom: ClassroomEntity,
    val circuits: List<CircuitEntity>,
    val liveKw: Double,
    val baselineKw: Double,
    val wasteKw: Double,
    val wasteWatts: Int,
    val dailyWasteCost: Double,
    val moodLabel: String,
    val moodRank: RoomHealth,
    val ecoScore: Int,
    val ecoBadge: String,
)

enum class RoomHealth {
    CRITICAL,
    DRIFT,
    OPTIMAL,
}

data class WattSenseUiState(
    val isLoading: Boolean = true,
    val settings: SchoolSettingsEntity = SchoolSettingsEntity(),
    val selectedTab: AppTab = AppTab.LIVE,
    val selectedClassroomId: Long? = null,
    val selectedTimeWindow: TimeWindow = TimeWindow.HOURS_24,
    val selectedAlertFilter: AlertFilter = AlertFilter.ALL,
    val selectedReportPeriod: ReportPeriod = ReportPeriod.DEC,
    val snapshots: List<ClassroomSnapshot> = emptyList(),
    val alerts: List<WasteAlertEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val openAlertCount: Int = 0,
    val totalLiveKw: Double = 0.0,
    val totalBaselineKw: Double = 0.0,
    val totalWasteKw: Double = 0.0,
    val wasteHourlyCost: Double = 0.0,
    val wastedTodayKwh: Double = 0.0,
    val wastedTodayCost: Double = 0.0,
    val savedMtdKwh: Double = 0.0,
    val savedMtdCost: Double = 0.0,
    val co2AvoidedKg: Double = 0.0,
    val ecoRankTitle: String = "Eco Scout",
    val ecoLevel: Int = 1,
    val ecoLevelProgress: Float = 0.4f,
    val isSetupOpen: Boolean = false,
    val errorMessage: String? = null,
)

class WattSenseViewModel(private val repository: WattSenseRepository) : ViewModel() {

    private val selectedTab = MutableStateFlow(AppTab.LIVE)
    private val selectedClassroomId = MutableStateFlow<Long?>(null)
    private val selectedTimeWindow = MutableStateFlow(TimeWindow.HOURS_24)
    private val selectedAlertFilter = MutableStateFlow(AlertFilter.ALL)
    private val selectedReportPeriod = MutableStateFlow(ReportPeriod.DEC)
    private val isSetupOpen = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
                .onFailure { errorMessage.value = "Could not load classroom data. Please retry." }
        }
    }

    private val uiControlsFlow = combine(
        selectedTab,
        selectedClassroomId,
        selectedTimeWindow,
        selectedAlertFilter,
        selectedReportPeriod,
    ) { tab, roomId, window, alertFilter, reportPeriod ->
        UiControls(tab, roomId, window, alertFilter, reportPeriod)
    }

    private val dbFlow = combine(
        repository.classrooms,
        repository.circuits,
        repository.alerts,
        repository.auditLogs,
        repository.settings,
    ) { classrooms, circuits, alerts, logs, settings ->
        DbBundle(classrooms, circuits, alerts, logs, settings ?: SchoolSettingsEntity())
    }

    val uiState: StateFlow<WattSenseUiState> = combine(
        dbFlow,
        uiControlsFlow,
        isSetupOpen,
        errorMessage,
    ) { db, controls, setupOpen, err ->
        val tariff = db.settings.tariffRatePerKwh
        val circuitsByRoom = db.circuits.groupBy { it.classroomId }

        val snapshots = db.classrooms.map { room ->
            val roomCircuits = circuitsByRoom[room.id].orEmpty()
            val liveWatts = roomCircuits.sumOf { if (it.isOn) it.watts else 0 }
            val liveKw = liveWatts / 1000.0
            val baselineKw = if (room.isOccupied) room.baselineOccupiedKw else room.baselineEmptyKw
            val wasteKw = (liveKw - baselineKw).coerceAtLeast(0.0)
            val nonEssentialOnWatts = if (!room.isOccupied) {
                roomCircuits.filter { it.isOn && !it.isEssentialWhenEmpty }.sumOf { it.watts }
            } else {
                ((wasteKw * 1000.0).toInt()).coerceAtLeast(0)
            }
            val actualWasteKw = if (!room.isOccupied) {
                (nonEssentialOnWatts / 1000.0).coerceAtLeast(wasteKw)
            } else {
                wasteKw
            }
            val health = when {
                actualWasteKw >= 1.0 -> RoomHealth.CRITICAL
                actualWasteKw >= 0.22 -> RoomHealth.DRIFT
                else -> RoomHealth.OPTIMAL
            }
            val moodLabel = when (health) {
                RoomHealth.CRITICAL -> if (!room.isOccupied) "Power Gremlin!" else "Peak Overload"
                RoomHealth.DRIFT -> "Idle Drift"
                RoomHealth.OPTIMAL -> if (room.isOccupied) "Volt Legend" else "Sleep Mode"
            }
            val ecoScore = (100 - (actualWasteKw * 28).toInt()).coerceIn(18, 100)
            val ecoBadge = when {
                ecoScore >= 88 -> "Volt Legend"
                ecoScore >= 70 -> "Grid Guardian"
                ecoScore >= 45 -> "Watt Rookie"
                else -> "Power Hog"
            }
            ClassroomSnapshot(
                classroom = room,
                circuits = roomCircuits,
                liveKw = liveKw,
                baselineKw = baselineKw,
                wasteKw = actualWasteKw,
                wasteWatts = (actualWasteKw * 1000).toInt(),
                dailyWasteCost = actualWasteKw * 5.0 * tariff,
                moodLabel = moodLabel,
                moodRank = health,
                ecoScore = ecoScore,
                ecoBadge = ecoBadge,
            )
        }

        val scopedSnapshots = if (controls.classroomId != null) {
            snapshots.filter { it.classroom.id == controls.classroomId }
        } else {
            snapshots
        }

        val totalLiveKw = scopedSnapshots.sumOf { it.liveKw }
        val totalBaselineKw = scopedSnapshots.sumOf { it.baselineKw }
        val totalWasteKw = scopedSnapshots.sumOf { it.wasteKw }
        val wasteHourlyCost = totalWasteKw * tariff

        val windowMultiplier = when (controls.timeWindow) {
            TimeWindow.HOURS_24 -> 1.0
            TimeWindow.DAYS_7 -> 5.0
            TimeWindow.DAYS_30 -> 22.0
        }
        val wastedTodayKwh = (totalWasteKw * 4.5) * windowMultiplier
        val wastedTodayCost = wastedTodayKwh * tariff

        val baseSavedKwh = db.auditLogs.sumOf { it.kwhSaved }
        val savedMtdKwh = when (controls.reportPeriod) {
            ReportPeriod.DEC -> baseSavedKwh
            ReportPeriod.NOV -> (baseSavedKwh * 0.78).coerceAtLeast(110.0)
            ReportPeriod.SEMESTER -> (baseSavedKwh * 3.4).coerceAtLeast(480.0)
        }
        val savedMtdCost = savedMtdKwh * tariff
        val co2AvoidedKg = savedMtdKwh * 0.42

        val xp = db.settings.ecoXp
        val level = (xp / 150) + 1
        val levelProgress = ((xp % 150) / 150f).coerceIn(0f, 1f)
        val rankTitle = when {
            level >= 5 -> "Grid Grandmaster"
            level >= 4 -> "Eco Ninja"
            level >= 3 -> "Volt Captain"
            level >= 2 -> "Eco Scout"
            else -> "Watt Rookie"
        }

        val openAlerts = db.alerts.count { it.status == "OPEN" }

        WattSenseUiState(
            isLoading = db.classrooms.isEmpty() && err == null,
            settings = db.settings,
            selectedTab = controls.tab,
            selectedClassroomId = controls.classroomId,
            selectedTimeWindow = controls.timeWindow,
            selectedAlertFilter = controls.alertFilter,
            selectedReportPeriod = controls.reportPeriod,
            snapshots = snapshots,
            alerts = db.alerts,
            auditLogs = db.auditLogs,
            openAlertCount = openAlerts,
            totalLiveKw = totalLiveKw,
            totalBaselineKw = totalBaselineKw,
            totalWasteKw = totalWasteKw,
            wasteHourlyCost = wasteHourlyCost,
            wastedTodayKwh = wastedTodayKwh,
            wastedTodayCost = wastedTodayCost,
            savedMtdKwh = savedMtdKwh,
            savedMtdCost = savedMtdCost,
            co2AvoidedKg = co2AvoidedKg,
            ecoRankTitle = rankTitle,
            ecoLevel = level,
            ecoLevelProgress = levelProgress,
            isSetupOpen = setupOpen,
            errorMessage = err,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WattSenseUiState(),
    )

    fun selectTab(tab: AppTab) {
        selectedTab.value = tab
    }

    fun selectClassroom(classroomId: Long?) {
        selectedClassroomId.value = classroomId
    }

    fun selectTimeWindow(window: TimeWindow) {
        selectedTimeWindow.value = window
    }

    fun selectAlertFilter(filter: AlertFilter) {
        selectedAlertFilter.value = filter
    }

    fun selectReportPeriod(period: ReportPeriod) {
        selectedReportPeriod.value = period
    }

    fun setSetupOpen(open: Boolean) {
        isSetupOpen.value = open
    }

    fun retryLoad() {
        errorMessage.value = null
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
                .onFailure { errorMessage.value = "Still unable to load local database." }
        }
    }

    fun toggleCircuit(circuit: CircuitEntity, classroom: ClassroomEntity) {
        val tariff = uiState.value.settings.tariffRatePerKwh
        viewModelScope.launch {
            val outcome = repository.toggleCircuit(circuit, classroom, tariff)
            if (outcome.wasWasteSniped) {
                val perHr = String.format(Locale.US, "$%.2f/hr", outcome.costPerHour)
                _toastEvents.tryEmit("Sniped! ${circuit.name} off — saved $perHr (+${outcome.xpEarned} XP)")
            } else {
                val stateLabel = if (circuit.isOn) "off" else "on"
                _toastEvents.tryEmit("${circuit.name} switched $stateLabel in Room ${classroom.code}")
            }
        }
    }

    fun toggleOccupancy(classroom: ClassroomEntity) {
        viewModelScope.launch {
            repository.toggleOccupancy(classroom)
            val next = if (classroom.isOccupied) "empty" else "in session"
            _toastEvents.tryEmit("Room ${classroom.code} marked $next")
        }
    }

    fun snipeAllInRoom(snapshot: ClassroomSnapshot) {
        val tariff = uiState.value.settings.tariffRatePerKwh
        viewModelScope.launch {
            val xp = repository.snipeAllInRoom(snapshot.classroom, snapshot.wasteWatts, tariff)
            if (xp > 0) {
                _toastEvents.tryEmit("Room ${snapshot.classroom.code} eco-swept! +$xp XP")
            } else {
                _toastEvents.tryEmit("Room ${snapshot.classroom.code} is already chill & lean")
            }
        }
    }

    fun resolveAlert(alert: WasteAlertEntity) {
        val tariff = uiState.value.settings.tariffRatePerKwh
        viewModelScope.launch {
            repository.resolveAlert(alert, tariff)
            val xp = if (alert.severity == "CRITICAL") 35 else 20
            _toastEvents.tryEmit("Circuit sniped! ${alert.classroomLabel} fixed (+$xp XP)")
        }
    }

    fun snoozeAlert(alert: WasteAlertEntity) {
        viewModelScope.launch {
            repository.snoozeAlert(alert.id)
            _toastEvents.tryEmit("Snoozed for 24h: ${alert.title}")
        }
    }

    fun reopenAlert(alert: WasteAlertEntity) {
        viewModelScope.launch {
            repository.reopenAlert(alert.id)
            _toastEvents.tryEmit("Alert reopened: ${alert.title}")
        }
    }

    fun logPatrolSpot(classroom: ClassroomEntity, devices: List<String>, note: String) {
        if (devices.isEmpty()) {
            _toastEvents.tryEmit("Pick at least one device left running first")
            return
        }
        val tariff = uiState.value.settings.tariffRatePerKwh
        viewModelScope.launch {
            val xp = repository.logPatrolSpot(classroom, devices, note, tariff)
            _toastEvents.tryEmit("Patrol spot logged for Room ${classroom.code}! +$xp XP")
        }
    }

    fun addClassroom(code: String, name: String, wing: String, roomType: String) {
        if (code.isBlank() || name.isBlank()) {
            _toastEvents.tryEmit("Enter both room number and name")
            return
        }
        viewModelScope.launch {
            repository.addClassroom(code, name, wing, roomType)
            _toastEvents.tryEmit("Added Room ${code.trim().uppercase(Locale.getDefault())} to campus")
        }
    }

    fun updateTariffAndSchool(rateText: String, schoolName: String) {
        val parsed = rateText.toDoubleOrNull()
        if (parsed == null || parsed <= 0.0) {
            _toastEvents.tryEmit("Enter a valid tariff like 0.16")
            return
        }
        viewModelScope.launch {
            repository.updateTariffAndSchool(parsed, schoolName)
            _toastEvents.tryEmit("Updated school profile & $${String.format(Locale.US, "%.2f", parsed)}/kWh rate")
        }
    }

    fun updateDarkMode(mode: Int) {
        viewModelScope.launch {
            repository.updateDarkMode(mode)
        }
    }

    fun resetSampleCampus() {
        viewModelScope.launch {
            selectedClassroomId.value = null
            repository.resetToSampleCampus()
            _toastEvents.tryEmit("Campus telemetry reset to fresh demo state")
        }
    }

    private data class UiControls(
        val tab: AppTab,
        val classroomId: Long?,
        val timeWindow: TimeWindow,
        val alertFilter: AlertFilter,
        val reportPeriod: ReportPeriod,
    )

    private data class DbBundle(
        val classrooms: List<ClassroomEntity>,
        val circuits: List<CircuitEntity>,
        val alerts: List<WasteAlertEntity>,
        val auditLogs: List<AuditLogEntity>,
        val settings: SchoolSettingsEntity,
    )

    class Factory(private val repository: WattSenseRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WattSenseViewModel(repository) as T
        }
    }
}
