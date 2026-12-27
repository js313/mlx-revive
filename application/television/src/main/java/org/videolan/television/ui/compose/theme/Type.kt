/*
 * ************************************************************************
 *  Type.kt
 * *************************************************************************
 * Copyright © 2025 VLC authors and VideoLAN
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

package org.videolan.television.ui.compose.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import org.videolan.television.R

private val rubik = FontFamily(
    Font(R.font.rubik_regular),
    Font(R.font.rubik_medium, FontWeight.Medium),
    Font(R.font.rubik_bold, FontWeight.Bold),
)

val Typography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = rubik),
        displayMedium = displayMedium.copy(fontFamily = rubik),
        displaySmall = displaySmall.copy(fontFamily = rubik),
        headlineLarge = headlineLarge.copy(fontFamily = rubik),
        headlineMedium = headlineMedium.copy(fontFamily = rubik),
        headlineSmall = headlineSmall.copy(fontFamily = rubik),
        titleLarge = titleLarge.copy(fontFamily = rubik, fontSize = 26.sp),
        titleMedium = titleMedium.copy(fontFamily = rubik),
        titleSmall = titleSmall.copy(fontFamily = rubik),
        bodyLarge = bodyLarge.copy(fontFamily = rubik),
        bodyMedium = bodyMedium.copy(fontFamily = rubik),
        bodySmall = bodySmall.copy(fontFamily = rubik),
        labelLarge = labelLarge.copy(fontFamily = rubik),
        labelMedium = labelMedium.copy(fontFamily = rubik),
        labelSmall = labelSmall.copy(fontFamily = rubik),
    )
}
