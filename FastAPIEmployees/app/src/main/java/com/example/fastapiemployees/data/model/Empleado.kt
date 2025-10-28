
package com.example.fastapiemployees.data.model

data class Empleado(
    val id: Int,
    val nombre: String,
    val puesto: String,
    val salario: Int
)

data class EmpleadoCreate(
    val nombre: String,
    val puesto: String,
    val salario: Int
)
