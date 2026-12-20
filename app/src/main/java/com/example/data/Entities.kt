package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "classrooms")
data class ClassroomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val wing: String,
    val roomType: String, // "Standard", "Lab", "Studio", "Hall"
    val isOccupied: Boolean,
    val baselineOccupiedKw: Double,
    val baselineEmptyKw: Double,
    val floorAreaSqFt: Int,
    val mascotTag: String,
)

@Entity(
    tableName = "circuits",
    foreignKeys = [
        ForeignKey(
            entity = ClassroomEntity::class,
            parentColumns = ["id"],
            childColumns = ["classroomId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("classroomId")],
)
data class CircuitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val name: String,
    val category: String, // "HVAC", "LIGHTING", "DISPLAY", "COMPUTING", "APPLIANCE"
    val watts: Int,
    val standbyWatts: Int,
    val isOn: Boolean,
    val isEssentialWhenEmpty: Boolean,
    val quirkyNote: String,
)

@Entity(tableName = "waste_alerts")
data class WasteAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val circuitId: Long?,
    val classroomLabel: String,
    val title: String,
    val description: String,
    val recommendedFix: String,
    val severity: String, // "CRITICAL", "DRIFT"
    val status: String, // "OPEN", "SNOOZED", "RESOLVED"
    val excessKw: Double,
    val hoursRunningDaily: Double,
    val detectedTimeLabel: String,
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomLabel: String,
    val category: String,
    val actionTaken: String,
    val kwhSaved: Double,
    val costSaved: Double,
    val xpEarned: Int,
    val dateLabel: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "school_settings")
data class SchoolSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val schoolName: String = "Oakridge High • North Wing",
    val tariffRatePerKwh: Double = 0.16,
    val ecoXp: Int = 240,
    val patrolStreakDays: Int = 5,
    val darkModeMode: Int = 0, // 0 = System, 1 = Light, 2 = Dark
)
