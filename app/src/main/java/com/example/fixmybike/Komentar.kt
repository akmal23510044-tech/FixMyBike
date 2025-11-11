package com.example.fixmybike
import com.google.firebase.Timestamp

data class Komentar(
    val pengirim: String = "",
    val teks: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val role: String = "Pengguna" // Default pengguna
)
