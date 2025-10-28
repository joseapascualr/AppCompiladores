
package com.example.fastapiemployees

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fastapiemployees.ui.viewmodel.LoginViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var etUsuario: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar

    private val vm: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etUsuario = findViewById(R.id.etUsuario)
        etPassword = findViewById(R.id.etPassword)
        btnLogin  = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)

        lifecycleScope.launch {
            vm.state.collectLatest { s ->
                progressBar.visibility = if (s.loading) View.VISIBLE else View.GONE
                s.error?.let { Toast.makeText(this@LoginActivity, it, Toast.LENGTH_LONG).show() }
            }
        }

        btnLogin.setOnClickListener {
            val u = etUsuario.text.toString().trim()
            val p = etPassword.text.toString().trim()
            if (u.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Ingrese usuario y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            vm.login(u, p) {
                startActivity(Intent(this, EmpleadosActivity::class.java))
                finish()
            }
        }

        val btnGoRegister: Button = findViewById(R.id.btnGoRegister)
        btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

    }
}
