package com.example.fpconnect.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fpconnect.R

class LoginEstudianteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_estudiante)
        //bucamo en el XMl
        val btnLogin = findViewById<Button>(R.id.btnLoginEstudiante)
        val txtRegistro = findViewById<TextView>(R.id.txtRegistroEstudiante)
        btnLogin.setOnClickListener {
            Toast.makeText(
                this,
                "Inicio de sesión pendiente de conectar",
                Toast.LENGTH_SHORT
            ).show()
        }
        txtRegistro.setOnClickListener {
            val intent = Intent(
                this,
                RegistroEstudianteActivity::class.java
            )
            startActivity(intent)
        }
    }
}
