package com.example.fixmybike

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.fixmybike.databinding.ActivityLaporanBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging // <-- Pastikan ini di-import

class LaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaporanBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var mode: String? = null
    private var laporanId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // --- INI KODE YANG SEHARUSNYA ---

        // Cek Mode Edit
        mode = intent.getStringExtra("MODE")
        if (mode == "EDIT") {
            laporanId = intent.getStringExtra("LAPORAN_ID")
            binding.etNamaMotor.setText(intent.getStringExtra("NAMA_MOTOR"))
            binding.etKeluhan.setText(intent.getStringExtra("KELUHAN"))
            binding.etFotoUrl.setText(intent.getStringExtra("FOTO_URL"))
            binding.btnKirim.text = "Update Laporan"
        }

        // Tombol Kirim / Update
        binding.btnKirim.setOnClickListener {
            val namaMotor = binding.etNamaMotor.text.toString().trim()
            val keluhan = binding.etKeluhan.text.toString().trim()
            val fotoUrl = binding.etFotoUrl.text.toString().trim()

            if (namaMotor.isEmpty() || keluhan.isEmpty()) {
                Toast.makeText(this, "Nama motor dan keluhan wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Pilih Simpan / Update
            if (mode == "EDIT" && laporanId != null) {
                updateLaporan(laporanId!!, namaMotor, keluhan, fotoUrl)
            } else {
                simpanLaporanBaru(namaMotor, keluhan, fotoUrl)
            }
        }

        // Tombol Buka Browser
        binding.btnBukaBrowser.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.image2url.com/")))
        }
    }

    // Fungsi UPDATE LAPORAN
    private fun updateLaporan(id: String, namaMotor: String, keluhan: String, fotoUrl: String) {
        val data = mapOf(
            "motor" to namaMotor,
            "keluhan" to keluhan,
            "fotoUrl" to fotoUrl
        )
        db.collection("laporan").document(id)
            .update(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Laporan berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memperbarui laporan", Toast.LENGTH_SHORT).show()
            }
    }

    // Fungsi SIMPAN LAPORAN BARU + SIMPAN TOKEN FCM
    private fun simpanLaporanBaru(namaMotor: String, keluhan: String, fotoUrl: String) {
        val userName = auth.currentUser?.displayName ?: "Pengguna"
        val uid = auth.currentUser?.uid ?: return // Ambil UID

        // Ambil token user dari collection 'users'
        // (Ini mengasumsikan LoginActivity sudah menyimpan token ke users/uid)
        db.collection("users").document(uid).get().addOnSuccessListener { userDoc ->
            val token = userDoc.getString("fcmToken") ?: ""

            val laporan = Laporan(
                id = "",
                user = userName,
                motor = namaMotor,
                keluhan = keluhan,
                fotoUrl = fotoUrl,
                status = "Menunggu Konfirmasi",
                userToken = token // Simpan token ke laporan
            )

            db.collection("laporan")
                .add(laporan)
                .addOnSuccessListener {
                    Toast.makeText(this, "Laporan berhasil dikirim!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal mengirim laporan", Toast.LENGTH_SHORT).show()
                }
        }.addOnFailureListener {
            Toast.makeText(this, "Gagal mengambil token FCM", Toast.LENGTH_SHORT).show()
        }
    }
}