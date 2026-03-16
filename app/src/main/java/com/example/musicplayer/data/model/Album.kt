package com.example.musicplayer.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Album(
    val name: String,
    val artist: String,
    val coverUri: android.net.Uri?,
    val musics: List<Music>
) : Parcelable