package com.example.fpconnect.estudiante

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.fpconnect.ApiConfig
import com.example.fpconnect.R
import com.example.fpconnect.SesionUsuario
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class estudiante_inicio : AppCompatActivity() {
    private lateinit var adaptadorOfertas: OfertaAdapter
    private fun inscribirseEnOferta(idOferta: Long) {
        val idUsuario = SesionUsuario.obtenerId(this)
        val token = SesionUsuario.obtenerToken(this)

        if (idUsuario <= 0L || token.isNullOrBlank()) {
            Toast.makeText(
                this,
                "Debes iniciar sesión",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        adaptadorOfertas.actualizarEstado(idOferta, true)

        Thread {
            var conexion: HttpURLConnection? = null

            try {
                val url = URL(
                    "${ApiConfig.BASE_URL}/api/estudiantes/$idUsuario/solicitudes"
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
                    "Authorization",
                    "Bearer $token"
                )

                val datos = JSONObject().apply {
                    put("idOferta", idOferta)
                }

                conexion.outputStream.use {
                    it.write(
                        datos.toString()
                            .toByteArray(Charsets.UTF_8)
                    )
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

                runOnUiThread {
                    if (codigo == 201) {
                        adaptadorOfertas.actualizarEstado(idOferta, false, true)

                        val dialogo = AlertDialog.Builder(this)
                            .setTitle("Inscripción realizada")
                            .setMessage("Te has inscrito correctamente. " + "La solicitud está en estado Enviada.")
                            .setPositiveButton("Ver solicitudes") { _, _ ->
                                val intent = Intent(
                                    this,
                                    estudiante_solicitudes::class.java
                                )
                                startActivity(intent)
                            }
                            .setNegativeButton("Cerrar", null)
                            .show()

                        dialogo.window?.setBackgroundDrawableResource(
                            R.drawable.fondo_dialogo
                        )

                        dialogo.getButton(
                            AlertDialog.BUTTON_POSITIVE
                        ).setTextColor(
                            getColor(R.color.texto_azul_oscuro)
                        )
                    } else {
                        adaptadorOfertas.actualizarEstado(idOferta, false)

                        val mensaje = try {
                            JSONObject(respuestaTexto).optString(
                                "mensaje",
                                "Error al realizar la inscripción"
                            )
                        } catch (e: Exception) {
                            "Error al realizar la inscripción"
                        }

                        Toast.makeText(
                            this,
                            "HTTP $codigo: $mensaje",
                            Toast.LENGTH_LONG
                        ).show()

                        android.util.Log.e(
                            "INSCRIPCION",
                            "HTTP $codigo - Respuesta: $respuestaTexto"
                        )
                    }

                }

            } catch (e: Exception) {
                runOnUiThread {
                    adaptadorOfertas.actualizarEstado(idOferta, false)

                    Toast.makeText(
                        this,
                        "Error de conexión: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } finally {
                conexion?.disconnect()
            }
        }.start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.estudiante_inicio)

        val btnSolicitudes = findViewById<ImageButton>(R.id.btnSolicitudes)
        val btnPerfil = findViewById<ImageButton>(R.id.btnPerfil)

        btnSolicitudes.setOnClickListener {
            val intent = Intent(this, estudiante_solicitudes::class.java)
            startActivity(intent)
        }

        btnPerfil.setOnClickListener {
            val intent = Intent(this, estudiante_perfil::class.java)
            startActivity(intent)
        }

        val recyclerOfertas = findViewById<RecyclerView>(R.id.recyclerOfertas)

        val listaOfertas = mutableListOf<OfertaEstudiante>()

        adaptadorOfertas = OfertaAdapter(listaOfertas) { idOferta -> inscribirseEnOferta(idOferta) }

        recyclerOfertas.layoutManager = LinearLayoutManager(this)
        recyclerOfertas.adapter = adaptadorOfertas

        Thread {
            var conexion: HttpURLConnection? = null

            try {
                val url = URL("${ApiConfig.BASE_URL}/api/ofertas")

                conexion = url.openConnection() as HttpURLConnection
                conexion.connectTimeout = 5000
                conexion.readTimeout = 5000

                val respuesta = conexion.inputStream
                    .bufferedReader().use { it.readText() }

                val ofertas = JSONArray(respuesta)
                val nuevasOfertas = mutableListOf<OfertaEstudiante>()

                for (i in 0 until ofertas.length()) {

                    val oferta = ofertas.getJSONObject(i)

                    nuevasOfertas.add(
                        OfertaEstudiante(
                            oferta.getLong("idOferta"),
                            oferta.getString("empresa"),
                            oferta.getString("puesto"),
                            oferta.getString("descripcion")
                        )
                    )
                }

                runOnUiThread {
                    listaOfertas.clear()
                    listaOfertas.addAll(nuevasOfertas)
                    adaptadorOfertas.notifyDataSetChanged()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } finally {
                conexion?.disconnect()
            }

        }.start()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.inicio)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}