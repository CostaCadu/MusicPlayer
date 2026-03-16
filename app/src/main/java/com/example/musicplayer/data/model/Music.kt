package com.example.musicplayer.data.model

import android.net.Uri
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Music(
    val id: Long,
    val title: String,
    val artist: String,
    val uri: android.net.Uri, // Com @Parcelize, o Android aceita Uri sem crashar!
    val duration: Long,
    val albumArtUri: android.net.Uri?,
    val albumName: String? = null,
    val albumId: Long,
): Parcelable
