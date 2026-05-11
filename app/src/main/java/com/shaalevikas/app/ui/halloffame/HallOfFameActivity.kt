package com.shaalevikas.app.ui.halloffame

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.databinding.ActivityHallOfFameBinding
import com.shaalevikas.app.utils.formatRupees
import com.shaalevikas.app.utils.getInitials
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show

class HallOfFameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHallOfFameBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHallOfFameBinding.inflate(layoutInflater)
        setContentView(binding.root)
        loadLeaderboard()
    }

    override fun onResume() {
        super.onResume()
        loadLeaderboard()
    }

    private fun loadLeaderboard() {
        val allNeeds = JsonManager.loadNeeds(this)

        // Aggregate donors by name: name -> (totalAmount, count)
        val donorMap = mutableMapOf<String, Pair<Int, Int>>()
        allNeeds.forEach { need ->
            need.donors.forEach { donor ->
                val name = donor.name.trim().takeIf { it.isNotBlank() } ?: "Anonymous"
                val current = donorMap[name] ?: Pair(0, 0)
                donorMap[name] = Pair(current.first + donor.amount, current.second + 1)
            }
        }

        // Sort by total amount descending
        val sorted = donorMap.entries
            .sortedByDescending { it.value.first }
            .mapIndexed { index, entry ->
                LeaderboardEntry(
                    rank = index + 1,
                    name = entry.key,
                    totalAmount = entry.value.first,
                    contributionCount = entry.value.second
                )
            }

        // Podium: top 3
        val top1 = sorted.getOrNull(0)
        val top2 = sorted.getOrNull(1)
        val top3 = sorted.getOrNull(2)

        binding.tvInitials1.text = top1?.name?.getInitials() ?: "?"
        binding.tvName1.text = top1?.name ?: "—"
        binding.tvAmount1.text = "₹${top1?.totalAmount?.formatRupees() ?: "0"}"

        binding.tvInitials2.text = top2?.name?.getInitials() ?: "?"
        binding.tvName2.text = top2?.name ?: "—"
        binding.tvAmount2.text = "₹${top2?.totalAmount?.formatRupees() ?: "0"}"

        binding.tvInitials3.text = top3?.name?.getInitials() ?: "?"
        binding.tvName3.text = top3?.name ?: "—"
        binding.tvAmount3.text = "₹${top3?.totalAmount?.formatRupees() ?: "0"}"

        // Remaining list (rank 4+)
        val remaining = sorted.drop(3)
        if (remaining.isEmpty()) {
            binding.recyclerLeaderboard.hide()
        } else {
            binding.recyclerLeaderboard.show()
            binding.recyclerLeaderboard.layoutManager = LinearLayoutManager(this)
            binding.recyclerLeaderboard.adapter = LeaderboardAdapter(remaining, this)
        }
    }
}
