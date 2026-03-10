package com.farmenegse.mensefa.lkjh.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class FarmManagerEntity (
    @SerialName("ok")
    val farmManagerOk: Boolean,
    @SerialName("url")
    val farmManagerUrl: String,
    @SerialName("expires")
    val farmManagerExpires: Long,
)