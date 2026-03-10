package com.farmenegse.mensefa.lkjh.data.repo

import android.util.Log
import com.farmenegse.mensefa.lkjh.domain.model.FarmManagerEntity
import com.farmenegse.mensefa.lkjh.domain.model.FarmManagerParam
import com.farmenegse.mensefa.lkjh.presentation.app.FarmManagerApplication.Companion.FARM_MANAGER_MAIN_TAG
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.plugin
import io.ktor.client.request.accept
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.serializer



private const val FARM_MANAGER_MAIN = "https://farmmanagger.com/config.php"

class FarmManagerRepository {


    private val farmManagerKtorClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            })
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 30000
            socketTimeoutMillis = 30000
            requestTimeoutMillis = 30000
        }

    }

    suspend fun farmManagerGetClient(
        farmManagerParam: FarmManagerParam,
        farmManagerConversion: MutableMap<String, Any>?
    ): FarmManagerEntity? =
        withContext(Dispatchers.IO) {
            farmManagerKtorClient.plugin(HttpSend).intercept { request ->
                Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: Intercept body ${request.body}")
                execute(request)
            }
            val farmManagerJson = Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            }
            Log.d(
                FARM_MANAGER_MAIN_TAG,
                "Ktor: conversation json: ${farmManagerConversion.toString()}"
            )
            val farmManagerBody = farmManagerMergeToFlatJson(
                json = farmManagerJson,
                param = farmManagerParam,
                conversation = farmManagerConversion
            )
            Log.d(
                FARM_MANAGER_MAIN_TAG,
                "Ktor: request json: $farmManagerBody"
            )
            return@withContext try {
                val response = farmManagerKtorClient.post(FARM_MANAGER_MAIN) {
                    contentType(ContentType.Application.Json) // обязательно JSON
                    accept(ContentType.Application.Json)
                    setBody(farmManagerBody) // JsonObject
                }
                val code = response.status.value
                Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: Request status code: $code")
                if (code == 200) {
                    val rawBody = response.bodyAsText() // читаем ответ как текст
                    val farmManagerEntity = Json { ignoreUnknownKeys = true }
                        .decodeFromString(FarmManagerEntity.serializer(), rawBody)
                    Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: Get request success")
                    Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: $farmManagerEntity")
                    farmManagerEntity
                } else {
                    Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: Status code invalid, return null")
                    Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: ${response.body<String>()}")
                    null
                }

            } catch (e: Exception) {
                Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: Get request failed")
                Log.d(FARM_MANAGER_MAIN_TAG, "Ktor: ${e.message}")
                null
            }
        }

    private inline fun <reified T> Json.farmManagerEncodeToJsonObject(value: T): JsonObject =
        encodeToJsonElement(serializer(), value).jsonObject

    private inline fun <reified T> farmManagerMergeToFlatJson(
        json: Json,
        param: T,
        conversation: Map<String, Any>?
    ): JsonObject {

        val paramJson = json.farmManagerEncodeToJsonObject(param)

        return buildJsonObject {
            // поля из param
            paramJson.forEach { (key, value) ->
                put(key, value)
            }

            // динамические поля
            conversation?.forEach { (key, value) ->
                put(key, farmManagerAnyToJsonElement(value))
            }
        }
    }

    private fun farmManagerAnyToJsonElement(value: Any?): JsonElement {
        return when (value) {
            null -> JsonNull
            is String -> JsonPrimitive(value)
            is Number -> JsonPrimitive(value)
            is Boolean -> JsonPrimitive(value)
            is Map<*, *> -> buildJsonObject {
                value.forEach { (k, v) ->
                    if (k is String) {
                        put(k, farmManagerAnyToJsonElement(v))
                    }
                }
            }
            is List<*> -> buildJsonArray {
                value.forEach {
                    add(farmManagerAnyToJsonElement(it))
                }
            }
            else -> JsonPrimitive(value.toString())
        }
    }


}
