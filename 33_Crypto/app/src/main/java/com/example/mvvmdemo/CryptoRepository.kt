package com.example.mvvmdemo

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Класс для загрузки текущих котировок криптовалют через API CryptoCompare.
 */
class CryptoRepository {

    companion object {
        private const val API_KEY =
            "3c1a32c3d041d40e3f89fe71ae9b71de0bf548c77456cf5cd10c1362384901b8"
        private const val BASE_URL = "https://min-api.cryptocompare.com/data/price"
    }

    fun fetchPrice(crypto: String, fiat: String): Result<Double> {
        return try {
            val urlString = "$BASE_URL?fsym=$crypto&tsyms=$fiat&api_key=$API_KEY"
            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 7000
            connection.readTimeout = 7000

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return Result.failure(Exception("HTTP ошибка: $responseCode"))
            }

            val reader = BufferedReader(InputStreamReader(connection.inputStream))
            val response = reader.readText()
            reader.close()
            connection.disconnect()

            val json = JSONObject(response)
            if (!json.has(fiat)) {
                val message = json.optString("Message", "Валюта $fiat не найдена в ответе")
                return Result.failure(Exception(message))
            }

            val price = json.getDouble(fiat)
            Result.success(price)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
