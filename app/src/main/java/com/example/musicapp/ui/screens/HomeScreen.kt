package com.example.musicapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.musicapp.models.Album
import com.example.musicapp.ui.state.UiState
import com.example.musicapp.viewmodel.HomeViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onAlbumClick: (Album) -> Unit) {
    val vm: HomeViewModel = viewModel()
    val albumsState by vm.albumsState.collectAsState()

    // state for mini player
    var playingAlbum by remember { mutableStateOf<Album?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            MiniPlayer(playingAlbum, isPlaying) { newState -> isPlaying = newState }
        },
        backgroundColor = Color(0xFFF3ECFF)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Header with gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF8A5CFF), Color(0xFF6A3AF0))
                        )
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Icon(Icons.Default.Menu, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Good Morning!", color = Color(0x99FFFFFF))
                    Text("Juan Frausto", style = MaterialTheme.typography.h4, color = Color.White)
                }
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Albums", style = MaterialTheme.typography.h6)
                Text("See more", color = Color(0xFF7B4CFF))
            }

            Spacer(Modifier.height(12.dp))

            when (albumsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    val msg = (albumsState as UiState.Error).message
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        Text("Error: $msg")
                    }
                }
                is UiState.Success -> {
                    val albums = (albumsState as UiState.Success<List<Album>>).data
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(albums.size) { i ->
                            val album = albums[i]
                            AlbumCarouselCard(album, onPlay = {
                                playingAlbum = album
                                isPlaying = true
                            }, onClick = { onAlbumClick(album) })
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Recently Played", style = MaterialTheme.typography.h6)
                        Text("See more", color = Color(0xFF7B4CFF))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(albums.size) { i ->
                            val album = albums[i]
                            RecentlyPlayedItem(album, onClickItem = { onAlbumClick(album) }, onPlay = {
                                playingAlbum = album
                                isPlaying = true
                            })
                        }
                        item { Spacer(modifier = Modifier.height(80.dp)) } // to leave space above mini player
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumCarouselCard(album: Album, onPlay: () -> Unit, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 260.dp, height = 160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = album.imageUrl,
            contentDescription = album.title,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0x80000000), Color(0x00000000)))
                )
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
            Text(album.title, color = Color.White, style = MaterialTheme.typography.h6)
            Text(album.artist, color = Color.White.copy(alpha = 0.9f))
        }
        IconButton(
            onClick = onPlay,
            modifier = Modifier
                .size(44.dp)
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .background(color = Color(0xFF6A3AF0), shape = CircleShape)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "play", tint = Color.White)
        }
    }
}

@Composable
fun RecentlyPlayedItem(album: Album, onClickItem: () -> Unit, onPlay: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClickItem() }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = album.imageUrl,
                contentDescription = album.title,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(album.title, style = MaterialTheme.typography.subtitle1)
                Text(album.artist, style = MaterialTheme.typography.body2, color = Color.Gray)
            }
            IconButton(onClick = onPlay) {
                Icon(Icons.Default.PlayArrow, contentDescription = "play")
            }
        }
    }
}

@Composable
fun MiniPlayer(album: Album?, isPlaying: Boolean, onPlayToggle: (Boolean) -> Unit) {
    Surface(
        elevation = 12.dp,
        color = Color(0xFF2E0236),
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            if (album != null) {
                AsyncImage(
                    model = album.imageUrl,
                    contentDescription = album.title,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(album.title, style = MaterialTheme.typography.subtitle1, color = Color.White)
                    Text(album.artist, style = MaterialTheme.typography.body2, color = Color.White.copy(alpha = 0.8f))
                }
                IconButton(onClick = { onPlayToggle(!isPlaying) }) {
                    Icon(
                        imageVector = if (isPlaying) androidx.compose.material.icons.Icons.Default.PlayArrow else androidx.compose.material.icons.Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White
                    )
                }
            } else {
                Text("No track playing", color = Color.White)
            }
        }
    }
}
