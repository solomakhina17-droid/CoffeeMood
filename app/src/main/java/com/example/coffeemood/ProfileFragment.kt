package com.example.coffeemood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showUser()

        // Карандаш, открывает панель «Редактировать»
        binding.btnEditProfile.setOnClickListener {
            EditProfileBottomSheet().show(parentFragmentManager, "edit_profile")
        }

        // Когда в панели сохранили данные, обновляем имя и почту на экране
        parentFragmentManager.setFragmentResultListener(
            EditProfileBottomSheet.RESULT_KEY,
            viewLifecycleOwner
        ) { _, _ -> showUser() }

        // «История заказов»
        binding.rowOrders.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, OrdersFragment())
                .addToBackStack(null)
                .commit()
        }

        // «О приложении»
        binding.rowAbout.setOnClickListener {
            startActivity(Intent(requireContext(), AuthorActivity::class.java))
        }
    }

    // Показывает имя и почту пользователя
    private fun showUser() {
        binding.tvProfileName.text = UserRepository.name
        binding.tvProfileEmail.text = UserRepository.email
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}