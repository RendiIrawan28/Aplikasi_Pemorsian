package com.example.timpemorsian.model

data class LoginRequest(
    val action: String = "login",
    val username: String,
    val password: String
)
