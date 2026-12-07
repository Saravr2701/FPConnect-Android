package com.example.fpconnect

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
class RegistroCentroActivity : AppCompatActivity() {
    private val ciclos = arrayOf(
        "DAM - Desarrollo de Aplicaciones Multiplataforma",
        "DAW - Desarrollo de Aplicaciones Web",
        "SMR - Sistemas Microinformáticos y Redes",
        "ASIR - Administración de Sistemas Informáticos",
        "Administración y Finanzas",
        "Educación Infantil",
        "Integración Social",
        "Mediación Comunicativa",
        "Proyectos de Edificación",
        "Otro"
    )
    // Ciclos selec X  centro
    private val seleccionados = mutableSetOf<String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_centro)
        val btnCiclos = findViewById<Button>(R.id.btnSeleccionarCiclos)
        val txtCiclos = findViewById<TextView>(R.id.txtCiclosSeleccionados)
        btnCiclos.setOnClickListener {
            // TEST sele
            val marcados = BooleanArray(ciclos.size) {
                seleccionados.contains(ciclos[it])
            }
            AlertDialog.Builder(this)
                .setTitle("Selecciona los ciclos formativos")
                .setMultiChoiceItems(ciclos, marcados) {
                        _, posicion, marcado ->
                    marcados[posicion] = marcado
                }
                .setPositiveButton("Aceptar") { _, _ ->
                    seleccionados.clear()
                    for (i in ciclos.indices) {
                        if (marcados[i]) {
                            seleccionados.add(ciclos[i])
                        }
                    }
                    if (seleccionados.isEmpty()) {
                        txtCiclos.text = "Ningún ciclo seleccionado"
                    } else {
                        txtCiclos.text = seleccionados.joinToString(", ")
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }
}
