package com.rafsanza.event.data.model


import com.google.gson.annotations.SerializedName

data class EventResponse(
    @SerializedName("error")
    val error: Boolean,
    @SerializedName("listEvents")
    val listEvents: List<Event>,
    @SerializedName("message")
    val message: String
)