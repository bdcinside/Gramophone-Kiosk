/*
 *     Copyright (C) 2024 Akane Foundation
 *
 *     Gramophone is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Gramophone is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.akanework.gramophone.ui.components

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import coil3.asDrawable
import coil3.dispose
import coil3.imageLoader
import coil3.request.Disposable
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.error
import coil3.size.Scale
import org.akanework.gramophone.R
import org.akanework.gramophone.custom.EmojiDisplay
import org.akanework.gramophone.ui.MainActivity

class PreviewBottomSheet(
    context: Context,
    attrs: AttributeSet?,
    defStyleAttr: Int,
    defStyleRes: Int
) :
    ConstraintLayout(context, attrs, defStyleAttr, defStyleRes), Player.Listener {
    private val activity
        get() = context as MainActivity
    private val instance: MediaController?
        get() = activity.getPlayer()
    private val bottomSheetPreviewCover: ImageView
    private val bottomSheetPreviewTitle: TextView
    private val bottomSheetPreviewSubtitle: TextView
    private val seekBar: SeekBar
    private val waveDrawable = SquigglyProgress()
    private val progressHandler = Handler(Looper.getMainLooper())
    private var isUserSeeking = false
    private val progressTicker = object : Runnable {
        override fun run() {
            if (isAttachedToWindow) {
                updateSeekProgress()
                progressHandler.postDelayed(this, 500L)
            }
        }
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) :
            this(context, attrs, defStyleAttr, 0)

    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)

    init {
        inflate(context, R.layout.preview_player, this)
        bottomSheetPreviewTitle = findViewById(R.id.preview_song_name)
        bottomSheetPreviewSubtitle = findViewById(R.id.preview_artist_name)
        bottomSheetPreviewCover = findViewById(R.id.preview_album_cover)
        seekBar = findViewById(R.id.preview_seek)
        // Use the same squiggly progress rendering as Gramophone's full player.
        // Retain a standard SeekBar so dragging continues to seek within the track.
        seekBar.progressDrawable = waveDrawable.apply {
            waveLength = resources.getDimensionPixelSize(R.dimen.media_seekbar_progress_wavelength).toFloat()
            lineAmplitude = resources.getDimensionPixelSize(R.dimen.media_seekbar_progress_amplitude).toFloat()
            phaseSpeed = resources.getDimensionPixelSize(R.dimen.media_seekbar_progress_phase).toFloat()
            strokeWidth = resources.getDimensionPixelSize(R.dimen.media_seekbar_progress_stroke_width).toFloat()
            transitionEnabled = true
            animate = false // Playback listener enables the wave while music is playing.
        }
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(bar: SeekBar) {
                isUserSeeking = true
                waveDrawable.animate = false
                // The SeekBar consumes the gesture, so scrubbing does not expand the player.
            }

            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {}

            override fun onStopTrackingTouch(bar: SeekBar) {
                val player = instance
                val duration = player?.duration ?: 0L
                if (duration > 0L && duration != androidx.media3.common.C.TIME_UNSET &&
                    player?.isCurrentMediaItemSeekable == true
                ) {
                    player.seekTo(duration * bar.progress / bar.max.coerceAtLeast(1))
                }
                isUserSeeking = false
                waveDrawable.animate = instance?.isPlaying == true
                updateSeekProgress()
            }
        })
        // The entire mini-player opens the full player, except the draggable seek bar.
        setOnClickListener { activity.playerBottomSheet.open() }
        findViewById<android.view.View>(R.id.preview_album_frame)
            .setOnClickListener { activity.playerBottomSheet.open() }
        findViewById<android.view.View>(R.id.preview_title_area)
            .setOnClickListener { activity.playerBottomSheet.open() }

        activity.controllerViewModel.addRecreationalPlayerListener(activity.lifecycle, this) {
            onPlaybackStateChanged(instance?.playbackState ?: Player.STATE_IDLE)
            onMediaItemTransition(
                instance?.currentMediaItem,
                Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED
            )
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        progressHandler.removeCallbacks(progressTicker)
        progressHandler.post(progressTicker)
    }

    override fun onDetachedFromWindow() {
        progressHandler.removeCallbacks(progressTicker)
        super.onDetachedFromWindow()
    }

    /** Keep the mini-player's colors exactly in sync with the large player's album palette. */
    fun applyAlbumColors(backgroundColor: Int, titleColor: Int, subtitleColor: Int, inactiveColor: Int) {
        setBackgroundColor(backgroundColor)
        bottomSheetPreviewTitle.setTextColor(titleColor)
        bottomSheetPreviewSubtitle.setTextColor(subtitleColor)
        seekBar.progressTintList = ColorStateList.valueOf(titleColor)
        seekBar.thumbTintList = ColorStateList.valueOf(titleColor)
        waveDrawable.setTint(titleColor)
        // The drawable internally uses a faded rendition of its main tint for the unplayed part.
        // Set the SeekBar track tint as a fallback for older Android rendering paths.
        seekBar.progressBackgroundTintList = ColorStateList.valueOf(inactiveColor)
    }

    private fun updateSeekProgress() {
        waveDrawable.animate = !isUserSeeking && instance?.isPlaying == true
        if (isUserSeeking) return
        val player = instance
        val duration = player?.duration ?: 0L
        val seekable = duration > 0L && duration != androidx.media3.common.C.TIME_UNSET &&
            player?.isCurrentMediaItemSeekable == true
        seekBar.isEnabled = seekable
        seekBar.progress = if (seekable) {
            ((player!!.currentPosition.coerceIn(0L, duration) * seekBar.max) / duration).toInt()
        } else 0
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) = updateSeekProgress()

    override fun onPlaybackStateChanged(playbackState: Int) = updateSeekProgress()

    override fun onMediaItemTransition(
        mediaItem: MediaItem?,
        reason: @Player.MediaItemTransitionReason Int
    ) {
        updateSeekProgress()
        if ((instance?.mediaItemCount ?: 0) > 0) {
            bottomSheetPreviewCover.dispose()
            bottomSheetPreviewCover.loadNoPlaceholder(mediaItem?.mediaMetadata?.artworkUri) {
                // do not react to onStart() which sets placeholder
                scale(Scale.FILL)
                error(R.drawable.ic_default_cover)
            }
            bottomSheetPreviewTitle.text = EmojiDisplay.display(context, mediaItem?.mediaMetadata?.title)
            bottomSheetPreviewSubtitle.text = EmojiDisplay.display(
                context, mediaItem?.mediaMetadata?.albumTitle
                    ?: context.getString(R.string.unknown_album)
            )
        } else {
            bottomSheetPreviewCover.dispose()
        }
    }
}