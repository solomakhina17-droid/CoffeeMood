package com.example.coffeemood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.example.coffeemood.databinding.FragmentCategoryBinding

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private var categoryId: Int = 0
    private var titleRes: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Достаём то, что передал главный экран
        categoryId = requireArguments().getInt(ARG_CATEGORY_ID)
        titleRes = requireArguments().getInt(ARG_TITLE_RES)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Заголовок экрана: «Кофе», «Чай», «Матча» или «Десерты»
        binding.tvCategoryTitle.setText(titleRes)

        // Стрелка назад возвращает на главный экран
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_CATEGORY_ID = "category_id"
        private const val ARG_TITLE_RES = "title_res"

        // Так главный экран создаёт этот фрагмент и передаёт ему данные
        fun newInstance(categoryId: Int, titleRes: Int) = CategoryFragment().apply {
            arguments = bundleOf(
                ARG_CATEGORY_ID to categoryId,
                ARG_TITLE_RES to titleRes
            )
        }
    }
}