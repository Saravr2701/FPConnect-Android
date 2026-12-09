package com.example.fpconnect.centro

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.ApiConfig
import com.example.fpconnect.R
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class centro_alumnos : AppCompatActivity() {
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var contenedor: LinearLayout
    private lateinit var etBuscar: EditText
    private val alumnos = mutableListOf<Alumno>()

    data class Alumno(
        val idUsuario: Long,
        val nombre: String,
        val estudios: String,
        val descripcion: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.centro_alumnos)

        contenedor = findViewById(R.id.contenedorAlumnosCentro)
        etBuscar = findViewById(R.id.etBuscarAlumnoCentro)

        val btnSolicitudes =
            findViewById<ImageButton>(R.id.btnSolicitudes)

        btnSolicitudes.setOnClickListener {
            val intent = Intent(
                this,
                centro_solicitudes::class.java
            )
            startActivity(intent)
            finish()
        }

        // buscador dinamic
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                mostrarAlumnos(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        cargarAlumnos()
    }

    // obtain alumn from api
    private fun cargarAlumnos() {
        // Obtain ID of centro
        val idCentro = getSharedPreferences(
            "FPConnectSesion",
            MODE_PRIVATE
        ).getLong("idUsuario", -1L)

        if (idCentro <= 0L) {
            mostrarMensaje("No se ha encontrado la sesión del centro")
            return
        }

        mostrarMensaje("Cargando alumnos...")

        executor.execute {
            var conexion: HttpURLConnection? = null
            try {
                val url = URL(
                    "${ApiConfig.BASE_URL}/api/centros/$idCentro/alumnos"
                )
                conexion = url.openConnection() as HttpURLConnection
                conexion.requestMethod = "GET"
                conexion.connectTimeout = 10000
                conexion.readTimeout = 10000

                val codigo = conexion.responseCode
                if (codigo !in 200..299) {
                    throw Exception("Error HTTP: $codigo")
                }

                val respuesta = conexion.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                // anwser in list
                val datos = JSONArray(respuesta)
                val nuevosAlumnos = mutableListOf<Alumno>()

                for (i in 0 until datos.length()) {
                    val objeto = datos.getJSONObject(i)
                    val alumno = Alumno(
                        idUsuario = objeto.optLong("idUsuario"),
                        nombre = objeto.optString("nombre").trim(),
                        estudios = objeto.optString("estudios"),
                        descripcion = objeto.optString("descripcion")
                    )
                    nuevosAlumnos.add(alumno)
                }

                runOnUiThread {
                    alumnos.clear()
                    alumnos.addAll(nuevosAlumnos)
                    mostrarAlumnos(etBuscar.text.toString())
                }
            } catch (e: Exception) {
                Log.e(
                    "CENTRO_ALUMNOS",
                    "Error al cargar alumnos",
                    e
                )
                runOnUiThread {
                    mostrarMensaje(
                        "No se pudieron cargar los alumnos: ${e.localizedMessage}"
                    )
                }
            } finally {
                conexion?.disconnect()
            }
        }
    }

    // tarjeta x alumn
    private fun mostrarAlumnos(busqueda: String) {
        contenedor.removeAllViews()
        val filtrados = alumnos.filter { alumno ->
            alumno.nombre.contains(busqueda.trim(), ignoreCase = true) ||
                    alumno.estudios.contains(busqueda.trim(), ignoreCase = true)
        }
        if (filtrados.isEmpty()) {
            val mensaje = if (alumnos.isEmpty()) {
                "Este centro todavía no tiene alumnos registrados"
            } else {
                "No se encontraron alumnos"
            }
            mostrarMensaje(mensaje)
            return
        }

        for (alumno in filtrados) {
            val tarjeta = layoutInflater.inflate(
                R.layout.tarjeta_alumno_centro,
                contenedor,
                false
            )
            val txtInicial = tarjeta.findViewById<TextView>(
                R.id.txtInicialAlumnoCentro
            )
            val txtNombre = tarjeta.findViewById<TextView>(
                R.id.txtNombreAlumnoCentro
            )
            val txtEstudios = tarjeta.findViewById<TextView>(
                R.id.txtEstudiosAlumnoCentro
            )
            val txtDescripcion = tarjeta.findViewById<TextView>(
                R.id.txtDescripcionAlumnoCentro
            )
            val btnVerAlumno = tarjeta.findViewById<Button>(
                R.id.btnVerAlumnoCentro
            )

            txtInicial.text = alumno.nombre
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString() ?: "?"

            txtNombre.text = alumno.nombre
            txtEstudios.text = alumno.estudios.ifBlank {
                "Ciclo no indicado"
            }

            if (alumno.descripcion.isBlank()) {
                txtDescripcion.visibility = View.GONE
            } else {
                txtDescripcion.text = alumno.descripcion
                txtDescripcion.visibility = View.VISIBLE
            }

            btnVerAlumno.setOnClickListener {
                val informacion = buildString {
                    append("Ciclo: ${alumno.estudios}")
                    if (alumno.descripcion.isNotBlank()) {
                        append("\n\n${alumno.descripcion}")
                    }
                }
                AlertDialog.Builder(this)
                    .setTitle(alumno.nombre)
                    .setMessage(informacion)
                    .setPositiveButton("Cerrar", null)
                    .show()
            }
            contenedor.addView(tarjeta)
        }
    }

    private fun mostrarMensaje(mensaje: String) {
        contenedor.removeAllViews()
        val texto = TextView(this).apply {
            text = mensaje
            textSize = 15f
            setTextColor(
                android.graphics.Color.parseColor("#555555")
            )
            setPadding(12, 20, 12, 20)
        }

        contenedor.addView(texto)
    }
    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}