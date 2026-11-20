package com.example.widgetsdemo2728

import com.google.gson.annotations.SerializedName

data class WeatherData(
    @SerializedName("city")
    val city: String,
    @SerializedName("tempC")
    val tempC: Double,
    @SerializedName("condition")
    val condition: String,
    @SerializedName("windSpeed")
    val windSpeed: Double,
    @SerializedName("windDirection")
    val windDirection: String,
    @SerializedName("humidity")
    val humidity: Int,
    var isFromOnline: Boolean = false
) {
    // Температура в градусах Фаренгейта: F = C * 9/5 + 32
    val tempF: Double
        get() = tempC * 9.0 / 5.0 + 32.0
}
