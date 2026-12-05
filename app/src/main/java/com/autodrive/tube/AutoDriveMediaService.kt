package com.autodrive.tube

import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.IBinder
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class AutoDriveMediaService : Service(), MediaBridgeHub.MediaSessionListener {

    private lateinit var mediaSession: MediaSessionCompat
    private val imageExecutor = Executors.newSingleThreadExecutor()
    @Volatile
    private var cachedArtworkUrl: String = ""
    @Volatile
    private var cachedArtworkBitmap: Bitmap? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSessionCompat(this, "AutoDriveMediaSession").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() {
                    MediaBridgeHub.sendToWeb("play")
                }

                override fun onPause() {
                    MediaBridgeHub.sendToWeb("pause")
                }

                override fun onSkipToNext() {
                    MediaBridgeHub.sendToWeb("next")
                }

                override fun onSkipToPrevious() {
                    MediaBridgeHub.sendToWeb("previous")
                }
            })
            isActive = true
        }
        MediaBridgeHub.sessionListener = this
    }

    override fun onNowPlayingUpdated(
        videoId: String,
        title: String,
        author: String,
        thumbnailUrl: String,
        isPlaying: Boolean,
        positionMs: Long,
        durationMs: Long
    ) {
        val state = if (isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED
        val actions = (
            PlaybackStateCompat.ACTION_PLAY
                or PlaybackStateCompat.ACTION_PAUSE
                or PlaybackStateCompat.ACTION_PLAY_PAUSE
                or PlaybackStateCompat.ACTION_SKIP_TO_NEXT
                or PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
            )
        mediaSession.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(actions)
                .setState(state, positionMs, 1.0f)
                .build()
        )

        if (thumbnailUrl.isNotBlank() && thumbnailUrl != cachedArtworkUrl) {
            cachedArtworkUrl = thumbnailUrl
            imageExecutor.execute {
                val bmp = downloadBitmap(thumbnailUrl)
                if (bmp != null) {
                    cachedArtworkBitmap = bmp
                    publishMetadata(title, author, bmp, durationMs)
                }
            }
        }
        publishMetadata(title, author, cachedArtworkBitmap, durationMs)
    }

    private fun publishMetadata(title: String, author: String, artwork: Bitmap?, durationMs: Long) {
        val builder = MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, author)
            .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, "AutoDrive")
        if (durationMs > 0L) {
            builder.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, durationMs)
        }
        if (artwork != null) {
            builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, artwork)
        }
        mediaSession.setMetadata(builder.build())
    }

    private fun downloadBitmap(urlStr: String): Bitmap? {
        return try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                doInput = true
            }
            conn.connect()
            conn.inputStream.use { BitmapFactory.decodeStream(it) }
        } catch (_: Exception) {
            null
        }
    }

    override fun onDestroy() {
        MediaBridgeHub.sessionListener = null
        mediaSession.isActive = false
        mediaSession.release()
        imageExecutor.shutdown()
        super.onDestroy()
    }
}
