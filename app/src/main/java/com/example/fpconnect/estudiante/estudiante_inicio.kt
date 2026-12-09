package com.example.fpconnect.estudiante

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.example.fpconnect.R
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class estudiante_inicio : AppCompatActivity() {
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

        val contenedor = findViewById<LinearLayout>(R.id.contenedorOfertas)

        Thread {
            try {
                //url para la conexion a la tabla a través de internet
                val url = URL("http://127.0.0.1:8081/api/ofertas")
                val conexion = url.openConnection() as HttpURLConnection
                conexion.connectTimeout = 5000
                conexion.readTimeout = 5000

                val respuesta = conexion.inputStream.bufferedReader().use { it.readText() }

                conexion.disconnect()

                val ofertas = JSONArray(respuesta)

                //bucle para recorrer todos los elementos de la tabla y crear su tarjeta correspondiente para cada elemento
                runOnUiThread {
                    for (i in 0 until ofertas.length()) {
                        val oferta = ofertas.getJSONObject(i)

                        val tarjeta = layoutInflater.inflate(R.layout.tarjeta_oferta, contenedor, false)

                        val nombreEmpresa = tarjeta.findViewById<TextView>(R.id.nombreEmpresa)
                        val nombrePuesto = tarjeta.findViewById<TextView>(R.id.nombrePuesto)
                        val descripcionPuesto = tarjeta.findViewById<TextView>(R.id.descripcionPuesto)

                        nombreEmpresa.text = oferta.getString("empresa")
                        nombrePuesto.text = oferta.getString("puesto")
                        descripcionPuesto.text = oferta.getString("descripcion")

                        val btnInscribirse = tarjeta.findViewById<Button>(R.id.btnInscribirse)

                        btnInscribirse.setOnClickListener {
                            val dialogo = AlertDialog.Builder(this)
                                .setTitle("Inscripción realizada")
                                .setMessage("¡Te has inscrito correctamente en la oferta!")
                                .setPositiveButton("Cerrar", null)
                                .show()

                            dialogo.window?.setBackgroundDrawableResource(R.drawable.fondo_dialogo)

                            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getColor(R.color.texto_azul_oscuro))
                        }
                        contenedor.addView(tarjeta)
                    }
                }
            //para capturar errores de, por ejemplo, fallos al iniciar la bd o conectarse a spring
            } catch (e: Exception) {
            runOnUiThread {
                val mensaje = TextView(this)
                mensaje.text = "ERROR: ${e.message}"
                mensaje.textSize = 18f
                contenedor.addView(mensaje)
            }
        }
        }.start()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.inicio)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}