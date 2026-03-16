package com.example.musicplayer.ui.play

import android.content.ComponentName
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.musicplayer.R
import com.example.musicplayer.data.model.Music
import com.example.musicplayer.databinding.FragmentPlayBinding
import com.example.musicplayer.service.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class PlayFragment : Fragment() {

    private var _binding: FragmentPlayBinding? = null
    private val binding get() = _binding!!

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val mediaController: MediaController? get() = if (controllerFuture?.isDone == true) controllerFuture?.get() else null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPlayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configuração dos botões de navegação
        binding.ivNext.setOnClickListener {
            mediaController?.let { controller ->
                if (controller.hasNextMediaItem()){
                    controller.seekToNext()
                } else {
                    controller.seekToDefaultPosition(0)
                }
            }
        }

        binding.ivBack.setOnClickListener {
            mediaController?.let { controller ->
                if (controller.currentPosition > 3000){
                    controller.seekTo(0)
                } else {
                    controller.seekToPrevious()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val sessionToken = SessionToken(
            requireContext(),
            ComponentName(requireContext(), PlaybackService::class.java)
        )


        controllerFuture = MediaController.Builder(requireContext(), sessionToken).buildAsync()

        controllerFuture?.addListener({
            try {
                val controller = mediaController ?: return@addListener

                // 1. Pega a música selecionada
                val musicReceived = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    arguments?.getParcelable("music", Music::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    arguments?.getParcelable("music")
                }

                // 2. Pega a playlist completa (ArrayList)
                val playlistReceived = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    arguments?.getParcelableArrayList("playlist", Music::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    arguments?.getParcelableArrayList<Music>("playlist")
                }

                android.util.Log.d("PLAYER_DEBUG", "Playlist chegou com: ${playlistReceived?.size ?: 0} músicas")

                if (musicReceived != null) {
                    // Só inicia se for uma música diferente da que já está tocando
                    if (controller.currentMediaItem?.mediaId != musicReceived.id.toString()) {
                        startPlaying(musicReceived, playlistReceived ?: emptyList())
                    }
                    atualizarUIComMusica(musicReceived)
                } else {
                    sincronizarUIPeloService(controller)
                }

                setupUI()
                updateProgressBar()

            } catch (e: Exception) {
                android.util.Log.e("PLAYER_DEBUG", "Erro no onStart: ${e.message}")
            }
        }, MoreExecutors.directExecutor())
    }




    private fun startPlaying(music: Music, fullList: List<Music>) {
        val controller = mediaController ?: return

        if (fullList.isNotEmpty()) {
            val mediaItems = fullList.map { m ->
                MediaItem.Builder()
                    .setMediaId(m.id.toString())
                    .setUri(m.uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(m.title)
                            .setArtist(m.artist)
                            .setArtworkUri(m.albumArtUri)
                            .build()
                    )
                    .build()
            }

            val index = fullList.indexOfFirst { it.id == music.id }.coerceAtLeast(0)
            controller.setMediaItems(mediaItems, index, 0L)
        } else {
            val mediaItem = MediaItem.Builder()
                .setMediaId(music.id.toString())
                .setUri(music.uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(music.title)
                        .setArtist(music.artist)
                        .setArtworkUri(music.albumArtUri)
                        .build()
                )
                .build()
            controller.setMediaItem(mediaItem)
        }

        controller.prepare()
        controller.play()
    }

    private fun setupUI() {
        val controller = mediaController ?: return

        binding.ivPlay.setOnClickListener {
            if (controller.isPlaying) controller.pause() else controller.play()
        }

        binding.musicSeekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) controller.seekTo(progress.toLong())
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Listener central para mudanças de estado e transição de músicas
        controller.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                // Esse código atualiza a tela quando você pula a música
                mediaItem?.let {
                    binding.tvNameMusic.text = it.mediaMetadata.title
                    binding.tvNameArtist.text = it.mediaMetadata.artist
                    Glide.with(this@PlayFragment)
                        .load(it.mediaMetadata.artworkUri)
                        .placeholder(R.drawable.ic_music)
                        .into(binding.ivAlbum)
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                binding.ivPlay.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    binding.musicSeekbar.max = controller.duration.toInt()
                }
            }
        })
    }

    private fun updateProgressBar() {
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        handler.post(object : Runnable {
            override fun run() {
                mediaController?.let { controller ->
                    if (controller.playbackState != Player.STATE_IDLE) {

                        val duration = controller.duration.coerceAtLeast(0)
                        val currentPos = controller.currentPosition.coerceAtLeast(0)

                        // 1. Atualiza o SeekBar
                        if (duration > 0) {
                            binding.musicSeekbar.max = duration.toInt()
                        }
                        binding.musicSeekbar.progress = currentPos.toInt()

                        // 2. Tempo Atual (ex: 01:20)
                        binding.tvCurrentTime.text = formatTime(currentPos)

                        // 3. Quanto tempo falta (ex: -02:15)
                        val remainingTime = duration - currentPos
                        binding.tvTotalTime.text = "-${formatTime(remainingTime)}"
                    }

                    if (_binding != null) {
                        handler.postDelayed(this, 1000) // Atualiza a cada 1 segundo
                    }
                }
            }
        })
    }
    private fun sincronizarUIPeloService(controller: MediaController) {
        val metadata = controller.mediaMetadata
        binding.tvNameMusic.text = metadata.title ?: "Desconhecido"
        binding.tvNameArtist.text = metadata.artist ?: "Artista Desconhecido"

        Glide.with(this)
            .load(metadata.artworkUri)
            .placeholder(R.drawable.ic_music)
            .into(binding.ivAlbum)

        binding.ivPlay.setImageResource(
            if (controller.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )
    }
    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun atualizarUIComMusica(music: Music) {
        binding.tvNameMusic.text = music.title
        binding.tvNameArtist.text = music.artist

        Glide.with(this)
            .load(music.albumArtUri)
            .placeholder(R.drawable.ic_music)
            .into(binding.ivAlbum)
    }

    override fun onStop() {
        super.onStop()
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}