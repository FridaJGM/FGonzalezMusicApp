package com.example.musicapp.ui.screens

import ads_mobile_sdk.h5
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.musicapp.models.Album
import com.example.musicapp.ui.state.UiState
import com.example.musicapp.viewmodel.DetailViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musicapp.ui.theme.backgroundColor


@Composable
fun DetailScreen(albumId: Int, onBack: () -> Unit) {
    val vm: DetailViewModel = viewModel()
    val state by vm.detailState.collectAsState()

    // mini player state
    var isPlaying by remember { mutableStateOf(false) }
    var playingAlbum by remember { mutableStateOf<Album?>(null) }

    LaunchedEffect(key1 = albumId) {
        vm.loadDetail(albumId)
    }

    Scaffold(
        bottomBar = {
            MiniPlayer(playingAlbum, isPlaying) { newState -> isPlaying = newState }
        },
        backgroundColor = Color(0xFFF3ECFF)
    ) { padding ->
        when (state) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("Error: ${(state as UiState.Error).message}")
                }
            }
            is UiState.Success -> {
                val album = (state as UiState.Success<Album>).data
                playingAlbum = album // allow mini player show album

                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)) {

                    // Header area with big image + scrim + title + actions
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(20.dp))
                    ) {
                        AsyncImage(
                            model = album.imageUrl,
                            contentDescription = album.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color(0x80000000), Color(0x00000000)))
                                )
                        )
                        IconButton(onClick = { onBack() }, modifier = Modifier.align(Alignment.TopStart).padding(12.dp).background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(20.dp))) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "back", tint = Color.White)
                        }
                        IconButton(onClick = { /* favorite */ }, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(20.dp))) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = "fav", tint = Color.White)
                        }

                        Column(modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                            Text(album.title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Text(album.artist, color = Color.White.copy(alpha = 0.9f))
                            Spacer(modifier = Modifier.height(12.dp))
                            Row {
                                Button(onClick = { isPlaying = true }, colors = ButtonDefaults.buttonColors(
                                    backgroundColor)) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "play", tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Play", color = Color.White)
                                }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(onClick = { /* shuffle */ }) {
                                    Text("Shuffle")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        elevation = 6.dp,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("About this album", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(album.description ?: "No description available", color = Color.Gray)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Artist chip
                    Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFBF7FF)
                        ) {
                            Text("Artist: ${album.artist}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Track list (fictitious 10 tracks)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(10) { index ->
                            Card(shape = RoundedCornerShape(12.dp), elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                                    AsyncImage(
                                        model = album.imageUrl,
                                        contentDescription = "track thumb",
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${album.title} • Track ${index + 1}", style = MaterialTheme.typography.titleMedium)
                                        Text(album.artist, color = Color.Gray)
                                    }
                                    IconButton(onClick = { isPlaying = true }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "play")
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }
}
