package com.example.fpconnect.centro

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.ApiConfig
import com.example.fpconnect.R
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class centro_solicitudes : AppCompatActivity() {
    private lateinit var contenedor: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.centro_solicitudes)
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.raizSolicitudesCentro)
        ) { v, insets -> val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout())
            v.setPadding(
                barras.left,
                barras.top,
                barras.right,
                barras.bottom
            )
            insets
        }
        contenedor = findViewById(
            R.id.contenedorSolicitudesCentro
        )
        val btnAlumnos = findViewById<ImageButton>(
            R.id.btnAlumnos
        )
        btnAlumnos.setOnClickListener {
            val intent = Intent(
                this,
                centro_alumnos::class.java
            )
            startActivity(intent)
            finish()
        }
    }
    override fun onResume() {
        super.onResume()
        cargarSolicitudes()
    }
    private fun cargarSolicitudes() {
        val preferencias = getSharedPreferences(
            "FPConnectSesion",
            MODE_PRIVATE
        )
        val idCentro = preferencias.getLong(
            "idUsuario", -1L
        )
        val token = preferencias.getString(
            "token", null
        )
        if (idCentro <= 0L || token.isNullOrBlank()) {
            mostrarMensaje("Debes iniciar sesión")
            return
        }
        mostrarMensaje("Cargando solicitudes...")
        Thread {

            var conexion: HttpURLConnection? = null
            try {
                val url = URL(
                    "${ApiConfig.BASE_URL}/api/centros/$idCentro/solicitudes"
                )
                conexion = url.openConnection()
                        as HttpURLConnection
                conexion.requestMethod = "GET"
                conexion.connectTimeout = 10000
                conexion.readTimeout = 10000
                conexion.setRequestProperty(
                    "Authorization",
                    "Bearer $token"
                )
                val codigo = conexion.responseCode
                if (codigo == 401) {
                    throw Exception(
                        "Sesión caducada. Vuelve a iniciar sesión"
                    )
                }
                if (codigo !in 200..299) {
                    throw Exception("Error HTTP: $codigo")
                }
                val respuesta = conexion.inputStream
                    .bufferedReader()
                    .use { it.readText() }
                val solicitudes = JSONArray(respuesta)
                runOnUiThread {
                    mostrarSolicitudes(solicitudes)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    mostrarMensaje(
                        "Error al cargar: ${e.message}"
                    )
                }
            } finally {
                conexion?.disconnect()
            }
        }.start()
    }

    private fun mostrarSolicitudes(
        solicitudes: JSONArray
    ) {
        contenedor.removeAllViews()
        if (solicitudes.length() == 0) {
            mostrarMensaje(
                "No hay solicitudes de tus alumnos"
            )
            return
        }
        for (i in 0 until solicitudes.length()) {
            val solicitud = solicitudes.getJSONObject(i)
            val tarjeta = layoutInflater.inflate(
                R.layout.tarjeta_solicitud_centro,
                contenedor,
                false
            )
            val alumno = solicitud.getString("alumno")
            val estudios = solicitud.getString("estudios")
            val empresa = solicitud.getString("empresa")
            val puesto = solicitud.getString("puesto")
            val descripcion = solicitud.optString("descripcion")
            val estado = solicitud.getString("estado")
            val resultado = solicitud.getString("resultado")

            tarjeta.findViewById<TextView>(
                R.id.txtAlumnoSolicitud
            ).text = alumno
            tarjeta.findViewById<TextView>(
                R.id.txtEstudiosSolicitud
            ).text = estudios
            tarjeta.findViewById<TextView>(
                R.id.txtEmpresaSolicitud
            ).text = "Empresa: $empresa"
            tarjeta.findViewById<TextView>(
                R.id.txtPuestoSolicitud
            ).text = "Puesto: $puesto"
            tarjeta.findViewById<TextView>(
                R.id.txtEstadoSolicitud
            ).text = "Estado: ${formatearEstado(estado)}"
            val txtResultado = tarjeta.findViewById<TextView>(
                R.id.txtResultadoSolicitud
            )
            txtResultado.text =
                "Resultado: ${formatearEstado(resultado)}"

            // Colores según el resultado
            when (resultado) {
                "ACEPTADA" -> txtResultado.setTextColor(
                    Color.parseColor("#2E7D32")
                )
                "RECHAZADA" -> txtResultado.setTextColor(
                    Color.parseColor("#C62828")
                )
                else -> txtResultado.setTextColor(
                    Color.parseColor("#B77900")
                )
            }
            val btnVerSolicitud = tarjeta.findViewById<Button>(
                R.id.btnVerSolicitudCentro
            )
            btnVerSolicitud.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Solicitud de $alumno")
                    .setMessage(
                        "Ciclo: $estudios\n" +
                                "Empresa: $empresa\n" +
                                "Puesto: $puesto\n" +
                                "Estado: ${formatearEstado(estado)}\n" +
                                "Resultado: ${formatearEstado(resultado)}\n\n" +
                                "Descripción:\n$descripcion"
                    )
                    .setPositiveButton("Cerrar", null)
                    .show()
            }
            contenedor.addView(tarjeta)
        }
    }

    private fun formatearEstado(estado: String): String {
        return when (estado) {
            "ENVIADA" -> "Enviada"
            "EN_REVISION" -> "En revisión"
            "RESUELTA" -> "Resuelta"
            "PENDIENTE" -> "Pendiente"
            "ACEPTADA" -> "Aceptada"
            "RECHAZADA" -> "Rechazada"

            else -> estado
        }
    }
    private fun mostrarMensaje(mensaje: String) {
        contenedor.removeAllViews()
        val texto = TextView(this)
        texto.text = mensaje
        texto.textSize = 16f
        texto.setTextColor(
            Color.parseColor("#145B7A")
        )
        contenedor.addView(texto)
    }
}