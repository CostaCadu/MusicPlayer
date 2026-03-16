package com.example.musicplayer.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.musicplayer.data.model.Music
import com.example.musicplayer.data.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MusicRepository) : ViewModel() {


    val allMusics = mutableListOf<Music>()

    private val _filteredMusics = MutableLiveData<List<Music>>()
    val filteredMusics: LiveData<List<Music>> = _filteredMusics

    init {
        // Carrega todas as músicas inicialmente
        allMusics.addAll(repository.fetchLocalMusic())
        _filteredMusics.value = allMusics
    }


    fun filterMusics(query: String) {
        val list = if (query.isEmpty()) {
            allMusics
        } else {
            allMusics.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.artist.contains(query, ignoreCase = true)
            }
        }
        _filteredMusics.value = list
    }
}