package com.example.dragonballapp.model

// Datos de paginación que devuelve la API
data class Meta(
    val totalItems: Int,
    val itemCount: Int,
    val itemsPerPage: Int,
    val totalPages: Int,
    val currentPage: Int
)
