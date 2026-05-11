package com.shaalevikas.app.ui.profile

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.User
import com.shaalevikas.app.databinding.ActivityProfileBinding
import com.shaalevikas.app.ui.auth.LoginActivity
import com.shaalevikas.app.ui.role.RoleSelectionActivity
import com.shaalevikas.app.utils.Constants

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var prefs: SharedPreferences
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
        val userId = prefs.getInt(Constants.KEY_USER_ID, -1)

        currentUser = JsonManager.getUserById(this, userId)
        if (currentUser == null) {
            Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupUI()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        binding.etName.setText(currentUser?.name)

        binding.btnSave.setOnClickListener {
            saveChanges()
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun saveChanges() {
        val newName = binding.etName.text.toString().trim()
        val newPassword = binding.etPassword.text.toString()

        if (newName.isBlank()) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        var updatedUser = currentUser!!.copy(name = newName)
        if (newPassword.isNotBlank()) {
            updatedUser = updatedUser.copy(password = newPassword)
        }

        val allUsers = JsonManager.loadUsers(this).toMutableList()
        val index = allUsers.indexOfFirst { it.id == updatedUser.id }
        if (index != -1) {
            allUsers[index] = updatedUser
            if (JsonManager.saveUsers(this, allUsers)) {
                Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
                prefs.edit().putString(Constants.KEY_USER_NAME, newName).apply()
                finish()
            } else {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun logout() {
        prefs.edit().clear().apply()
        
        val intent = Intent(this, RoleSelectionActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
