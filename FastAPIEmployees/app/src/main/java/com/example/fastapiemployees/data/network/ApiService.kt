
package com.example.fastapiemployees.data.network

import com.example.fastapiemployees.data.model.Empleado
import com.example.fastapiemployees.data.model.EmpleadoCreate
import com.example.fastapiemployees.data.request.LoginRequest
import retrofit2.Response
import retrofit2.http.*

data class TokenResponse(val access_token: String, val token_type: String)
data class RegisterRequest(val username: String, val password: String)
data class ChangePasswordRequest(val new_password: String)

interface ApiService {
    @POST("/auth/login")
    suspend fun login(@Body usuario: LoginRequest): Response<TokenResponse>

    @POST("/auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<Map<String, Any>>

    @PUT("/auth/change-password")
    suspend fun changePassword(@Body req: ChangePasswordRequest): Response<Map<String, String>>

    @GET("/empleados/")
    suspend fun listarEmpleados(): Response<List<Empleado>>

    @POST("/empleados/")
    suspend fun crearEmpleado(@Body empleado: EmpleadoCreate): Response<Empleado>

    @PUT("/empleados/{id}")
    suspend fun editarEmpleado(@Path("id") id: Int, @Body empleado: EmpleadoCreate): Response<Empleado>

    @DELETE("/empleados/{id}")
    suspend fun eliminarEmpleado(@Path("id") id: Int): Response<Map<String, String>>
}
