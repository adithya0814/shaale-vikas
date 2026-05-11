package com.shaalevikas.app.data.model

import com.google.gson.annotations.SerializedName

data class UsersResponse(
    @SerializedName("users") val users: MutableList<User> = mutableListOf()
)
