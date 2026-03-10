package com.farmenegse.mensefa.lkjh.data.utils

import android.util.Log
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import java.lang.Exception

class FarmManagerPushToken {

    suspend fun farmManagerGetToken(
        farmManagerMaxAttempts: Int = 3,
        farmManagerDelayMs: Long = 1500
    ): String {

        repeat(farmManagerMaxAttempts - 1) {
            try {
                val farmManagerToken = FirebaseMessaging.getInstance().token.await()
                return farmManagerToken
            } catch (e: Exception) {
                Log.e(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Token error (attempt ${it + 1}): ${e.message}")
                delay(farmManagerDelayMs)
            }
        }

        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            Log.e(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Token error final: ${e.message}")
            "null"
        }
    }


}