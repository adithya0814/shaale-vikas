package com.shaalevikas.app.ui.impact

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.databinding.ActivityImpactBinding
import com.shaalevikas.app.utils.formatRupees
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show

class ImpactActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImpactBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImpactBinding.inflate(layoutInflater)
        setContentView(binding.root)
        loadImpactData()
    }

    override fun onResume() {
        super.onResume()
        loadImpactData()
    }

    private fun loadImpactData() {
        val allNeeds = JsonManager.loadNeeds(this)
        val completedNeeds = allNeeds.filter { it.isCompleted }

        // Stats
        binding.tvSchoolsCompleted.text = "${completedNeeds.size} Schools"

        // Count unique donors
        val allDonors = allNeeds.flatMap { it.donors }
        val uniqueDonors = allDonors.map { it.name }.toSet().size
        binding.tvAlumniCount.text = "$uniqueDonors+"

        // Total funds across all needs
        val totalFunds = allNeeds.sumOf { it.collected }
        binding.tvTotalFunds.text = "₹${totalFunds.formatRupees()}"

        // Completed projects list
        if (completedNeeds.isEmpty()) {
            binding.emptyImpact.show()
            binding.recyclerImpact.hide()
        } else {
            binding.emptyImpact.hide()
            binding.recyclerImpact.show()
            binding.recyclerImpact.layoutManager = LinearLayoutManager(this)
            binding.recyclerImpact.adapter = ImpactAdapter(completedNeeds, this)
        }
    }
}
