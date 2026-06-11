package com.example.timpemorsian.model

data class PemorsianSisaRequest(
    val action: String = "addPemorsianSisa",
    val tanggal: String,
    val rute: String,
    val waktuCekSisa: String,
    val jenisMakanan: String,
    val beratSisaKg: String,
    val keterangan: String,
    val namaPetugas: String,
    val fotoBase64: String = "",
    val fotoName: String = ""
)
