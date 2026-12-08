package com.example.coffeemood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.example.coffeemood.data.CartRepository
import com.example.coffeemood.data.UserRepository
import com.example.coffeemood.databinding.FragmentProfileBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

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

        // открывает панель «Редактировать»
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
            parentFragmentManager.beginTransaction().setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, OrdersFragment())
                .addToBackStack(null)
                .commit()
        }

        // «О приложении»
        binding.rowAbout.setOnClickListener {
            startActivity(Intent(requireContext(), AuthorActivity::class.java))
        }

        // «Выйти» (у гостя кнопка называется «Войти»)
        binding.btnLogout.setOnClickListener {
            binding.btnLogout.isEnabled = false
            val context = requireContext()
            viewLifecycleOwner.lifecycleScope.launch {
                if (!UserRepository.isGuest) CartRepository.clear()
                UserRepository.logout()
                AuthActivity.open(context)
            }
        }
    }

    // Показывает имя и почту
    private fun showUser() {
        val isGuest = UserRepository.isGuest
        binding.tvProfileName.text =
            if (isGuest) getString(R.string.profile_guest_name) else UserRepository.name
        binding.tvProfileEmail.text = UserRepository.email
        binding.tvProfileEmail.isVisible = !isGuest
        binding.btnEditProfile.isVisible = !isGuest
        binding.btnLogout.setText(if (isGuest) R.string.profile_login else R.string.profile_logout)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}