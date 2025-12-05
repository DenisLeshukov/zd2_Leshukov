package com.example.myapplication.Room_DB

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.R
import com.example.myapplication.main_screen
import kotlinx.coroutines.launch

class chat_list : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_chat_list)
        val stringResources = listOf(
            getString(R.string.Lucifer),
            getString(R.string.The_Witcher),
            getString(R.string.LOST),
            getString(R.string.The_Magicans)
        )


        val items = stringResources.map { StringItem(text = it) }

        // Сохраняем в БД (в фоновом потоке!)
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@chat_list)
            db.stringItemDao().deleteAll()
            db.stringItemDao().insertAll(items)
        }

    }
    fun Back(view: View) {
        val intent= Intent(this@chat_list, main_screen::class.java)
        startActivity(intent)
        finish()
    }
}