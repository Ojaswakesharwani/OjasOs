package com.ojasos.app.di

import com.ojasos.app.alarm.ExactCallAlarmScheduler
import com.ojasos.app.data.local.createOjasOsDatabase
import com.ojasos.app.data.local.createSettingsDataStore
import com.ojasos.app.data.local.db.OjasOsDatabase
import com.ojasos.app.platform.AndroidPermissionChecker
import com.ojasos.app.platform.CallScheduler
import com.ojasos.app.platform.HinglishTtsEngine
import com.ojasos.app.platform.PermissionChecker
import com.ojasos.app.tts.AndroidHinglishTtsEngine
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single { createOjasOsDatabase(androidContext()) }
    single { get<OjasOsDatabase>().taskDao() }
    single { get<OjasOsDatabase>().nightCallSessionDao() }
    single { get<OjasOsDatabase>().eodReportDao() }

    single { createSettingsDataStore(androidContext()) }

    single<HinglishTtsEngine> { AndroidHinglishTtsEngine(androidContext()) }
    single<CallScheduler> { ExactCallAlarmScheduler(androidContext()) }
    single<PermissionChecker> { AndroidPermissionChecker(androidContext()) }
}
