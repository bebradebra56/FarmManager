package com.farmenegse.mensefa.lkjh.presentation.pushhandler

import android.os.Bundle
import android.util.Log
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication

class FarmManagerPushHandler {
    fun farmManagerHandlePush(extras: Bundle?) {
        Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Extras from Push = ${extras?.keySet()}")
        if (extras != null) {
            val map: MutableMap<String, String?> = HashMap()
            val ks = extras.keySet()
            val iterator: Iterator<String> = ks.iterator()
            while (iterator.hasNext()) {
                val key = iterator.next()
                map[key] = extras.getString(key)
            }
            Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Map from Push = $map")
            map.let {
                if (map.containsKey("url")) {
                    FarmManagerApplication.FARM_MANAGER_FB_LI = map["url"]
                    Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "UrlFromActivity = $map")
                }
            }
        } else {
            Log.d(FarmManagerApplication.FARM_MANAGER_MAIN_TAG, "Push data no!")
        }
    }

}