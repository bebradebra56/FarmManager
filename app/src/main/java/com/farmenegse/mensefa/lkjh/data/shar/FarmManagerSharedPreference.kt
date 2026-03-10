package com.farmenegse.mensefa.lkjh.data.shar

import android.content.Context
import androidx.core.content.edit

class FarmManagerSharedPreference(context: Context) {
    private val farmManagerPrefs = context.getSharedPreferences("farmManagerSharedPrefsAb", Context.MODE_PRIVATE)

    var farmManagerSavedUrl: String
        get() = farmManagerPrefs.getString(FARM_MANAGER_SAVED_URL, "") ?: ""
        set(value) = farmManagerPrefs.edit { putString(FARM_MANAGER_SAVED_URL, value) }

    var farmManagerExpired : Long
        get() = farmManagerPrefs.getLong(FARM_MANAGER_EXPIRED, 0L)
        set(value) = farmManagerPrefs.edit { putLong(FARM_MANAGER_EXPIRED, value) }

    var farmManagerAppState: Int
        get() = farmManagerPrefs.getInt(FARM_MANAGER_APPLICATION_STATE, 0)
        set(value) = farmManagerPrefs.edit { putInt(FARM_MANAGER_APPLICATION_STATE, value) }

    var farmManagerNotificationRequest: Long
        get() = farmManagerPrefs.getLong(FARM_MANAGER_NOTIFICAITON_REQUEST, 0L)
        set(value) = farmManagerPrefs.edit { putLong(FARM_MANAGER_NOTIFICAITON_REQUEST, value) }

    var farmManagerNotificationState:Int
        get() = farmManagerPrefs.getInt(FARM_MANAGER_NOTIFICATION_STATE, 0)
        set(value) = farmManagerPrefs.edit { putInt(FARM_MANAGER_NOTIFICATION_STATE, value) }

    companion object {
        private const val FARM_MANAGER_NOTIFICATION_STATE = "farmManagerNotificationState"
        private const val FARM_MANAGER_SAVED_URL = "farmManagerSavedUrl"
        private const val FARM_MANAGER_EXPIRED = "farmManagerExpired"
        private const val FARM_MANAGER_APPLICATION_STATE = "farmManagerApplicationState"
        private const val FARM_MANAGER_NOTIFICAITON_REQUEST = "farmManagerNotificationRequest"
    }
}