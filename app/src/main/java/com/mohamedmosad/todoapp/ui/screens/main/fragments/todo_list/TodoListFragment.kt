package com.mohamedmosad.todoapp.ui.screens.main.fragments.todo_list


import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.kizitonwose.calendar.core.Week
import com.kizitonwose.calendar.core.WeekDay
import com.kizitonwose.calendar.core.WeekDayPosition
import com.kizitonwose.calendar.core.atStartOfMonth
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.view.DaySize
import com.kizitonwose.calendar.view.WeekDayBinder
import com.kizitonwose.calendar.view.WeekHeaderFooterBinder
import com.mohamedmosad.todoapp.R
import com.mohamedmosad.todoapp.database.MyDatabase
import com.mohamedmosad.todoapp.databinding.FragmentTodoListBinding
import com.mohamedmosad.todoapp.ui.model.Todo
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import androidx.recyclerview.widget.ItemTouchHelper
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar

class TodoListFragment : Fragment() {

    private var _binding: FragmentTodoListBinding? = null
    private val binding get() = _binding!!
    var adapter = TodosAdapter(emptyList())
    var selectedDate = WeekDay(date = LocalDate.now(), position = WeekDayPosition.InDate)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodoListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initTodosRecycler()
        refreshTodosList()
        initCalendarView()
    }

    private fun initCalendarView() {
        binding.calendarView.dayBinder = object : WeekDayBinder<DayViewHolder> {
            override fun bind(container: DayViewHolder, data: WeekDay) {
                if (selectedDate.date.compareTo(data.date) == 0) {
                    container.view.backgroundTintList =
                        ContextCompat.getColorStateList(requireContext(), R.color.blue)
                    container.day.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                    container.name.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                } else {
                    container.view.backgroundTintList =
                        ContextCompat.getColorStateList(requireContext(), R.color.white)
                    container.day.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                    container.name.setTextColor(ContextCompat.getColor(requireContext(), R.color.grey2))
                }
                container.day.text = data.date.dayOfMonth.toString()
                container.name.text =
                    data.date.dayOfWeek.getDisplayName(
                        java.time.format.TextStyle.SHORT,
                        java.util.Locale.ENGLISH
                    )
                container.view.setOnClickListener {
                    val tempDate = selectedDate.copy()
                    selectedDate = data
                    binding.calendarView.notifyDayChanged(tempDate)
                    binding.calendarView.notifyDayChanged(data)
                    refreshTodosList()
                }
            }


            override fun create(view: View) = DayViewHolder(view)
        }
        binding.calendarView.daySize = DaySize.Square
        binding.calendarView.scrollPaged = true
        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(12)
        val endMonth = currentMonth.plusMonths(12)
        val firstDayOfWeek = firstDayOfWeekFromLocale()
        binding.calendarView.setup(
            startMonth.atStartOfMonth(),
            endMonth.atStartOfMonth(),
            firstDayOfWeek
        )
        binding.calendarView.scrollToWeek(LocalDate.now())
        binding.calendarView.weekHeaderBinder = object : WeekHeaderFooterBinder<WeekViewHolder> {
            override fun bind(container: WeekViewHolder, data: Week) {
                container.week.text =
                    "${
                        data.days.first().date.month.getDisplayName(
                            java.time.format.TextStyle.FULL,
                            java.util.Locale.ENGLISH
                        )
                    } - ${data.days.first().date.year}"
            }

            override fun create(view: View): WeekViewHolder = WeekViewHolder(view)

        }

    }

    fun getSelectedDateInMillis(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(selectedDate.date.year, selectedDate.date.monthValue - 1, selectedDate.date.dayOfMonth)
        return calendar.timeInMillis
    }

    fun refreshTodosList() {
        lifecycleScope.launch(Dispatchers.IO) {
            var todos = MyDatabase.getInstance().getTodoDao().getAllTodos()
            todos = todos.filter {
                val todoDate = Instant.ofEpochMilli(it.date)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                return@filter todoDate.year == selectedDate.date.year
                        && todoDate.month == selectedDate.date.month
                        && todoDate.dayOfMonth == selectedDate.date.dayOfMonth
            }
            withContext(Dispatchers.Main) {
                if (todos.isEmpty()) {
                    _binding?.emptyStateView?.visibility = View.VISIBLE
                    _binding?.todosRecycler?.visibility = View.GONE
                } else {
                    _binding?.emptyStateView?.visibility = View.GONE
                    _binding?.todosRecycler?.visibility = View.VISIBLE
                }
                adapter.submitList(todos)
            }
        }
    }

    private fun initTodosRecycler() {
        childFragmentManager.setFragmentResultListener(EditTodoBottomSheet.REQUEST_KEY, this) { _, _ ->
            refreshTodosList()
        }
        adapter.itemClickListener = object : TodosAdapter.ItemClickListener {
            override fun onItemClick(todo: Todo) {

                val updateTodoFragment = EditTodoBottomSheet.newInstance(todo)
                updateTodoFragment.show(childFragmentManager, null)
            }

            override fun onDoneClick(todo: Todo) {
                todo.isDone = !todo.isDone
                lifecycleScope.launch(Dispatchers.IO) {
                    MyDatabase.getInstance().getTodoDao().updateTodo(todo)
                    withContext(Dispatchers.Main) {
                        refreshTodosList()
                    }
                }
            }

            override fun onDeleteClick(todo: Todo) {
                deleteTodo(todo)
            }
        }
        binding.todosRecycler.adapter = adapter
        
        val swipeHandler = SwipeToDeleteCallback(requireContext()) { position ->
            val removedTodo = adapter.removeTaskAt(position) ?: return@SwipeToDeleteCallback

            if (adapter.todos.isEmpty()) {
                _binding?.emptyStateView?.visibility = View.VISIBLE
                _binding?.todosRecycler?.visibility = View.GONE
            }

            var isUndone = false

            Snackbar.make(binding.root, R.string.task_deleted, Snackbar.LENGTH_LONG)
                .setAction(R.string.undo) {
                    isUndone = true
                    adapter.restoreTaskAt(position, removedTodo)
                    _binding?.emptyStateView?.visibility = View.GONE
                    _binding?.todosRecycler?.visibility = View.VISIBLE
                }
                .addCallback(object : BaseTransientBottomBar.BaseCallback<Snackbar>() {
                    override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                        if (!isUndone && event != DISMISS_EVENT_ACTION) {
                            viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                                MyDatabase.getInstance().getTodoDao().deleteTodo(removedTodo)
                            }
                        }
                    }
                })
                .show()
        }
        val itemTouchHelper = ItemTouchHelper(swipeHandler)
        itemTouchHelper.attachToRecyclerView(binding.todosRecycler)
    }

    private fun deleteTodo(todo: Todo) {
        lifecycleScope.launch(Dispatchers.IO) {
            MyDatabase.getInstance().getTodoDao().deleteTodo(todo)
            withContext(Dispatchers.Main) {
                refreshTodosList()
            }
        }
    }
}