package com.mohamedmosad.todoapp.ui.screens.main
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.mohamedmosad.todoapp.R
import com.mohamedmosad.todoapp.databinding.ActivityMainBinding
import com.mohamedmosad.todoapp.ui.screens.add_todo.AddTodoBottomSheet
import com.mohamedmosad.todoapp.ui.screens.main.fragments.settings.SettingsFragment
import com.mohamedmosad.todoapp.ui.screens.main.fragments.todo_list.TodoListFragment

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        com.mohamedmosad.todoapp.ui.utils.ThemeManager.applySavedTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initListeners()
        showFragment(todoListFragment)

    }

    val todoListFragment = TodoListFragment()
    private fun initListeners() {
        supportFragmentManager.setFragmentResultListener(AddTodoBottomSheet.REQUEST_KEY, this) { _, _ ->
            todoListFragment.refreshTodosList()
        }

        binding.fab.setOnClickListener {
            val addTodoFragment = AddTodoBottomSheet.newInstance(todoListFragment.getSelectedDateInMillis())
            addTodoFragment.show(supportFragmentManager, null)
        }
        binding.bottomNavBar.setOnItemSelectedListener {
            if (it.itemId == R.id.itemList) {
                showFragment(todoListFragment)
            } else if (it.itemId == R.id.itemSettings) {
                showFragment(SettingsFragment())
            }
            return@setOnItemSelectedListener true
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}