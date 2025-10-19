package com.example.musicapp.repository

import com.example.musicapp.models.Album
import com.example.musicapp.network.ApiClient
import retrofit2.Response

class MusicRepository {
    private val api = ApiClient.retrofit

    suspend fun fetchAlbums(): Response<List<Album>> = api.getAlbums()
    suspend fun fetchAlbumDetail(id: Int): Response<Album> = api.getAlbumDetail(id)
}
