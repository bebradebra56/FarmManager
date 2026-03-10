package com.farmenegse.mensefa.lkjh.presentation.ui.load

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmenegse.mensefa.lkjh.data.shar.FarmManagerSharedPreference
import com.farmenegse.mensefa.lkjh.data.utils.FarmManagerSystemService
import com.farmenegse.mensefa.lkjh.domain.usecases.FarmManagerGetAllUseCase
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerAppsFlyerState
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FarmManagerLoadViewModel(
    private val farmManagerGetAllUseCase: FarmManagerGetAllUseCase,
    private val farmManagerSharedPreference: FarmManagerSharedPreference,
    private val farmManagerSystemService: FarmManagerSystemService
) : ViewModel() {

    private val _farmManagerHomeScreenState: MutableStateFlow<FarmManagerHomeScreenState> =
        MutableStateFlow(FarmManagerHomeScreenState.FarmManagerLoading)
    val farmManagerHomeScreenState = _farmManagerHomeScreenState.asStateFlow()

    private var farmManagerGetApps = false


    init {
        viewModelScope.launch {
            when (farmManagerSharedPreference.farmManagerAppState) {
                0 -> {
                    if (farmManagerSystemService.farmManagerIsOnline()) {
                        FarmManagerApplication.farmManagerConversionFlow.collect {
                            when(it) {
                                FarmManagerAppsFlyerState.FarmManagerDefault -> {}
                                FarmManagerAppsFlyerState.FarmManagerError -> {
                                    farmManagerSharedPreference.farmManagerAppState = 2
                                    _farmManagerHomeScreenState.value =
                                        FarmManagerHomeScreenState.FarmManagerError
                                    farmManagerGetApps = true
                                }
                                is FarmManagerAppsFlyerState.FarmManagerSuccess -> {
                                    if (!farmManagerGetApps) {
                                        farmManagerGetData(it.farmManagerData)
                                        farmManagerGetApps = true
                                    }
                                }
                            }
                        }
                    } else {
                        _farmManagerHomeScreenState.value =
                            FarmManagerHomeScreenState.FarmManagerNotInternet
                    }
                }
                1 -> {
                    if (farmManagerSystemService.farmManagerIsOnline()) {
                        if (FarmManagerApplication.FARM_MANAGER_FB_LI != null) {
                            _farmManagerHomeScreenState.value =
                                FarmManagerHomeScreenState.FarmManagerSuccess(
                                    FarmManagerApplication.FARM_MANAGER_FB_LI.toString()
                                )
                        } else if (System.currentTimeMillis() / 1000 > farmManagerSharedPreference.farmManagerExpired) {
                            Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Current time more then expired, repeat request")
                            FarmManagerApplication.farmManagerConversionFlow.collect {
                                when(it) {
                                    FarmManagerAppsFlyerState.FarmManagerDefault -> {}
                                    FarmManagerAppsFlyerState.FarmManagerError -> {
                                        _farmManagerHomeScreenState.value =
                                            FarmManagerHomeScreenState.FarmManagerSuccess(
                                                farmManagerSharedPreference.farmManagerSavedUrl
                                            )
                                        farmManagerGetApps = true
                                    }
                                    is FarmManagerAppsFlyerState.FarmManagerSuccess -> {
                                        if (!farmManagerGetApps) {
                                            farmManagerGetData(it.farmManagerData)
                                            farmManagerGetApps = true
                                        }
                                    }
                                }
                            }
                        } else {
                            Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Current time less then expired, use saved url")
                            _farmManagerHomeScreenState.value =
                                FarmManagerHomeScreenState.FarmManagerSuccess(
                                    farmManagerSharedPreference.farmManagerSavedUrl
                                )
                        }
                    } else {
                        _farmManagerHomeScreenState.value =
                            FarmManagerHomeScreenState.FarmManagerNotInternet
                    }
                }
                2 -> {
                    _farmManagerHomeScreenState.value =
                        FarmManagerHomeScreenState.FarmManagerError
                }
            }
        }
    }


    private suspend fun farmManagerGetData(conversation: MutableMap<String, Any>?) {
        val farmManagerData = farmManagerGetAllUseCase.invoke(conversation)
        if (farmManagerSharedPreference.farmManagerAppState == 0) {
            if (farmManagerData == null) {
                farmManagerSharedPreference.farmManagerAppState = 2
                _farmManagerHomeScreenState.value =
                    FarmManagerHomeScreenState.FarmManagerError
            } else {
                farmManagerSharedPreference.farmManagerAppState = 1
                farmManagerSharedPreference.apply {
                    farmManagerExpired = farmManagerData.farmManagerExpires
                    farmManagerSavedUrl = farmManagerData.farmManagerUrl
                }
                _farmManagerHomeScreenState.value =
                    FarmManagerHomeScreenState.FarmManagerSuccess(farmManagerData.farmManagerUrl)
            }
        } else  {
            if (farmManagerData == null) {
                _farmManagerHomeScreenState.value =
                    FarmManagerHomeScreenState.FarmManagerSuccess(farmManagerSharedPreference.farmManagerSavedUrl)
            } else {
                farmManagerSharedPreference.apply {
                    farmManagerExpired = farmManagerData.farmManagerExpires
                    farmManagerSavedUrl = farmManagerData.farmManagerUrl
                }
                _farmManagerHomeScreenState.value =
                    FarmManagerHomeScreenState.FarmManagerSuccess(farmManagerData.farmManagerUrl)
            }
        }
    }


    sealed class FarmManagerHomeScreenState {
        data object FarmManagerLoading : FarmManagerHomeScreenState()
        data object FarmManagerError : FarmManagerHomeScreenState()
        data class FarmManagerSuccess(val data: String) : FarmManagerHomeScreenState()
        data object FarmManagerNotInternet: FarmManagerHomeScreenState()
    }
}