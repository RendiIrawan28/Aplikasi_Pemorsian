package com.example.timpemorsian.model

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData?
)

data class LoginData(
    val id: String?,
    val username: String?,
    val nama: String?,
    val role: String?,
    val divisi: String?,
    val status: String?
)
