package com.mohamedmosad.todoapp.ui.screens.main.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.mohamedmosad.todoapp.R
import com.mohamedmosad.todoapp.databinding.FragmentSettingsBinding
import com.mohamedmosad.todoapp.ui.utils.ThemeManager

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initThemeDropdown()
    }

    private fun initThemeDropdown() {
        val modes = arrayOf(
            getString(R.string.system_default),
            getString(R.string.light),
            getString(R.string.dark)
        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, modes)
        binding.themeAutoComplete.setAdapter(adapter)

        val currentMode = ThemeManager.getSavedThemeMode(requireContext())
        val selectedIndex = when (currentMode) {
            ThemeManager.MODE_LIGHT -> 1
            ThemeManager.MODE_DARK -> 2
            else -> 0
        }
        binding.themeAutoComplete.setText(modes[selectedIndex], false)

        binding.themeAutoComplete.setOnItemClickListener { _, _, position, _ ->
            val targetMode = when (position) {
                1 -> ThemeManager.MODE_LIGHT
                2 -> ThemeManager.MODE_DARK
                else -> ThemeManager.MODE_SYSTEM
            }
            if (targetMode != currentMode) {
                ThemeManager.saveAndApplyThemeMode(requireContext(), targetMode)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
