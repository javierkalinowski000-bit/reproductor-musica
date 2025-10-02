package com.example.reproductormusicaia.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.reproductormusicaia.model.PlaybackState
import com.example.reproductormusicaia.model.Song
import com.example.reproductormusicaia.repository.MusicRepository
import com.example.reproductormusicaia.service.MusicPlaybackService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MusicPlayerViewModel(application: Application) : AndroidViewModel(application) {
    
    private val musicRepository = MusicRepository(application.contentResolver)
    
    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()
    
    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()
    
    private val _playbackState = MutableStateFlow(PlaybackState.IDLE)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()
    
    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()
    
    private val _volume = MutableStateFlow(0.7f)
    val volume: StateFlow<Float> = _volume.asStateFlow()
    
    private var mediaController: MediaController? = null
    private var currentSongIndex = 0
    
    init {
        loadSongs()
        initializeMediaController()
    }
    
    private fun loadSongs() {
        viewModelScope.launch {
            val songList = musicRepository.getSongs()
            _songs.value = songList
        }
    }
    
    private fun initializeMediaController() {
        val sessionToken = SessionToken(
            getApplication(),
            android.content.ComponentName(
                getApplication(),
                MusicPlaybackService::class.java
            )
        )
        
        val controllerFuture = MediaController.Builder(getApplication(), sessionToken).buildAsync()
        controllerFuture.addListener({
            mediaController = controllerFuture.get()
            mediaController?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    _playbackState.value = when (playbackState) {
                        Player.STATE_IDLE -> PlaybackState.IDLE
                        Player.STATE_BUFFERING -> PlaybackState.LOADING
                        Player.STATE_READY -> {
                            if (mediaController?.isPlaying == true) {
                                PlaybackState.PLAYING
                            } else {
                                PlaybackState.PAUSED
                            }
                        }
                        Player.STATE_ENDED -> PlaybackState.IDLE
                        else -> PlaybackState.IDLE
                    }
                }
                
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) {
                        startPositionUpdater()
                    }
                }
            })
        }, androidx.media3.common.util.Util.getCurrentOrMainLooper())
    }
    
    private fun startPositionUpdater() {
        viewModelScope.launch {
            while (mediaController?.isPlaying == true) {
                _currentPosition.value = mediaController?.currentPosition ?: 0L
                kotlinx.coroutines.delay(1000)
            }
        }
    }
    
    fun playSong(song: Song) {
        val index = _songs.value.indexOfFirst { it.id == song.id }
        if (index >= 0) {
            currentSongIndex = index
            _currentSong.value = song
            
            val mediaItem = MediaItem.fromUri(song.uri)
            mediaController?.setMediaItem(mediaItem)
            mediaController?.prepare()
            mediaController?.play()
        }
    }
    
    fun pausePlayback() {
        mediaController?.pause()
    }
    
    fun resumePlayback() {
        mediaController?.play()
    }
    
    fun seekTo(position: Long) {
        mediaController?.seekTo(position)
        _currentPosition.value = position
    }
    
    fun playNext() {
        val songList = _songs.value
        if (songList.isNotEmpty() && currentSongIndex < songList.size - 1) {
            currentSongIndex++
            playSong(songList[currentSongIndex])
        }
    }
    
    fun playPrevious() {
        val songList = _songs.value
        if (songList.isNotEmpty() && currentSongIndex > 0) {
            currentSongIndex--
            playSong(songList[currentSongIndex])
        }
    }
    
    fun setVolume(newVolume: Float) {
        _volume.value = newVolume.coerceIn(0f, 1f)
        mediaController?.volume = _volume.value
    }
    
    fun formatDuration(duration: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(duration)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(duration) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
    
    override fun onCleared() {
        super.onCleared()
        mediaController?.release()
    }
}