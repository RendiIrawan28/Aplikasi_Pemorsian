package com.example.timpemorsian.model

data class UpdatePemorsianOmprengRequest(
    val action: String = "updatePemorsianOmpreng",
    val id: String,
    val tanggal: String,
    val rute: String,
    val qtyOmprengKecil: String,
    val qtyOmprengBesar: String,
    val waktuPemorsian: String,
    val namaPetugas: String,
    val fotoBase64: String = "",
    val fotoName: String = ""
)
