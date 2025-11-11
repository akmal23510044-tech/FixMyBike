package com.example.fixmybike

import android.content.Intent // <-- PASTIKAN INI ADA
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fixmybike.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
// import com.example.fixmybike.LaporanActivity // <-- Import ini tidak diperlukan jika LaporanActivity ada di package yang sama

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var laporanList = ArrayList<Laporan>()
    private lateinit var laporanAdapter: UserLaporanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val currentUser = auth.currentUser
        binding.tvWelcome.text = "Selamat datang, ${currentUser?.displayName ?: "Pengguna"}"

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // --- INI PERBAIKAN (Baris 42) ---
        binding.btnBuatLaporan.setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java)) // Ini sudah benar
        }

        setupRecyclerView()

        if (currentUser != null) {
            loadLaporanSaya(currentUser.displayName)
        }
    }

    private fun setupRecyclerView() {
        laporanAdapter = UserLaporanAdapter(
            laporanList,
            { laporan -> // onEditClick
                // --- INI PERBAIKAN (Baris 60) ---
                val intent = Intent(this, LaporanActivity::class.java) // Ini sudah benar
                intent.putExtra("MODE", "EDIT")
                intent.putExtra("LAPORAN_ID", laporan.id)
                intent.putExtra("NAMA_MOTOR", laporan.motor)
                intent.putExtra("KELUHAN", laporan.keluhan)
                intent.putExtra("FOTO_URL", laporan.fotoUrl)
                startActivity(intent)
            },
            { laporan -> // onItemClick (untuk buka chat)
                val intent = Intent(this, DetailLaporanActivity::class.java)
                intent.putExtra("LAPORAN_ID", laporan.id)
                intent.putExtra("MOTOR", laporan.motor)
                intent.putExtra("KELUHAN", laporan.keluhan)
                intent.putExtra("STATUS", laporan.status)
                intent.putExtra("FOTO_URL", laporan.fotoUrl)
                startActivity(intent)
            }
        )

        binding.rvLaporanUser.layoutManager = LinearLayoutManager(this)
        binding.rvLaporanUser.adapter = laporanAdapter
    }

    private fun loadLaporanSaya(namaPengguna: String?) {
        if (namaPengguna == null) {
            Toast.makeText(this, "Tidak bisa memuat data, nama pengguna tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }
        laporanList.clear()
        db.collection("laporan")
            .whereEqualTo("user", namaPengguna)
            .orderBy("status", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                laporanList.clear()
                if (result.isEmpty) {
                    // Tampilkan pesan "belum ada laporan" jika perlu
                }
                for (doc in result) {
                    val laporan = doc.toObject(Laporan::class.java).copy(id = doc.id)
                    laporanList.add(laporan)
                }
                laporanAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil riwayat laporan", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onResume() {
        super.onResume()
        if (auth.currentUser != null) {
            loadLaporanSaya(auth.currentUser?.displayName)
        }
    }
}