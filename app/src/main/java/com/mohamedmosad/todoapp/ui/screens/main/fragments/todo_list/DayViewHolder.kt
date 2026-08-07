package com.mohamedmosad.todoapp.ui.screens.main.fragments.todo_list

import android.view.View
import com.kizitonwose.calendar.view.ViewContainer
import com.mohamedmosad.todoapp.databinding.CalendarDayLayoutBinding

class DayViewHolder(view: View) : ViewContainer(view) {
    private val binding = CalendarDayLayoutBinding.bind(view)
    val day = binding.calendarDay
    val name = binding.calendarDayName
}