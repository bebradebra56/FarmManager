package com.farmenegse.mensefa.lkjh.presentation.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import android.view.WindowManager
import androidx.room.Room
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
import com.farmenegse.mensefa.data.FarmDatabase
import com.farmenegse.mensefa.data.repository.CoopRepository
import com.farmenegse.mensefa.data.repository.EggRepository
import com.farmenegse.mensefa.data.repository.FarmLogRepository
import com.farmenegse.mensefa.data.repository.FeedRepository
import com.farmenegse.mensefa.data.repository.FinanceRepository
import com.farmenegse.mensefa.data.repository.FlockRepository
import com.farmenegse.mensefa.data.repository.HealthRepository
import com.farmenegse.mensefa.data.repository.IncubationRepository
import com.farmenegse.mensefa.data.repository.InventoryRepository
import com.farmenegse.mensefa.data.repository.ReminderRepository
import com.farmenegse.mensefa.data.repository.TaskRepository
import com.farmenegse.mensefa.lkjh.presentation.di.farmManagerModule
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.longOrNull
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level


sealed interface FarmManagerAppsFlyerState {
    data object FarmManagerDefault : FarmManagerAppsFlyerState
    data class FarmManagerSuccess(val farmManagerData: MutableMap<String, Any>?) :
        FarmManagerAppsFlyerState

    data object FarmManagerError : FarmManagerAppsFlyerState
}


private const val FARM_MANAGER_APP_DEV = "ESRq4pf5G443thkw9hs5V7"
private const val FARM_MANAGER_LIN = "com.farmenegse.mensefa"

class FarmManagerApplication : Application() {

    private val farmManagerKtorClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 30000
            socketTimeoutMillis = 30000
            requestTimeoutMillis = 30000
        }

    }


    private var farmManagerIsResumed = false
//    private var farmManagerConversionTimeoutJob: Job? = null
    private var farmManagerDeepLinkData: MutableMap<String, Any>? = null



    val database by lazy {
        Room.databaseBuilder(this, FarmDatabase::class.java, "farm_manager.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val flockRepository by lazy { FlockRepository(database.flockDao()) }
    val eggRepository by lazy { EggRepository(database.eggDao()) }
    val incubationRepository by lazy { IncubationRepository(database.incubationDao()) }
    val feedRepository by lazy { FeedRepository(database.feedDao()) }
    val healthRepository by lazy { HealthRepository(database.healthDao()) }
    val coopRepository by lazy { CoopRepository(database.coopDao()) }
    val taskRepository by lazy { TaskRepository(database.taskDao()) }
    val financeRepository by lazy { FinanceRepository(database.financeDao()) }
    val inventoryRepository by lazy { InventoryRepository(database.inventoryDao()) }
    val reminderRepository by lazy { ReminderRepository(database.reminderDao()) }
    val farmLogRepository by lazy { FarmLogRepository(database.farmLogDao()) }

    override fun onCreate() {
        super.onCreate()

        instance = this
        createNotificationChannel()


        val appsflyer = AppsFlyerLib.getInstance()
        farmManagerSetDebufLogger(appsflyer)
        farmManagerMinTimeBetween(appsflyer)

        AppsFlyerLib.getInstance().subscribeForDeepLink(object : DeepLinkListener {
            override fun onDeepLinking(p0: DeepLinkResult) {
                when (p0.status) {
                    DeepLinkResult.Status.FOUND -> {
                        farmManagerExtractDeepMap(p0.deepLink)
                        Log.d(FARM_MANAGER_MAIN_TAG, "onDeepLinking found: ${p0.deepLink}")

                    }

                    DeepLinkResult.Status.NOT_FOUND -> {
                        Log.d(FARM_MANAGER_MAIN_TAG, "onDeepLinking not found: ${p0.deepLink}")
                    }

                    DeepLinkResult.Status.ERROR -> {
                        Log.d(FARM_MANAGER_MAIN_TAG, "onDeepLinking error: ${p0.error}")
                    }
                }
            }

        })


        appsflyer.init(
            FARM_MANAGER_APP_DEV,
            object : AppsFlyerConversionListener {
                override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
//                    farmManagerConversionTimeoutJob?.cancel()
                    Log.d(FARM_MANAGER_MAIN_TAG, "onConversionDataSuccess: $p0")

                    val afStatus = p0?.get("af_status")?.toString() ?: "null"
                    if (afStatus == "Organic") {
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                delay(5000)
                                val response = farmManagerKtorClient.get("https://gcdsdk.appsflyer.com/install_data/v4.0/$FARM_MANAGER_LIN") {
                                    parameter("devkey", FARM_MANAGER_APP_DEV)
                                    parameter("device_id", farmManagerGetAppsflyerId())
                                }

                                val resp = response.body<MutableMap<String, JsonElement>?>()
                                val f = resp?.mapValues { (_, v) -> jsonElementToAny(v) }?.toMutableMap() ?: mutableMapOf()
                                Log.d(FARM_MANAGER_MAIN_TAG, "After 5s: $resp")
                                if (resp?.get("af_status")?.jsonPrimitive?.content == "Organic" || resp?.get("af_status") == null) {
                                    farmManagerResume(
                                        FarmManagerAppsFlyerState.FarmManagerError
                                    )
                                } else {
                                    farmManagerResume(
                                        FarmManagerAppsFlyerState.FarmManagerSuccess(
                                            f
                                        )
                                    )
                                }
                            } catch (d: Exception) {
                                Log.d(FARM_MANAGER_MAIN_TAG, "Error: ${d.message}")
                                farmManagerResume(FarmManagerAppsFlyerState.FarmManagerError)
                            }
                        }
                    } else {
                        farmManagerResume(FarmManagerAppsFlyerState.FarmManagerSuccess(p0))
                    }
                }

                override fun onConversionDataFail(p0: String?) {
//                    farmManagerConversionTimeoutJob?.cancel()
                    Log.d(FARM_MANAGER_MAIN_TAG, "onConversionDataFail: $p0")
                    farmManagerResume(FarmManagerAppsFlyerState.FarmManagerError)
                }

                override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
                    Log.d(FARM_MANAGER_MAIN_TAG, "onAppOpenAttribution")
                }

                override fun onAttributionFailure(p0: String?) {
                    Log.d(FARM_MANAGER_MAIN_TAG, "onAttributionFailure: $p0")
                }
            },
            this
        )

        appsflyer.start(this, FARM_MANAGER_APP_DEV, object :
            AppsFlyerRequestListener {
            override fun onSuccess() {
                Log.d(FARM_MANAGER_MAIN_TAG, "AppsFlyer started")
            }

            override fun onError(p0: Int, p1: String) {
                Log.d(FARM_MANAGER_MAIN_TAG, "AppsFlyer start error: $p0 - $p1")
            }
        })
//        farmManagerStartConversionTimeout()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@FarmManagerApplication)
            modules(
                listOf(
                    farmManagerModule
                )
            )
        }
    }

    fun jsonElementToAny(element: JsonElement): Any {
        return when (element) {
            is JsonPrimitive -> {
                when {
                    element.isString -> element.content
                    element.booleanOrNull != null -> element.boolean
                    element.longOrNull != null -> element.long
                    element.doubleOrNull != null -> element.double
                    else -> element.content
                }
            }
            is JsonObject -> element.mapValues { (_, v) -> jsonElementToAny(v) }
            is JsonArray -> element.map { jsonElementToAny(it) }

        }
    }

    private fun farmManagerExtractDeepMap(dl: DeepLink) {
        val map = mutableMapOf<String, Any>()
        dl.deepLinkValue?.let { map["deep_link_value"] = it }
        dl.mediaSource?.let { map["media_source"] = it }
        dl.campaign?.let { map["campaign"] = it }
        dl.campaignId?.let { map["campaign_id"] = it }
        dl.afSub1?.let { map["af_sub1"] = it }
        dl.afSub2?.let { map["af_sub2"] = it }
        dl.afSub3?.let { map["af_sub3"] = it }
        dl.afSub4?.let { map["af_sub4"] = it }
        dl.afSub5?.let { map["af_sub5"] = it }
        dl.matchType?.let { map["match_type"] = it }
        dl.clickHttpReferrer?.let { map["click_http_referrer"] = it }
        dl.getStringValue("timestamp")?.let { map["timestamp"] = it }
        dl.isDeferred?.let { map["is_deferred"] = it }
        for (i in 1..10) {
            val key = "deep_link_sub$i"
            dl.getStringValue(key)?.let {
                if (!map.containsKey(key)) {
                    map[key] = it
                }
            }
        }
        Log.d(FARM_MANAGER_MAIN_TAG, "Extracted DeepLink data: $map")
        farmManagerDeepLinkData = map
    }

//    private fun farmManagerStartConversionTimeout() {
//        farmManagerConversionTimeoutJob = CoroutineScope(Dispatchers.Main).launch {
//            delay(30000)
//            if (!farmManagerIsResumed) {
//                Log.d(PLINK_ZEN_MAIN_TAG, "TIMEOUT: No conversion data received in 30s")
//                farmManagerResume(PlinkZenAppsFlyerState.PlinkZenError)
//            }
//        }
//    }

    private fun farmManagerResume(state: FarmManagerAppsFlyerState) {
//        farmManagerConversionTimeoutJob?.cancel()
        if (state is FarmManagerAppsFlyerState.FarmManagerSuccess) {
            val convData = state.farmManagerData ?: mutableMapOf()
            val deepData = farmManagerDeepLinkData ?: mutableMapOf()
            val merged = mutableMapOf<String, Any>().apply {
                putAll(convData)
                for ((key, value) in deepData) {
                    if (!containsKey(key)) {
                        put(key, value)
                    }
                }
            }
            if (!farmManagerIsResumed) {
                farmManagerIsResumed = true
                farmManagerConversionFlow.value =
                    FarmManagerAppsFlyerState.FarmManagerSuccess(merged)
            }
        } else {
            if (!farmManagerIsResumed) {
                farmManagerIsResumed = true
                farmManagerConversionFlow.value = state
            }
        }
    }

    private fun farmManagerGetAppsflyerId(): String {
        val appsflyrid = AppsFlyerLib.getInstance().getAppsFlyerUID(this) ?: ""
        Log.d(FARM_MANAGER_MAIN_TAG, "AppsFlyer: AppsFlyer Id = $appsflyrid")
        return appsflyrid
    }

    private fun farmManagerSetDebufLogger(appsflyer: AppsFlyerLib) {
        appsflyer.setDebugLog(true)
    }

    private fun farmManagerMinTimeBetween(appsflyer: AppsFlyerLib) {
        appsflyer.setMinTimeBetweenSessions(0)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Farm Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for farm reminders and tasks"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {

        lateinit var instance: FarmManagerApplication
            private set
        const val REMINDER_CHANNEL_ID = "farm_reminders"



        var farmManagerInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        val farmManagerConversionFlow: MutableStateFlow<FarmManagerAppsFlyerState> = MutableStateFlow(
            FarmManagerAppsFlyerState.FarmManagerDefault
        )
        var FARM_MANAGER_FB_LI: String? = null
        const val FARM_MANAGER_MAIN_TAG = "FarmManagerMainTag"
    }
}