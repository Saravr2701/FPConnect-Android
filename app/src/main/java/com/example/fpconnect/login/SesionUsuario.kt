package com.example.fpconnect

import android.content.Context

object SesionUsuario {
    private const val PREFERENCIAS = "sesion_fpconnect"

    fun guardar(
        context: Context,
        idUsuario: Long,
        tipoCuenta: String,
        token: String
    ) {
        context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        ).edit()
            .putLong("idUsuario", idUsuario)
            .putString("tipoCuenta", tipoCuenta)
            .putString("token", token)
            .apply()
    }

    fun obtenerId(context: Context): Long {
        return context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        ).getLong("idUsuario", -1L)
    }

    fun obtenerToken(context: Context): String? {
        return context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        ).getString("token", null)
    }

    fun cerrarSesion(context: Context) {
        context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        ).edit().clear().apply()
    }
}