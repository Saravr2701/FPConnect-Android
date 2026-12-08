package com.example.fpconnect.empresa

data class empresa_oferta(
    val id: Int,
    var titulo: String,
    var ciclo: String,
    var ubicacion: String,
    var plazas: Int,
    var descripcion: String,
    var requisitos: String,
    var estado: String
)