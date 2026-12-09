package com.example.fpconnect.login

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.R

class Bienvenida : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.bienvenida)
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
                            login_estudiante::class.java
                        )
                        startActivity(intent)
                    } else {
                        // Abrir registro del estudiante
                        val intent = Intent(
                            this,
                            registro_estudiante::class.java
                        )
                        startActivity(intent)
                    }
                } else if (tipo == "Empresa") {
                    if (opcion == 0) {
                        // Abrir login de empresa
                        val intent = Intent(
                            this,
                            login_empresa::class.java
                        )
                        startActivity(intent)
                    } else {
                        // Abrir registro de empresa
                        val intent = Intent(
                            this,
                            registro_empresa::class.java
                        )
                        startActivity(intent)
                    }
                } else if (tipo == "Centro educativo") {
                    if (opcion == 0) {
                        // Abrir login del centro
                        val intent = Intent(
                            this,
                            login_centro::class.java
                        )
                        startActivity(intent)
                    } else {
                        // Abrir registro del centro
                        val intent = Intent(
                            this,
                            registro_centro::class.java
                        )
                        startActivity(intent)
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
