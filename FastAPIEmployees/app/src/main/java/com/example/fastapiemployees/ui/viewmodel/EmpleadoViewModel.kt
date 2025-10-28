package com.example.fastapiemployees.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fastapiemployees.data.model.Empleado
import com.example.fastapiemployees.data.model.EmpleadoCreate
import com.example.fastapiemployees.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Estado unificado para la pantalla
data class EmpleadosUiState(
    val loading: Boolean = false,
    val empleados: List<Empleado> = emptyList(),
    val error: String? = null
)

class EmpleadoViewModel : ViewModel() {

    private val _state = MutableStateFlow(EmpleadosUiState())
    val state: StateFlow<EmpleadosUiState> = _state

    fun cargar() {
        viewModelScope.launch(Dispatchers.IO) {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val listaDeferred = async { RetrofitClient.instance.listarEmpleados() }
                val results = awaitAll(listaDeferred)
                val resp = results.first()
                if (resp.isSuccessful) {
                    _state.value = _state.value.copy(
                        loading = false,
                        empleados = resp.body().orEmpty()
                    )
                } else {
                    _state.value = _state.value.copy(
                        loading = false,
                        error = "Error al cargar empleados"
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message)
            }
        }
    }

    fun crear(nombre: String, puesto: String, salario: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val dto = EmpleadoCreate(nombre, puesto, salario)
                val resp = RetrofitClient.instance.crearEmpleado(dto)
                if (resp.isSuccessful) {
                    val nuevo = resp.body()!!
                    _state.value = _state.value.copy(
                        empleados = listOf(nuevo) + _state.value.empleados
                    )
                } else {
                    _state.value = _state.value.copy(error = "No se pudo crear")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun editar(id: Int, nombre: String, puesto: String, salario: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val dto = EmpleadoCreate(nombre, puesto, salario)
                val resp = RetrofitClient.instance.editarEmpleado(id, dto)
                if (resp.isSuccessful) {
                    val actualizado = resp.body()!!
                    _state.value = _state.value.copy(
                        empleados = _state.value.empleados.map { if (it.id == id) actualizado else it }
                    )
                } else {
                    _state.value = _state.value.copy(error = "No se pudo actualizar")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.instance.eliminarEmpleado(id)
                if (resp.isSuccessful) {
                    _state.value = _state.value.copy(
                        empleados = _state.value.empleados.filterNot { it.id == id }
                    )
                } else {
                    _state.value = _state.value.copy(error = "No se pudo eliminar")
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}
