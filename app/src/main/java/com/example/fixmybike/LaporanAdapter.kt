package com.example.fixmybike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.fixmybike.databinding.ItemLaporanBinding

class LaporanAdapter(
    private val data: List<Laporan>,
    private val onStatusClick: (Laporan) -> Unit,
    private val onDeleteClick: (Laporan) -> Unit,
    private val onItemClick: (Laporan) -> Unit // <-- 1. PASTIKAN PARAMETER INI ADA
) : RecyclerView.Adapter<LaporanAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemLaporanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLaporanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val laporan = data[position]

        // ... (Kode mengisi teks & gambar) ...
        holder.binding.tvNamaMotor.text = laporan.motor
        holder.binding.tvKeluhan.text = "Keluhan: ${laporan.keluhan}"
        holder.binding.tvStatus.text = "Status: ${laporan.status}"
        holder.binding.tvNamaUser.text = "Pelapor: ${laporan.user}"
        // ... (Kode Glide) ...
        if (laporan.fotoUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context).load(laporan.fotoUrl).into(holder.binding.imgFotoLaporan)
            holder.binding.imgFotoLaporan.visibility = View.VISIBLE
        } else {
            holder.binding.imgFotoLaporan.visibility = View.GONE
        }


        // Tombol Ubah Status
        holder.binding.btnUpdateStatus.setOnClickListener {
            onStatusClick(laporan)
        }

        // Tombol Hapus
        holder.binding.btnHapus.setOnClickListener {
            onDeleteClick(laporan)
        }

        // --- 2. PASTIKAN KODE INI ADA ---
        // Ini membuat seluruh kartu bisa diklik
        holder.itemView.setOnClickListener {
            onItemClick(laporan)
        }
    }

    override fun getItemCount() = data.size
}