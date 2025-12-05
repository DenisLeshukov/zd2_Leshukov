package com.example.myapplication

import com.example.myapplication.Room_DB.chat_list
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class main_screen : AppCompatActivity() {



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main_screen)



    }
    fun CharList(view: View) {
        val intent= Intent(this@main_screen, chat_list::class.java)
        startActivity(intent)
        finish()
    }
    fun LikedList(view: View) {
        val intent= Intent(this@main_screen, film_list::class.java)
        startActivity(intent)
        finish()
    }



}