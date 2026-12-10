package com.ojasos.app.di

import com.ojasos.app.data.local.prefs.SettingsStore
import com.ojasos.app.data.repository.CallSessionRepository
import com.ojasos.app.data.repository.TaskRepository
import com.ojasos.app.ui.viewmodel.ActiveCallViewModel
import com.ojasos.app.ui.viewmodel.SettingsViewModel
import com.ojasos.app.ui.viewmodel.TodayViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val commonModule = module {
    single { SettingsStore(get()) }
    single { TaskRepository(get()) }
    single { CallSessionRepository(get(), get()) }

    viewModel { TodayViewModel(get(), get(), get(), get()) }
    viewModel { ActiveCallViewModel(get(), get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get(), get(), get()) }
}
