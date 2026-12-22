package com.aca.appmovil.domain.model

class AppSession(
    val userId: String,
    val displayName: String,
    val role: String,
    val token: String,
    val farms: List<Farm>,
)
