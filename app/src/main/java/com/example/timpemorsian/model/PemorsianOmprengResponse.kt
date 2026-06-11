package com.example.timpemorsian.model

data class PemorsianOmprengResponse(
    val success: Boolean,
    val message: String,
    val data: List<PemorsianOmprengItem>?
)

data class PemorsianOmprengItem(
    val id: String?,
    val tanggal: String?,
    val rute: String?,
    val qtyOmprengKecil: String?,
    val qtyOmprengBesar: String?,
    val waktuPemorsian: String?,
    val namaPetugas: String?,
    val fotoUrl: String?,
    val createdAt: String?
)
