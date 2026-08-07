package com.mohamedmosad.todoapp.ui.screens.add_todo

import android.app.DatePickerDialog

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mohamedmosad.todoapp.database.MyDatabase
import com.mohamedmosad.todoapp.databinding.BottomSheetAddTodoBinding
import com.mohamedmosad.todoapp.ui.model.Todo
import com.mohamedmosad.todoapp.ui.utils.getFormattedDate
import com.mohamedmosad.todoapp.ui.utils.getFormattedTime
import java.util.Calendar

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.mohamedmosad.todoapp.R

class AddTodoBottomSheet : BottomSheetDialogFragment() {
    companion object {
        const val REQUEST_KEY = "add_todo_request"
        private const val ARG_DATE = "arg_date"

        fun newInstance(dateInMillis: Long): AddTodoBottomSheet {
            return AddTodoBottomSheet().apply {
                arguments = Bundle().apply {
                    putLong(ARG_DATE, dateInMillis)
                }
            }
        }
    }

    private var _binding: BottomSheetAddTodoBinding? = null
    private val binding get() = _binding!!

    private var selectedDate: Calendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetAddTodoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val initialDate = arguments?.getLong(ARG_DATE)
        if (initialDate != null && initialDate > 0) {
            selectedDate = Calendar.getInstance().apply { timeInMillis = initialDate }
        }
        initListeners()
        bindDate()
        bindTime()
    }

    private fun bindDate() {
        binding.selectedDate.text = selectedDate.getFormattedDate()
    }

    private fun bindTime() {
        binding.selectedTime.text = selectedDate.getFormattedTime()
    }

    private fun initListeners() {
        binding.addBtn.setOnClickListener {
            if (!isValidForm()) return@setOnClickListener

            val todo = Todo(
                title = binding.titleInputLayout.editText!!.text.toString().trim(),
                description = binding.descriptionInputLayout.editText!!.text.toString().trim(),
                date = selectedDate.timeInMillis, isDone = false
            )

            lifecycleScope.launch(Dispatchers.IO) {
                MyDatabase.getInstance().getTodoDao().addTodo(todo)
                withContext(Dispatchers.Main) {
                    parentFragmentManager.setFragmentResult(REQUEST_KEY, Bundle())
                    dismiss()
                }
            }
        }

        binding.selectedDate.setOnClickListener {
            val picker = DatePickerDialog(
                requireContext(), { _, year, month, day ->
                    selectedDate[Calendar.YEAR] = year
                    selectedDate[Calendar.MONTH] = month
                    selectedDate[Calendar.DAY_OF_MONTH] = day
                    bindDate()
                },
                selectedDate[Calendar.YEAR],
                selectedDate[Calendar.MONTH],
                selectedDate[Calendar.DAY_OF_MONTH]
            )
            picker.show()
        }

        binding.selectedTime.setOnClickListener {
            val picker = TimePickerDialog(requireContext(),
                { _, hour, minute ->
                    selectedDate[Calendar.HOUR_OF_DAY] = hour
                    selectedDate[Calendar.MINUTE] = minute
                    bindTime()
                }, selectedDate[Calendar.HOUR_OF_DAY], selectedDate[Calendar.MINUTE], true
            )
            picker.show()
        }

    }

    private fun isValidForm(): Boolean {
        var isValid = true
        if (binding.titleInputLayout.editText?.text.toString().isEmpty()) {
            binding.titleInputLayout.error = getString(R.string.error_valid_title)
            isValid = false
        } else {
            binding.titleInputLayout.error = null
        }

        if (binding.descriptionInputLayout.editText?.text.toString().isEmpty()) {
            binding.descriptionInputLayout.error = getString(R.string.error_valid_description)
            isValid = false
        } else {
            binding.descriptionInputLayout.error = null
        }
        return isValid
    }
}
