package com.shaalevikas.app.data.model

import com.google.gson.annotations.SerializedName

data class Donor(
    @SerializedName("name") val name: String = "",
    @SerializedName("amount") val amount: Int = 0
)
