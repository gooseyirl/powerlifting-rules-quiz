package com.gooseco.technicalrulesquiz.ui.home

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.edit
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.gooseco.technicalrulesquiz.R
import com.gooseco.technicalrulesquiz.data.model.QuizCategory
import com.gooseco.technicalrulesquiz.data.repository.QuizRepository
import com.gooseco.technicalrulesquiz.databinding.FragmentQuizSetupBinding
import com.google.android.material.chip.Chip

class QuizSetupFragment : Fragment() {

    private var _binding: FragmentQuizSetupBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: QuizRepository
    private var categories: List<QuizCategory> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizSetupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = bars.top, bottom = bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        repository = QuizRepository(requireContext())
        categories = repository.getCategories()
        buildCategoryChips()

        binding.card10.setOnClickListener { startQuiz(10) }
        binding.card25.setOnClickListener { startQuiz(25) }
        binding.card50.setOnClickListener { startQuiz(50) }
    }

    /** One filter chip per category; the last choice is remembered, all are on at first. */
    private fun buildCategoryChips() {
        val prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ids = categories.map { it.id }.toSet()
        val saved = prefs.getStringSet(KEY_CATEGORIES, null)?.intersect(ids)
        val selected = if (saved.isNullOrEmpty()) ids else saved
        val counts = repository.getAllQuestions().groupingBy { it.category }.eachCount()

        binding.categoryChips.removeAllViews()
        for (category in categories) {
            val chip = (layoutInflater.inflate(R.layout.item_category_chip, binding.categoryChips, false) as Chip).apply {
                id = View.generateViewId()
                tag = category.id
                text = getString(R.string.quiz_category_chip, category.name, counts[category.id] ?: 0)
                isCheckable = true
                isChecked = category.id in selected
            }
            binding.categoryChips.addView(chip)
        }
        binding.categoryChips.setOnCheckedStateChangeListener { _, _ ->
            prefs.edit { putStringSet(KEY_CATEGORIES, selectedCategories()) }
            showAvailableCount()
        }
        showAvailableCount()
    }

    private fun selectedCategories(): Set<String> =
        binding.categoryChips.checkedChipIds
            .mapNotNull { binding.categoryChips.findViewById<Chip>(it)?.tag as? String }
            .toSet()

    private fun showAvailableCount() {
        val n = repository.getQuestionsInCategories(selectedCategories()).size
        binding.availableCount.text =
            resources.getQuantityString(R.plurals.quiz_available_count, n, n)
    }

    private fun startQuiz(questionCount: Int) {
        val chosen = selectedCategories()
        val args = bundleOf("questionCount" to questionCount)
        // With no categories in the question bank, every question is in play
        if (categories.isNotEmpty() && chosen.isNotEmpty()) {
            args.putStringArray("categories", chosen.toTypedArray())
        }
        findNavController().navigate(R.id.action_quiz_setup_to_quiz, args)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val PREFS = "quiz_setup"
        private const val KEY_CATEGORIES = "categories"
    }
}
