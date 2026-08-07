package com.mohamedmosad.todoapp.ui.screens.main.fragments.todo_list

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mohamedmosad.todoapp.database.MyDatabase
import com.mohamedmosad.todoapp.databinding.BottomSheetEditTaskBinding
import com.mohamedmosad.todoapp.ui.model.Todo
import com.mohamedmosad.todoapp.ui.utils.getFormattedDate
import com.mohamedmosad.todoapp.ui.utils.getFormattedTime
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class EditTodoBottomSheet : BottomSheetDialogFragment() {

    companion object {
        const val REQUEST_KEY = "edit_todo_request"
        private const val ARG_ID = "arg_id"
        private const val ARG_TITLE = "arg_title"
        private const val ARG_DESCRIPTION = "arg_description"
        private const val ARG_DATE = "arg_date"
        private const val ARG_IS_DONE = "arg_is_done"

        fun newInstance(todo: Todo): EditTodoBottomSheet {
            return EditTodoBottomSheet().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ID, todo.id)
                    putString(ARG_TITLE, todo.title)
                    putString(ARG_DESCRIPTION, todo.description)
                    putLong(ARG_DATE, todo.date)
                    putBoolean(ARG_IS_DONE, todo.isDone)
                }
            }
        }
    }

    private var _binding: BottomSheetEditTaskBinding? = null
    private val binding get() = _binding!!
    private lateinit var selectedDate: Calendar
    private var todoId: Int = 0
    private var isDone: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?

    ): View {
        _binding = BottomSheetEditTaskBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initListeners()
        bindDate()
        bindTime()
    }

    private fun initViews() {
        val id = arguments?.getInt(ARG_ID) ?: 0
        val title = arguments?.getString(ARG_TITLE).orEmpty()
        val description = arguments?.getString(ARG_DESCRIPTION).orEmpty()
        val date = arguments?.getLong(ARG_DATE) ?: System.currentTimeMillis()
        isDone = arguments?.getBoolean(ARG_IS_DONE) ?: false
        todoId = id

        selectedDate = Calendar.getInstance().apply { timeInMillis = date }
        binding.editTextTitle.setText(title)
        binding.editTextDetails.setText(description)
    }

    private fun bindDate() {
        binding.selectedDate.text = selectedDate.getFormattedDate()
    }

    private fun bindTime() {
        binding.selectedTime.text = selectedDate.getFormattedTime()
    }

    private fun initListeners() {
        binding.btnSaveChanges.setOnClickListener {
            if (!isValidForm()) return@setOnClickListener

            val updatedTodo = Todo(
                id = todoId,
                title = binding.editTextTitle.text.toString().trim(),
                description = binding.editTextDetails.text.toString().trim(),
                date = selectedDate.timeInMillis,
                isDone = isDone
            )

            lifecycleScope.launch(Dispatchers.IO) {
                MyDatabase.getInstance().getTodoDao().updateTodo(updatedTodo)
                withContext(Dispatchers.Main) {
                    parentFragmentManager.setFragmentResult(REQUEST_KEY, Bundle())
                    dismiss()
                }
            }
        }

        binding.selectedDate.setOnClickListener {
            val picker = DatePickerDialog(
                requireContext(), { _, year, month, day ->
                    selectedDate.set(year, month, day)
                    bindDate()
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            )
            picker.show()
        }

        binding.selectedTime.setOnClickListener {
            val picker = TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    selectedDate.set(Calendar.HOUR_OF_DAY, hour)
                    selectedDate.set(Calendar.MINUTE, minute)
                    bindTime()
                }, selectedDate.get(Calendar.HOUR_OF_DAY), selectedDate.get(Calendar.MINUTE), true
            )
            picker.show()
        }
    }

    private fun isValidForm(): Boolean {
        var isValid = true
        if (binding.editTextTitle.text.toString().isEmpty()) {
            binding.titleInput.error = getString(com.mohamedmosad.todoapp.R.string.error_valid_title)
            isValid = false
        } else {
            binding.titleInput.error = null
        }
        if (binding.editTextDetails.text.toString().isEmpty()) {
            binding.detailsInput.error = getString(com.mohamedmosad.todoapp.R.string.error_valid_description)
            isValid = false
        } else {
            binding.detailsInput.error = null
        }
        return isValid
    }
}