package com.example.timpemorsian.model

data class DeletePemorsianSisaRequest(
    val action: String = "deletePemorsianSisa",
    val tanggal: String,
    val id: String
)
