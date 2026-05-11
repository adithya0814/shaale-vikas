package com.shaalevikas.app.ui.role

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.shaalevikas.app.databinding.ActivityRoleSelectionBinding
import com.shaalevikas.app.ui.auth.LoginActivity
import com.shaalevikas.app.utils.Constants

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRoleSelectionBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.cardAdmin.setOnClickListener {
            it.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(80)
                .withEndAction {
                    it.animate().scaleX(1f).scaleY(1f).setDuration(80).withEndAction {
                        navigateToLogin(Constants.ROLE_ADMIN)
                    }.start()
                }
                .start()
        }

        binding.cardAlumni.setOnClickListener {
            it.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(80)
                .withEndAction {
                    it.animate().scaleX(1f).scaleY(1f).setDuration(80).withEndAction {
                        navigateToLogin(Constants.ROLE_ALUMNI)
                    }.start()
                }
                .start()
        }
    }

    private fun navigateToLogin(role: String) {
        val intent = Intent(this, LoginActivity::class.java)
        intent.putExtra(Constants.KEY_ROLE, role)
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}
