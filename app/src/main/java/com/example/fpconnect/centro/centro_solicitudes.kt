package com.example.fpconnect.centro

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.widget.ImageButton
import com.example.fpconnect.R

class centro_solicitudes : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_solicitudes_centro)
        val btnSolicitud1 =findViewById<Button>(R.id.btnSolicitud1Centro)
        val btnSolicitud2= findViewById<Button>(R.id.btnSolicitud2Centro)
        val btnAlumnos=findViewById<ImageButton>(R.id.btnAlumnos)
        //btn barrita inferior
        btnAlumnos.setOnClickListener {
            val intent=Intent(this, centro_alumnos::class.java)
            startActivity(intent)
        }

        btnSolicitud1.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Solicitud de Jesús Navas")
                .setMessage(
                    "Ciclo: DAM - 2º curso\n" + "Empresa: Accenture\n" + "Estado: En revisión"
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }
        btnSolicitud2.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Solicitud de Choquito JR")
                .setMessage(
                    "Ciclo: DAW - 2º curso\n" + "Empresa: NTT DATA\n" + "Estado: Enviada"
                )
                .setPositiveButton("Cerrar", null)
                .show()
        }
    }
}