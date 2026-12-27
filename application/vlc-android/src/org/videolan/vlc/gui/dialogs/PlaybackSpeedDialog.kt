/**
 * **************************************************************************
 * PickTimeFragment.java
 * ****************************************************************************
 * Copyright © 2015 VLC authors and VideoLAN
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston MA 02110-1301, USA.
 * ***************************************************************************
 */
package org.videolan.vlc.gui.dialogs

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import org.videolan.medialibrary.interfaces.media.MediaWrapper
import org.videolan.tools.KEY_INCOGNITO
import org.videolan.tools.KEY_INCOGNITO_PLAYBACK_SPEED_AUDIO_GLOBAL_VALUE
import org.videolan.tools.KEY_PLAYBACK_SPEED_AUDIO_GLOBAL
import org.videolan.tools.KEY_PLAYBACK_SPEED_AUDIO_GLOBAL_VALUE
import org.videolan.tools.Settings
import org.videolan.tools.dp
import org.videolan.tools.formatRateString
import org.videolan.vlc.R
import org.videolan.vlc.databinding.DialogPlaybackSpeedBinding
import org.videolan.vlc.gui.helpers.OnRepeatListenerKey
import org.videolan.vlc.gui.helpers.OnRepeatListenerTouch
import org.videolan.vlc.gui.video.VideoPlayerActivity
import org.videolan.vlc.media.PlaylistManager
import org.videolan.vlc.util.isSchemeStreaming
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt


class PlaybackSpeedDialog : PlaybackBottomSheetDialogFragment() {

    private lateinit var settings: SharedPreferences
    private val forVideo get() = activity is VideoPlayerActivity
    private var audioBinding: DialogPlaybackSpeedBinding? = null
    private lateinit var speedValue: TextView
    private lateinit var speedSeek: SeekBar

    private var textColor: Int = 0

    private val accentColor:Int
        get() {
                val typedValue = TypedValue()
                val theme = requireActivity().theme
                theme.resolveAttribute(R.attr.colorPrimary, typedValue, true)
                return typedValue.data
        }

    private val seekBarListener = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
            if (playbackService == null || playbackService!!.currentMediaWrapper == null)
                return
            if (fromUser) {
                val coef = if (progress < 100) 4.0 else 8.0
                val rate = (coef).pow(progress.toDouble() / 100.0 - 1).toFloat()
                changeSpeedTo(rate, true)
            }
        }

        override fun onStartTrackingTouch(seekBar: SeekBar) {}

        override fun onStopTrackingTouch(seekBar: SeekBar) {}
    }

    private val speedUpListener = View.OnClickListener {
        if (playbackService == null)
            return@OnClickListener
        changeSpeedTo(playbackService!!.rate + 0.01f)
    }

    private val speedDownListener = View.OnClickListener {
        if (playbackService == null)
            return@OnClickListener
        changeSpeedTo(playbackService!!.rate - 0.01f)
    }

    override fun initialFocusedView(): View {
        return speedValue
    }

    override fun onResume() {
        super.onResume()
        if (forVideo) {
            val width = minOf(360.dp, resources.displayMetrics.widthPixels)
            dialog?.window?.setLayout(width, ViewGroup.LayoutParams.MATCH_PARENT)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        val view = if (forVideo) {
            inflater.inflate(R.layout.dialog_video_playback_speed, container, false)
        } else {
            DialogPlaybackSpeedBinding.inflate(inflater, container, false).also { audioBinding = it }.root
        }
        speedValue = view.findViewById(R.id.playback_speed_value)
        speedSeek = view.findViewById(R.id.playback_speed_seek)
        textColor = speedValue.currentTextColor

        speedSeek.setOnSeekBarChangeListener(seekBarListener)
        speedValue.setOnClickListener {
            val service = playbackService ?: return@setOnClickListener
            if (service.rate == 1F || service.currentMediaWrapper == null) return@setOnClickListener
            service.setRate(1F, true)
            setRateProgress()
        }
        val presets = listOf(
            R.id.button_speed_08 to 0.8F,
            R.id.button_speed_1 to 1F,
            R.id.button_speed_125 to 1.25F,
            R.id.button_speed_15 to 1.5F,
            R.id.button_speed_2 to 2F
        )
        for ((buttonId, rate) in presets) {
            view.findViewById<View>(buttonId).setOnClickListener { changeSpeedTo(rate) }
        }
        audioBinding?.let { setupAudioControls(it) }

        dialog?.setCancelable(true)
        dialog?.setCanceledOnTouchOutside(true)
        return view
    }

    override fun onDestroyView() {
        audioBinding = null
        super.onDestroyView()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupAudioControls(binding: DialogPlaybackSpeedBinding) {
        settings = Settings.getInstance(requireActivity())
        binding.buttonSpeedMinus.setOnTouchListener(OnRepeatListenerTouch(clickListener = speedDownListener, listenerLifecycle = lifecycle))
        binding.buttonSpeedPlus.setOnTouchListener(OnRepeatListenerTouch(clickListener = speedUpListener, listenerLifecycle = lifecycle))
        binding.buttonSpeedMinus.setOnKeyListener(OnRepeatListenerKey(clickListener = speedDownListener, listenerLifecycle = lifecycle))
        binding.buttonSpeedPlus.setOnKeyListener(OnRepeatListenerKey(clickListener = speedUpListener, listenerLifecycle = lifecycle))
        binding.buttonSpeedMinus.setOnClickListener(speedDownListener)
        binding.buttonSpeedPlus.setOnClickListener(speedUpListener)
        binding.toggleButton.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) when (checkedId) {
                R.id.this_media -> {
                    settings.edit(commit = true) {
                        putBoolean(KEY_PLAYBACK_SPEED_AUDIO_GLOBAL, false)
                    }
                    val newValue = getCurrentMedia()?.getMetaString(MediaWrapper.META_SPEED)?.toFloatOrNull() ?: 1F
                    changeSpeedTo(newValue)
                }
                R.id.all_media -> {
                    settings.edit(commit = true) {
                        putBoolean(KEY_PLAYBACK_SPEED_AUDIO_GLOBAL, true)
                    }
                    val key = if (settings.getBoolean(KEY_INCOGNITO, false)) KEY_INCOGNITO_PLAYBACK_SPEED_AUDIO_GLOBAL_VALUE else KEY_PLAYBACK_SPEED_AUDIO_GLOBAL_VALUE
                    val newValue = settings.getFloat(key, 1F)
                    changeSpeedTo(newValue)
                }
            }
            updateExplanation(binding)
        }

        val initialCheckedId = if (settings.getBoolean(KEY_PLAYBACK_SPEED_AUDIO_GLOBAL, false)) R.id.all_media else R.id.this_media
        binding.toggleButton.check(initialCheckedId)
        updateExplanation(binding)
    }

    /**
     * Update the explanation text based on the current playback speed mode.
     *
     */
    private fun updateExplanation(binding: DialogPlaybackSpeedBinding) {
        binding.speedModeExplanation.text = when {
            binding.toggleButton.checkedButtonId == R.id.all_media && settings.getBoolean(KEY_INCOGNITO, false) -> buildString {
                append(if (forVideo) getString(R.string.playback_speed_explanation_all_videos) else getString(R.string.playback_speed_explanation_all_tracks) )
                append("\n\n")
                append(getString(R.string.playback_speed_explanation_all_incognito))
            }
            binding.toggleButton.checkedButtonId == R.id.all_media -> getString(R.string.playback_speed_explanation_all_tracks)
            else -> getString(R.string.playback_speed_explanation_one_track)
        }
    }

    override fun onServiceAvailable() {
        setRateProgress()
    }

    override fun onMediaChanged() {
        setRateProgress()
    }

    private fun setRateProgress() {
        val rate = playbackService?.rate ?: return
        val speed = rate.toDouble()
        val coef = if (speed < 1.0) 4.0 else 8.0
        speedSeek.progress = (100 * (1 + ln(speed) / ln(coef))).roundToInt()
        updateInterface(rate)
    }

    /**
     * Change the playback speed, saving it to audio preferences or the current track only for audio.
     *
     * @param newValue the new playback speed
     * @param preventChangeProgressbar if true, the progress bar will not be updated
     */
    private fun changeSpeedTo(newValue: Float, preventChangeProgressbar:Boolean = false) {
        val service = playbackService ?: return
        if (newValue !in 0.25F..8F) return
        val binding = audioBinding
        if (binding != null && !service.playlistManager.isVideoPlayback()) {
            if (binding.toggleButton.checkedButtonId == R.id.this_media) {
                getCurrentMedia()?.setStringMeta(MediaWrapper.META_SPEED, newValue.toString())
            } else {
                val key = if (settings.getBoolean(KEY_INCOGNITO, false)) KEY_INCOGNITO_PLAYBACK_SPEED_AUDIO_GLOBAL_VALUE else KEY_PLAYBACK_SPEED_AUDIO_GLOBAL_VALUE
                settings.edit { putFloat(key, newValue) }
            }
        }
        service.setRate(newValue, true)
        if (preventChangeProgressbar) updateInterface(service.rate) else setRateProgress()
    }

    private fun getCurrentMedia():MediaWrapper? {
        PlaylistManager.currentPlayedMedia.value?.let {
            if (it.id > 0) return it
             return  playbackService?.medialibrary?.getMedia(it.uri)
        }
        return null
    }

    private fun updateInterface(rate: Float) {
        val formattedRate = rate.formatRateString()
        speedValue.text = formattedRate
        ViewCompat.setStateDescription(speedSeek, formattedRate)
        speedValue.setTextColor(if (rate != 1F) accentColor else textColor)
        audioBinding?.streamWarning?.visibility = if (isSchemeStreaming(playbackService?.currentMediaLocation) && rate > 1) View.VISIBLE else View.INVISIBLE
    }

    override fun getDefaultState(): Int {
        return com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
    }

    override fun allowRemote() = true

    override fun needToManageOrientation(): Boolean {
        return true
    }

    companion object {

        const val TAG = "VLC/PlaybackSpeedDialog"

        fun newInstance(): PlaybackSpeedDialog {
            return PlaybackSpeedDialog()
        }
    }
}
