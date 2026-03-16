package com.example.musicplayer.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicplayer.data.model.Album
import com.example.musicplayer.data.model.Music
import com.example.musicplayer.data.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MusicRepository
) : ViewModel() {

    private val _albumList = MutableLiveData<List<Album>>()
    val albumList: LiveData<List<Album>> = _albumList

    private val _musicList = MutableLiveData<List<Music>>()
    val musicList: LiveData<List<Music>> = _musicList


    fun fetchMusic() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.fetchLocalMusic()
            }
            _musicList.value = result
            agruparMusicasPorAlbum(result)
        }
    }

    private fun agruparMusicasPorAlbum(allMusic: List<Music>) {
        val grouped = allMusic.groupBy { it.albumName ?: "Desconhecido" }
        val albums = grouped.map { (name, musics) ->
            Album(
                name = name,
                artist = musics[0].artist,
                coverUri = musics[0].albumArtUri,
                musics = musics
            )
        }
        _albumList.postValue(albums)
    }
}