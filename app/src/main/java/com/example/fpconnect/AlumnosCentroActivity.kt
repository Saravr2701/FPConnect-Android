package com.example.fpconnect

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.widget.ImageButton

class AlumnosCentroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alumnos_centro)
        val etBuscar = findViewById<EditText>(R.id.etBuscarAlumnoCentro)
        val tarjetaJesus = findViewById<View>(R.id.tarjetaAlumnoJesus)
        val tarjetaChoquito = findViewById<View>(R.id.tarjetaAlumnoChoquito)

        val btnSolicitudes = findViewById<ImageButton>(R.id.btnSolicitudes)
        val btnAlumno1 = findViewById<Button>(R.id.btnVerAlumno1)
        val btnAlumno2 = findViewById<Button>(R.id.btnVerAlumno2)

        btnSolicitudes.setOnClickListener {
            val intent= Intent(this, SolicitudesCentroActivity::class.java)
            startActivity(intent)
            finish()
        }
        // search alumn
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}
            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                val texto = s.toString().trim()
                // show u ocult tarje Jesus
                tarjetaJesus.visibility =
                    if ("Jesús Navas".contains(texto, ignoreCase = true) || "DAM".contains(texto, ignoreCase = true)) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                // show u ocult tarje Choquito
                tarjetaChoquito.visibility =
                    if ("Choquito JR".contains(texto, ignoreCase = true) || "DAW".contains(texto, ignoreCase = true)) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        btnAlumno1.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Jesús Navas")
                .setMessage(
                    "Ciclo: DAM\n" + "Curso: 2º\n" + "Estado: Prácticas en revisión"
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }
        btnAlumno2.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Choquito JR")
                .setMessage(
                    "Ciclo: DAW\n" + "Curso: 2º\n" + "Estado: Buscando empresa"
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }
    }
}