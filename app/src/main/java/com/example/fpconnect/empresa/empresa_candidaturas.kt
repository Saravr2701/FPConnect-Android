package com.example.fpconnect.empresa
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import org.json.JSONArray
import java.net.HttpURLConnection
import org.json.JSONObject
import java.net.URL
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fpconnect.R
import com.example.fpconnect.ApiConfig

class EmpresaCandidaturas : AppCompatActivity() {
    private var filtro = "Todas"
    private var idOferta = -1
    private var idEmpresa: Long = -1L
    private fun cargarCandidaturas() {
        Thread {
            try {
                val url = URL(
                    "${ApiConfig.BASE_URL}/api/empresas/$idEmpresa/candidaturas"
                )

                val conexion = url.openConnection() as HttpURLConnection

                try {
                    conexion.requestMethod = "GET"
                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 5000

                    if (conexion.responseCode != 200) {
                        throw Exception("Error HTTP: ${conexion.responseCode}")
                    }

                    val respuesta = conexion.inputStream
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }

                    val datos = JSONArray(respuesta)
                    val nuevasCandidaturas =
                        mutableListOf<EmpresaInicio.Companion.Candidatura>()

                    for (i in 0 until datos.length()) {
                        val objeto = datos.getJSONObject(i)

                        nuevasCandidaturas.add(
                            EmpresaInicio.Companion.Candidatura(
                                objeto.getInt("idSolicitud"),
                                objeto.getInt("idOferta"),
                                objeto.getString("alumno"),
                                objeto.getString("ciclo"),
                                objeto.getString("estado")
                            )
                        )
                    }

                    runOnUiThread {
                        EmpresaInicio.candidaturas.clear()
                        EmpresaInicio.candidaturas.addAll(nuevasCandidaturas)
                        mostrarCandidaturas()
                    }

                } finally {
                    conexion.disconnect()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Error al cargar candidaturas: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.empresa_candidaturas)
        // Recu id empre
        idEmpresa = getSharedPreferences(
            "FPConnectSesion",
            MODE_PRIVATE
        ).getLong("idUsuario", -1L)

        if (idEmpresa <= 0L) {
            Toast.makeText(
                this,
                "Debes iniciar sesión",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }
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

        idOferta = intent.getIntExtra("idOferta", -1)
        findViewById<TextView>(R.id.filtroOferta).text =
            EmpresaInicio.ofertas.find {
                it.id == idOferta
            }?.titulo ?: "Todas las ofertas"



        // Filtros
        findViewById<Button>(R.id.btnTodas).setOnClickListener { filtro = "Todas"
            mostrarCandidaturas()
        }
        findViewById<Button>(R.id.btnPendientes).setOnClickListener { filtro = "Pendientes"
            mostrarCandidaturas()
        }
        findViewById<Button>(R.id.btnResueltas).setOnClickListener { filtro = "Resueltas"
            mostrarCandidaturas()
        }

        // Barra inferior
        findViewById<ImageView>(R.id.imgEmpresaCandidaturas)
            ?.setColorFilter(getColor(R.color.fondo_botones))
        findViewById<View>(R.id.navEmpresaInicio).setOnClickListener {
            val intent = Intent(this, EmpresaInicio::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
        findViewById<View>(R.id.navEmpresaPublicar).setOnClickListener {
            startActivity(Intent(this, EmpresaPublicar::class.java))
            finish()
        }
        cargarCandidaturas()
    }

    private fun resolverCandidatura(idSolicitud: Int, resultado: String) {
        Thread {
            try {
                val url = URL(
                    "${ApiConfig.BASE_URL}/api/empresas/$idEmpresa/candidaturas/$idSolicitud/resultado"
                )

                val conexion = url.openConnection() as HttpURLConnection

                try {
                    conexion.requestMethod = "PATCH"
                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 5000

                    conexion.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                    )

                    conexion.doOutput = true

                    val datos = JSONObject()
                    datos.put("resultado", resultado)

                    conexion.outputStream.use {
                        it.write(datos.toString().toByteArray(Charsets.UTF_8))
                    }

                    val codigo = conexion.responseCode

                    if (codigo in 200..299) {
                        runOnUiThread {
                            Toast.makeText(
                                this,
                                "Candidatura actualizada correctamente",
                                Toast.LENGTH_SHORT
                            ).show()

                            cargarCandidaturas()
                        }
                    } else {
                        val error = conexion.errorStream
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }

                        throw Exception(error ?: "Error HTTP: $codigo")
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
    private fun mostrarCandidaturas() {
        val lista = findViewById<LinearLayout>(R.id.listaCandidaturasEmpresa)

        lista.removeAllViews()
        val botones = listOf(
            R.id.btnTodas,
            R.id.btnPendientes,
            R.id.btnResueltas
        )
        botones.forEachIndexed { i, id ->
            val boton = findViewById<Button>(id)
            val seleccionado = listOf("Todas", "Pendientes", "Resueltas")[i] == filtro

            boton.backgroundTintList = null
            boton.setBackgroundResource(
                if (seleccionado) R.drawable.fondo_boton_azul
                else R.drawable.fondo_azul_claro
            )
            boton.setTextColor(
                getColor(
                    if (seleccionado) R.color.white
                    else R.color.fondo_botones
                )
            )
        }

        val candidaturas = EmpresaInicio.candidaturas.filter {
            (idOferta == -1 || it.idOferta == idOferta) &&
                    when (filtro) {
                        "Pendientes" -> it.estado == "Pendiente"

                        "Resueltas" -> it.estado == "Aceptada" ||
                                it.estado == "Rechazada" ||
                                it.estado == "Finalizada"
                        else -> true
                    }
        }

        if (candidaturas.isEmpty()) {
            val mensaje = TextView(this)
            mensaje.text = "No hay candidaturas"
            mensaje.setTextColor(getColor(R.color.gris_texto))
            lista.addView(mensaje)
        }

        for (c in candidaturas) {
            val tarjeta = LinearLayout(this)
            tarjeta.orientation = LinearLayout.VERTICAL
            tarjeta.setPadding(30, 25, 30, 25)
            tarjeta.setBackgroundResource(R.drawable.fondo_tarjeta)

            val medidas = LinearLayout.LayoutParams(-1, -2)
            medidas.bottomMargin = 25
            lista.addView(tarjeta, medidas)

            val estado = TextView(this)
            estado.text = c.estado

            estado.setTextColor(getColor(when (c.estado) {
                "Pendiente" -> R.color.naranja
                "Aceptada" -> R.color.verde
                "Rechazada" -> R.color.rojo
                else -> R.color.gris_texto
            }))

            tarjeta.addView(estado)
            val nombre = TextView(this)
            nombre.text = c.alumno
            nombre.textSize = 18f
            nombre.setTextColor(getColor(R.color.black))
            tarjeta.addView(nombre)

            val oferta = EmpresaInicio.ofertas.find {
                it.id == c.idOferta
            }

            val datos = TextView(this)
            datos.text = "${c.ciclo}\n${oferta?.titulo ?: ""}"
            datos.setTextColor(getColor(R.color.gris_texto))
            tarjeta.addView(datos)

            val boton = AppCompatButton(this)
            boton.text = "Ver candidatura"
            boton.isAllCaps = false
            boton.setTextColor(getColor(R.color.white))
            boton.setBackgroundResource(R.drawable.fondo_boton_azul)
            tarjeta.addView(boton)

            boton.setOnClickListener {

                val dialogo = AlertDialog.Builder(this)
                    .setTitle(c.alumno)
                    .setMessage(
                        "Ciclo: ${c.ciclo}\nEstado: ${c.estado}"
                    )
                    .setNeutralButton("Cerrar", null)

                if (c.estado == "Pendiente" &&
                    oferta?.estado == "Activa") {

                    dialogo.setPositiveButton("Aceptar") { _, _ ->
                        resolverCandidatura(c.idSolicitud, "ACEPTADA")
                    }

                    dialogo.setNegativeButton("Rechazar") { _, _ ->
                        resolverCandidatura(c.idSolicitud, "RECHAZADA")
                    }
                }

                dialogo.show()
            }
        }
    }
}
