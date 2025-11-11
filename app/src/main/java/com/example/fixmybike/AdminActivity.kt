package com.example.fixmybike

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fixmybike.databinding.ActivityAdminBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.app.AlertDialog


class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private val db = FirebaseFirestore.getInstance()
    private var laporanList = ArrayList<Laporan>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvLaporan.layoutManager = LinearLayoutManager(this)
        loadLaporan()

        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadLaporan() {
        db.collection("laporan")
            .get()
            .addOnSuccessListener { result ->
                laporanList.clear()
                for (doc in result) {
                    val laporan = doc.toObject(Laporan::class.java).copy(id = doc.id)
                    laporanList.add(laporan)
                }

                // Panggil adapter dengan 4 parameter (untuk status, hapus, dan klik chat)
                binding.rvLaporan.adapter = LaporanAdapter(
                    laporanList,
                    { laporan -> ubahStatusDialog(laporan) },
                    { laporan -> hapusLaporanDialog(laporan) },
                    { laporan ->
                        val intent = Intent(this, DetailLaporanActivity::class.java)
                        intent.putExtra("LAPORAN_ID", laporan.id)
                        intent.putExtra("MOTOR", laporan.motor)
                        intent.putExtra("KELUHAN", laporan.keluhan)
                        intent.putExtra("STATUS", laporan.status)
                        intent.putExtra("FOTO_URL", laporan.fotoUrl)
                        startActivity(intent)
                    }
                )
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal mengambil data", Toast.LENGTH_SHORT).show()
            }
    }

    // --- ▼▼▼ INI ADALAH FUNGSI DENGAN KODE FCM V1 ▼▼▼ ---
    private fun ubahStatusDialog(laporan: Laporan) {
        val statusOptions = arrayOf("Menunggu Konfirmasi", "Sedang Dikerjakan", "Selesai")

        AlertDialog.Builder(this)
            .setTitle("Ubah Status Laporan")
            .setItems(statusOptions) { _, which ->
                val selectedStatus = statusOptions[which]

                db.collection("laporan")
                    .document(laporan.id)
                    .update("status", selectedStatus)
                    .addOnSuccessListener {
                        // KODE NOTIFIKASI DIHAPUS DARI SINI
                        Toast.makeText(this, "Status diperbarui", Toast.LENGTH_SHORT).show()
                        loadLaporan() // Cukup refresh list
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal memperbarui status", Toast.LENGTH_SHORT).show()
                    }
            }
            .show()
    }
    // --- ▲▲▲ BATAS AKHIR FUNGSI NOTIFIKASI ▲▲▲ ---


    // ... (Fungsi hapusLaporanDialog dan deleteLaporanFromFirestore Anda sudah benar) ...
    private fun hapusLaporanDialog(laporan: Laporan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Laporan")
            .setMessage("Apakah Anda yakin ingin menghapus laporan motor '${laporan.motor}'?")
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton("Hapus") { _, _ ->
                deleteLaporanFromFirestore(laporan)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteLaporanFromFirestore(laporan: Laporan) {
        db.collection("laporan").document(laporan.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Laporan berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadLaporan() // Refresh list setelah hapus
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menghapus laporan", Toast.LENGTH_SHORT).show()
            }
    }
}