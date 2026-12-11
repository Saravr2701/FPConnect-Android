package com.example.fpconnect.estudiante

data class OfertaEstudiante(
    val idOferta: Long,
    val empresa: String,
    val puesto: String,
    val descripcion: String,
    var inscrita: Boolean = false,
    var enviando: Boolean = false
)