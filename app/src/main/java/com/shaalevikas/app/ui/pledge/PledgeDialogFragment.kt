package com.shaalevikas.app.ui.pledge

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import com.shaalevikas.app.R
import com.shaalevikas.app.data.JsonManager
import com.shaalevikas.app.data.model.Donor
import com.shaalevikas.app.databinding.DialogPledgeBinding
import com.shaalevikas.app.utils.Constants
import android.content.Context
import android.view.inputmethod.EditorInfo
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show

class PledgeDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogPledgeBinding? = null
    private val binding get() = _binding!!
    private var needId: Int = -1
    var onPledgeSuccess: (() -> Unit)? = null

    companion object {
        fun newInstance(needId: Int): PledgeDialogFragment {
            val fragment = PledgeDialogFragment()
            fragment.arguments = Bundle().apply {
                putInt(Constants.EXTRA_NEED_ID, needId)
            }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        needId = arguments?.getInt(Constants.EXTRA_NEED_ID, -1) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogPledgeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val prefs = requireContext().getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
        val userName = prefs.getString(Constants.KEY_USER_NAME, "")
        if (!userName.isNullOrEmpty()) {
            binding.etDonorName.setText(userName)
        }
        
        setupSupportTypeSpinner()
        setupSubmitButton()

        binding.etDonationAmount.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                validateAndSubmit()
                true
            } else {
                false
            }
        }
    }

    private fun setupSupportTypeSpinner() {
        val types = arrayOf(Constants.SUPPORT_CASH, Constants.SUPPORT_MATERIAL, Constants.SUPPORT_LABOUR)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, types)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSupportType.adapter = adapter
    }

    private fun setupSubmitButton() {
        binding.btnSubmitPledge.setOnClickListener {
            validateAndSubmit()
        }
    }

    private fun validateAndSubmit() {
        val name = binding.etDonorName.text?.toString()?.trim() ?: ""
        val amountStr = binding.etDonationAmount.text?.toString()?.trim() ?: ""

        binding.tvError.hide()

        if (name.isBlank()) {
            showError("Please enter your name.")
            return
        }

        val amount = amountStr.toIntOrNull() ?: 0
        if (amount <= 0) {
            showError(getString(R.string.amount_must_be_positive))
            return
        }

        val need = JsonManager.getNeedById(requireContext(), needId) ?: run {
            showError("Need not found.")
            return
        }

        if (amount > need.remaining) {
            showError(getString(R.string.amount_exceeds_remaining))
            return
        }

        // Update need
        val donor = Donor(name = name, amount = amount)
        need.donors.add(donor)
        need.collected = need.collected + amount

        val success = JsonManager.updateNeed(requireContext(), need)
        if (success) {
            Snackbar.make(requireView(), getString(R.string.pledge_success), Snackbar.LENGTH_LONG).show()
            onPledgeSuccess?.invoke()
            dismiss()
        } else {
            showError("Failed to save pledge. Please try again.")
        }
    }

    private fun showError(msg: String) {
        binding.tvError.text = msg
        binding.tvError.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
