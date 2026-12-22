// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.core

/** UI sound events raised by the kit's components. */
enum class VanshuM3ESfx { BACK, CLICK, CONFIRM, NAV, OPEN, REFRESH, SELECT, SLIDER_TICK, TOGGLE_OFF, TOGGLE_ON }

/** The kit ships no audio. Set [player] to play your own sounds; by default every event is ignored. */
object VanshuM3ESounds {
    @Volatile
    var player: ((VanshuM3ESfx) -> Unit)? = null

    fun play(sfx: VanshuM3ESfx) {
        player?.invoke(sfx)
    }
}
