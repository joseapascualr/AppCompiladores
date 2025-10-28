package com.example.fastapiemployees

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fastapiemployees.data.network.ChangePasswordRequest
import com.example.fastapiemployees.data.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var etNewPass: EditText
    private lateinit var btnChange: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        etNewPass = findViewById(R.id.etNewPass)
        btnChange = findViewById(R.id.btnChange)

        btnChange.setOnClickListener {
            val p = etNewPass.text.toString().trim()
            if (p.isEmpty()) {
                Toast.makeText(this, "Ingrese la nueva contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val resp = RetrofitClient.instance.changePassword(ChangePasswordRequest(p))
                    runOnUiThread {
                        if (resp.isSuccessful) {
                            Toast.makeText(this@ChangePasswordActivity, "Contraseña actualizada", Toast.LENGTH_LONG).show()
                            finish()
                        } else {
                            Toast.makeText(this@ChangePasswordActivity, "No se pudo actualizar", Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this@ChangePasswordActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
