package com.example.fpconnect.centro

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.R
import com.google.android.material.bottomnavigation.BottomNavigationView

fun configurarBarraCentro(
    activity: AppCompatActivity,
    opcionActual: Int
) {
    val barra = activity.findViewById<BottomNavigationView>(
        R.id.barraNavegacionCentro
    )

    barra.selectedItemId = opcionActual

    barra.setOnItemSelectedListener { item ->

        if (item.itemId == opcionActual) {
            return@setOnItemSelectedListener true
        }

        when (item.itemId) {

            R.id.navCentroSolicitudes -> {
                activity.startActivity(
                    Intent(activity, centro_solicitudes::class.java)
                )
                activity.finish()
            }

            R.id.navCentroAlumnos -> {
                activity.startActivity(
                    Intent(activity, centro_alumnos::class.java)
                )
                activity.finish()
            }
        }

        false
    }
}
