
package com.example.fpconnect.empresa

import android.content.Intent
import android.os.Bundle
import com.example.fpconnect.ApiConfig
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fpconnect.R
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class EmpresaInicio : AppCompatActivity() {

    private var idEmpresa: Long = -1L
    private lateinit var direccion: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.empresa_inicio)
// Recuperar el ID de la empresa que ha iniciado sesión
        idEmpresa = getSharedPreferences(
            "FPConnectSesion",
            MODE_PRIVATE
        ).getLong("idUsuario", -1L)

// Comprobar que existe una sesión
        if (idEmpresa <= 0L) {
            Toast.makeText(
                this,
                "Debes iniciar sesión",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

// Construir la dirección de la API
        direccion = "${ApiConfig.BASE_URL}/api/empresas/$idEmpresa/ofertas"
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.raizEmpresa)
        ) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            v.setPadding(
                barras.left, barras.top,
                barras.right, barras.bottom
            )
            insets
        }

        findViewById<ImageView>(R.id.imgEmpresaInicio)
            .setColorFilter(getColor(R.color.fondo_botones))

        findViewById<View>(R.id.navEmpresaPublicar)
            .setOnClickListener {
                startActivity(
                    Intent(this, EmpresaPublicar::class.java)
                )
            }

        findViewById<View>(R.id.navEmpresaCandidaturas)
            .setOnClickListener {
                startActivity(
                    Intent(this, EmpresaCandidaturas::class.java)
                )
            }
    }

    override fun onResume() {
        super.onResume()
        if (::direccion.isInitialized) {
            cargarOfertas()
        }
    }

    // Cargar ofertas desde PostgreSQL
    private fun cargarOfertas() {
        Thread {
            try {
                val url = URL(direccion)
                val conexion =
                    url.openConnection() as HttpURLConnection

                try {
                    conexion.requestMethod = "GET"
                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 5000

                    if (conexion.responseCode != 200) {
                        throw Exception(
                            "Error HTTP: ${conexion.responseCode}"
                        )
                    }

                    val respuesta = conexion.inputStream
                        .bufferedReader().use { it.readText() }

                    val datos = JSONArray(respuesta)
                    val nuevasOfertas = mutableListOf<Oferta>()

                    for (i in 0 until datos.length()) {
                        val objeto = datos.getJSONObject(i)

                        nuevasOfertas.add(
                            Oferta(
                                objeto.getInt("id"),
                                objeto.getString("titulo"),
                                objeto.getString("ciclo"),
                                objeto.getString("ubicacion"),
                                objeto.getInt("plazas"),
                                objeto.optString("descripcion", ""),
                                objeto.optString("requisitos", ""),
                                objeto.getString("estado")
                            )
                        )
                    }

                    runOnUiThread {
                        ofertas.clear()
                        ofertas.addAll(nuevasOfertas)
                        mostrarOfertas()
                    }

                } finally {
                    conexion.disconnect()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Error al cargar: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.start()
    }

    // Mostrar las tarjetas de ofertas
    private fun mostrarOfertas() {
        val lista = findViewById<LinearLayout>(
            R.id.listaOfertasEmpresa
        )

        lista.removeAllViews()

        for (oferta in ofertas) {

            val tarjeta = LinearLayout(this)
            tarjeta.orientation = LinearLayout.VERTICAL
            tarjeta.setPadding(30, 25, 30, 25)
            tarjeta.setBackgroundResource(R.drawable.fondo_tarjeta)

            val medidas = LinearLayout.LayoutParams(-1, -2)
            medidas.bottomMargin = 25
            lista.addView(tarjeta, medidas)

            val estado = TextView(this)
            estado.text = oferta.estado

            estado.setTextColor(getColor(
                when (oferta.estado) {
                    "Activa" -> R.color.verde
                    "Pendiente" -> R.color.naranja
                    else -> R.color.gris_texto
                }
            ))

            tarjeta.addView(estado)

            val titulo = TextView(this)
            titulo.text = oferta.titulo
            titulo.textSize = 18f
            titulo.setTextColor(getColor(R.color.black))
            tarjeta.addView(titulo)

            val datos = TextView(this)
            datos.text = "${oferta.ciclo} · ${oferta.ubicacion}\n${oferta.plazas} plazas"
            datos.setTextColor(getColor(R.color.gris_texto))
            tarjeta.addView(datos)

            crearBoton(tarjeta, "Ver candidaturas") {
                val intent = Intent(
                    this, EmpresaCandidaturas::class.java
                )
                intent.putExtra("idOferta", oferta.id)
                startActivity(intent)
            }

            crearBoton(tarjeta, "Gestionar oferta") {
                gestionarOferta(oferta)
            }
        }
    }

    // Ventana para gestionar las ofertas
    private fun gestionarOferta(oferta: Oferta) {

        val contenido = LinearLayout(this)
        contenido.orientation = LinearLayout.VERTICAL
        contenido.setPadding(45, 35, 45, 30)
        contenido.setBackgroundResource(R.drawable.fondo_tarjeta)

        val titulo = TextView(this)
        titulo.text = "Gestionar oferta"
        titulo.textSize = 23f
        titulo.gravity = android.view.Gravity.CENTER
        titulo.setTextColor(getColor(R.color.black))
        titulo.setTypeface(null, android.graphics.Typeface.BOLD)
        contenido.addView(titulo)

        val descripcion = TextView(this)
        descripcion.text = "${oferta.titulo}\nSelecciona una acción"
        descripcion.gravity = android.view.Gravity.CENTER
        descripcion.setTextColor(getColor(R.color.gris_texto))
        descripcion.setPadding(0, 15, 0, 25)
        contenido.addView(descripcion)

        val ventana = AlertDialog.Builder(this)
            .setView(contenido)
            .create()

        crearBoton(contenido, "Modificar oferta") {
            ventana.dismiss()

            val intent = Intent(
                this, EmpresaPublicar::class.java
            )

            intent.putExtra("idOferta", oferta.id)
            startActivity(intent)
        }

        if (oferta.estado == "Finalizada") {

            crearBoton(contenido, "Activar oferta") {
                ventana.dismiss()
                cambiarEstado(oferta.id, "ACTIVA")            }

        } else if (oferta.estado == "Activa") {

            crearBoton(contenido, "Finalizar oferta") {
                ventana.dismiss()
                cambiarEstado(oferta.id, "CERRADA")            }
        }

        crearBoton(contenido, "Eliminar oferta") {
            ventana.dismiss()

            AlertDialog.Builder(this)
                .setTitle("Eliminar oferta")
                .setMessage(
                    "¿Seguro que quieres eliminar esta oferta?"
                )
                .setPositiveButton("Eliminar") { _, _ ->
                    eliminarOferta(oferta.id)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        val eliminar = contenido.getChildAt(
            contenido.childCount - 1
        ) as Button

        eliminar.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#FFF0F0")
            )

        eliminar.setTextColor(getColor(R.color.rojo))

        val cancelar = TextView(this)
        cancelar.text = "Cancelar"
        cancelar.gravity = android.view.Gravity.CENTER
        cancelar.setTextColor(getColor(R.color.gris_texto))
        cancelar.setPadding(0, 35, 0, 15)

        cancelar.setOnClickListener {
            ventana.dismiss()
        }

        contenido.addView(cancelar)
        ventana.show()

        ventana.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )
    }

    // Activar o finalizar una oferta
    private fun cambiarEstado(id: Int, estado: String) {

        val datos = JSONObject()
        datos.put("estado", estado)

        realizarOperacion(
            "$direccion/$id/estado",
            "PATCH",
            datos,
            "Estado actualizado correctamente"
        )
    }

    // Eliminar una oferta
    private fun eliminarOferta(id: Int) {

        realizarOperacion(
            "$direccion/$id",
            "DELETE",
            null,
            "Oferta eliminada correctamente"
        )
    }

    // Realizar operaciones en PostgreSQL mediante la API
    private fun realizarOperacion(
        direccion: String,
        metodo: String,
        datos: JSONObject?,
        mensaje: String
    ) {
        Thread {
            try {
                val url = URL(direccion)
                val conexion =
                    url.openConnection() as HttpURLConnection

                try {
                    conexion.requestMethod = metodo
                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 5000

                    if (datos != null) {
                        conexion.setRequestProperty(
                            "Content-Type",
                            "application/json; charset=UTF-8"
                        )

                        conexion.doOutput = true

                        conexion.outputStream.use {
                            it.write(
                                datos.toString()
                                    .toByteArray(Charsets.UTF_8)
                            )
                        }
                    }

                    val codigo = conexion.responseCode

                    if (codigo in 200..299) {

                        runOnUiThread {
                            Toast.makeText(
                                this,
                                mensaje,
                                Toast.LENGTH_SHORT
                            ).show()

                            cargarOfertas()
                        }

                    } else {
                        throw Exception("Error HTTP: $codigo")
                    }

                } finally {
                    conexion.disconnect()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

        }.start()
    }

    private fun crearBoton(
        tarjeta: LinearLayout,
        texto: String,
        accion: () -> Unit
    ) {
        val boton = AppCompatButton(this)
        boton.text = texto
        boton.isAllCaps = false
        boton.setTextColor(getColor(R.color.white))
        boton.setBackgroundResource(R.drawable.fondo_boton_azul)

        val medidas = LinearLayout.LayoutParams(-1, -2)
        medidas.topMargin = 15
        tarjeta.addView(boton, medidas)

        boton.setOnClickListener {
            accion()
        }
    }

    companion object {

        data class Oferta(
            val id: Int,
            var titulo: String,
            var ciclo: String,
            var ubicacion: String,
            var plazas: Int,
            var descripcion: String,
            var requisitos: String,
            var estado: String
        )

        data class Candidatura(
            val idSolicitud: Int,
            val idOferta: Int,
            val alumno: String,
            val ciclo: String,
            var estado: String
        )

        val ofertas = mutableListOf<Oferta>()
        val candidaturas = mutableListOf<Candidatura>()
    }
}
