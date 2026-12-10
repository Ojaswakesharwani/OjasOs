package com.ojasos.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.ojasos.app.data.local.db.OjasOsDatabase
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toPath

fun createOjasOsDatabase(context: Context): OjasOsDatabase {
    val dbFile = context.getDatabasePath("ojasos.db")
    return Room.databaseBuilder<OjasOsDatabase>(
        context = context.applicationContext,
        name = dbFile.absolutePath
    )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}

fun createSettingsDataStore(context: Context): DataStore<Preferences> {
    return PreferenceDataStoreFactory.createWithPath(
        produceFile = { context.filesDir.resolve("ojasos_settings.preferences_pb").absolutePath.toPath() }
    )
}
