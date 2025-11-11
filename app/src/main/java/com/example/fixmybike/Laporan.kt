package com.example.fixmybike

// Pastikan data class Anda memiliki semua field ini
data class Laporan(
    val id: String = "",
    val user: String = "",
    val motor: String = "", // Gunakan 'motor', bukan 'namaMotor'
    val keluhan: String = "",
    val fotoUrl: String = "",
    val status: String = "",
    val userToken: String = ""

)