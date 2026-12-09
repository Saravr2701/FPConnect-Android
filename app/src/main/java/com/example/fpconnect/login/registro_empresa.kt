package com.example.fpconnect.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.ApiConfig
import com.example.fpconnect.R
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class registro_empresa : AppCompatActivity() {
    private val executor = Executors.newSingleThreadExecutor()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.registro_empresa)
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
        val btnVolver =findViewById<TextView>(R.id.btnVolverRegistroEmpresa)
        btnVolver.setOnClickListener {
            val intent= Intent(this, login_empresa::class.java)
            startActivity(intent)
            finish()
        }

        btnRegistro.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val cif = etCif.text.toString().trim()
            val ciudad = etCiudad.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString()
            val confirmar = etConfirmar.text.toString()
            val sector = spSector.selectedItem.toString()

            // Validacisao
            if (nombre.isEmpty() || cif.isEmpty() ||
                ciudad.isEmpty() || direccion.isEmpty() ||
                correo.isEmpty() || contrasena.isEmpty() ||
                confirmar.isEmpty()
            ) {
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
                    "Debes aceptar los permisos web",
                    Toast.LENGTH_SHORT
                ).show()
            } else {

                // datos api
                val datos = JSONObject().apply {
                    put("nombre", nombre)
                    put("cif", cif)
                    put("ciudad", ciudad)
                    put("direccion", direccion)
                    put("sector", sector)
                    put("email", correo)
                    put("contrasena", contrasena)
                    put("aceptaTerminos", cbTerminos.isChecked)
                }
                btnRegistro.isEnabled = false
                // connect intel
                executor.execute {
                    var conexion: HttpURLConnection? = null
                    try {
                        val url = URL(
                            "${ApiConfig.BASE_URL}/api/auth/registro/empresa"
                        )
                        conexion = url.openConnection() as HttpURLConnection
                        conexion.requestMethod = "POST"
                        conexion.connectTimeout = 10000
                        conexion.readTimeout = 10000
                        conexion.doOutput = true
                        conexion.setRequestProperty(
                            "Content-Type",
                            "application/json; charset=UTF-8"
                        )
                        conexion.setRequestProperty(
                            "Accept",
                            "application/json"
                        )
                        // Send datos
                        conexion.outputStream.use {
                            it.write(
                                datos.toString().toByteArray(Charsets.UTF_8)
                            )
                        }
                        val codigoRespuesta = conexion.responseCode
                        val respuestaTexto = if (codigoRespuesta in 200..299) {

                            conexion.inputStream.bufferedReader().use {
                                it.readText()
                            }
                        } else {
                            conexion.errorStream?.bufferedReader()?.use {
                                it.readText()
                            } ?: ""
                        }
                        val respuesta = try {
                            JSONObject(respuestaTexto)
                        } catch (e: Exception) {
                            JSONObject()
                        }
                        runOnUiThread {
                            btnRegistro.isEnabled = true
                            if (codigoRespuesta in 200..299) {
                                Toast.makeText(
                                    this,
                                    respuesta.optString(
                                        "mensaje",
                                        "Empresa registrada correctamente"
                                    ),
                                    Toast.LENGTH_LONG
                                ).show()
                                // VOLVER AL LOGIN
                                val intent = Intent(
                                    this,
                                    login_empresa::class.java
                                )
                                startActivity(intent)
                                finish()
                            } else {
                                val mensaje = respuesta.optString(
                                    "mensaje",
                                    "Error al registrar la empresa"
                                )
                                Toast.makeText(
                                    this,
                                    mensaje,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(
                            "REGISTRO_EMPRESA",
                            "Error al conectar con la API",
                            e
                        )
                        runOnUiThread {
                            btnRegistro.isEnabled = true
                            Toast.makeText(
                                this,
                                "Error de conexión: ${e.localizedMessage}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } finally {
                        conexion?.disconnect()
                    }
                }
            }
        }

        txtVolverLogin.setOnClickListener {
            val intent = Intent(
                this,
                login_empresa::class.java
            )
            startActivity(intent)
            finish()
        }
    }
    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
