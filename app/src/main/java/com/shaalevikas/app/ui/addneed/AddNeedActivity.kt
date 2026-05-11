package com.shaalevikas.app.ui.addneed

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.R
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.databinding.ActivityAddNeedBinding
import com.shaalevikas.app.utils.Constants

class AddNeedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNeedBinding
    private val selectedImageUris = mutableListOf<String>()
    private var videoUri: String = ""
    private var editNeedId: Int = -1
    private var isEditMode = false

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        handleImageSelection(uris)
    }

    private val videoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            try {
                contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {}
            videoUri = it.toString()
            binding.tvVideoName.text = it.lastPathSegment ?: "Video selected"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddNeedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        isEditMode = intent.getBooleanExtra(Constants.EXTRA_IS_EDIT, false)
        editNeedId = intent.getIntExtra(Constants.EXTRA_NEED_ID, -1)

        setupCategorySpinner()
        setupClickListeners()

        if (isEditMode && editNeedId != -1) {
            binding.tvScreenTitle.text = getString(R.string.edit_need)
            loadExistingNeed()
        }
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf(
            Constants.CATEGORY_INFRASTRUCTURE,
            Constants.CATEGORY_STATIONERY,
            Constants.CATEGORY_TECHNOLOGY,
            Constants.CATEGORY_SPORTS,
            Constants.CATEGORY_LIBRARY,
            Constants.CATEGORY_SANITATION
        )
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = spinnerAdapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnAddImage.setOnClickListener {
            if (selectedImageUris.size >= Constants.MAX_IMAGES) {
                Snackbar.make(binding.root, getString(R.string.max_images_error), Snackbar.LENGTH_SHORT).show()
            } else {
                imagePicker.launch("image/*")
            }
        }

        binding.btnAddVideo.setOnClickListener {
            videoPicker.launch("video/*")
        }

        binding.btnSaveProject.setOnClickListener {
            saveProject()
        }
    }

    private fun loadExistingNeed() {
        val need = JsonManager.getNeedById(this, editNeedId) ?: return
        binding.etTitle.setText(need.title)
        binding.etDescription.setText(need.description)
        binding.etAmount.setText(need.cost.toString())
        videoUri = need.videoUri ?: ""
        if (videoUri.isNotBlank()) binding.tvVideoName.text = "Video selected"

        selectedImageUris.clear()
        selectedImageUris.addAll(need.beforeImages)
        refreshImagePreviews()
    }

    private fun handleImageSelection(uris: List<Uri>) {
        val available = Constants.MAX_IMAGES - selectedImageUris.size
        val toAdd = uris.take(available)
        if (uris.size > available) {
            Snackbar.make(binding.root, getString(R.string.max_images_error), Snackbar.LENGTH_SHORT).show()
        }
        
        toAdd.forEach { uri ->
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {}
        }
        
        selectedImageUris.addAll(toAdd.map { it.toString() })
        refreshImagePreviews()
    }

    private fun refreshImagePreviews() {
        val container = binding.imagePreviewContainer
        // Keep first child (the add button), remove rest
        while (container.childCount > 1) {
            container.removeViewAt(1)
        }

        selectedImageUris.forEachIndexed { index, uriStr ->
            val view = LayoutInflater.from(this).inflate(R.layout.item_image_preview, container, false)
            val ivPreview = view.findViewById<ImageView>(R.id.ivPreview)
            val btnRemove = view.findViewById<ImageButton>(R.id.btnRemove)

            try {
                ivPreview.load(uriStr) {
                    crossfade(true)
                    error(R.drawable.ic_placeholder_school)
                    placeholder(R.drawable.ic_placeholder_school)
                }
            } catch (e: Exception) {
                ivPreview.setImageResource(R.drawable.ic_placeholder_school)
            }

            btnRemove.setOnClickListener {
                if (index < selectedImageUris.size) {
                    selectedImageUris.removeAt(index)
                    refreshImagePreviews()
                }
            }
            container.addView(view)
        }

        binding.tvImageCount.text = "${selectedImageUris.size}/5 selected"
    }

    private fun saveProject() {
        val title = binding.etTitle.text?.toString()?.trim() ?: ""
        val description = binding.etDescription.text?.toString()?.trim() ?: ""
        val amountStr = binding.etAmount.text?.toString()?.trim() ?: ""

        if (title.isBlank() || description.isBlank() || amountStr.isBlank()) {
            Snackbar.make(binding.root, getString(R.string.fill_all_fields), Snackbar.LENGTH_SHORT).show()
            return
        }

        val amount = amountStr.toIntOrNull() ?: 0
        if (amount <= 0) {
            Snackbar.make(binding.root, getString(R.string.amount_must_be_positive), Snackbar.LENGTH_SHORT).show()
            return
        }

        val category = binding.spinnerCategory.selectedItem?.toString() ?: Constants.CATEGORY_INFRASTRUCTURE

        if (isEditMode && editNeedId != -1) {
            val existing = JsonManager.getNeedById(this, editNeedId) ?: return
            val updated = existing.copy(
                title = title,
                description = description,
                cost = amount,
                category = category,
                beforeImages = selectedImageUris.toMutableList(),
                videoUri = videoUri
            )
            JsonManager.updateNeed(this, updated)
        } else {
            val need = Need(
                id = 0,
                title = title,
                description = description,
                cost = amount,
                category = category,
                beforeImages = selectedImageUris.toMutableList(),
                videoUri = videoUri
            )
            JsonManager.addNeed(this, need)
        }

        Snackbar.make(binding.root, "Project saved! 🎉", Snackbar.LENGTH_SHORT).show()
        finish()
    }
}
