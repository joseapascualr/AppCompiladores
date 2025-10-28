package com.example.fastapiemployees

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.fastapiemployees.data.auth.TokenStore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.fastapiemployees.ui.EmpleadoAdapter
import com.example.fastapiemployees.ui.viewmodel.EmpleadoViewModel
import kotlinx.coroutines.delay

class EmpleadosActivity : AppCompatActivity() {
    private val vm: EmpleadoViewModel by viewModels()

    private lateinit var rv: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var btnAgregar: Button
    private lateinit var btnSendEmail: Button
    private lateinit var btnChangePassword: Button
    private lateinit var btnLogout: Button
    private lateinit var adapter: EmpleadoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_empleados)

        rv = findViewById(R.id.rvEmpleados)
        progress = findViewById(R.id.progressBar)
        btnAgregar = findViewById(R.id.btnAgregar)
        btnSendEmail = findViewById(R.id.btnSendEmail)
        btnChangePassword = findViewById(R.id.btnChangePassword)
        btnLogout = findViewById(R.id.btnLogout)

        adapter = EmpleadoAdapter(
            emptyList(),
            onDelete = { emp -> vm.eliminar(emp.id) },
            onEdit = { emp -> mostrarDialogoEditar(emp.id, emp.nombre, emp.puesto, emp.salario) }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        lifecycleScope.launch {
            vm.state.collectLatest { ui ->
                if (!isFinishing) {
                    progress.visibility = if (ui.loading) View.VISIBLE else View.GONE
                }
                adapter.updateData(ui.empleados)
                ui.error?.let { Toast.makeText(this@EmpleadosActivity, it, Toast.LENGTH_LONG).show() }
            }
        }

        btnAgregar.setOnClickListener { mostrarDialogoAgregar() }
        btnSendEmail.setOnClickListener { showSendEmailDialog() }

        btnChangePassword.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }

        btnLogout.setOnClickListener { logout() }

        vm.cargar()
    }

    private fun logout() {
        // 1. Borrar el token
        TokenStore.setToken(null)

        // 2. Navegar a Login y limpiar el historial
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun showSendEmailDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_send_email, null)
        val etTo = view.findViewById<EditText>(R.id.etTo)
        val etSubject = view.findViewById<EditText>(R.id.etSubject)
        val etBody = view.findViewById<EditText>(R.id.etBody)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Enviar correo")
            .setView(view)
            .setPositiveButton("Enviar", null) // Se establece a null para sobreescribirlo
            .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val to = etTo.text.toString().trim()
                if (to.isEmpty()) {
                    etTo.error = "El destinatario es obligatorio"
                    return@setOnClickListener
                }

                // Simulación de envío
                simulateEmailSend(to)

                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun simulateEmailSend(to: String) {
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE // Mostrar spinner
            delay(2000) // Simular espera de 2 segundos
            progress.visibility = View.GONE // Ocultar spinner
            Toast.makeText(this@EmpleadosActivity, "Correo enviado a $to", Toast.LENGTH_LONG).show() // Notificación
        }
    }

    private fun mostrarDialogoAgregar() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_agregar_empleado, null)
        val etNombre = view.findViewById<EditText>(R.id.etNombre)
        val etPuesto = view.findViewById<EditText>(R.id.etPuesto)
        val etSalario = view.findViewById<EditText>(R.id.etSalario)

        AlertDialog.Builder(this)
            .setTitle("Nuevo empleado")
            .setView(view)
            .setPositiveButton("Guardar") { d, _ ->
                val nombre = etNombre.text.toString().trim()
                val puesto = etPuesto.text.toString().trim()
                val salario = etSalario.text.toString().toIntOrNull() ?: 0
                vm.crear(nombre, puesto, salario)
                d.dismiss()
            }
            .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }
            .show()
    }

    private fun mostrarDialogoEditar(id: Int, nombreIni: String, puestoIni: String, salarioIni: Int) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_agregar_empleado, null)
        val etNombre = view.findViewById<EditText>(R.id.etNombre)
        val etPuesto = view.findViewById<EditText>(R.id.etPuesto)
        val etSalario = view.findViewById<EditText>(R.id.etSalario)

        etNombre.setText(nombreIni)
        etPuesto.setText(puestoIni)
        etSalario.setText(salarioIni.toString())

        AlertDialog.Builder(this)
            .setTitle("Editar empleado")
            .setView(view)
            .setPositiveButton("Guardar") { d, _ ->
                val nombre = etNombre.text.toString().trim()
                val puesto = etPuesto.text.toString().trim()
                val salario = etSalario.text.toString().toIntOrNull() ?: 0
                vm.editar(id, nombre, puesto, salario)
                d.dismiss()
            }
            .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }
            .show()
    }
}
