package com.shaalevikas.app.ui.success

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.data.model.Donor
import com.shaalevikas.app.databinding.ItemDonorListBinding
import com.shaalevikas.app.utils.formatRupees

class SuccessDonorAdapter(private val donors: List<Donor>) : RecyclerView.Adapter<SuccessDonorAdapter.DonorVH>() {

    inner class DonorVH(val binding: ItemDonorListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonorVH {
        val binding = ItemDonorListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DonorVH(binding)
    }

    override fun getItemCount() = donors.size

    override fun onBindViewHolder(holder: DonorVH, position: Int) {
        val donor = donors[position]
        holder.binding.tvDonorName.text = donor.name
        holder.binding.tvDonorAmount.text = "₹${donor.amount.formatRupees()}"
    }
}
