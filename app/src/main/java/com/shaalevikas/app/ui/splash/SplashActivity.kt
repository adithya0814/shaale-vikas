package com.shaalevikas.app.ui.splash

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.shaalevikas.app.databinding.ActivitySplashBinding
import com.shaalevikas.app.ui.dashboard.DashboardActivity
import com.shaalevikas.app.ui.role.RoleSelectionActivity
import com.shaalevikas.app.utils.Constants

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)

        animateSplash()
    }

    private fun animateSplash() {
        // Logo scale + fade animation
        binding.logoCard.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(600)
            .setStartDelay(100)
            .withEndAction {
                // App name fade
                binding.tvAppName.animate()
                    .alpha(1f)
                    .setDuration(400)
                    .withEndAction {
                        binding.tvTagline.animate()
                            .alpha(1f)
                            .setDuration(300)
                            .withEndAction {
                                binding.loadingContainer.animate()
                                    .alpha(1f)
                                    .setDuration(300)
                                    .withEndAction { navigateNext() }
                                    .start()
                            }
                            .start()
                    }
                    .start()
            }
            .start()
    }

    private fun navigateNext() {
        binding.root.postDelayed({
            val savedUserId = prefs.getInt(Constants.KEY_USER_ID, -1)
            val intent = if (savedUserId != -1) {
                Intent(this, DashboardActivity::class.java)
            } else {
                Intent(this, RoleSelectionActivity::class.java)
            }
            startActivity(intent)
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 800)
    }
}
