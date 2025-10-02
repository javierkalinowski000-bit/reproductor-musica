package com.example.reproductormusicaia.model

import android.net.Uri

data class Song(
    val id: Long = 0,
    val title: String,
    val artist: String,
    val album: String = "",
    val duration: Long = 0,
    val uri: Uri,
    val albumArtUri: Uri? = null
)