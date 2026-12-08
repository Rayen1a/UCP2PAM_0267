package com.example.ternakku.network

import com.example.ternakku.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanDetailResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<BasicResponse>
}