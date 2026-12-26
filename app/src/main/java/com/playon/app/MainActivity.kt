
package com.playon.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {

    private val bg = Color.rgb(250, 250, 250)
    private val black = Color.rgb(25, 25, 25)
    private val gray = Color.rgb(120, 120, 120)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 20)
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "PLAYON"
            textSize = 28f
            setTextColor(black)
            gravity = Gravity.CENTER_VERTICAL
        }

        val subtitle = TextView(this).apply {
            text = "Your simple video player"
            textSize = 14f
            setTextColor(gray)
            setPadding(0, 4, 0, 24)
        }

        val search = EditText(this).apply {
            hint = "Paste a YouTube video link"
            textSize = 15f
            singleLine = true
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            setPadding(16, 14, 16, 14)
            setBackgroundColor(Color.WHITE)
        }

        val play = Button(this).apply {
            text = "OPEN VIDEO"
        }

        val message = TextView(this).apply {
            text = "Paste a YouTube link to get started."
            textSize = 14f
            setTextColor(gray)
            gravity = Gravity.CENTER
            setPadding(10, 28, 10, 10)
        }

        play.setOnClickListener {
            val link = search.text.toString().trim()

            if (link.isEmpty()) {
                message.text = "Please enter a video link."
            } else if (
                link.contains("youtube.com") ||
                link.contains("youtu.be")
            ) {
                message.text =
                    "YouTube video selected. Playback will use the official YouTube player."
                Toast.makeText(
                    this,
                    "Video link accepted",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                message.text = "Please enter a valid YouTube link."
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(search)
        root.addView(play)
        root.addView(message)

        setContentView(root)
    }
}
