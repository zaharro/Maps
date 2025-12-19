package com.example.maps


import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    // Метод для получения текущей погоды по координатам
    // Документация: https://www.weatherapi.com/docs/#current
    @GET("current.json")
    suspend fun getCurrentWeather(
        @Query("key") apiKey: String,
        @Query("q") query: String, // Долгота, широта, напр. "48.8566,2.3522"
        @Query("lang") lang: String = "ru" // язык
    ): Response<WeatherApiComResponse>

    // WeatherAPI.com не имеет отдельного эндпоинта для города,
    // но можно передать название города напрямую в 'q'
    @GET("current.json")
    suspend fun getCurrentWeatherByCityName(
        @Query("key") apiKey: String,
        @Query("q") cityName: String,
        @Query("lang") lang: String = "ru"
    ): Response<WeatherApiComResponse>
}