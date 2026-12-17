package ru.bmz.zayavki

import android.app.Application
import androidx.room.Room
import ru.bmz.zayavki.data.AppDatabase
import ru.bmz.zayavki.data.RequestRepository

class App : Application() {
    val db: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "bmz.db").build()
    }
    val repo: RequestRepository by lazy { RequestRepository(db) }
}
