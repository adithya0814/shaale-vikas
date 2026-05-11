package com.shaalevikas.app.ui.impact

import android.content.Context
import android.content.Intent
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.databinding.ItemImpactCardBinding
import com.shaalevikas.app.ui.success.SuccessStoryActivity
import com.shaalevikas.app.utils.Constants
import com.shaalevikas.app.utils.formatRupees
import com.shaalevikas.app.utils.loadImageSafely

class ImpactAdapter(
    private val needs: List<Need>,
    private val context: Context
) : RecyclerView.Adapter<ImpactAdapter.ImpactVH>() {

    inner class ImpactVH(val binding: ItemImpactCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImpactVH {
        val binding = ItemImpactCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImpactVH(binding)
    }

    override fun getItemCount() = needs.size

    override fun onBindViewHolder(holder: ImpactVH, position: Int) {
        val need = needs.getOrNull(position) ?: return
        val b = holder.binding

        b.tvProjectTitle.text = need.title.takeIf { it.isNotBlank() } ?: "Untitled"
        b.tvCategory.text = need.category.takeIf { it.isNotBlank() } ?: ""
        b.tvCompletionDate.text = "Completed ${need.completionDate.takeIf { it.isNotBlank() } ?: "—"}"
        b.tvFundsRaised.text = "₹${need.collected.formatRupees()}"
        b.tvDonorCount.text = "${need.donorCount} Donors"

        // Before image (grayscale)
        val beforeImg = need.beforeImages.firstOrNull() ?: ""
        b.ivBefore.loadImageSafely(beforeImg, context)
        val grayscale = ColorMatrix().apply { setSaturation(0f) }
        b.ivBefore.colorFilter = ColorMatrixColorFilter(grayscale)

        // After image (color)
        val afterImg = need.afterImages.firstOrNull() ?: beforeImg
        b.ivAfter.loadImageSafely(afterImg, context)
        b.ivAfter.colorFilter = null

        b.btnViewStory.setOnClickListener {
            val intent = Intent(context, SuccessStoryActivity::class.java)
            intent.putExtra(Constants.EXTRA_NEED_ID, need.id)
            context.startActivity(intent)
        }
    }
}
