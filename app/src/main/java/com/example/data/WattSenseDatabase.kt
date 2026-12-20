package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClassroomEntity::class,
        CircuitEntity::class,
        WasteAlertEntity::class,
        AuditLogEntity::class,
        SchoolSettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class WattSenseDatabase : RoomDatabase() {
    abstract fun wattSenseDao(): WattSenseDao

    companion object {
        @Volatile
        private var INSTANCE: WattSenseDatabase? = null

        fun getInstance(context: Context): WattSenseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WattSenseDatabase::class.java,
                    "wattsense_classroom.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
