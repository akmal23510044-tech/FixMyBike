package com.example.fixmybike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fixmybike.databinding.ItemLaporanUserBinding

// --- PASTIKAN ADA 3 PARAMETER DI SINI ---
class UserLaporanAdapter(
    private val data: List<Laporan>,
    private val onEditClick: (Laporan) -> Unit,
    private val onItemClick: (Laporan) -> Unit // <-- Parameter ke-3
) : RecyclerView.Adapter<UserLaporanAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemLaporanUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLaporanUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val laporan = data[position]

        // ... (kode mengisi teks & gambar) ...
        holder.binding.tvNamaMotor.text = laporan.motor
        holder.binding.tvKeluhan.text = "Keluhan: ${laporan.keluhan}"
        holder.binding.tvStatus.text = "Status: ${laporan.status}"
        if (laporan.fotoUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context).load(laporan.fotoUrl).into(holder.binding.imgFotoLaporan)
            holder.binding.imgFotoLaporan.visibility = View.VISIBLE
        } else {
            holder.binding.imgFotoLaporan.visibility = View.GONE
        }


        // Tombol Edit
        if (laporan.status == "Menunggu Konfirmasi") {
            holder.binding.btnEditLaporan.visibility = View.VISIBLE
            holder.binding.btnEditLaporan.setOnClickListener {
                onEditClick(laporan)
            }
        } else {
            holder.binding.btnEditLaporan.visibility = View.GONE
        }

        // --- TAMBAHKAN INI UNTUK MEMBUAT ITEM BISA DIKLIK ---
        holder.itemView.setOnClickListener {
            onItemClick(laporan)
        }
    }

    override fun getItemCount() = data.size
}