package com.example.resinando

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        val usuarioDao = AppDatabase.getOrCreateInstance(this).usuarioDao()

        val nombres = findViewById<EditText>(R.id.etNombres)
        val apellidos = findViewById<EditText>(R.id.etApellidos)
        val correo = findViewById<EditText>(R.id.etCorreo)
        val password = findViewById<EditText>(R.id.etPassword)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val btnRetroceder = findViewById<Button>(R.id.btnRetroceder)

        btnRegistrar.setOnClickListener {
            val nuevonombre = nombres.text.toString().trim()
            val nuevoapellido = apellidos.text.toString().trim()
            val nuevocorreo = correo.text.toString().trim()
            val nuevopassword = password.text.toString().trim()

            // Validación
            if (nuevonombre.isEmpty() || nuevoapellido.isEmpty() || nuevocorreo.isEmpty() || nuevopassword.isEmpty()) {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevoUsuario = Usuario(
                nombres = nuevonombre,
                apellidos = nuevoapellido,
                email = nuevocorreo,
                password = nuevopassword
            )

            // Desactivar el botón para evitar doble click
            btnRegistrar.isEnabled = false
            btnRegistrar.text = "Registrando..."

            lifecycleScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        usuarioDao.insert(nuevoUsuario)
                    }

                    Toast.makeText(this@RegistroActivity, "✅ Usuario registrado con éxito", Toast.LENGTH_SHORT).show()
                    delay(600) // deja que el Toast se vea
                    finish()

                } catch (e: Exception) {
                    Toast.makeText(this@RegistroActivity, "❌ Error al registrar: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    btnRegistrar.isEnabled = true
                    btnRegistrar.text = "Registrar"
                }
            }
        }

        btnRetroceder.setOnClickListener {
            finish()
        }
    }
}
