package com.example.fpconnect.estudiante

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.R
import com.google.android.material.bottomnavigation.BottomNavigationView

fun configurarBarraEstudiante(activity: AppCompatActivity, opcionActual: Int) {
    val barra = activity.findViewById<BottomNavigationView>(R.id.barraNavegacion)

    barra.selectedItemId = opcionActual

    barra.setOnItemSelectedListener { item ->

        if (item.itemId == opcionActual) {
            return@setOnItemSelectedListener true
        }

        when (item.itemId) {
            R.id.navEstudianteInicio -> {
                activity.startActivity(
                    Intent(activity, estudiante_inicio::class.java)
                )
            }

            R.id.navEstudianteSolicitudes -> {
                activity.startActivity(
                    Intent(activity, estudiante_solicitudes::class.java)
                )
            }

            R.id.navEstudiantePerfil -> {
                activity.startActivity(
                    Intent(activity, estudiante_perfil::class.java)
                )
            }
        }
        false
    }
}
