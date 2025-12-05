package com.example.myapplication.Room_DB

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "string_items")
data class StringItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val text: String
)
