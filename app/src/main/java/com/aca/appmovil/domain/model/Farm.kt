package com.aca.appmovil.domain.model

data class Farm(
    val id: Int,
    val name: String,
    val location: String = "",
    val crop: String = "",
    val hectares: String = "",
)

data class FarmDetails(
    val name: String,
    val location: String,
    val crop: String,
    val hectares: String,
)
