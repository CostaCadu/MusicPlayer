package com.example.musicplayer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
// IMPORTANTE: Use este ListAdapter abaixo:
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.musicplayer.data.model.Music
import com.example.musicplayer.databinding.ItemMusicBinding
import com.example.musicplayer.R

class MusicAdapter(private val onItemClick: (Music) -> Unit) :
    ListAdapter<Music, MusicAdapter.MusicViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MusicViewHolder {
        val binding = ItemMusicBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MusicViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MusicViewHolder, position: Int) {
        val music = getItem(position)
        holder.bind(music)
    }

    inner class MusicViewHolder(private val binding: ItemMusicBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(music: Music) {
            binding.tvMusic.text = music.title
            binding.tvArtist.text = music.artist

            // Usando Glide para carregar a capa do álbum
            Glide.with(binding.ivMusic.context)
                .load(music.albumArtUri)
                .placeholder(R.drawable.ic_music) // ícone padrão se não tiver capa
                .error(R.drawable.ic_music)
                .into(binding.ivMusic)

            binding.root.setOnClickListener { onItemClick(music) }
        }
    }
    companion object DiffCallback : DiffUtil.ItemCallback<Music>() {
        override fun areItemsTheSame(oldItem: Music, newItem: Music): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: Music, newItem: Music): Boolean {
            return oldItem == newItem
        }
    }
}