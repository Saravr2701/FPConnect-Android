package com.example.fpconnect

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class RegistroEstudianteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_estudiante)

        //find spinne in XML
        val spCiclo = findViewById<Spinner>(R.id.spCicloEstudiante)

        val ciclos=arrayOf(
            "Selecciona tu ciclo formativo",
            "DAM - Desarrollo de Aplicaciones Multiplataforma",
            "DAW - Desarrollo de Aplicaciones WEB",
            "SMR - Sistemas Microinformáticos y Redes",
            "ASIR - Administración de Sistemas Informáticos",
            "Administración y Finanzas",
            "Educación  Infantil",
            "Integración Social",
            "Mediación Comunicativa",
            "Proyectos de Edificación",
            "Otros"
        )
        //creamo el adapt
        val adaptador= ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ciclos
        )
        //dseign list despegable
        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spCiclo.adapter = adaptador
    }

}