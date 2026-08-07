package com.mohamedmosad.todoapp.ui.screens.main.fragments.todo_list

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.mohamedmosad.todoapp.R
import com.mohamedmosad.todoapp.databinding.ItemTodoBinding
import com.mohamedmosad.todoapp.ui.model.Todo

import com.mohamedmosad.todoapp.ui.utils.getFormattedTime
import java.util.Calendar

class TodosAdapter(var todos: List<Todo>) : Adapter<TodosAdapter.TodoViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val binding = ItemTodoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TodoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = todos[position]
        holder.bind(todo)
    }

    override fun getItemCount(): Int = todos.size


    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newsTodos: List<Todo>){
        todos = newsTodos
        notifyDataSetChanged()
    }

    fun removeTaskAt(position: Int): Todo? {
        if (position !in todos.indices) return null
        val mutableTodos = todos.toMutableList()
        val removed = mutableTodos.removeAt(position)
        todos = mutableTodos
        notifyItemRemoved(position)
        return removed
    }

    fun restoreTaskAt(position: Int, todo: Todo) {
        val mutableTodos = todos.toMutableList()
        val insertIndex = position.coerceIn(0, mutableTodos.size)
        mutableTodos.add(insertIndex, todo)
        todos = mutableTodos
        notifyItemInserted(insertIndex)
    }


    var itemClickListener: ItemClickListener? = null

    interface ItemClickListener{
        fun onItemClick(todo: Todo)

        fun onDoneClick(todo: Todo)

        fun onDeleteClick(todo: Todo)
    }

    inner class TodoViewHolder(val binding: ItemTodoBinding) : ViewHolder(binding.root) {
        fun bind(todo: Todo) {
            binding.itemTodoTitle.text = todo.title
            val calendar = Calendar.getInstance().apply { timeInMillis = todo.date }
            binding.itemTodoTime.text = calendar.getFormattedTime()
            binding.dragItem.setOnClickListener {
                itemClickListener?.onItemClick(todo)
            }
            if (todo.isDone) {
                binding.dragItem.setOnClickListener(null)
            } else {
                binding.dragItem.setOnClickListener {
                    itemClickListener?.onItemClick(todo)
                }
            }
            if (todo.isDone) {
                binding.icDone.setImageResource(R.drawable.done_)
                binding.icDone.backgroundTintList =
                    ContextCompat.getColorStateList(binding.root.context, R.color.white)
                binding.itemTodoTitle.setTextColor(ContextCompat.getColor(binding.root.context, R.color.green2))
                binding.verticalView.setBackgroundColor(ContextCompat.getColor(binding.root.context, R.color.green2))

                binding.icDone.setOnClickListener(null)
            } else {
                binding.icDone.setImageResource(R.drawable.ic_check)
                binding.icDone.backgroundTintList =
                    ContextCompat.getColorStateList(binding.root.context, R.color.blue)
                binding.itemTodoTitle.setTextColor(ContextCompat.getColor(binding.root.context, R.color.blue))
                binding.verticalView.setBackgroundColor(ContextCompat.getColor(binding.root.context, R.color.blue))
                binding.icDone.setOnClickListener {
                    itemClickListener?.onDoneClick(todo)
                }
            }
        }
    }
}