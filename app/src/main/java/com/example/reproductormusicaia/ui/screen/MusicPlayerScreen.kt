package com.example.reproductormusicaia.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reproductormusicaia.model.PlaybackState
import com.example.reproductormusicaia.ui.components.PlayerControls
import com.example.reproductormusicaia.ui.components.SongList
import com.example.reproductormusicaia.viewmodel.MusicPlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicPlayerScreen(
    modifier: Modifier = Modifier,
    viewModel: MusicPlayerViewModel = viewModel()
) {
    val songs by viewModel.songs.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val volume by viewModel.volume.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Song List
        SongList(
            songs = songs,
            onSongClick = { song ->
                viewModel.playSong(song)
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Player Controls
        PlayerControls(
            currentSong = currentSong,
            playbackState = playbackState,
            currentPosition = currentPosition,
            volume = volume,
            onPlayPause = {
                when (playbackState) {
                    PlaybackState.PLAYING -> viewModel.pausePlayback()
                    PlaybackState.PAUSED -> viewModel.resumePlayback()
                    else -> {
                        // If no song is selected, play the first song
                        songs.firstOrNull()?.let { viewModel.playSong(it) }
                    }
                }
            },
            onNext = viewModel::playNext,
            onPrevious = viewModel::playPrevious,
            onSeek = viewModel::seekTo,
            onVolumeChange = viewModel::setVolume
        )
    }
}