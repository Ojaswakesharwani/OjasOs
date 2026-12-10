package com.ojasos.app.data.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters

@Database(
    entities = [
        TaskEntity::class,
        NightCallSessionEntity::class,
        EodReportEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
@ConstructedBy(OjasOsDatabaseConstructor::class)
abstract class OjasOsDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun nightCallSessionDao(): NightCallSessionDao
    abstract fun eodReportDao(): EodReportDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object OjasOsDatabaseConstructor : RoomDatabaseConstructor<OjasOsDatabase> {
    override fun initialize(): OjasOsDatabase
}
