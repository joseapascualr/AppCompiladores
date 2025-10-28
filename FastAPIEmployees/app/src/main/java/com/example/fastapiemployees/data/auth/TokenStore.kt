package com.example.fastapiemployees.data.auth

import android.content.Context
import android.content.SharedPreferences
import com.example.fastapiemployees.App
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object TokenStore {

    private val prefs: SharedPreferences by lazy {
        App.context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    }

    private val _token = MutableStateFlow(prefs.getString("jwt_token", null))
    val token = _token.asStateFlow()

    fun setToken(value: String?) {
        prefs.edit().putString("jwt_token", value).apply()
        _token.value = value
    }
}