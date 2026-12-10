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
import com.example.fpconnect.SesionUsuario
import com.example.fpconnect.estudiante.estudiante_inicio
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import android.app.AlertDialog
import org.json.JSONArray

class registro_estudiante : AppCompatActivity() {
    private val executor = Executors.newSingleThreadExecutor()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.registro_estudiante)

        val btnHabilidades = findViewById<Button>(
            R.id.btnSeleccionarHabilidades
        )
        val txtHabilidades = findViewById<TextView>(
            R.id.txtHabilidadesSeleccionadas
        )
        val etDescripcion = findViewById<EditText>(
            R.id.etDescripcionEstudiante
        )

        val habilidadesSeleccionadas = mutableSetOf<Long>()
        btnHabilidades.setOnClickListener {
            btnHabilidades.isEnabled = false
            executor.execute {
                var conexion: HttpURLConnection? = null
                try {
                    val url = URL("${ApiConfig.BASE_URL}/api/habilidades")
                    conexion = url.openConnection() as HttpURLConnection
                    conexion.requestMethod = "GET"
                    conexion.connectTimeout = 10000
                    conexion.readTimeout = 10000
                    if (conexion.responseCode != 200) {
                        throw Exception("No se pudieron cargar las habilidades")
                    }
                    val respuesta = conexion.inputStream
                        .bufferedReader()
                        .use { it.readText() }
                    val datos = JSONArray(respuesta)
                    val habilidades = mutableListOf<Pair<Long, String>>()
                    for (i in 0 until datos.length()) {
                        val objeto = datos.getJSONObject(i)
                        habilidades.add(
                            Pair(
                                objeto.getLong("idHabilidad"),
                                objeto.getString("nombre")
                            )
                        )
                    }
                    runOnUiThread {
                        btnHabilidades.isEnabled = true
                        // conservar only exits
                        habilidadesSeleccionadas.retainAll(
                            habilidades.map { it.first }.toSet()
                        )
                        if (habilidades.isEmpty()) {
                            Toast.makeText(
                                this,
                                "No hay habilidades disponibles",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            val nombres = habilidades
                                .map { it.second }
                                .toTypedArray()
                            val marcadas = BooleanArray(habilidades.size) {
                                habilidadesSeleccionadas.contains(
                                    habilidades[it].first
                                )
                            }
                            AlertDialog.Builder(this)
                                .setTitle("Selecciona tus habilidades")
                                .setMultiChoiceItems(
                                    nombres,
                                    marcadas
                                ) { _, posicion, marcado ->
                                    marcadas[posicion] = marcado
                                }
                                .setPositiveButton("Aceptar") { _, _ ->
                                    habilidadesSeleccionadas.clear()
                                    for (i in habilidades.indices) {
                                        if (marcadas[i]) {
                                            habilidadesSeleccionadas.add(
                                                habilidades[i].first
                                            )
                                        }
                                    }
                                    val elegidas = habilidades
                                        .filter {
                                            habilidadesSeleccionadas.contains(it.first)
                                        }
                                        .map { it.second }
                                    txtHabilidades.text =
                                        if (elegidas.isEmpty()) {
                                            "Ninguna habilidad seleccionada"
                                        } else {
                                            elegidas.joinToString(", ")
                                        }
                                }
                                .setNegativeButton("Cancelar", null)
                                .show()
                        }
                    }

                } catch (e: Exception) {
                    Log.e("HABILIDADES", "Error al cargar", e)
                    runOnUiThread {
                        btnHabilidades.isEnabled = true
                        Toast.makeText(
                            this,
                            "Error al obtener habilidades: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } finally {
                    conexion?.disconnect()
                }
            }
        }
        val spCiclo = findViewById<Spinner>(R.id.spCicloEstudiante)
        val ciclos = arrayOf(
            "Selecciona tu ciclo formativo",
            "DAM - Desarrollo de Aplicaciones Multiplataforma",
            "DAW - Desarrollo de Aplicaciones WEB",
            "SMR - Sistemas Microinformáticos y Redes",
            "ASIR - Administración de Sistemas Informáticos",
            "Administración y Finanzas",
            "Educación Infantil",
            "Integración Social",
            "Mediación Comunicativa",
            "Proyectos de Edificación",
            "Otros"
        )
        val adaptador = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ciclos
        )
        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spCiclo.adapter = adaptador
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
            // Valid
            if (nombre.isEmpty() || apellidos.isEmpty() ||
                centro.isEmpty() || correo.isEmpty() ||
                contrasena.isEmpty() || confirmar.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Rellena todos los campos",
                    Toast.LENGTH_SHORT
                ).show()
            } else if (spCiclo.selectedItemPosition == 0) {
                Toast.makeText(
                    this,
                    "Selecciona un ciclo formativo",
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
                // covert ciclo a cod postgre
                val ciclo = when (spCiclo.selectedItemPosition) {
                    1 -> "DAM"
                    2 -> "DAW"
                    3 -> "SMR"
                    4 -> "ASIR"
                    5 -> "ADE"
                    6 -> "EDUCACION_INFANTIL"
                    7 -> "INTEGRACION_SOCIAL"
                    8 -> "MEDIACION_COMUNICATIVA"
                    9 -> "PROYECTOS_EDIFICACION"
                    else -> "OTRO"
                }
                val datos = JSONObject().apply {
                    put("nombre", nombre)
                    put("apellidos", apellidos)
                    put("centro", centro)
                    put("ciclo", ciclo)
                    put("email", correo)
                    put("contrasena", contrasena)
                    put("aceptaTerminos", cbTerminos.isChecked)
                    put("descripcion", etDescripcion.text.toString().trim())
                    put("habilidades", JSONArray(habilidadesSeleccionadas.toList()))

                }

                btnRegistro.isEnabled = false
                executor.execute {
                    var conexion: HttpURLConnection? = null
                    try {
                        val url = URL(
                            "${ApiConfig.BASE_URL}/api/auth/registro/estudiante"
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
                        // send datos
                        conexion.outputStream.use {
                            it.write(
                                datos.toString().toByteArray(Charsets.UTF_8)
                            )
                        }
                        // anwser api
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
                        val sesion = if (codigoRespuesta in 200..299) {
                            try {
                                iniciarSesionAutomaticamente(correo, contrasena)
                            } catch (e: Exception) {
                                Log.e("REGISTRO_ESTUDIANTE", "Error en login automático", e)
                                null
                            }
                        } else {
                            null
                        }
                        runOnUiThread {
                            btnRegistro.isEnabled = true
                            if (codigoRespuesta in 200..299) {
                                val idUsuario = sesion?.optLong("idUsuario", -1L) ?: -1L
                                val token = sesion?.optString("token").orEmpty()
                                if (idUsuario > 0 && token.isNotBlank()) {
                                    SesionUsuario.guardar(
                                        this,
                                        idUsuario,
                                        "ESTUDIANTE",
                                        token
                                    )
                                    Toast.makeText(
                                        this,
                                        "¡Registro completado correctamente!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    val intent = Intent(
                                        this,
                                        estudiante_inicio::class.java
                                    )

                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                                    Intent.FLAG_ACTIVITY_CLEAR_TASK

                                    startActivity(intent)
                                    finish()

                                } else {
                                    Toast.makeText(
                                        this,
                                        "Registro completado. Inicia sesión para continuar.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    startActivity(
                                        Intent(this, login_estudiante::class.java)
                                    )
                                    finish()
                                }

                            } else {
                                val mensaje = respuesta.optString("mensaje")
                                    .takeIf { it.isNotBlank() && it != "null" }
                                    ?: "Error al registrar estudiante. Código: $codigoRespuesta"

                                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(
                            "REGISTRO_ESTUDIANTE",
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
                login_estudiante::class.java
            )
            startActivity(intent)
            finish()
        }
    }

    private fun iniciarSesionAutomaticamente(
        correo: String,
        contrasena: String
    ): JSONObject? {
        val url = URL("${ApiConfig.BASE_URL}/api/auth/login")
        val conexion = url.openConnection() as HttpURLConnection

        try {
            conexion.requestMethod = "POST"
            conexion.connectTimeout = 10000
            conexion.readTimeout = 10000
            conexion.doOutput = true
            conexion.setRequestProperty(
                "Content-Type",
                "application/json; charset=UTF-8"
            )

            val datos = JSONObject().apply {
                put("email", correo)
                put("contrasena", contrasena)
                put("tipoCuenta", "ESTUDIANTE")
            }

            conexion.outputStream.use {
                it.write(datos.toString().toByteArray(Charsets.UTF_8))
            }

            if (conexion.responseCode != 200) {
                return null
            }

            val respuesta = conexion.inputStream
                .bufferedReader().use { it.readText() }

            return JSONObject(respuesta)

        } finally {
            conexion.disconnect()
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
