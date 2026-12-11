package com.example.fpconnect.empresa

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fpconnect.R
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.example.fpconnect.ApiConfig

class EmpresaPublicar : AppCompatActivity() {
    private var idEmpresa: Long = -1L
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.empresa_publicar)
        // Recup id empresa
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

        val titulo = findViewById<EditText>(R.id.tituloOferta)
        val ciclo = findViewById<EditText>(R.id.cicloFormativo)
        val ubicacion = findViewById<EditText>(R.id.ubicacionOferta)
        val plazas = findViewById<EditText>(R.id.numeroPlazas)
        val descripcion = findViewById<EditText>(R.id.descripcionOferta)
        val requisitos = findViewById<EditText>(R.id.requisitosOferta)
        val boton = findViewById<Button>(R.id.btnPublicarOferta)

        val id = intent.getIntExtra("idOferta", -1)
        val oferta = EmpresaInicio.ofertas.find { it.id == id }

        // Si estamos editando una oferta
        if (oferta != null) {

            findViewById<TextView>(R.id.tituloFormulario)
                .text = "Editar oferta"

            titulo.setText(oferta.titulo)
            ciclo.setText(oferta.ciclo)
            ubicacion.setText(oferta.ubicacion)
            plazas.setText(oferta.plazas.toString())
            descripcion.setText(oferta.descripcion)
            requisitos.setText(oferta.requisitos)

            boton.text = "Guardar cambios"
        }

        // Guardar oferta
        boton.setOnClickListener {

            val numero = plazas.text.toString().toIntOrNull()

            if (titulo.text.isBlank() ||
                ciclo.text.isBlank() ||
                ubicacion.text.isBlank() ||
                descripcion.text.isBlank() ||
                requisitos.text.isBlank() ||
                numero == null || numero <= 0
            ) {
                Toast.makeText(
                    this,
                    "Completa correctamente todos los campos",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val datos = JSONObject()

                datos.put("titulo", titulo.text.toString())
                datos.put("ciclo", ciclo.text.toString())
                datos.put("ubicacion", ubicacion.text.toString())
                datos.put("plazas", numero)
                datos.put("descripcion", descripcion.text.toString())
                datos.put("requisitos", requisitos.text.toString())

                guardarOferta(id, datos, boton)
            }
        }

        // Barra inferior
        findViewById<ImageView>(R.id.imgEmpresaPublicar)
            .setColorFilter(getColor(R.color.fondo_botones))

        findViewById<View>(R.id.navEmpresaInicio)
            .setOnClickListener {
                volverInicio()
            }

        findViewById<View>(R.id.navEmpresaCandidaturas)
            .setOnClickListener {
                startActivity(
                    Intent(this, EmpresaCandidaturas::class.java)
                )
                finish()
            }
    }
    // Guardar en PostgreSQL mediante la API
    private fun guardarOferta(
        id: Int,
        datos: JSONObject,
        boton: Button
    ) {

        boton.isEnabled = false

        Thread {
            try {

                val direccion =
                    "${ApiConfig.BASE_URL}/api/empresa/$idEmpresa/ofertas"

                val url = if (id == -1) {
                    URL(direccion)
                } else {
                    URL("$direccion/$id")
                }

                val conexion =
                    url.openConnection() as HttpURLConnection

                try {

                    conexion.requestMethod = if (id == -1) {
                        "POST"
                    } else {
                        "PUT"
                    }

                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 5000

                    conexion.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                    )

                    conexion.doOutput = true

                    conexion.outputStream.use {
                        it.write(datos.toString().toByteArray(Charsets.UTF_8))
                    }

                    val codigo = conexion.responseCode

                    if (codigo in 200..299) {

                        runOnUiThread {

                            Toast.makeText(
                                this,
                                "Oferta guardada correctamente",
                                Toast.LENGTH_SHORT
                            ).show()

                            volverInicio()
                        }

                    } else {
                        throw Exception("Error HTTP: $codigo")
                    }

                } finally {
                    conexion.disconnect()
                }

            } catch (e: Exception) {

                runOnUiThread {

                    boton.isEnabled = true

                    Toast.makeText(
                        this,
                        "Error al guardar: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

        }.start()
    }

    private fun volverInicio() {
        val intent = Intent(this, EmpresaInicio::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }
}
