package com.example.fpconnect

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginEmpresaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_empresa)
        val btnLogin = findViewById<Button>(R.id.btnLoginEmpresa)
        val txtRegistro = findViewById<TextView>(R.id.txtRegistroEmpresa)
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
                RegistroEmpresaActivity::class.java
            )
            startActivity(intent)
        }
    }
}
