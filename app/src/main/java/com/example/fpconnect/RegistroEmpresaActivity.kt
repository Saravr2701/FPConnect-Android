package com.example.fpconnect

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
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


        val etNombre = findViewById<EditText>(R.id.etNombreEmpresa)
        val etCif = findViewById<EditText>(R.id.etCifEmpresa)
        val etCiudad = findViewById<EditText>(R.id.etCiudadEmpresa)
        val etDireccion = findViewById<EditText>(R.id.etDireccionEmpresa)
        val etCorreo = findViewById<EditText>(R.id.etCorreoRegistroEmpresa)
        val etContrasena = findViewById<EditText>(R.id.etContrasenaRegistroEmpresa)
        val etConfirmar = findViewById<EditText>(R.id.etConfirmarContrasenaEmpresa)
        val cbTerminos = findViewById<CheckBox>(R.id.cbTerminosEmpresa)
        val btnRegistro = findViewById<Button>(R.id.btnRegistroEmpresa)
        val txtVolverLogin = findViewById<TextView>(R.id.txtVolverLoginEmpresa)
        btnRegistro.setOnClickListener {

            val nombre = etNombre.text.toString().trim()
            val cif = etCif.text.toString().trim()
            val ciudad = etCiudad.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString()
            val confirmar = etConfirmar.text.toString()
            if (nombre.isEmpty() || cif.isEmpty() || ciudad.isEmpty() || direccion.isEmpty() || correo.isEmpty() || contrasena.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(
                    this,
                    "Rellena todos los campos",
                    Toast.LENGTH_SHORT
                ).show()
            } else if (spSector.selectedItemPosition == 0) {
                Toast.makeText(
                    this,
                    "Selecciona un sector profesional",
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
        // back al incio empresa
        txtVolverLogin.setOnClickListener {
            val intent = Intent(
                this,
                LoginEmpresaActivity::class.java
            )
            startActivity(intent)
            finish()
        }
    }
}
