package com.example.fixmybike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fixmybike.databinding.ItemKomentarBinding
import java.text.SimpleDateFormat
import java.util.*

class KomentarAdapter(
    private val listKomentar: List<Komentar>,
    private val currentUser: String // email / username pengirim yg sedang login
) : RecyclerView.Adapter<KomentarAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemKomentarBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemKomentarBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val komentar = listKomentar[position]

        val isMe = komentar.pengirim == currentUser

        holder.binding.tvPengirimKomentar.text = komentar.pengirim
        holder.binding.tvIsiKomentar.text = komentar.teks

        val sdf = SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault())
        holder.binding.tvTimestampKomentar.text = komentar.timestamp?.toDate()?.let { sdf.format(it) } ?: "-"

        if (isMe) {
            holder.binding.layoutBubble.setBackgroundResource(R.drawable.bg_bubble_user)
            holder.binding.root.layoutDirection = View.LAYOUT_DIRECTION_RTL
            holder.binding.layoutBubble.layoutDirection = View.LAYOUT_DIRECTION_LTR
        } else {
            holder.binding.layoutBubble.setBackgroundResource(R.drawable.bg_bubble_other)
            holder.binding.root.layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
    }

    override fun getItemCount() = listKomentar.size
}
