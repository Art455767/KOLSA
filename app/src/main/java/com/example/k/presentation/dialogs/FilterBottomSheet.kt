package com.example.k.presentation.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.k.R
import com.example.k.databinding.BottomSheetFilterBinding
import com.example.k.domain.models.WorkoutType
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class FilterBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetFilterBinding? = null
    private val binding get() = _binding!!

    private var onFilterSelectedListener: ((WorkoutType?) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnClear.setOnClickListener {
            binding.filterGroup.clearCheck()
            onFilterSelectedListener?.invoke(null)
            dismiss()
        }

        binding.btnApply.setOnClickListener {
            val selectedId = binding.filterGroup.checkedRadioButtonId
            val type = when(selectedId) {
                R.id.radioTraining -> WorkoutType.WORKOUT
                R.id.radioLive -> WorkoutType.LIVE
                R.id.radioComplex -> WorkoutType.COMPLEX
                else -> null
            }
            onFilterSelectedListener?.invoke(type)
            dismiss()
        }
    }

    fun setOnFilterSelectedListener(listener: (WorkoutType?) -> Unit) {
        onFilterSelectedListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}