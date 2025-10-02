package com.example.reproductormusicaia.utils

import com.example.reproductormusicaia.model.Song
import android.net.Uri

object SampleMusicData {
    fun getSampleSongs(): List<Song> {
        return listOf(
            Song(
                id = 1,
                title = "Canción de Ejemplo 1",
                artist = "Artista Ejemplo",
                album = "Álbum de Prueba",
                duration = 180000, // 3 minutes
                uri = Uri.parse("android.resource://com.example.reproductormusicaia/raw/sample_song")
            ),
            Song(
                id = 2,
                title = "Melodía Demo",
                artist = "Compositor Demo",
                album = "Colección Demo",
                duration = 240000, // 4 minutes
                uri = Uri.parse("android.resource://com.example.reproductormusicaia/raw/sample_song2")
            ),
            Song(
                id = 3,
                title = "Ritmo de Prueba",
                artist = "Grupo Musical",
                album = "Singles",
                duration = 200000, // 3.33 minutes
                uri = Uri.parse("android.resource://com.example.reproductormusicaia/raw/sample_song3")
            )
        )
    }
}