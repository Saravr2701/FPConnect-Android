package com.example.fpconnect

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class RegistroEmpresaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_empresa)
        val spSector = findViewById<Spinner>(R.id.spSectorEmpresa)
        val sectores = arrayOf(
            "Selecciona un sector profesional",
            "Informática y Comunicaciones",
            "Administración y Gestión",
            "Comercio y Marketing",
            "Sanidad",
            "Servicios Socioculturales y a la Comunidad",
            "Edificación y Obra Civil",
            "Electricidad y Electrónica",
            "Hostelería y Turismo",
            "Transporte y Mantenimiento de Vehículos",
            "Imagen y Sonido",
            "Actividades Físicas y Deportivas",
            "Otro"
        )
        val adaptador = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            sectores
        )
        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spSector.adapter = adaptador
    }
}
