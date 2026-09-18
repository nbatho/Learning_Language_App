package com.example.languagelearning.feature.course

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.databinding.FragmentCourseBinding
import kotlinx.coroutines.launch

/** TODO: Implement the Khóa học screen and navigation callbacks. */
class CourseFragment : Fragment(R.layout.fragment_course) {
    private var _binding: FragmentCourseBinding? = null
    private val viewModel: CourseViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentCourseBinding.bind(view)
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