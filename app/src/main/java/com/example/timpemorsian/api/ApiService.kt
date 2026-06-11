package com.example.timpemorsian.api

import com.example.timpemorsian.model.ApiResponse
import com.example.timpemorsian.model.DeletePemorsianOmprengRequest
import com.example.timpemorsian.model.DeletePemorsianSisaRequest
import com.example.timpemorsian.model.GetPemorsianOmprengRequest
import com.example.timpemorsian.model.GetPemorsianSisaRequest
import com.example.timpemorsian.model.LoginRequest
import com.example.timpemorsian.model.LoginResponse
import com.example.timpemorsian.model.PemorsianExportRequest
import com.example.timpemorsian.model.PemorsianExportResponse
import com.example.timpemorsian.model.PemorsianOmprengRequest
import com.example.timpemorsian.model.PemorsianOmprengResponse
import com.example.timpemorsian.model.PemorsianSisaRequest
import com.example.timpemorsian.model.PemorsianSisaResponse
import com.example.timpemorsian.model.UpdatePemorsianOmprengRequest
import com.example.timpemorsian.model.UpdatePemorsianSisaRequest
import com.example.timpemorsian.model.AslapDashboardRequest
import com.example.timpemorsian.model.AslapDashboardResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("exec")
    fun login(
        @Body request: LoginRequest
    ): Call<LoginResponse>

    @POST("exec")
    fun getAslapDashboard(
        @Body request: AslapDashboardRequest
    ): Call<AslapDashboardResponse>

    @POST("exec")
    fun addPemorsianOmpreng(
        @Body request: PemorsianOmprengRequest
    ): Call<ApiResponse>

    @POST("exec")
    fun getPemorsianOmpreng(
        @Body request: GetPemorsianOmprengRequest
    ): Call<PemorsianOmprengResponse>

    @POST("exec")
    fun updatePemorsianOmpreng(
        @Body request: UpdatePemorsianOmprengRequest
    ): Call<ApiResponse>

    @POST("exec")
    fun deletePemorsianOmpreng(
        @Body request: DeletePemorsianOmprengRequest
    ): Call<ApiResponse>

    @POST("exec")
    fun addPemorsianSisa(
        @Body request: PemorsianSisaRequest
    ): Call<ApiResponse>

    @POST("exec")
    fun getPemorsianSisa(
        @Body request: GetPemorsianSisaRequest
    ): Call<PemorsianSisaResponse>

    @POST("exec")
    fun updatePemorsianSisa(
        @Body request: UpdatePemorsianSisaRequest
    ): Call<ApiResponse>

    @POST("exec")
    fun deletePemorsianSisa(
        @Body request: DeletePemorsianSisaRequest
    ): Call<ApiResponse>

    @POST("exec")
    fun getPemorsianExport(
        @Body request: PemorsianExportRequest
    ): Call<PemorsianExportResponse>
}