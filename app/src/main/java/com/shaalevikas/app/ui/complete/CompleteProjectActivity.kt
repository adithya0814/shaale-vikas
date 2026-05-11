package com.shaalevikas.app.ui.complete

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.shaalevikas.app.R
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.databinding.ActivityCompleteProjectBinding
import com.shaalevikas.app.utils.Constants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CompleteProjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCompleteProjectBinding
    private val selectedImages = mutableListOf<String>()
    private var needId: Int = -1
    private var need: Need? = null

    private val pickImages = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) {
            val spaceLeft = Constants.MAX_IMAGES - selectedImages.size
            val urisToAdd = uris.take(spaceLeft)
            
            urisToAdd.forEach { uri ->
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (e: Exception) {
                    // Ignore if permission cannot be taken
                }
                selectedImages.add(uri.toString())
            }
            updateImagePreview()
            
            if (uris.size > spaceLeft) {
                Toast.makeText(this, "Maximum ${Constants.MAX_IMAGES} images allowed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCompleteProjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        needId = intent.getIntExtra(Constants.EXTRA_NEED_ID, -1)
        need = JsonManager.getNeedById(this, needId)

        if (need == null) {
            Toast.makeText(this, "Project not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupUI()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnPickImages.setOnClickListener {
            if (selectedImages.size >= Constants.MAX_IMAGES) {
                Toast.makeText(this, "Maximum ${Constants.MAX_IMAGES} images allowed", Toast.LENGTH_SHORT).show()
            } else {
                pickImages.launch("image/*")
            }
        }

        binding.btnComplete.setOnClickListener {
            completeProject()
        }
    }

    private fun updateImagePreview() {
        val container = binding.imagePreviewContainer
        container.removeAllViews()

        selectedImages.forEachIndexed { index, uriStr ->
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
                if (index < selectedImages.size) {
                    selectedImages.removeAt(index)
                    updateImagePreview()
                }
            }
            container.addView(view)
        }
    }

    private fun completeProject() {
        if (selectedImages.isEmpty()) {
            Toast.makeText(this, "Please upload at least one After Photo", Toast.LENGTH_SHORT).show()
            return
        }

        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val dateString = dateFormat.format(Date())

        val updatedNeed = need!!.copy(
            status = Constants.STATUS_COMPLETED,
            afterImages = selectedImages,
            completionDate = dateString
        )

        if (JsonManager.updateNeed(this, updatedNeed)) {
            Toast.makeText(this, "Project marked as completed!", Toast.LENGTH_SHORT).show()
            setResult(RESULT_OK)
            finish()
        } else {
            Toast.makeText(this, "Failed to complete project", Toast.LENGTH_SHORT).show()
        }
    }
}
