package com.example.fpconnect.login

import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.R

class RegistroEstudianteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_estudiante)

        //find spinne in XML
        val spCiclo = findViewById<Spinner>(R.id.spCicloEstudiante)

        val ciclos = arrayOf(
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
        val adaptador = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ciclos
        )
        //dseign list despegable
        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spCiclo.adapter = adaptador

        //find field form
        val etNombre = findViewById<EditText>(R.id.etNombreEstudiante)
        val etApellidos = findViewById<EditText>(R.id.etApellidosEstudiante)
        val etCentro = findViewById<EditText>(R.id.etCentroEstudiante)
        val etCorreo = findViewById<EditText>(R.id.etCorreoRegistroEstudiante)
        val etContrasena = findViewById<EditText>(R.id.etContrasenaRegistroEstudiante)
        val etConfirmar = findViewById<EditText>(R.id.etConfirmarContrasena)
        val cbTerminos = findViewById<CheckBox>(R.id.cbTerminosEstudiante)
        val btnRegistro = findViewById<Button>(R.id.btnRegistroEstudiante)
        val txtVolverLogin = findViewById<TextView>(R.id.txtVolverLogin)

        btnRegistro.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
            val centro = etCentro.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString()
            val confirmar = etConfirmar.text.toString()

            //comrpobamo los fields
            if (nombre.isEmpty() || apellidos.isEmpty() || centro.isEmpty() || correo.isEmpty() || contrasena.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
            } else if (spCiclo.selectedItemPosition == 0) {
                Toast.makeText(this, "Selecciona un ciclo formativo", Toast.LENGTH_SHORT).show()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                etCorreo.error = "Correo electrónico no válido"
            } else if (contrasena != confirmar) {
                etConfirmar.error = "Las contraseñas no coinciden"
            } else if (!cbTerminos.isChecked) {
                Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT)
                    .show()
            } else {
                Toast.makeText(
                    this,
                    "Datos correctos. Pendiente de guardar el registro",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        // back inicio sesioon
        txtVolverLogin.setOnClickListener {
            val intent = Intent(
                this,
                LoginEstudianteActivity::class.java
            )
            startActivity(intent)
            finish()
        }
    }
}