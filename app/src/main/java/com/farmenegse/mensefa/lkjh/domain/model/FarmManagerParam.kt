package com.farmenegse.mensefa.lkjh.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


private const val FARM_MANAGER_A = "com.farmenegse.mensefa"
private const val FARM_MANAGER_B = "farmmanager-3517b"
@Serializable
data class FarmManagerParam (
    @SerialName("af_id")
    val farmManagerAfId: String,
    @SerialName("bundle_id")
    val farmManagerBundleId: String = FARM_MANAGER_A,
    @SerialName("os")
    val farmManagerOs: String = "Android",
    @SerialName("store_id")
    val farmManagerStoreId: String = FARM_MANAGER_A,
    @SerialName("locale")
    val farmManagerLocale: String,
    @SerialName("push_token")
    val farmManagerPushToken: String,
    @SerialName("firebase_project_id")
    val farmManagerFirebaseProjectId: String = FARM_MANAGER_B,
    )