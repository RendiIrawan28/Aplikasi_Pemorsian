package com.example.timpemorsian.model

data class ApiResponse(
    val success: Boolean,
    val message: String,
    val data: ApiResponseData?
)

data class ApiResponseData(
    val id: String?,
    val sheetName: String?,
    val folderName: String?,
    val fotoUrl: String?
)
