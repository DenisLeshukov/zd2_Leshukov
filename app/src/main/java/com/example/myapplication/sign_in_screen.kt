package com.example.myapplication

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import com.google.android.material.snackbar.Snackbar

class sign_in_screen : AppCompatActivity() {
    lateinit var email:EditText
    lateinit var password:EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in_screen)
        email=findViewById(R.id.Login_email)
        password=findViewById(R.id.Password_text)
        }

    fun LogInto(view: View) {
        val shapedpreference=getSharedPreferences("my_log",Context.MODE_PRIVATE)

        val Login=shapedpreference.getString("User_Log","")
        if(Login!=""){
            val passw=shapedpreference.getString("User_Passw","")
            shapedpreference.edit()
                .putString("User_Passw","${passw}")
                .putString("User_Log","${Login}")
                .apply()
            if(Login==email.text.toString()&&passw==password.text.toString()){
                var intent= Intent(this@sign_in_screen, main_screen::class.java)
                startActivity(intent)
                finish()
            }
            else{
                Toast.makeText(this, "Неверный пароль!", Toast.LENGTH_SHORT).show()


            }
        }
        else{
            shapedpreference.edit()
                .putString("User_Passw","${password.text.toString()}")
                .putString("User_Log","${email.text.toString()}")
                .apply()

            var intent= Intent(this@sign_in_screen, main_screen::class.java)
            startActivity(intent)
            finish()
        }

    }



    }



