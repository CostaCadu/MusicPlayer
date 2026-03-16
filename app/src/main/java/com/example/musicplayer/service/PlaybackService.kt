package com.example.musicplayer.service

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()



        // 1. Configura os atributos de áudio
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // 2. Cria o Player
        val player = ExoPlayer.Builder(this).build().also {
            it.setAudioAttributes(audioAttributes, true)
            it.setWakeMode(C.WAKE_MODE_LOCAL)
        }

        // --- O CÓDIGO NOVO ENTRA AQUI ---

        // Define qual Activity abrir ao clicar na notificação (geralmente a sua MainActivity)
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = android.app.PendingIntent.getActivity(
            this,
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE
        )

        // 3. Vincula o player e a intent à sessão de mídia
        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(pendingIntent)
            .build()




    }


    // Retorna a sessão quando o Fragment (ou o sistema) tentar se conectar
    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }


}