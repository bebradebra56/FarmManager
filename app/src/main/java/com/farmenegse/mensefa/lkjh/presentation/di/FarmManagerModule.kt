package com.farmenegse.mensefa.lkjh.presentation.di

import com.farmenegse.mensefa.lkjh.data.repo.FarmManagerRepository
import com.farmenegse.mensefa.lkjh.data.shar.FarmManagerSharedPreference
import com.farmenegse.mensefa.lkjh.data.utils.FarmManagerPushToken
import com.farmenegse.mensefa.lkjh.data.utils.FarmManagerSystemService
import com.farmenegse.mensefa.lkjh.domain.usecases.FarmManagerGetAllUseCase
import com.farmenegse.mensefa.lkjh.presentation.pushhandler.FarmManagerPushHandler
import com.farmenegse.mensefa.lkjh.presentation.ui.load.FarmManagerLoadViewModel
import com.farmenegse.mensefa.lkjh.presentation.ui.view.FarmManagerViFun
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val farmManagerModule = module {
    factory {
        FarmManagerPushHandler()
    }
    single {
        FarmManagerRepository()
    }
    single {
        FarmManagerSharedPreference(get())
    }
    factory {
        FarmManagerPushToken()
    }
    factory {
        FarmManagerSystemService(get())
    }
    factory {
        FarmManagerGetAllUseCase(
            get(), get(), get()
        )
    }
    factory {
        FarmManagerViFun(get())
    }
    viewModel {
        FarmManagerLoadViewModel(get(), get(), get())
    }
}