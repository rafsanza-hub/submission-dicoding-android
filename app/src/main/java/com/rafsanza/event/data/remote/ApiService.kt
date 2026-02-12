package com.rafsanza.event.data.remote

import com.rafsanza.event.data.model.EventDetailResponse
import com.rafsanza.event.data.model.EventResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("events")
    fun getEvent(
        @Query("active") active : Int = 1
    ): Call<EventResponse>

    @GET("events")
    fun searchEvents(
        @Query("active") active: Int = -1,
        @Query("q") q: String
    ): Call<EventResponse>

    @GET("events/{id}")
    fun getEventByID(
        @Path("id") id : Int
    ) : Call<EventDetailResponse>
}