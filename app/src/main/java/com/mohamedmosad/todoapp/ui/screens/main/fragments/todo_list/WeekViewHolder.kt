package com.mohamedmosad.todoapp.ui.screens.main.fragments.todo_list

import android.view.View
import com.kizitonwose.calendar.view.ViewContainer
import com.mohamedmosad.todoapp.databinding.CalendarWeekHeaderBinding

class WeekViewHolder(view: View) : ViewContainer(view) {
    val week = CalendarWeekHeaderBinding.bind(view).calendarDayName
}