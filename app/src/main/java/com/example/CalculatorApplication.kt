package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.HistoryRepository
import com.example.data.AppLockManager

class CalculatorApplication : Application() {
    lateinit var database: AppDatabase
    lateinit var repository: HistoryRepository
    lateinit var appLockManager: AppLockManager

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "calculator_database"
        ).build()
        repository = HistoryRepository(database.historyDao())
        appLockManager = AppLockManager(this)
    }
}
