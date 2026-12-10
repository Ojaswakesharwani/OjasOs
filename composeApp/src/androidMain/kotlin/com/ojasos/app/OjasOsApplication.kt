package com.ojasos.app

import android.app.Application
import com.ojasos.app.di.androidModule
import com.ojasos.app.di.commonModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class OjasOsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@OjasOsApplication)
            modules(commonModule, androidModule)
        }
    }
}
