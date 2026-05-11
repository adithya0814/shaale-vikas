package com.shaalevikas.app.ui.success

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.databinding.ActivitySuccessStoryBinding
import com.shaalevikas.app.utils.Constants
import com.shaalevikas.app.utils.loadImageSafely

class SuccessStoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySuccessStoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySuccessStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val needId = intent.getIntExtra(Constants.EXTRA_NEED_ID, -1)
        val need = JsonManager.getNeedById(this, needId)

        if (need == null) {
            Toast.makeText(this, "Success story not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.tvTitle.text = need.title
        binding.tvDescription.text = need.description

        // Before image (grayscale)
        val beforeImg = need.beforeImages.firstOrNull() ?: ""
        binding.ivBefore.loadImageSafely(beforeImg, this)
        val grayscale = ColorMatrix().apply { setSaturation(0f) }
        binding.ivBefore.colorFilter = ColorMatrixColorFilter(grayscale)

        // After image (color)
        val afterImg = need.afterImages.firstOrNull() ?: beforeImg
        binding.ivAfter.loadImageSafely(afterImg, this)
        binding.ivAfter.colorFilter = null

        // Donor list
        binding.rvDonors.layoutManager = LinearLayoutManager(this)
        binding.rvDonors.adapter = SuccessDonorAdapter(need.donors)
    }
}
