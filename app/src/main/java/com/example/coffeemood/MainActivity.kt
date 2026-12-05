package com.example.coffeemood

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeemood.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HomeFragment())
                .commit()
        }
        binding.navHome.isSelected = true
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}