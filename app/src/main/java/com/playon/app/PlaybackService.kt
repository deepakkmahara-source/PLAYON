package com.playon.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.OpenableColumns
import android.view.SurfaceHolder

class PlaybackService : Service() {

    companion object {
        const val OPEN = "open"
        const val TOGGLE = "toggle"
        private var player: MediaPlayer? = null
        private var screen: SurfaceHolder? = null

        fun show(holder: SurfaceHolder?) {
            screen = holder
            player?.setDisplay(holder)
        }
    }

    private lateinit var session: MediaSession
    private var title = "PLAYON"
    private var ready = false

    private val focus = AudioManager.OnAudioFocusChangeListener { change ->
        if (change < 0) pause()
    }

    override fun onCreate() {
        super.onCreate()
        session = MediaSession(this, "PLAYON")
        session.setCallback(object : MediaSession.Callback() {
            override fun onPlay() = play()
            override fun onPause() = pause()
        })
        session.isActive = true
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("play", "Playback", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        refresh()
        val uri = intent?.data
        if (intent?.action == OPEN && uri != null) open(uri)
        if (intent?.action == TOGGLE) {
            if (player?.isPlaying == true) pause() else play()
        }
        return START_NOT_STICKY
    }

    private fun open(uri: Uri) {
        player?.release()
        ready = false
        title = contentResolver.query(uri, null, null, null, null)?.use {
            val column = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst() && column >= 0) it.getString(column) else null
        } ?: "PLAYON"

        val next = MediaPlayer()
        player = next
        next.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
        next.setDisplay(screen)
        next.setOnPreparedListener {
            ready = true
            play()
        }
        next.setOnCompletionListener { refresh() }
        next.setDataSource(this, uri)
        next.prepareAsync()
    }

    private fun play() {
        if (!ready) return
        getSystemService(AudioManager::class.java)
            .requestAudioFocus(focus, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        player?.start()
        refresh()
    }

    private fun pause() {
        if (!ready) return
        player?.pause()
        refresh()
    }

    private fun refresh() {
        val playing = ready && player?.isPlaying == true
        session.setMetadata(
            MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE, title).build()
        )
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE)
                .setState(
                    if (playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    if (ready) player?.currentPosition?.toLong() ?: 0L else 0L,
                    1f
                )
                .build()
        )

        val toggle = PendingIntent.getService(
            this, 0, Intent(this, PlaybackService::class.java).setAction(TOGGLE),
            PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "play")
        else Notification.Builder(this)
        val icon = if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        @Suppress("DEPRECATION")
        builder.addAction(icon, "Play / Pause", toggle)
        builder.setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(title)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken).setShowActionsInCompactView(0))
        startForeground(1, builder.build())
    }

    override fun onDestroy() {
        player?.release()
        player = null
        session.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
