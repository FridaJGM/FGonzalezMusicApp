package com.example.musicapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicapp.models.Album
import com.example.musicapp.repository.MusicRepository
import com.example.musicapp.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel(private val repo: MusicRepository = MusicRepository()) : ViewModel() {
    private val _detailState = MutableStateFlow<UiState<Album>>(UiState.Loading)
    val detailState: StateFlow<UiState<Album>> = _detailState

    fun loadDetail(id: Int) {
        _detailState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val resp = repo.fetchAlbumDetail(id)
                if (resp.isSuccessful) {
                    resp.body()?.let {
                        _detailState.value = UiState.Success(it)
                    } ?: run {
                        _detailState.value = UiState.Error("Empty body")
                    }
                } else {
                    _detailState.value = UiState.Error("Error ${resp.code()}")
                }
            } catch (e: Exception) {
                _detailState.value = UiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}
