package com.farmenegse.mensefa.lkjh.domain.usecases

import android.util.Log
import com.farmenegse.mensefa.lkjh.data.repo.FarmManagerRepository
import com.farmenegse.mensefa.lkjh.data.utils.FarmManagerPushToken
import com.farmenegse.mensefa.lkjh.data.utils.FarmManagerSystemService
import com.farmenegse.mensefa.lkjh.domain.model.FarmManagerEntity
import com.farmenegse.mensefa.lkjh.domain.model.FarmManagerParam
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication

class FarmManagerGetAllUseCase(
    private val farmManagerRepository: FarmManagerRepository,
    private val farmManagerSystemService: FarmManagerSystemService,
    private val farmManagerPushToken: FarmManagerPushToken,
) {
    suspend operator fun invoke(conversion: MutableMap<String, Any>?) : FarmManagerEntity?{
        val params = FarmManagerParam(
            farmManagerLocale = farmManagerSystemService.farmManagerGetLocale(),
            farmManagerPushToken = farmManagerPushToken.farmManagerGetToken(),
            farmManagerAfId = farmManagerSystemService.farmManagerGetAppsflyerId()
        )
        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Params for request: $params")
        return farmManagerRepository.farmManagerGetClient(params, conversion)
    }



}