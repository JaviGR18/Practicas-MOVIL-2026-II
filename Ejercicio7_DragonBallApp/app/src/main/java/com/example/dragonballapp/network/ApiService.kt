package com.example.dragonballapp.network

import com.example.dragonballapp.model.RespuestaDragonBall
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

// Define los endpoints del servicio REST
interface ApiService {

    // GET https://dragonball-api.com/api/characters?page=1&limit=20
    @GET("characters")
    fun obtenerPersonajes(
        @Query("page") pagina: Int,
        @Query("limit") limite: Int
    ): Call<RespuestaDragonBall>
}
