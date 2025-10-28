package com.tuapp.empleados.model

data class UsuarioLogin(
    val username: String,
    val password: String
)

data class LoginResponse(
    val mensaje: String,
    val usuario: String
)
