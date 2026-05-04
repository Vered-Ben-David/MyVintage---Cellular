package com.example.myvintage.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query

interface DistanceApiService {

    @GET("maps/api/distancematrix/json")
    suspend fun getDistance(
        @Query("origins") origins: String,
        @Query("destinations") destinations: String,
        @Query("key") apiKey: String,
        @Query("language") language: String = "he"
    ): DistanceResponse
}

data class DistanceResponse(
    val rows: List<Row> = emptyList(),
    val status: String = ""
)

data class Row(
    val elements: List<Element> = emptyList()
)

data class Element(
    val distance: Distance? = null,
    val duration: Duration? = null,
    val status: String = ""
)

data class Distance(
    val text: String = "",
    val value: Int = 0
)

data class Duration(
    val text: String = "",
    val value: Int = 0
)