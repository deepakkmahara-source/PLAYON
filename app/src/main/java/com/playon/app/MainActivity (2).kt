package com.playon.app

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.Button
import android.widget.LinearLayout

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val video = SurfaceView(this)
        video.holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) = PlaybackService.show(holder)
            override fun surfaceChanged(holder: SurfaceHolder, f: Int, w: Int, h: Int) {}
            override fun surfaceDestroyed(holder: SurfaceHolder) = PlaybackService.show(null)
        })

        val open = Button(this)
        open.text = "Open file"
        open.setOnClickListener {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT)
            pick.addCategory(Intent.CATEGORY_OPENABLE)
            pick.type = "*/*"
            pick.putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("audio/*", "video/*"))
            startActivityForResult(pick, 1)
        }

        val toggle = Button(this)
        toggle.text = "Play / Pause"
        toggle.setOnClickListener { send(PlaybackService.TOGGLE, null) }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.fitsSystemWindows = true
        root.addView(video, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(open)
        root.addView(toggle)
        setContentView(root)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 2)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data ?: return
        if (requestCode == 1 && resultCode == RESULT_OK) send(PlaybackService.OPEN, uri)
    }

    private fun send(command: String, uri: android.net.Uri?) {
        val intent = Intent(this, PlaybackService::class.java)
        intent.action = command
        intent.data = uri
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
    }
}
