package com.netmirror.tv

import android.app.Activity
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.KeyEvent
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView
import android.widget.MediaController

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 14, 20)
    private val panel = Color.rgb(25, 29, 40)
    private val accent = Color.rgb(105, 85, 230)
    private lateinit var video: VideoView
    private lateinit var urlInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 22, 24, 22)
            setBackgroundColor(bg)
            isFocusableInTouchMode = true
        }
        val brand = TextView(this).apply {
            text = "netmirrorTV"
            textSize = 30f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val subtitle = TextView(this).apply {
            text = "Your screen. Your media."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 18)
        }
        val section = TextView(this).apply {
            text = "PLAY A VIDEO"
            textSize = 13f
            setTextColor(Color.rgb(180, 175, 255))
            setPadding(0, 4, 0, 8)
        }
        urlInput = EditText(this).apply {
            hint = "Enter a direct HTTPS video URL"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            singleLine = true
            setPadding(14, 10, 14, 10)
            setBackgroundColor(panel)
            setSelectAllOnFocus(true)
        }
        val play = Button(this).apply {
            text = "PLAY"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            textSize = 16f
            setOnClickListener { playVideo() }
        }
        status = TextView(this).apply {
            text = "Use a video URL that you own or are authorized to play."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 8)
        }
        video = VideoView(this).apply {
            setBackgroundColor(Color.BLACK)
            setMediaController(MediaController(this@MainActivity))
        }
        root.addView(brand)
        root.addView(subtitle)
        root.addView(section)
        root.addView(urlInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 54))
        root.addView(play, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 52).apply { topMargin = 10 })
        root.addView(status)
        root.addView(video, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply { topMargin = 8 })
        setContentView(root)
        urlInput.requestFocus()
    }

    private fun playVideo() {
        val raw = urlInput.text.toString().trim()
        val uri = runCatching { Uri.parse(raw) }.getOrNull()
        if (uri == null || (uri.scheme != "https" && uri.scheme != "http") || uri.host.isNullOrBlank()) {
            status.text = "Please enter a valid HTTP or HTTPS video URL."
            return
        }
        status.text = "Loading video…"
        video.setVideoURI(uri)
        video.setOnPreparedListener {
            status.text = "Playing"
            it.start()
        }
        video.setOnErrorListener { _, _, _ ->
            status.text = "Could not play this URL. Try a direct MP4 or supported stream URL."
            true
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
            if (::video.isInitialized && video.isPlaying) video.pause() else if (::video.isInitialized) video.start()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
