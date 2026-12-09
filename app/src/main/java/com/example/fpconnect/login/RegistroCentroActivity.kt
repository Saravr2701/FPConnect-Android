package com.example.fpconnect.login

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.ApiConfig
import com.example.fpconnect.R
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class RegistroCentroActivity : AppCompatActivity() {
    private val executor = Executors.newSingleThreadExecutor()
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
        val txtVolverLogin = findViewById<TextView>(R.id.txtVolverLoginCentro)

        // Selección de ciclos formativos
        btnCiclos.setOnClickListener {
            val marcados = BooleanArray(ciclos.size) {
                seleccionados.contains(ciclos[it])
            }
            AlertDialog.Builder(this)
                .setTitle("Selecciona los ciclos formativos")
                .setMultiChoiceItems(ciclos, marcados) { _, posicion, marcado -> marcados[posicion] = marcado
                }
                .setPositiveButton("Aceptar") { _, _ ->
                    seleccionados.clear()
                    for (i in ciclos.indices) {
                        if (marcados[i]) {
                            seleccionados.add(ciclos[i])
                        }
                    }
                    txtCiclos.text = if (seleccionados.isEmpty()) {
                        "Ningún ciclo seleccionado"
                    } else {
                        seleccionados.joinToString(", ")
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
        // Registro del centro
        btnRegistro.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val codigo = etCodigo.text.toString().trim()
            val ciudad = etCiudad.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString()
            val confirmar = etConfirmar.text.toString()

            // Validaciones
            if (nombre.isEmpty() || ciudad.isEmpty() ||
                direccion.isEmpty() || correo.isEmpty() ||
                contrasena.isEmpty() || confirmar.isEmpty()
            ) {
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
                    this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT
                ).show()
            } else {
                // Convertir los ciclos a los códigos de PostgreSQL
                val ciclosJson = JSONArray()
                seleccionados.forEach { ciclo ->
                    ciclosJson.put(convertirCiclo(ciclo))
                }
                // Preparar los datos para la API
                val datos = JSONObject().apply {
                    put("nombre", nombre)
                    put("codigo", codigo)
                    put("ciudad", ciudad)
                    put("direccion", direccion)
                    put("ciclos", ciclosJson)
                    put("email", correo)
                    put("contrasena", contrasena)
                    put("aceptaTerminos", cbTerminos.isChecked)
                }
                btnRegistro.isEnabled = false
                // Conectar con IntelliJ
                executor.execute {
                    var conexion: HttpURLConnection? = null
                    try {
                        val url = URL("${ApiConfig.BASE_URL}/api/auth/registro/centro")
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
                        // Enviar JSON
                        conexion.outputStream.use {
                            it.write(datos.toString().toByteArray(Charsets.UTF_8))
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
                            if (respuestaTexto.isNotBlank()) {
                                JSONObject(respuestaTexto)
                            } else {
                                JSONObject()
                            }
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
                                        "Centro educativo registrado correctamente"
                                    ),
                                    Toast.LENGTH_LONG
                                ).show()

                                // Volver al login
                                val intent = Intent(
                                    this,
                                    LoginCentroActivity::class.java
                                )
                                startActivity(intent)
                                finish()

                            } else {
                                val mensaje = respuesta.optString("mensaje")
                                    .takeIf { it.isNotBlank() && it != "null" }
                                    ?: respuesta.optString("detail")
                                        .takeIf { it.isNotBlank() && it != "null" }
                                    ?: "No se pudo completar el registro. Código: $codigoRespuesta"
                                Toast.makeText(
                                    this,
                                    mensaje,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(
                            "REGISTRO_CENTRO",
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

        // Volver al login
        txtVolverLogin.setOnClickListener {
            val intent = Intent(
                this,
                LoginCentroActivity::class.java
            )
            startActivity(intent)
            finish()
        }
    }

    // Convertir los nombres de los ciclos a los códigos de la base de datos
    private fun convertirCiclo(ciclo: String): String {
        return when (ciclo) {
            "DAM - Desarrollo de Aplicaciones Multiplataforma" -> "DAM"
            "DAW - Desarrollo de Aplicaciones Web" -> "DAW"
            "SMR - Sistemas Microinformáticos y Redes" -> "SMR"
            "ASIR - Administración de Sistemas Informáticos" -> "ASIR"
            "Administración y Finanzas" -> "ADE"
            "Educación Infantil" -> "EDUCACION_INFANTIL"
            "Integración Social" -> "INTEGRACION_SOCIAL"
            "Mediación Comunicativa" -> "MEDIACION_COMUNICATIVA"
            "Proyectos de Edificación" -> "PROYECTOS_EDIFICACION"
            "Otro" -> "OTRO"
            else -> ciclo
        }
    }
    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
