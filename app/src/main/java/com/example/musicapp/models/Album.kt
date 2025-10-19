package com.example.musicapp.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Album(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("artist") val artist: String,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("description") val description: String? = null
) : Serializable