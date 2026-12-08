package com.example.ternakku.model

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserData(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class RegisterResponse(
    val message: String,
    val data: UserData? = null
)

data class LoginResponse(
    val message: String,
    @SerializedName("token")
    val token: String? = null,
    val user: UserData? = null
)