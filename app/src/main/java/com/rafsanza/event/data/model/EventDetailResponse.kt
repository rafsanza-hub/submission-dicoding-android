package com.rafsanza.event.data.model


import com.google.gson.annotations.SerializedName

data class EventDetailResponse(
    @SerializedName("error")
    val error: Boolean?,
    @SerializedName("event")
    val event: Event?,
    @SerializedName("message")
    val message: String?
)