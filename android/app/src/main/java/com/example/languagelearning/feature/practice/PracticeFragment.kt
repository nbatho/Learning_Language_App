package com.example.languagelearning.feature.practice

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.databinding.FragmentPracticeBinding
import kotlinx.coroutines.launch

/** TODO: Implement the Luyện tập screen and navigation callbacks. */
class PracticeFragment : Fragment(R.layout.fragment_practice) {
    private var _binding: FragmentPracticeBinding? = null
    private val viewModel: PracticeViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentPracticeBinding.bind(view)
        _binding = binding
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.placeholderText.setText(state.messageRes)
                    // TODO: Render loading, error, empty and content states.
                }
            }
        }
    }

    override fun onDestroyView() {
        // TODO: Detach RecyclerView adapters and release view-owned media if added.
        _binding = null
        super.onDestroyView()
    }
}