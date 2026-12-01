package com.example.dragonballapp.model

// La API devuelve "items" (lista de personajes) y "meta" (paginación)
data class RespuestaDragonBall(
    val items: List<Personaje>?,
    val meta: Meta?
)
