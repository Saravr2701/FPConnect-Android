package com.example.fpconnect.estudiante

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import android.content.res.ColorStateList
import android.graphics.Color
import com.example.fpconnect.SesionUsuario
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.R

class estudiante_perfil : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.estudiante_perfil)

        val btnInicio = findViewById<ImageButton>(R.id.btnInicio)
        val btnSolicitudes = findViewById<ImageButton>(R.id.btnSolicitudes)

        val nombre = findViewById<TextView>(R.id.nombre)
        val estudios = findViewById<TextView>(R.id.estudios)
        val descripcion = findViewById<TextView>(R.id.descripcion)

        nombre.text = "Cargando perfil..."
        estudios.text = "..."
        descripcion.text = "..."

        val contenedor = findViewById<ChipGroup>(R.id.habilidades)
        val tituloHab = findViewById<TextView>(R.id.tituloHab)

        tituloHab.visibility = View.GONE
        contenedor.visibility = View.GONE

        val idUsuario = SesionUsuario.obtenerId(this)
        val token = SesionUsuario.obtenerToken(this)

        if (idUsuario == -1L || token.isNullOrBlank()) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        cargarPerfil(idUsuario)

        btnInicio.setOnClickListener {
            val intent = Intent(this, estudiante_inicio::class.java)
            startActivity(intent)
        }

        btnSolicitudes.setOnClickListener {
            val intent = Intent(this, estudiante_solicitudes::class.java)
            startActivity(intent)
        }
    }

    private fun cargarPerfil(idUsuario: Long) {
        Thread {
            try {
                val url = URL("http://127.0.0.1:8081/api/estudiantes/$idUsuario/perfil")

                val conexion = url.openConnection() as HttpURLConnection
                conexion.requestMethod = "GET"
                conexion.connectTimeout = 5000
                conexion.readTimeout = 5000

                val respuesta = conexion.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                conexion.disconnect()

                val perfil = JSONObject(respuesta)

                runOnUiThread {
                    findViewById<TextView>(R.id.nombre).text = perfil.getString("nombre")

                    findViewById<TextView>(R.id.estudios).text = perfil.getString("estudios")

                    findViewById<TextView>(R.id.descripcion).text = perfil.getString("descripcion")

                    val habilidades = perfil.getJSONArray("habilidades")

                    val contenedor = findViewById<ChipGroup>(R.id.habilidades)
                    val tituloHab = findViewById<TextView>(R.id.tituloHab)

                    contenedor.removeAllViews()

                    if (habilidades.length() == 0) {
                        tituloHab.visibility = View.GONE
                        contenedor.visibility = View.GONE
                    } else {
                        tituloHab.visibility = View.VISIBLE
                        contenedor.visibility = View.VISIBLE


                        for (i in 0 until habilidades.length()) {

                            val habilidad = habilidades.getString(i)

                            val tarjeta = Chip(this@estudiante_perfil).apply {
                                text = habilidad
                                isCheckable = false
                                isClickable = false

                                chipBackgroundColor = ColorStateList.valueOf(getColor(R.color.white))

                                chipStrokeColor = ColorStateList.valueOf(Color.parseColor("#D6D6D6"))

                                chipStrokeWidth = resources.displayMetrics.density

                                setTextColor(getColor(R.color.texto_azul_oscuro))
                                textSize = 14f
                            }
                            contenedor.addView(tarjeta)
                        }
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    findViewById<TextView>(R.id.nombre).text =
                        "Error al cargar el perfil: ${e.message}"
                }
            }
        }.start()
    }
}

data class PerfilEstudiante(
    val nombre: String,
    val estudios: String,
    val descripcion: String
)