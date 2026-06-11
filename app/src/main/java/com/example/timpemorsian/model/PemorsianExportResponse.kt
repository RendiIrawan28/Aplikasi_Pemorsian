package com.example.timpemorsian.model

data class PemorsianExportResponse(
    val success: Boolean,
    val message: String,
    val data: PemorsianExportData?
)

data class PemorsianExportData(
    val tanggal: String?,
    val ompreng: List<PemorsianOmprengItem>?,
    val sisa: List<PemorsianSisaItem>?
)
