package com.shaalevikas.app.data.model

import com.google.gson.annotations.SerializedName

data class NeedsResponse(
    @SerializedName("needs") val needs: MutableList<Need> = mutableListOf()
)
