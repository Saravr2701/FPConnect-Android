package com.example.fpconnect.empresa

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.R
import com.google.android.material.bottomnavigation.BottomNavigationView

fun configurarBarraEmpresa(activity: AppCompatActivity, opcionActual: Int) {
    val barra = activity.findViewById<BottomNavigationView>(R.id.barraNavegacionEmpresa)

    barra.selectedItemId = opcionActual

    barra.setOnItemSelectedListener { item ->

        if (item.itemId == opcionActual) {
            return@setOnItemSelectedListener true
        }

        when (item.itemId) {

            R.id.navEmpresaInicio -> {
                val intent = Intent(
                    activity,
                    EmpresaInicio::class.java
                )

                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP

                activity.startActivity(intent)
                activity.finish()
            }

            R.id.navEmpresaPublicar -> {
                activity.startActivity(
                    Intent(activity, EmpresaPublicar::class.java)
                )

                if (activity !is EmpresaInicio) {
                    activity.finish()
                }
            }

            R.id.navEmpresaCandidaturas -> {
                activity.startActivity(
                    Intent(activity, EmpresaCandidaturas::class.java)
                )

                if (activity !is EmpresaInicio) {
                    activity.finish()
                }
            }
        }
        false
    }
}