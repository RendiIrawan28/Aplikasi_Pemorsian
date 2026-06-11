package com.example.timpemorsian.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.timpemorsian.R
import com.example.timpemorsian.model.PemorsianSisaItem

class SisaMakananAdapter(
    private val list: ArrayList<PemorsianSisaItem>,
    private val onClick: (PemorsianSisaItem) -> Unit
) : RecyclerView.Adapter<SisaMakananAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgFoto: ImageView = view.findViewById(R.id.imgFoto)
        val txtJenisMakanan: TextView = view.findViewById(R.id.txtJenisMakanan)
        val txtRuteTanggal: TextView = view.findViewById(R.id.txtRuteTanggal)
        val txtBerat: TextView = view.findViewById(R.id.txtBerat)
        val txtWaktu: TextView = view.findViewById(R.id.txtWaktu)
        val txtKeterangan: TextView = view.findViewById(R.id.txtKeterangan)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sisa_makanan, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = list[position]

        holder.txtJenisMakanan.text = item.jenisMakanan ?: "-"
        holder.txtRuteTanggal.text = "${item.rute ?: "-"} | ${item.tanggal ?: "-"}"
        holder.txtBerat.text = "Berat: ${item.beratSisaKg ?: "0"} Kg"
        holder.txtWaktu.text = "Waktu cek: ${item.waktuCekSisa ?: "-"}"
        holder.txtKeterangan.text = "Keterangan: ${item.keterangan ?: "-"}"

        if (!item.fotoUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(item.fotoUrl)
                .placeholder(R.drawable.ic_food)
                .error(R.drawable.ic_food)
                .into(holder.imgFoto)
        } else {
            holder.imgFoto.setImageResource(R.drawable.ic_food)
        }

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }

    fun updateData(newList: List<PemorsianSisaItem>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}