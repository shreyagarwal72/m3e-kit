// SPDX-License-Identifier: GPL-3.0-or-later
package dev.m3e.kit.core

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.widget.Toast
import androidx.annotation.StringRes
import android.os.SystemClock
import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLongArray
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/** Which Settings toggle gates a sound. */
enum class VanshuM3ESfxCategory { TAP, TOGGLE, NAV, STATUS }

/**
 * Every in-app sound effect. [file] is both the synthesized WAV name and the res/raw override name:
 * drop `res/raw/<file>.wav` (or .ogg) into the app and it replaces the built-in synthesized sound.
 */
enum class VanshuM3ESfx(val file: String, val category: VanshuM3ESfxCategory, val gapMs: Long) {
    CLICK("sfx_click", VanshuM3ESfxCategory.TAP, 80L),
    TOGGLE_ON("sfx_toggle_on", VanshuM3ESfxCategory.TOGGLE, 90L),
    TOGGLE_OFF("sfx_toggle_off", VanshuM3ESfxCategory.TOGGLE, 90L),
    SELECT("sfx_select", VanshuM3ESfxCategory.TOGGLE, 90L),
    SLIDER_TICK("sfx_slider_tick", VanshuM3ESfxCategory.TOGGLE, 45L),
    NAV("sfx_nav", VanshuM3ESfxCategory.NAV, 120L),
    BACK("sfx_back", VanshuM3ESfxCategory.NAV, 150L),
    OPEN("sfx_open", VanshuM3ESfxCategory.NAV, 150L),
    REFRESH("sfx_refresh", VanshuM3ESfxCategory.STATUS, 400L),
    CONFIRM("sfx_confirm", VanshuM3ESfxCategory.STATUS, 150L),
    SUCCESS("sfx_success", VanshuM3ESfxCategory.STATUS, 250L),
    ERROR("sfx_error", VanshuM3ESfxCategory.STATUS, 250L),
}

/**
 * Zero-latency UI sound engine (SoundPool).
 *
 *  - Sounds are synthesized once into filesDir/sfx_v1 (no binary assets in the repo) and preloaded.
 *  - A res/raw file with the same name as [VanshuM3ESfx.file] overrides the synthesized one.
 *  - Settings are mirrored into volatile fields so [play] never blocks or touches DataStore.
 *  - Usage is MEDIA so screen recordings capture the sounds; they follow the media volume.
 */
object VanshuM3ESounds {
    private const val TAG = "VanshuM3ESounds"
    private const val SAMPLE_RATE = 22050
    private const val CACHE_DIR = "sfx_v1"

    private val loader = Executors.newSingleThreadExecutor { r -> Thread(r, "vanshum3e-sfx-loader").apply { isDaemon = true } }
    private val player = Executors.newSingleThreadExecutor { r ->
        Thread(r, "vanshum3e-sfx-player").apply { isDaemon = true; priority = Thread.MAX_PRIORITY }
    }

    private val lastAt = AtomicLongArray(VanshuM3ESfx.entries.size)
    private val ids = ConcurrentHashMap<VanshuM3ESfx, Int>()
    private val loaded = ConcurrentHashMap.newKeySet<Int>()

    @Volatile private var pool: SoundPool? = null
    @Volatile private var started = false
    @Volatile private var clickSuppressUntil = 0L
    @Volatile private var clickStream = 0

    /** Master switch, volume (0..1) and per-category switches. Persist them in your app if users can change them. */
    @Volatile var enabled = true
    @Volatile var volume = 0.7f
    @Volatile var tapOn = true
    @Volatile var toggleOn = true
    @Volatile var navOn = true
    @Volatile var statusOn = true

    /** Call once from Application.onCreate. The kit stays silent until this is called. */
    fun init(ctx: Context) {
        if (started) return
        synchronized(this) { if (started) return; started = true }
        val app = ctx.applicationContext
        loader.execute {
            runCatching {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val sp = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build()
                sp.setOnLoadCompleteListener { _, sampleId, status -> if (status == 0) loaded += sampleId }
                pool = sp
                val dir = File(app.filesDir, CACHE_DIR).apply { mkdirs() }
                for (sfx in VanshuM3ESfx.entries) {
                    val rawId = app.resources.getIdentifier(sfx.file, "raw", app.packageName)
                    ids[sfx] = if (rawId != 0) {
                        sp.load(app, rawId, 1)
                    } else {
                        val f = File(dir, sfx.file + ".wav")
                        if (!f.exists() || f.length() < 64L) writeWav(f, synth(sfx))
                        sp.load(f.absolutePath, 1)
                    }
                }
            }.onFailure { android.util.Log.w(TAG, "Sound engine init failed", it) }
        }
    }

    private fun categoryOn(c: VanshuM3ESfxCategory) = when (c) {
        VanshuM3ESfxCategory.TAP -> tapOn
        VanshuM3ESfxCategory.TOGGLE -> toggleOn
        VanshuM3ESfxCategory.NAV -> navOn
        VanshuM3ESfxCategory.STATUS -> statusOn
    }

    /** Plays [sfx] if sounds and its category are enabled. Safe to call from any thread, any time. */
    fun play(sfx: VanshuM3ESfx) {
        if (!enabled || !categoryOn(sfx.category)) return
        dispatch(sfx, volume, preview = false)
    }

    /** Settings preview: ignores the master/category toggles, uses the given volume. */
    fun preview(sfx: VanshuM3ESfx, vol: Float) = dispatch(sfx, vol, preview = true)

    private fun dispatch(sfx: VanshuM3ESfx, vol: Float, preview: Boolean) {
        val v = vol.coerceIn(0f, 1f)
        if (v <= 0.01f) return
        val sp = pool ?: return
        val sid = ids[sfx] ?: return
        if (sid !in loaded) return
        val now = SystemClock.elapsedRealtime()
        if (!preview && sfx == VanshuM3ESfx.CLICK && now < clickSuppressUntil) return
        val idx = sfx.ordinal
        val prev = lastAt.get(idx)
        if (!preview && now - prev < sfx.gapMs) return
        if (!lastAt.compareAndSet(idx, prev, now)) return
        // A specific sound right after a tap means the generic click was redundant: swallow later ones and cut an earlier one.
        val specific = sfx != VanshuM3ESfx.CLICK && sfx != VanshuM3ESfx.SLIDER_TICK
        if (!preview && specific) clickSuppressUntil = now + 150L
        val gain = v.toDouble().pow(1.4).toFloat().coerceIn(0f, 1f)
        player.execute {
            runCatching {
                if (sfx == VanshuM3ESfx.CLICK) {
                    if (clickStream != 0) sp.stop(clickStream)
                    clickStream = sp.play(sid, gain, gain, 1, 0, 1f)
                } else {
                    if (specific && clickStream != 0) { sp.stop(clickStream); clickStream = 0 }
                    sp.play(sid, gain, gain, 2, 0, 1f)
                }
            }
        }
    }

    // region toasts

    private val BAD_TOAST = Regex(
        "fail|error|couldn.t|could not|can.t|cannot|denied|unable|invalid|not supported|unsupported|not available|timed out|refused|rejected",
        RegexOption.IGNORE_CASE,
    )
    private val GOOD_TOAST = Regex(
        "saved|applied|enabled|disabled|copied|done|success|restored|exported|imported|updated|cleared|installed|granted|started|stopped|complete|reset|removed|added|created|activated|unlocked",
        RegexOption.IGNORE_CASE,
    )

    private fun toastCue(text: CharSequence?) {
        val s = text?.toString().orEmpty()
        when {
            BAD_TOAST.containsMatchIn(s) -> play(VanshuM3ESfx.ERROR)
            GOOD_TOAST.containsMatchIn(s) -> play(VanshuM3ESfx.SUCCESS)
        }
    }

    /** Drop-in for Toast.makeText that also plays an error/success sound judged from the message. */
    fun toastText(ctx: Context, text: CharSequence, duration: Int): Toast {
        toastCue(text)
        return Toast.makeText(ctx, text, duration)
    }

    fun toastText(ctx: Context, @StringRes res: Int, duration: Int): Toast {
        toastCue(runCatching { ctx.getString(res) }.getOrNull())
        return Toast.makeText(ctx, res, duration)
    }

    // endregion

    // region synthesis

    private class Note(
        val f0: Float,
        val f1: Float,
        val ms: Int,
        val tauMs: Float,
        val amp: Float,
        val startMs: Int = 0,
        val h2: Float = 0.25f,
        val h3: Float = 0f,
    )

    private fun recipe(sfx: VanshuM3ESfx): List<Note> = when (sfx) {
        VanshuM3ESfx.CLICK -> listOf(Note(2200f, 1500f, 45, 9f, 0.55f, h2 = 0.15f))
        VanshuM3ESfx.TOGGLE_ON -> listOf(Note(720f, 720f, 60, 22f, 0.5f), Note(1080f, 1080f, 90, 30f, 0.55f, startMs = 45))
        VanshuM3ESfx.TOGGLE_OFF -> listOf(Note(1080f, 1080f, 60, 22f, 0.45f), Note(720f, 720f, 90, 30f, 0.5f, startMs = 45))
        VanshuM3ESfx.SELECT -> listOf(Note(1320f, 1240f, 70, 20f, 0.5f, h2 = 0.3f))
        VanshuM3ESfx.SLIDER_TICK -> listOf(Note(2800f, 2600f, 20, 4f, 0.4f, h2 = 0.1f))
        VanshuM3ESfx.NAV -> listOf(Note(520f, 780f, 130, 40f, 0.5f, h2 = 0.35f))
        VanshuM3ESfx.BACK -> listOf(Note(780f, 520f, 130, 40f, 0.5f, h2 = 0.35f))
        VanshuM3ESfx.OPEN -> listOf(Note(420f, 920f, 190, 70f, 0.5f, h2 = 0.3f))
        VanshuM3ESfx.REFRESH -> listOf(Note(600f, 1200f, 140, 55f, 0.45f), Note(1500f, 1500f, 100, 28f, 0.4f, startMs = 120))
        VanshuM3ESfx.CONFIRM -> listOf(Note(880f, 880f, 130, 45f, 0.5f), Note(1320f, 1320f, 160, 55f, 0.45f, startMs = 55))
        VanshuM3ESfx.SUCCESS -> listOf(
            Note(523f, 523f, 110, 40f, 0.45f),
            Note(659f, 659f, 110, 40f, 0.45f, startMs = 80),
            Note(784f, 784f, 260, 90f, 0.5f, startMs = 160),
        )
        VanshuM3ESfx.ERROR -> listOf(
            Note(330f, 280f, 130, 50f, 0.5f, h2 = 0.3f, h3 = 0.2f),
            Note(300f, 240f, 190, 70f, 0.5f, startMs = 150, h2 = 0.3f, h3 = 0.2f),
        )
    }

    private fun synth(sfx: VanshuM3ESfx): ShortArray {
        val notes = recipe(sfx)
        val totalMs = notes.maxOf { it.startMs + it.ms } + 40
        val out = FloatArray(totalMs * SAMPLE_RATE / 1000)
        for (n in notes) {
            val start = n.startMs * SAMPLE_RATE / 1000
            val len = n.ms * SAMPLE_RATE / 1000
            val attack = (SAMPLE_RATE * 0.003f).toInt().coerceAtLeast(1)
            var phase = 0.0
            for (i in 0 until len) {
                if (start + i >= out.size) break
                val t = i.toFloat() / SAMPLE_RATE
                val frac = i.toFloat() / len
                val freq = n.f0 + (n.f1 - n.f0) * frac
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val tone = sin(phase) + n.h2 * sin(2.0 * phase) + n.h3 * sin(3.0 * phase)
                val env = exp(-t * 1000f / n.tauMs) * (if (i < attack) i.toFloat() / attack else 1f)
                // Fade the last 8 ms so a note never ends on a click.
                val tail = (len - i).toFloat() / (SAMPLE_RATE * 0.008f)
                out[start + i] += (tone * env * n.amp * tail.coerceIn(0f, 1f)).toFloat()
            }
        }
        return ShortArray(out.size) { (out[it].coerceIn(-1f, 1f) * 32000f).toInt().toShort() }
    }

    private fun writeWav(file: File, pcm: ShortArray) {
        val dataLen = pcm.size * 2
        RandomAccessFile(file, "rw").use { raf ->
            raf.setLength(0)
            val b = java.nio.ByteBuffer.allocate(44 + dataLen).order(java.nio.ByteOrder.LITTLE_ENDIAN)
            b.put("RIFF".toByteArray()).putInt(36 + dataLen).put("WAVE".toByteArray())
            b.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
            b.putInt(SAMPLE_RATE).putInt(SAMPLE_RATE * 2).putShort(2).putShort(16)
            b.put("data".toByteArray()).putInt(dataLen)
            for (s in pcm) b.putShort(s)
            raf.write(b.array())
        }
    }

    // endregion
}
