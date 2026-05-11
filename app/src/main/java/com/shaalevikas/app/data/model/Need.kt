package com.shaalevikas.app.data.model

import com.google.gson.annotations.SerializedName

data class Need(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("category") val category: String = "Infrastructure",
    @SerializedName("cost") val cost: Int = 0,
    @SerializedName("collected") var collected: Int = 0,
    @SerializedName("status") var status: String = "active",
    @SerializedName("completionDate") var completionDate: String = "",
    @SerializedName("beforeImages") val beforeImages: MutableList<String> = mutableListOf(),
    @SerializedName("afterImages") val afterImages: MutableList<String> = mutableListOf(),
    @SerializedName("videoUri") val videoUri: String = "",
    @SerializedName("donors") val donors: MutableList<Donor> = mutableListOf()
) {
    val percentage: Int
        get() = if (cost > 0) ((collected.toFloat() / cost) * 100).toInt().coerceIn(0, 100) else 0

    val remaining: Int
        get() = (cost - collected).coerceAtLeast(0)

    val isUrgent: Boolean
        get() = percentage < 20 && status == "active"

    val isCompleted: Boolean
        get() = status == "completed"

    val donorCount: Int
        get() = donors.size
}
