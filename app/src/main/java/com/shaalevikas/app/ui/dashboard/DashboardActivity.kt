package com.shaalevikas.app.ui.dashboard

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.R
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.Need
import com.shaalevikas.app.databinding.ActivityDashboardBinding
import com.shaalevikas.app.ui.addneed.AddNeedActivity
import com.shaalevikas.app.ui.halloffame.HallOfFameActivity
import com.shaalevikas.app.ui.impact.ImpactActivity
import com.shaalevikas.app.ui.needdetails.NeedDetailsActivity
import com.shaalevikas.app.ui.profile.ProfileActivity
import com.shaalevikas.app.utils.Constants
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var prefs: SharedPreferences
    private lateinit var adapter: NeedCardAdapter
    private var allNeeds: List<Need> = emptyList()
    private var isAdmin = false
    private var currentFilter = "all" // all | active | completed | urgent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE)
        isAdmin = prefs.getString(Constants.KEY_ROLE, Constants.ROLE_ALUMNI) == Constants.ROLE_ADMIN

        setupUI()
        setupRecyclerView()
        setupBottomNav()
        setupSearch()
        setupFilterChips()
    }

    override fun onResume() {
        super.onResume()
        loadNeeds()
    }

    private fun setupUI() {
        binding.tvGreeting.text = if (isAdmin)
            getString(R.string.namaste_admin)
        else
            getString(R.string.namaste_alumni)

        if (isAdmin) {
            binding.fabAddNeed.show()
            binding.fabAddNeed.setOnClickListener {
                startActivity(Intent(this, AddNeedActivity::class.java))
            }
        } else {
            binding.fabAddNeed.hide()
            binding.bottomNav.menu.removeItem(R.id.nav_add)
        }

        binding.tvGreetingRole.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        adapter = NeedCardAdapter(
            isAdmin = isAdmin,
            onViewDetails = { need ->
                val intent = Intent(this, NeedDetailsActivity::class.java)
                intent.putExtra(Constants.EXTRA_NEED_ID, need.id)
                startActivity(intent)
            },
            onEdit = { need ->
                val intent = Intent(this, AddNeedActivity::class.java)
                intent.putExtra(Constants.EXTRA_NEED_ID, need.id)
                intent.putExtra(Constants.EXTRA_IS_EDIT, true)
                startActivity(intent)
            },
            onDelete = { need -> confirmDelete(need) },
            onMarkCompleted = { need -> confirmMarkCompleted(need) }
        )
        binding.recyclerNeeds.layoutManager = LinearLayoutManager(this)
        binding.recyclerNeeds.adapter = adapter
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.nav_needs
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_needs -> true
                R.id.nav_add -> {
                    if (isAdmin) {
                        startActivity(Intent(this, AddNeedActivity::class.java))
                    } else {
                        Snackbar.make(binding.root, "Only admins can add needs.", Snackbar.LENGTH_SHORT).show()
                    }
                    false
                }
                R.id.nav_impact -> {
                    startActivity(Intent(this, ImpactActivity::class.java))
                    false
                }
                R.id.nav_hall -> {
                    startActivity(Intent(this, HallOfFameActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { applyFilterAndSearch() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupFilterChips() {
        binding.chipAll.setOnCheckedChangeListener { _, checked -> if (checked) { currentFilter = "all"; applyFilterAndSearch() } }
        binding.chipActive.setOnCheckedChangeListener { _, checked -> if (checked) { currentFilter = "active"; applyFilterAndSearch() } }
        binding.chipCompleted.setOnCheckedChangeListener { _, checked -> if (checked) { currentFilter = "completed"; applyFilterAndSearch() } }
        binding.chipUrgent.setOnCheckedChangeListener { _, checked -> if (checked) { currentFilter = "urgent"; applyFilterAndSearch() } }
    }

    private fun loadNeeds() {
        allNeeds = JsonManager.loadNeeds(this)
        applyFilterAndSearch()
    }

    private fun applyFilterAndSearch() {
        val query = binding.etSearch.text?.toString() ?: ""

        var filtered = when (currentFilter) {
            "active" -> allNeeds.filter { !it.isCompleted }
            "completed" -> allNeeds.filter { it.isCompleted }
            "urgent" -> allNeeds.filter { it.isUrgent }
            else -> allNeeds
        }

        if (query.isNotBlank()) {
            filtered = filtered.filter { need ->
                need.title.contains(query, ignoreCase = true) ||
                need.description.contains(query, ignoreCase = true) ||
                need.category.contains(query, ignoreCase = true)
            }
        }

        adapter.submitList(filtered)

        if (filtered.isEmpty()) {
            binding.emptyState.show()
            binding.recyclerNeeds.hide()
        } else {
            binding.emptyState.hide()
            binding.recyclerNeeds.show()
        }
    }

    private fun confirmDelete(need: Need) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.confirm_delete))
            .setMessage(getString(R.string.confirm_delete_message))
            .setPositiveButton(getString(R.string.yes_delete)) { _, _ ->
                JsonManager.deleteNeed(this, need.id)
                loadNeeds()
                Snackbar.make(binding.root, "Need deleted.", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun confirmMarkCompleted(need: Need) {
        val intent = Intent(this, com.shaalevikas.app.ui.complete.CompleteProjectActivity::class.java)
        intent.putExtra(Constants.EXTRA_NEED_ID, need.id)
        startActivity(intent)
    }
}
