package com.example.fpconnect

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
class LoginCentroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_centro)
        val btnLogin = findViewById<Button>(R.id.btnLoginCentro)
        val txtRegistro = findViewById<TextView>(R.id.txtRegistroCentro)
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
                RegistroCentroActivity::class.java
            )
            startActivity(intent)
        }
    }
}
