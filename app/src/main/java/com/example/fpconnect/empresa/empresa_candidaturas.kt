package com.example.fpconnect.empresa
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.fpconnect.R

class EmpresaCandidaturas : AppCompatActivity() {
    private var filtro = "Todas"
    private var idOferta = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.empresa_candidaturas)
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
            .setColorFilter(getColor(R.color.fondo_botones))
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
        mostrarCandidaturas()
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
                        val aceptadas = EmpresaInicio.candidaturas.count {
                            it.idOferta == c.idOferta &&
                                    it.estado == "Aceptada"
                        }
                        if (aceptadas < oferta.plazas) {
                            c.estado = "Aceptada"
                            mostrarCandidaturas()
                        } else {
                            Toast.makeText(
                                this,
                                "No quedan plazas disponibles",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    dialogo.setNegativeButton("Rechazar") { _, _ ->
                        c.estado = "Rechazada"
                        mostrarCandidaturas()
                    }
                }
                dialogo.show()
            }
        }
    }
}
