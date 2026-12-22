// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.core

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object VanshuM3ECornerShapes {
    val Pill = RoundedCornerShape(percent = 50)
    val CardLarge = RoundedCornerShape(28.dp)
    val CardMedium = RoundedCornerShape(22.dp)
    val CardSmall = RoundedCornerShape(16.dp)
    val InnerTile = RoundedCornerShape(14.dp)
    val SheetTop = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

    fun groupItemShape(index: Int, count: Int, outer: Dp = 24.dp, inner: Dp = 6.dp): RoundedCornerShape {
        if (count <= 1) return RoundedCornerShape(outer)
        return when (index) {
            0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
            count - 1 -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
            else -> RoundedCornerShape(inner)
        }
    }
}
