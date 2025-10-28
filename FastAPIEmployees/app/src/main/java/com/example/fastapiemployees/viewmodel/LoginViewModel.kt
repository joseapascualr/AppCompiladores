package com.example.fastapiemployees.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fastapiemployees.data.auth.TokenStore
import com.example.fastapiemployees.data.network.RetrofitClient
import com.example.fastapiemployees.data.request.LoginRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val loading: Boolean = false,
    val error: String? = null
)

class LoginViewModel : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state

    fun login(username: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            _state.value = LoginUiState(loading = true)
            try {
                val resp = RetrofitClient.instance.login(LoginRequest(username, password))
                if (resp.isSuccessful) {
                    val token = resp.body()?.access_token
                    if (!token.isNullOrBlank()) {
                        TokenStore.setToken(token)
                        _state.value = LoginUiState()
                        onSuccess()
                    } else {
                        _state.value = LoginUiState(error = "Token vacío")
                    }
                } else {
                    _state.value = LoginUiState(error = "Credenciales inválidas")
                }
            } catch (e: Exception) {
                _state.value = LoginUiState(error = e.message ?: "Error de red")
            }
        }
    }
}
