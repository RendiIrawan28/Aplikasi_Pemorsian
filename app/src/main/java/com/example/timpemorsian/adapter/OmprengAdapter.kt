package com.example.timpemorsian.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.timpemorsian.R
import com.example.timpemorsian.model.PemorsianOmprengItem

class OmprengAdapter(
    private val list: ArrayList<PemorsianOmprengItem>,
    private val onClick: (PemorsianOmprengItem) -> Unit
) : RecyclerView.Adapter<OmprengAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgFoto: ImageView = view.findViewById(R.id.imgFoto)
        val txtRute: TextView = view.findViewById(R.id.txtRute)
        val txtTanggal: TextView = view.findViewById(R.id.txtTanggal)
        val txtQty: TextView = view.findViewById(R.id.txtQty)
        val txtWaktu: TextView = view.findViewById(R.id.txtWaktu)
        val txtPetugas: TextView = view.findViewById(R.id.txtPetugas)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ompreng, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = list[position]

        holder.txtRute.text = item.rute ?: "-"
        holder.txtTanggal.text = item.tanggal ?: "-"
        holder.txtQty.text =
            "Kecil: ${item.qtyOmprengKecil ?: "0"} | Besar: ${item.qtyOmprengBesar ?: "0"}"
        holder.txtWaktu.text = "Waktu: ${item.waktuPemorsian ?: "-"}"
        holder.txtPetugas.text = "Petugas: ${item.namaPetugas ?: "-"}"

        if (!item.fotoUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(item.fotoUrl)
                .placeholder(R.drawable.ic_box)
                .error(R.drawable.ic_box)
                .into(holder.imgFoto)
        } else {
            holder.imgFoto.setImageResource(R.drawable.ic_box)
        }

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }

    fun updateData(newList: List<PemorsianOmprengItem>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}
