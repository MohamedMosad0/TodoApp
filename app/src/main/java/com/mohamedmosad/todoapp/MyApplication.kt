package com.mohamedmosad.todoapp

import android.app.Application
import com.mohamedmosad.todoapp.database.MyDatabase

class MyApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        MyDatabase.init(this)
    }
}