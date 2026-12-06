
package com.example.fpconnect

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BienvenidaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bienvenida)
        val btnEstudiante = findViewById<Button>(R.id.btnEstudiante)
        val btnEmpresa = findViewById<Button>(R.id.btnEmpresa)
        val btnCentro = findViewById<Button>(R.id.btnCentro)
        btnEstudiante.setOnClickListener {
            mostrarOpciones("Estudiante")
        }
        btnEmpresa.setOnClickListener {
            mostrarOpciones("Empresa")
        }
        btnCentro.setOnClickListener {
            mostrarOpciones("Centro educativo")
        }
    }
    // El AlertDialog
    private fun mostrarOpciones(tipo: String) {
        val opciones = arrayOf("Iniciar sesión", "Registrarse")
        AlertDialog.Builder(this)
            .setTitle("Acceder como $tipo")
            .setItems(opciones) { _, opcion ->
                if (tipo == "Estudiante") {
                    if (opcion == 0) {
                        // Abrir login del estudiante
                        val intent = Intent(
                            this,
                            LoginEstudianteActivity::class.java
                        )
                        startActivity(intent)
                    } else {
                        // Abrir registro del estudiante
                        val intent = Intent(
                            this,
                            RegistroEstudianteActivity::class.java
                        )
                        startActivity(intent)
                    }
                } else {
                    // cambiar cuNDO ESTEN
                    Toast.makeText(
                        this,
                        "Pantalla de $tipo pendiente",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
