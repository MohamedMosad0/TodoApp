package com.mohamedmosad.todoapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mohamedmosad.todoapp.database.daos.TodoDao
import com.mohamedmosad.todoapp.ui.model.Todo

@Database(entities = [Todo::class], version = 1
)
abstract class MyDatabase : RoomDatabase() {
    abstract fun getTodoDao(): TodoDao

    companion object {
        private var database: MyDatabase? = null

        fun init(context: Context){
            if(database == null){
                database = Room.databaseBuilder(context, MyDatabase::class.java, "Todo")
                    .fallbackToDestructiveMigration(true)
                    .build()
            }
        }
        fun getInstance(): MyDatabase{
            return database!!
        }
    }
}
