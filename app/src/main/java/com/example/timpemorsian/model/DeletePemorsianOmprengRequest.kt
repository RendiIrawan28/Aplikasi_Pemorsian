package com.example.timpemorsian.model

data class DeletePemorsianOmprengRequest(
    val action: String = "deletePemorsianOmpreng",
    val tanggal: String,
    val id: String
)
