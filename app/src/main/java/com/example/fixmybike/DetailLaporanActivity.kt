package com.example.fixmybike

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.fixmybike.databinding.ActivityDetailLaporanBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp

class DetailLaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailLaporanBinding
    private val db = FirebaseFirestore.getInstance()
    private lateinit var auth: FirebaseAuth

    private var laporanId: String? = null
    private val komentarList = ArrayList<Komentar>()
    private lateinit var komentarAdapter: KomentarAdapter

    private val ADMIN_EMAIL = "admin@fixmybike.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()

        laporanId = intent.getStringExtra("LAPORAN_ID")
        val motor = intent.getStringExtra("MOTOR")
        val keluhan = intent.getStringExtra("KELUHAN")
        val status = intent.getStringExtra("STATUS")
        val fotoUrl = intent.getStringExtra("FOTO_URL")

        if (laporanId == null) {
            Toast.makeText(this, "Error: Laporan ID tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.tvDetailMotor.text = motor
        binding.tvDetailKeluhan.text = "Keluhan: $keluhan"
        binding.chipDetailStatus.text = "Status: $status"

        if (!fotoUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(fotoUrl)
                .placeholder(R.drawable.ic_launcher_foreground) // ganti jika kamu punya ic_placeholder
                .into(binding.imgDetailFoto)
        } else {
            binding.imgDetailFoto.visibility = View.GONE
        }

        setupRecyclerView()
        loadKomentar()

        binding.btnKirimKomentar.setOnClickListener {
            val teksKomentar = binding.etKomentarBaru.text.toString().trim()
            if (teksKomentar.isNotEmpty()) {
                kirimKomentar(teksKomentar)
            } else {
                Toast.makeText(this, "Komentar tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        val currentUser = auth.currentUser?.email ?: ""
        komentarAdapter = KomentarAdapter(komentarList, currentUser)
        binding.rvKomentar.layoutManager = LinearLayoutManager(this)
        binding.rvKomentar.adapter = komentarAdapter
    }


    private fun loadKomentar() {
        db.collection("laporan").document(laporanId!!)
            .collection("komentar")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(this, "Gagal memuat chat: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                komentarList.clear()
                if (snapshots != null) {
                    for (doc in snapshots) {
                        doc.toObject(Komentar::class.java)?.let { komentarList.add(it) }
                    }
                }
                komentarAdapter.notifyDataSetChanged()

                if (komentarList.isNotEmpty()) {
                    binding.rvKomentar.scrollToPosition(komentarList.size - 1)
                }
            }
    }

    private fun kirimKomentar(teks: String) {
        val currentUser = auth.currentUser ?: return

        val isAdmin = currentUser.email == ADMIN_EMAIL
        val role = if (isAdmin) "Admin" else "Pengguna"

        val namaPengirim = currentUser.displayName.let {
            if (!it.isNullOrEmpty()) "$it ($role)" else role
        }

        val komentarBaru = Komentar(
            pengirim = namaPengirim,
            teks = teks,
            timestamp = Timestamp.now(),
            role = role
        )

        db.collection("laporan").document(laporanId!!)
            .collection("komentar")
            .add(komentarBaru)
            .addOnSuccessListener { binding.etKomentarBaru.text?.clear() }
            .addOnFailureListener { Toast.makeText(this, "Gagal mengirim komentar: ${it.message}", Toast.LENGTH_SHORT).show() }
    }
}
