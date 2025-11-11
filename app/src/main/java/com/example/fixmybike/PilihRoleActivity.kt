package com.example.fixmybike

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.fixmybike.databinding.ActivityPilihRoleBinding
// Penting: Pastikan nama 'ActivityPilihRoleBinding' sesuai dengan nama file XML Anda

class PilihRoleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPilihRoleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Setup binding
        binding = ActivityPilihRoleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol untuk pindah ke Halaman Pengguna (MainActivity)
        binding.btnMasukUser.setOnClickListener {
            // Kita tidak perlu simpan nama lagi, langsung masuk
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Tombol untuk pindah ke Halaman Admin (AdminActivity)
        binding.btnMasukAdmin.setOnClickListener {
            // Kita tidak perlu kode rahasia lagi, langsung masuk
            startActivity(Intent(this, AdminActivity::class.java))
        }
    }
}