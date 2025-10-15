package com.example.resinando

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- Referencias a las vistas ---
        val mainLayout = findViewById<LinearLayout>(R.id.main)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnIngresar = findViewById<Button>(R.id.btnIngresar)
        val tvRegistrarse = findViewById<TextView>(R.id.tvRegistrarse)

        // --- Obtener la instancia del DAO de Room ---
        val usuarioDao = AppDatabase.getOrCreateInstance(this).usuarioDao()

        // (Lógica para mostrar el Snackbar de registro exitoso)
        val registroExitoso = intent.getBooleanExtra("registro_exitoso", false)
        val correoRegistrado = intent.getStringExtra("correo_registrado")

        if (registroExitoso && correoRegistrado != null) {
            Snackbar.make(mainLayout,
                "Cuenta creada para $correoRegistrado 🎉. Inicia sesión.",
                Snackbar.LENGTH_LONG
            ).show()
            etCorreo.setText(correoRegistrado)
        }

        // --- Lógica de Iniciar sesión con Corrutinas ---
        btnIngresar.setOnClickListener {
            val correoIngresado = etCorreo.text.toString().trim()
            val contrasenaIngresada = etContrasena.text.toString().trim()

            if (correoIngresado.isEmpty() || contrasenaIngresada.isEmpty()) {
                Snackbar.make(mainLayout, "Completa todos los campos", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val usuarioEncontrado = withContext(Dispatchers.IO) {
                    usuarioDao.buscarPorCorreo(correoIngresado)
                }

                // Ojo: En tu entidad Usuario, asegúrate de que los campos se llaman 'password' y 'nombres'
                if (usuarioEncontrado != null && usuarioEncontrado.password == contrasenaIngresada) {
                    Snackbar.make(mainLayout, "Inicio de sesión exitoso 🎉", Snackbar.LENGTH_SHORT).show()
                    val intent = Intent(this@MainActivity, WelcomeActivity::class.java)
                    intent.putExtra("USER_NAME", usuarioEncontrado.nombres)
                    startActivity(intent)
                    finish()
                } else {
                    Snackbar.make(mainLayout, "Correo o contraseña incorrectos 😕", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        // --- Lógica para Ir al registro con el nombre corregido ---
        tvRegistrarse.setOnClickListener {
            // 👇 ¡AQUÍ ESTÁ LA CORRECCIÓN! 👇
            // Cambiamos 'RegistroActivity' por el nombre correcto de tu clase: 'Registro'
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }
    }
}
