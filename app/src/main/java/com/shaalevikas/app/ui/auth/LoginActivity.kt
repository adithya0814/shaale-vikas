package com.shaalevikas.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.databinding.ActivityLoginBinding
import com.shaalevikas.app.ui.dashboard.DashboardActivity
import com.shaalevikas.app.utils.Constants

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var role: String = Constants.ROLE_ALUMNI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        role = intent.getStringExtra(Constants.KEY_ROLE) ?: Constants.ROLE_ALUMNI

        binding.tvWelcomeTitle.text = if (role == Constants.ROLE_ADMIN) "Admin Login" else "Alumni Login"

        binding.btnBack.setOnClickListener { finish() }

        binding.tvSignupLink.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            intent.putExtra(Constants.KEY_ROLE, role)
            startActivity(intent)
        }

        binding.btnLogin.setOnClickListener {
            login()
        }
    }

    private fun login() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            return
        }

        val user = JsonManager.getUser(this, email)
        if (user != null && user.password == password) {
            if (user.role != role) {
                Toast.makeText(this, "Invalid role for this account.", Toast.LENGTH_SHORT).show()
                return
            }

            // Save session
            val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
            prefs.edit()
                .putInt(Constants.KEY_USER_ID, user.id)
                .putString(Constants.KEY_USER_NAME, user.name)
                .putString(Constants.KEY_USER_EMAIL, user.email)
                .putString(Constants.KEY_ROLE, user.role)
                .apply()

            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show()
        }
    }
}
