package com.example.fpconnect.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.ApiConfig
import com.example.fpconnect.R
import com.example.fpconnect.estudiante.estudiante_inicio
import org.json.JSONObject
import com.example.fpconnect.SesionUsuario
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class login_estudiante : AppCompatActivity() {
    private val executor = Executors.newSingleThreadExecutor()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_estudiante)
        val etCorreo = findViewById<EditText>(R.id.etCorreoEstudiante)
        val etContrasena = findViewById<EditText>(R.id.etContrasenaEstudiante)
        val btnLogin = findViewById<Button>(R.id.btnLoginEstudiante)
        val txtRegistro = findViewById<TextView>(R.id.txtRegistroEstudiante)
        val btnVolver = findViewById<TextView>(R.id.btnVolverLoginEstudiante)

        btnVolver.setOnClickListener {
            val intent = Intent(this, Bienvenida::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
            finish()
        }
        btnLogin.setOnClickListener {
            Log.d("LOGIN_ESTUDIANTE", "Se ha pulsado el botón")
            val email = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString()

            // VALIDAR CAMPOS
            if (email.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(
                    this,
                    "Introduce el correo y la contraseña",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            btnLogin.isEnabled = false
            executor.execute {
                var conexion: HttpURLConnection? = null
                try {
                    val url = URL("${ApiConfig.BASE_URL}/api/auth/login")
                    conexion = url.openConnection() as HttpURLConnection
                    conexion.requestMethod = "POST"
                    conexion.connectTimeout = 10000
                    conexion.readTimeout = 10000
                    conexion.doOutput = true
                    conexion.setRequestProperty(
                        "Content-Type",
                        "application/json"
                    )
                    val datos = JSONObject().apply {
                        put("email", email)
                        put("contrasena", contrasena)
                        put("tipoCuenta", "ESTUDIANTE")
                    }
                    conexion.outputStream.use {
                        it.write(datos.toString().toByteArray(Charsets.UTF_8))
                    }
                    val codigo = conexion.responseCode
                    val respuestaTexto = if (codigo in 200..299) {
                        conexion.inputStream.bufferedReader().use {
                            it.readText()
                        }
                    } else {
                        conexion.errorStream?.bufferedReader()?.use {
                            it.readText()
                        } ?: ""
                    }
                    Log.d("LOGIN_ESTUDIANTE", "Código HTTP: $codigo")
                    Log.d("LOGIN_ESTUDIANTE", "Respuesta: $respuestaTexto")
                    val respuesta = try {
                        JSONObject(respuestaTexto)
                    } catch (e: Exception) {
                        JSONObject()
                    }
                    runOnUiThread {
                        btnLogin.isEnabled = true
                        if (codigo == 200) {
                            val idUsuario = respuesta.optLong("idUsuario", -1)
                            val tipoCuenta = respuesta.optString("tipoCuenta", "ESTUDIANTE")
                            val token = respuesta.optString("token", "")

                            if (idUsuario <= 0 || token.isBlank()) {
                                Toast.makeText(
                                    this,
                                    "Respuesta de inicio de sesión no válida",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@runOnUiThread
                            }

                            SesionUsuario.guardar(
                                this,
                                idUsuario,
                                tipoCuenta,
                                token
                            )

                            Log.d("LOGIN_ESTUDIANTE", "Sesión guardada. ID: $idUsuario")

                            val intent = Intent(
                                this@login_estudiante,
                                estudiante_inicio::class.java
                            )

                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                            startActivity(intent)

                            Log.d("LOGIN_ESTUDIANTE", "Abriendo pantalla de inicio")

                            finish()

                        } else {
                            Toast.makeText(
                                this,
                                respuesta.optString(
                                    "mensaje",
                                    "Error al iniciar sesión"
                                ),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    Log.e(
                        "LOGIN_ESTUDIANTE",
                        "Error al conectar con la API",
                        e
                    )
                    runOnUiThread {
                        btnLogin.isEnabled = true
                        Toast.makeText(
                            this,
                            "Error: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } finally {
                    conexion?.disconnect()
                }
            }
        }
        txtRegistro.setOnClickListener {
            val intent = Intent(
                this,
                registro_estudiante::class.java
            )
            startActivity(intent)
        }
    }
    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
