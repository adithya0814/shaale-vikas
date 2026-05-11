package com.shaalevikas.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.User
import com.shaalevikas.app.databinding.ActivitySignupBinding
import com.shaalevikas.app.ui.dashboard.DashboardActivity
import com.shaalevikas.app.utils.Constants

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private var role: String = Constants.ROLE_ALUMNI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        role = intent.getStringExtra(Constants.KEY_ROLE) ?: Constants.ROLE_ALUMNI

        binding.tvWelcomeTitle.text = if (role == Constants.ROLE_ADMIN) "Admin Signup" else "Alumni Signup"

        binding.btnBack.setOnClickListener { finish() }

        binding.tvLoginLink.setOnClickListener { finish() }

        binding.btnSignup.setOnClickListener {
            signup()
        }
    }

    private fun signup() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val newUser = User(name = name, email = email, password = password, role = role)
        val createdUser = JsonManager.addUser(this, newUser)

        if (createdUser != null) {
            Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show()
            
            // Save session
            val prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
            prefs.edit()
                .putInt(Constants.KEY_USER_ID, createdUser.id)
                .putString(Constants.KEY_USER_NAME, createdUser.name)
                .putString(Constants.KEY_USER_EMAIL, createdUser.email)
                .putString(Constants.KEY_ROLE, createdUser.role)
                .apply()

            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "User with this email already exists", Toast.LENGTH_SHORT).show()
        }
    }
}
