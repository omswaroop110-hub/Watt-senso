package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WattSenseDao {
    @Query("SELECT * FROM classrooms ORDER BY code ASC")
    fun observeClassrooms(): Flow<List<ClassroomEntity>>

    @Query("SELECT COUNT(*) FROM classrooms")
    suspend fun classroomCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassroom(classroom: ClassroomEntity): Long

    @Query("UPDATE classrooms SET isOccupied = :isOccupied WHERE id = :classroomId")
    suspend fun updateClassroomOccupancy(classroomId: Long, isOccupied: Boolean)

    @Query("SELECT * FROM circuits ORDER BY classroomId ASC, watts DESC")
    fun observeCircuits(): Flow<List<CircuitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCircuits(circuits: List<CircuitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCircuit(circuit: CircuitEntity): Long

    @Query("UPDATE circuits SET isOn = :isOn WHERE id = :circuitId")
    suspend fun updateCircuitPower(circuitId: Long, isOn: Boolean)

    @Query("UPDATE circuits SET isOn = 0 WHERE classroomId = :classroomId AND isEssentialWhenEmpty = 0")
    suspend fun shutdownNonEssentialInRoom(classroomId: Long)

    @Query("SELECT * FROM circuits WHERE id = :circuitId LIMIT 1")
    suspend fun getCircuitById(circuitId: Long): CircuitEntity?

    @Query("SELECT * FROM classrooms WHERE id = :classroomId LIMIT 1")
    suspend fun getClassroomById(classroomId: Long): ClassroomEntity?

    @Query("SELECT * FROM waste_alerts ORDER BY CASE status WHEN 'OPEN' THEN 0 WHEN 'SNOOZED' THEN 1 ELSE 2 END, excessKw DESC")
    fun observeAlerts(): Flow<List<WasteAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<WasteAlertEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: WasteAlertEntity): Long

    @Query("UPDATE waste_alerts SET status = :status WHERE id = :alertId")
    suspend fun updateAlertStatus(alertId: Long, status: String)

    @Query("UPDATE waste_alerts SET status = 'RESOLVED' WHERE circuitId = :circuitId AND status != 'RESOLVED'")
    suspend fun resolveAlertsForCircuit(circuitId: Long)

    @Query("SELECT * FROM waste_alerts WHERE id = :alertId LIMIT 1")
    suspend fun getAlertById(alertId: Long): WasteAlertEntity?

    @Query("SELECT * FROM audit_logs ORDER BY timestampMillis DESC")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity): Long

    @Query("SELECT * FROM school_settings WHERE id = 1")
    fun observeSettings(): Flow<SchoolSettingsEntity?>

    @Query("SELECT * FROM school_settings WHERE id = 1")
    suspend fun getSettings(): SchoolSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: SchoolSettingsEntity)

    @Query("UPDATE school_settings SET ecoXp = ecoXp + :delta WHERE id = 1")
    suspend fun addEcoXp(delta: Int)

    @Query("UPDATE school_settings SET tariffRatePerKwh = :rate, schoolName = :schoolName WHERE id = 1")
    suspend fun updateTariffAndSchool(rate: Double, schoolName: String)

    @Query("UPDATE school_settings SET darkModeMode = :mode WHERE id = 1")
    suspend fun updateDarkMode(mode: Int)

    @Query("DELETE FROM classrooms")
    suspend fun clearClassrooms()

    @Query("DELETE FROM waste_alerts")
    suspend fun clearAlerts()

    @Query("DELETE FROM audit_logs")
    suspend fun clearAuditLogs()
}
