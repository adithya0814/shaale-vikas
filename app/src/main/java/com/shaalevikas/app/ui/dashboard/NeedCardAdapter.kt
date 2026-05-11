package com.shaalevikas.app.ui.dashboard

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.R
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.databinding.ItemNeedCardBinding
import com.shaalevikas.app.utils.formatRupees
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.loadImageSafely
import com.shaalevikas.app.utils.show

class NeedCardAdapter(
    private val isAdmin: Boolean,
    private val onViewDetails: (Need) -> Unit,
    private val onEdit: (Need) -> Unit,
    private val onDelete: (Need) -> Unit,
    private val onMarkCompleted: (Need) -> Unit
) : ListAdapter<Need, NeedCardAdapter.NeedViewHolder>(DiffCallback) {

    companion object DiffCallback : DiffUtil.ItemCallback<Need>() {
        override fun areItemsTheSame(oldItem: Need, newItem: Need) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Need, newItem: Need) = oldItem == newItem
    }

    inner class NeedViewHolder(private val binding: ItemNeedCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(need: Need, context: Context) {
            // Thumbnail image – safely load first image or placeholder
            val firstImage = need.beforeImages.firstOrNull() ?: ""
            binding.ivThumbnail.loadImageSafely(firstImage, context)

            // Title & description
            binding.tvTitle.text = need.title.takeIf { it.isNotBlank() } ?: "Untitled"
            binding.tvDescription.text = need.description.takeIf { it.isNotBlank() } ?: ""

            // Amount left
            val remaining = need.remaining
            binding.tvAmountLeft.text = "₹${remaining.formatRupees()} left"

            // Progress
            val pct = need.percentage
            binding.progressFunding.progress = pct
            binding.tvPercentFunded.text = "$pct% Funded"
            binding.tvTarget.text = "Target: ₹${need.cost.formatRupees()}"

            // Animate progress bar
            binding.progressFunding.animate()

            // Status badge
            if (need.isCompleted) {
                binding.tvStatusBadge.text = context.getString(R.string.completed)
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_completed)
                binding.tvStatusBadge.setTextColor(context.getColor(R.color.on_secondary_container))
            } else {
                binding.tvStatusBadge.text = context.getString(R.string.active)
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_active)
                binding.tvStatusBadge.setTextColor(context.getColor(R.color.on_primary_container))
            }

            // Urgent badge
            if (need.isUrgent) {
                binding.tvUrgentBadge.show()
            } else {
                binding.tvUrgentBadge.hide()
            }

            // Admin controls
            if (isAdmin) {
                binding.btnMoreOptions.show()
                binding.btnMoreOptions.setOnClickListener { view ->
                    showPopupMenu(view, need)
                }
            } else {
                binding.btnMoreOptions.hide()
            }

            // Card click → details
            binding.cardRoot.setOnClickListener { onViewDetails(need) }
            binding.btnViewDetails.setOnClickListener { onViewDetails(need) }
        }

        private fun showPopupMenu(anchor: View, need: Need) {
            val popup = PopupMenu(anchor.context, anchor)
            popup.menuInflater.inflate(R.menu.menu_need_card, popup.menu)
            
            if (need.isCompleted) {
                popup.menu.findItem(R.id.action_edit)?.isVisible = false
                popup.menu.findItem(R.id.action_mark_completed)?.isVisible = false
            }
            
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_edit -> { onEdit(need); true }
                    R.id.action_delete -> { onDelete(need); true }
                    R.id.action_mark_completed -> { onMarkCompleted(need); true }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NeedViewHolder {
        val binding = ItemNeedCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NeedViewHolder, position: Int) {
        val need = getItem(position) ?: return
        holder.bind(need, holder.itemView.context)
    }
}
