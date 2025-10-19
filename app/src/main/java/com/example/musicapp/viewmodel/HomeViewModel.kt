package com.example.musicapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicapp.models.Album
import com.example.musicapp.repository.MusicRepository
import com.example.musicapp.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repo: MusicRepository = MusicRepository()) : ViewModel() {

    private val _albumsState = MutableStateFlow<UiState<List<Album>>>(UiState.Loading)
    val albumsState: StateFlow<UiState<List<Album>>> = _albumsState

    init { loadAlbums() }

    fun loadAlbums() {
        _albumsState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val resp = repo.fetchAlbums()
                if (resp.isSuccessful) {
                    _albumsState.value = UiState.Success(resp.body() ?: emptyList())
                } else {
                    _albumsState.value = UiState.Error("Error ${resp.code()}")
                }
            } catch (e: Exception) {
                _albumsState.value = UiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}
