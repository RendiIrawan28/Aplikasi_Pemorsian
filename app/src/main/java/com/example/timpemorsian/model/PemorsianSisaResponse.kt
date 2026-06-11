package com.example.timpemorsian.model

data class PemorsianSisaResponse(
    val success: Boolean,
    val message: String,
    val data: List<PemorsianSisaItem>?
)

data class PemorsianSisaItem(
    val id: String?,
    val tanggal: String?,
    val rute: String?,
    val waktuCekSisa: String?,
    val jenisMakanan: String?,
    val beratSisaKg: String?,
    val keterangan: String?,
    val namaPetugas: String?,
    val fotoUrl: String?,
    val createdAt: String?
)