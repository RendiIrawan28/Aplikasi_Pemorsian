package com.example.timpemorsian.model

data class PemorsianOmprengRequest(
    val action: String = "addPemorsianOmpreng",
    val tanggal: String,
    val rute: String,
    val qtyOmprengKecil: String,
    val qtyOmprengBesar: String,
    val waktuPemorsian: String,
    val namaPetugas: String,
    val fotoBase64: String = "",
    val fotoName: String = ""
)
