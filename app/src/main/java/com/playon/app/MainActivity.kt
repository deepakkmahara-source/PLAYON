
package com.playon.app

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.net.URLEncoder

class MainActivity : Activity() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var player: MediaController? = null

    private lateinit var status: TextView
    private lateinit var audioUrl: EditText

    private val background = Color.rgb(18, 18, 22)
    private val panel = Color.rgb(39, 38, 45)
    private val accent = Color.rgb(174, 145, 235)
    private val white = Color.rgb(245, 245, 248)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        connectPlayer()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 38, 24, 24)
            setBackgroundColor(background)
        }

        val title = TextView(this).apply {
            text = "PLAYON"
            textSize = 30f
            setTextColor(white)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "Listen with your screen locked"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 6, 0, 28)
        }

        val youtubeHeading = makeHeading("YOUTUBE")

        val youtubeSearch = EditText(this).apply {
            hint = "Search videos and podcasts"
            singleLine = true
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            setPadding(16, 14, 16, 14)
            setBackgroundColor(panel)
        }

        val searchButton = makeButton("SEARCH YOUTUBE")
        searchButton.setOnClickListener {
            val query = youtubeSearch.text.toString().trim()

            if (query.isEmpty()) {
                status.text = "Enter something to search."
            } else {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url = "https://www.youtube.com/results?search_query=$encoded"

                startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url))
                )
            }
        }

        val audioHeading = makeHeading("BACKGROUND AUDIO").apply {
            setPadding(0, 28, 0, 8)
        }

        audioUrl = EditText(this).apply {
            hint = "Paste a direct audio URL"
            singleLine = true
            setTextColor(white)
            setHintTextColor(Color.GRAY)
            setPadding(16, 14, 16, 14)
            setBackgroundColor(panel)
        }

        val playButton = makeButton("PLAY AUDIO")
        playButton.setOnClickListener {
            playAudio()
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val pauseButton = makeButton("PAUSE")
        pauseButton.setOnClickListener {
            player?.pause()
            status.text = "Paused"
        }

        val resumeButton = makeButton("RESUME")
        resumeButton.setOnClickListener {
            player?.play()
            status.text = "Playing"
        }

        controls.addView(
            pauseButton,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply { marginEnd = 6 }
        )

        controls.addView(
            resumeButton,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply { marginStart = 6 }
        )

        status = TextView(this).apply {
            text = "Connecting audio player..."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 28, 8, 12)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(youtubeHeading)
        root.addView(youtubeSearch, matchWidth())
        root.addView(searchButton, matchWidth())
        root.addView(audioHeading)
        root.addView(audioUrl, matchWidth())
        root.addView(playButton, matchWidth())
        root.addView(controls, matchWidth())
        root.addView(status, matchWidth())

        setContentView(root)
    }

    private fun makeHeading(label: String): TextView {
        return TextView(this).apply {
            text = label
            textSize = 12f
            setTextColor(accent)
            setPadding(0, 0, 0, 8)
        }
    }

    private fun matchWidth(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 10
        }
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(91, 66, 143))
            isAllCaps = false
        }
    }

    private fun connectPlayer() {
        val token = SessionToken(
            this,
            ComponentName(this, PlaybackService::class.java)
        )

        controllerFuture =
            MediaController.Builder(this, token).buildAsync()

        controllerFuture?.addListener({
            try {
                player = controllerFuture?.get()
                status.text =
                    "Audio player ready. You can lock your screen during playback."
            } catch (exception: Exception) {
                status.text = "Could not connect to the audio player."
            }
        }, mainExecutor)
    }

    private fun playAudio() {
        val url = audioUrl.text.toString().trim()

        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            status.text = "Please enter a valid audio URL."
            return
        }

        val mediaController = player

        if (mediaController == null) {
            status.text = "Player is still connecting. Try again shortly."
            return
        }

        mediaController.setMediaItem(
            MediaItem.fromUri(url)
        )

        mediaController.prepare()
        mediaController.play()

        status.text = "Loading audio. You can lock your screen after playback starts."
    }

    override fun onDestroy() {
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }

        player = null
        super.onDestroy()
    }
}
