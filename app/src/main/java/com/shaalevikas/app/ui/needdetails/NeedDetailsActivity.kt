package com.shaalevikas.app.ui.needdetails

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.R
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.databinding.ActivityNeedDetailsBinding
import com.shaalevikas.app.ui.complete.CompleteProjectActivity
import com.shaalevikas.app.ui.pledge.PledgeDialogFragment
import com.shaalevikas.app.utils.Constants
import com.shaalevikas.app.utils.formatRupees
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.loadImageSafely
import com.shaalevikas.app.utils.show

class NeedDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNeedDetailsBinding
    private var needId: Int = -1
    private var isAdmin = false
    private var need: Need? = null
    private lateinit var prefs: SharedPreferences

    private val completeProjectLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            loadAndDisplay()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNeedDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
        isAdmin = prefs.getString(Constants.KEY_ROLE, Constants.ROLE_ALUMNI) == Constants.ROLE_ADMIN
        needId = intent.getIntExtra(Constants.EXTRA_NEED_ID, -1)

        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadAndDisplay()
    }

    private fun loadAndDisplay() {
        need = JsonManager.getNeedById(this, needId) ?: run {
            Snackbar.make(binding.root, "Need not found.", Snackbar.LENGTH_SHORT).show()
            finish()
            return
        }
        displayNeed(need!!)
    }

    private fun displayNeed(need: Need) {
        binding.tvTitle.text = need.title.takeIf { it.isNotBlank() } ?: "Untitled"
        binding.tvDescription.text = need.description
        binding.tvCategory.text = need.category

        // Funding
        binding.tvTargetAmount.text = "₹${need.cost.formatRupees()}"
        binding.tvRemaining.text = "₹${need.remaining.formatRupees()}"
        binding.progressFunding.progress = need.percentage
        binding.tvDonorCount.text = "${need.donorCount} Donors"

        // Carousel
        val images = need.beforeImages.takeIf { it.isNotEmpty() } ?: listOf("ic_placeholder_school")
        setupCarousel(images)

        // Work updates
        if (need.afterImages.isNotEmpty()) {
            binding.workUpdatesCard.show()
            setupWorkImages(need.afterImages)
        } else {
            binding.workUpdatesCard.hide()
        }

        // Donor chips
        binding.chipGroupDonors.removeAllViews()
        need.donors.take(8).forEach { donor ->
            val chip = Chip(this).apply {
                text = "${donor.name} ₹${donor.amount.formatRupees()}"
                isClickable = false
                setChipBackgroundColorResource(R.color.surface_container_lowest)
                setTextColor(getColor(R.color.on_surface))
            }
            binding.chipGroupDonors.addView(chip)
        }

        // Action button
        if (isAdmin) {
            binding.btnDelete.show()
            binding.btnDelete.setOnClickListener { confirmDelete() }
        } else {
            binding.btnDelete.hide()
        }

        when {
            need.isCompleted -> binding.btnPledgeSupport.hide()
            isAdmin -> {
                binding.btnPledgeSupport.show()
                binding.btnPledgeSupport.text = getString(R.string.mark_as_completed)
                binding.btnPledgeSupport.setOnClickListener { markAsCompleted() }
            }
            else -> {
                binding.btnPledgeSupport.show()
                binding.btnPledgeSupport.text = getString(R.string.pledge_support)
                binding.btnPledgeSupport.setOnClickListener {
                    val dialog = PledgeDialogFragment.newInstance(need.id)
                    dialog.onPledgeSuccess = {
                        loadAndDisplay()
                        showThankYouDialog()
                    }
                    dialog.show(supportFragmentManager, "pledge")
                }
            }
        }
    }

    private fun setupCarousel(images: List<String>) {
        binding.viewPagerImages.adapter = CarouselAdapter(images, this)
        buildDots(images.size)
        binding.viewPagerImages.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position, images.size)
            }
        })
    }

    private fun buildDots(count: Int) {
        binding.dotsContainer.removeAllViews()
        repeat(count) { i ->
            val dot = View(this)
            val size = if (i == 0) 24.dpPx else 8.dpPx
            val params = LinearLayout.LayoutParams(size, 4.dpPx)
            params.setMargins(2.dpPx, 0, 2.dpPx, 0)
            dot.layoutParams = params
            dot.setBackgroundColor(Color.WHITE)
            dot.alpha = if (i == 0) 1f else 0.4f
            binding.dotsContainer.addView(dot)
        }
    }

    private fun updateDots(selected: Int, count: Int) {
        for (i in 0 until count) {
            val dot = binding.dotsContainer.getChildAt(i) ?: continue
            val size = if (i == selected) 24.dpPx else 8.dpPx
            val params = dot.layoutParams as? LinearLayout.LayoutParams ?: continue
            params.width = size
            dot.layoutParams = params
            dot.alpha = if (i == selected) 1f else 0.4f
        }
    }

    private fun setupWorkImages(images: List<String>) {
        binding.rvWorkImages.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvWorkImages.adapter = CarouselAdapter(images, this)
    }

    private fun markAsCompleted() {
        if (need == null) return
        val intent = Intent(this, CompleteProjectActivity::class.java)
        intent.putExtra(Constants.EXTRA_NEED_ID, need!!.id)
        completeProjectLauncher.launch(intent)
    }

    private fun showThankYouDialog() {
        AlertDialog.Builder(this)
            .setTitle("Thank You! 🙏")
            .setMessage("Your generous support brings us one step closer to empowering these students. We are deeply grateful for your contribution to our school!")
            .setPositiveButton("You're Welcome") { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.confirm_delete))
            .setMessage(getString(R.string.confirm_delete_message))
            .setPositiveButton(getString(R.string.yes_delete)) { _, _ ->
                if (need != null) {
                    JsonManager.deleteNeed(this, need!!.id)
                    Snackbar.make(binding.root, "Project deleted.", Snackbar.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private val Int.dpPx: Int get() = (this * resources.displayMetrics.density).toInt()
}

/**
 * Reusable carousel adapter for ViewPager2 and horizontal RecyclerView.
 */
class CarouselAdapter(
    private val images: List<String>,
    private val context: Context
) : RecyclerView.Adapter<CarouselAdapter.VH>() {

    inner class VH(val iv: ImageView) : RecyclerView.ViewHolder(iv)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val iv = ImageView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        return VH(iv)
    }

    override fun getItemCount() = images.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.iv.loadImageSafely(images.getOrNull(position), context)
    }
}
