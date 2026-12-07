package com.example.fpconnect

import android.app.AlertDialog
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.content.Intent // NUEVO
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
    private val seleccionados = mutableSetOf<String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_centro)
        val btnCiclos = findViewById<Button>(R.id.btnSeleccionarCiclos)
        val txtCiclos = findViewById<TextView>(R.id.txtCiclosSeleccionados)
        val etNombre = findViewById<EditText>(R.id.etNombreCentro)
        val etCodigo = findViewById<EditText>(R.id.etCodigoCentro)
        val etCiudad = findViewById<EditText>(R.id.etCiudadCentro)
        val etDireccion = findViewById<EditText>(R.id.etDireccionCentro)
        val etCorreo = findViewById<EditText>(R.id.etCorreoRegistroCentro)
        val etContrasena = findViewById<EditText>(R.id.etContrasenaRegistroCentro)
        val etConfirmar = findViewById<EditText>(R.id.etConfirmarContrasenaCentro)
        val cbTerminos = findViewById<CheckBox>(R.id.cbTerminosCentro)
        val btnRegistro = findViewById<Button>(R.id.btnRegistroCentro)
        // pa volver al login
        val txtVolverLogin = findViewById<TextView>(R.id.txtVolverLoginCentro)
        btnCiclos.setOnClickListener {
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
        btnRegistro.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val codigo = etCodigo.text.toString().trim()
            val ciudad = etCiudad.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString()
            val confirmar = etConfirmar.text.toString()
            if (nombre.isEmpty() || ciudad.isEmpty() ||
                direccion.isEmpty() || correo.isEmpty() ||
                contrasena.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(
                    this,
                    "Rellena todos los campos obligatorios",
                    Toast.LENGTH_SHORT
                ).show()
            } else if (seleccionados.isEmpty()) {
                Toast.makeText(
                    this,
                    "Selecciona al menos un ciclo formativo",
                    Toast.LENGTH_SHORT
                ).show()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                etCorreo.error = "Correo electrónico no válido"
            } else if (contrasena != confirmar) {
                etConfirmar.error = "Las contraseñas no coinciden"
            } else if (!cbTerminos.isChecked) {
                Toast.makeText(
                    this,
                    "Debes aceptar los términos y condiciones",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Datos correctos. Pendiente de guardar el registro",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        txtVolverLogin.setOnClickListener {
            val intent = Intent(
                this,
                LoginCentroActivity::class.java
            )
            startActivity(intent)
            finish()
        }
    }
}
