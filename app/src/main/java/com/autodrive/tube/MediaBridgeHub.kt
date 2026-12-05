package com.autodrive.tube

object MediaBridgeHub {
    interface WebCommandListener {
        fun onMediaCommand(action: String, query: String?)
    }

    interface MediaSessionListener {
        fun onNowPlayingUpdated(
            videoId: String,
            title: String,
            author: String,
            thumbnailUrl: String,
            isPlaying: Boolean,
            positionMs: Long,
            durationMs: Long
        )
    }

    @Volatile
    var webListener: WebCommandListener? = null

    @Volatile
    var sessionListener: MediaSessionListener? = null

    fun sendToWeb(action: String, query: String? = null) {
        webListener?.onMediaCommand(action, query)
    }

    fun updateFromWeb(
        videoId: String,
        title: String,
        author: String,
        thumbnailUrl: String,
        isPlaying: Boolean,
        positionMs: Long,
        durationMs: Long
    ) {
        sessionListener?.onNowPlayingUpdated(
            videoId,
            title.ifBlank { "AutoDrive" },
            author.ifBlank { "YouTube" },
            thumbnailUrl,
            isPlaying,
            positionMs,
            durationMs
        )
    }
}
