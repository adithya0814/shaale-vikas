package com.shaalevikas.app.ui.halloffame

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.R
import com.shaalevikas.app.databinding.ItemLeaderboardBinding
import com.shaalevikas.app.utils.formatRupees
import com.shaalevikas.app.utils.getInitials
import com.shaalevikas.app.utils.show
import com.shaalevikas.app.utils.hide

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val totalAmount: Int,
    val contributionCount: Int
)

class LeaderboardAdapter(
    private val entries: List<LeaderboardEntry>,
    private val context: Context
) : RecyclerView.Adapter<LeaderboardAdapter.VH>() {

    inner class VH(val binding: ItemLeaderboardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemLeaderboardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount() = entries.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val entry = entries.getOrNull(position) ?: return
        val b = holder.binding

        b.tvRank.text = "#${entry.rank}"
        b.tvInitials.text = entry.name.getInitials()
        b.tvDonorName.text = entry.name
        b.tvContribCount.text = "${entry.contributionCount} contribution${if (entry.contributionCount > 1) "s" else ""}"
        b.tvTotalAmount.text = "₹${entry.totalAmount.formatRupees()}"

        // Show badge for top 10
        if (entry.rank <= 10) {
            b.ivBadge.show()
        } else {
            b.ivBadge.hide()
        }
    }
}
