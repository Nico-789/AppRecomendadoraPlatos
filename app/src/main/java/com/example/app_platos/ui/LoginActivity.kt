package com.example.app_platos.ui

import android.content.Intent
import android.graphics.Color
import androidx.core.graphics.toColorInt
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

import com.example.app_platos.R
import com.example.app_platos.data.SessionManager
import com.example.app_platos.data.api.RetrofitClient
import com.example.app_platos.data.dto.LoginRequest
import com.example.app_platos.data.dto.RegisterRequest

class LoginActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    // Tabs
    private lateinit var btnTabLogin: Button
    private lateinit var btnTabRegister: Button

    // Formularios
    private lateinit var formLogin: LinearLayout
    private lateinit var formRegister: LinearLayout

    // Campos login
    private lateinit var etLoginEmail: TextInputEditText
    private lateinit var etLoginPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton

    // Campos registro
    private lateinit var etRegisterName: TextInputEditText
    private lateinit var etRegisterEmail: TextInputEditText
    private lateinit var etRegisterPassword: TextInputEditText
    private lateinit var etRegisterConfirmPassword: TextInputEditText
    private lateinit var btnRegister: MaterialButton

    // Indicador de carga
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el contenido detrás de la barra de estado
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_login)

        // Ajusta el padding del header para no solaparse con la barra de estado
        val headerSection = findViewById<LinearLayout>(R.id.headerSection)
        ViewCompat.setOnApplyWindowInsetsListener(headerSection) { view, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val extraPadding = (24 * resources.displayMetrics.density).toInt()
            view.setPadding(
                view.paddingLeft,
                statusBarHeight + extraPadding,
                view.paddingRight,
                view.paddingBottom
            )
            insets
        }

        sessionManager = SessionManager(this)

        // Si ya hay sesión activa, ir directamente a la app
        if (sessionManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        initViews()
        setupTabs()
        setupButtons()
    }

    private fun initViews() {
        btnTabLogin = findViewById(R.id.btnTabLogin)
        btnTabRegister = findViewById(R.id.btnTabRegister)

        formLogin = findViewById(R.id.formLogin)
        formRegister = findViewById(R.id.formRegister)

        etLoginEmail = findViewById(R.id.etLoginEmail)
        etLoginPassword = findViewById(R.id.etLoginPassword)
        btnLogin = findViewById(R.id.btnLogin)

        etRegisterName = findViewById(R.id.etRegisterName)
        etRegisterEmail = findViewById(R.id.etRegisterEmail)
        etRegisterPassword = findViewById(R.id.etRegisterPassword)
        etRegisterConfirmPassword = findViewById(R.id.etRegisterConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)

        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupTabs() {
        btnTabLogin.setOnClickListener { showLoginForm() }
        btnTabRegister.setOnClickListener { showRegisterForm() }
    }

    private fun setupButtons() {
        btnLogin.setOnClickListener { performLogin() }
        btnRegister.setOnClickListener { performRegister() }
    }

    private fun showLoginForm() {
        formLogin.visibility = View.VISIBLE
        formRegister.visibility = View.GONE
        btnTabLogin.setBackgroundResource(R.drawable.tab_active_background)
        btnTabLogin.setTextColor(Color.WHITE)
        btnTabRegister.setBackgroundColor(Color.TRANSPARENT)
        btnTabRegister.setTextColor("#9E9E9E".toColorInt())
    }

    private fun showRegisterForm() {
        formLogin.visibility = View.GONE
        formRegister.visibility = View.VISIBLE
        btnTabRegister.setBackgroundResource(R.drawable.tab_active_background)
        btnTabRegister.setTextColor(Color.WHITE)
        btnTabLogin.setBackgroundColor(Color.TRANSPARENT)
        btnTabLogin.setTextColor("#9E9E9E".toColorInt())
    }

    private fun performLogin() {
        val email = etLoginEmail.text.toString().trim()
        val password = etLoginPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        lifecycleScope.launch {
            try {
                // El servidor devuelve: {id, email, nombre, fecha_creacion} — sin token JWT
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.login(LoginRequest(email, password))
                }

                withContext(Dispatchers.Main) {
                    if (!response.id.isNullOrEmpty()) {
                        // Guardamos el ID del usuario como identificador de sesión
                        sessionManager.saveToken(response.id!!)
                        sessionManager.saveUserId(response.id!!)
                        sessionManager.saveUserEmail(response.email ?: email)
                        sessionManager.saveUserName(response.nombre ?: "")
                        navigateToMain()
                    } else {
                        Toast.makeText(this@LoginActivity, "No se pudo iniciar sesión", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: HttpException) {
                val rawError = e.response()?.errorBody()?.string() ?: ""
                withContext(Dispatchers.Main) {
                    val serverMsg = try {
                        org.json.JSONObject(rawError).optString("detail").ifEmpty { null }
                    } catch (_: Exception) { null }

                    val msg = serverMsg ?: when (e.code()) {
                        401 -> "Email o contraseña incorrectos"
                        422 -> "Datos inválidos — verifica los campos enviados"
                        else -> "Error del servidor (${e.code()})"
                    }
                    Toast.makeText(this@LoginActivity, msg, Toast.LENGTH_LONG).show()
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Error de conexión. Verifica tu red.", Toast.LENGTH_LONG).show()
                }
            } finally {
                withContext(Dispatchers.Main) { setLoading(false) }
            }
        }
    }

    private fun performRegister() {
        val name = etRegisterName.text.toString().trim()
        val email = etRegisterEmail.text.toString().trim()
        val password = etRegisterPassword.text.toString().trim()
        val confirmPassword = etRegisterConfirmPassword.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        lifecycleScope.launch {
            try {
                // La API devuelve: { id, email, nombre, fecha_creacion } — sin token
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.registro(RegisterRequest(name, email, password))
                }

                withContext(Dispatchers.Main) {
                    if (!response.id.isNullOrEmpty()) {
                        // Registro exitoso: informar al usuario y llevar al login
                        Toast.makeText(
                            this@LoginActivity,
                            "¡Cuenta creada exitosamente! Ahora inicia sesión.",
                            Toast.LENGTH_LONG
                        ).show()
                        // Pre-llenar el email en el formulario de login
                        etLoginEmail.setText(email)
                        etLoginPassword.text?.clear()
                        // Cambiar al tab de login
                        showLoginForm()
                    } else {
                        Toast.makeText(this@LoginActivity, "No se pudo crear la cuenta", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: HttpException) {
                withContext(Dispatchers.Main) {
                    val msg = when (e.code()) {
                        409 -> "El correo ya está registrado"
                        400 -> "Datos inválidos, revisa los campos"
                        422 -> "Formato de datos incorrecto"
                        else -> "Error del servidor (${e.code()})"
                    }
                    Toast.makeText(this@LoginActivity, msg, Toast.LENGTH_LONG).show()
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Error de conexión. Verifica tu red.", Toast.LENGTH_LONG).show()
                }
            } finally {
                withContext(Dispatchers.Main) { setLoading(false) }
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnLogin.isEnabled = !isLoading
        btnRegister.isEnabled = !isLoading
        btnTabLogin.isEnabled = !isLoading
        btnTabRegister.isEnabled = !isLoading
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}

