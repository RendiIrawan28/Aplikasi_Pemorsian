package com.example.timpemorsian.model

data class AslapDashboardResponse(
    val success: Boolean,
    val message: String,
    val data: AslapDashboardData?
)

data class AslapDashboardData(
    val tanggalHariIni: String?,
    val tanggalBesok: String?,
    val totalDistribusiHariIni: Int?,
    val totalPlanningBesok: Int?
)
