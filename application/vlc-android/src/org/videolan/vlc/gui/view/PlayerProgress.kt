/*
 * ************************************************************************
 *  PlayerProgress.kt
 * *************************************************************************
 * Copyright © 2020 VLC authors and VideoLAN
 * Author: Nicolas POMEPUY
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
 * **************************************************************************
 *
 *
 */

package org.videolan.vlc.gui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.withClip
import org.videolan.tools.dp
import org.videolan.vlc.R

class PlayerProgress : View {
    enum class Range { STANDARD, BOOSTED_VOLUME, NIGHT_BRIGHTNESS }

    var range = Range.STANDARD
    private var value: Int = 50

    private val progressColor = ContextCompat.getColor(context, R.color.white)
    private val boostColor = ContextCompat.getColor(context, R.color.orange700)
    private val nightColor = ContextCompat.getColor(context, R.color.player_brightness_night)
    private val shadowColor = ContextCompat.getColor(context, R.color.blacktransparent)
    private val backgroundColor = ContextCompat.getColor(context, R.color.white_transparent_50)

    private val paintProgress = Paint()
    private val paintBackground = Paint()
    private val track = Path()
    private val progressWidth = 8.dp
    private val yOffset = 4.dp

    constructor(context: Context) : super(context) {
        initialize()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        initialize()
    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        initialize()
    }

    private fun initialize() {
        paintBackground.color = backgroundColor
        paintBackground.isAntiAlias = true
        paintProgress.isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        val left = (width.toFloat() - progressWidth.toFloat()) / 2
        val right = width - left
        val top = yOffset.toFloat()
        val bottom = height - yOffset.toFloat()
        val radius = (right - left) / 2

        track.rewind()
        track.addRoundRect(left, top, right, bottom, radius, radius, Path.Direction.CW)
        paintBackground.setShadowLayer(6f, 0f, 0f, shadowColor)
        canvas.drawPath(track, paintBackground)
        paintBackground.clearShadowLayer()
        canvas.drawPath(track, paintBackground)

        val midpoint = (top + bottom) / 2f
        val zero = if (range == Range.NIGHT_BRIGHTNESS) midpoint else bottom
        val hundred = if (range == Range.BOOSTED_VOLUME) midpoint else top
        val level = (zero - (zero - hundred) * (value / 100f)).coerceIn(top, bottom)

        if (value < 0) {
            drawSection(canvas, left, right, zero, level, nightColor)
        } else {
            val normalLevel = if (range == Range.BOOSTED_VOLUME) maxOf(level, midpoint) else level
            drawSection(canvas, left, right, normalLevel, zero, progressColor)
            if (level < normalLevel) drawSection(canvas, left, right, level, normalLevel, boostColor)
        }
        if (range == Range.NIGHT_BRIGHTNESS) {
            paintProgress.color = progressColor
            val halfMarkerHeight = 1.dp / 2f
            canvas.drawRect(left, midpoint - halfMarkerHeight, right, midpoint + halfMarkerHeight, paintProgress)
        }

        super.onDraw(canvas)
    }

    fun setValue(value: Int) {
        this.value = value
        invalidate()
    }

    private fun drawSection(canvas: Canvas, left: Float, right: Float, top: Float, bottom: Float, color: Int) {
        paintProgress.color = color
        canvas.withClip(left, top, right, bottom) {
            drawPath(track, paintProgress)
        }
    }
}
