/*
 * VideoThing additions (Dec 31, 2026): the old tube TV tricks. Channel-change static,
 * the tube shut-off, and a test pattern with the VideoThing TV monster. Original art.
 */
package org.videolan.vlc.videothing

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import org.videolan.vlc.R
import kotlin.random.Random

class VtTvView(context: Context) : View(context) {

    private enum class Mode { OFF, STATIC, SHUTOFF, PATTERN }

    private var mode = Mode.OFF
    private var progress = 0f
    private var animator: ValueAnimator? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val noisePaint = Paint().apply { isFilterBitmap = false }
    private val noise = Bitmap.createBitmap(NOISE_W, NOISE_H, Bitmap.Config.ARGB_8888)
    private val pixels = IntArray(NOISE_W * NOISE_H)
    private val full = Rect()
    private var captions = emptyArray<String>()

    init {
        visibility = GONE
    }

    /** A short burst of snow, like changing channels on an old set. */
    fun playStatic(sound: Boolean) {
        start(Mode.STATIC, STATIC_MS) {}
        if (sound) playHiss()
    }

    /** The picture collapses into a line, then a dot, like a tube TV being switched off. */
    fun playShutOff(done: () -> Unit) {
        start(Mode.SHUTOFF, SHUTOFF_MS, done)
    }

    fun showTestPattern() {
        animator?.cancel()
        mode = Mode.PATTERN
        captions = resources.getStringArray(R.array.vt_test_pattern_captions)
        progress = Random.nextFloat()
        visibility = VISIBLE
        isClickable = true
        contentDescription = context.getString(R.string.vt_test_pattern)
        setOnClickListener { hide() }
        invalidate()
    }

    val isShowingPattern get() = mode == Mode.PATTERN && visibility == VISIBLE

    fun hide() {
        animator?.cancel()
        mode = Mode.OFF
        visibility = GONE
        setOnClickListener(null)
        isClickable = false
    }

    private fun start(newMode: Mode, millis: Long, done: () -> Unit) {
        animator?.cancel()
        setOnClickListener(null)
        isClickable = false
        mode = newMode
        progress = 0f
        visibility = VISIBLE
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = millis
            interpolator = LinearInterpolator()
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                private var cancelled = false
                override fun onAnimationCancel(animation: Animator) {
                    cancelled = true
                }

                override fun onAnimationEnd(animation: Animator) {
                    if (cancelled) return
                    // The shut-off stays black until the player is gone.
                    if (newMode != Mode.SHUTOFF) hide()
                    done()
                }
            })
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        full.set(0, 0, width, height)
        when (mode) {
            Mode.STATIC -> drawStatic(canvas)
            Mode.SHUTOFF -> drawShutOff(canvas)
            Mode.PATTERN -> drawPattern(canvas)
            Mode.OFF -> {}
        }
    }

    private fun drawStatic(canvas: Canvas) {
        for (y in 0 until NOISE_H) {
            val band = if (Random.nextInt(9) == 0) 70 else 0
            for (x in 0 until NOISE_W) {
                val v = (Random.nextInt(256) - band).coerceIn(0, 255)
                pixels[y * NOISE_W + x] = Color.rgb(v, v, v)
            }
        }
        noise.setPixels(pixels, 0, NOISE_W, 0, 0, NOISE_W, NOISE_H)
        canvas.drawBitmap(noise, null, full, noisePaint)
        paint.typeface = Typeface.MONOSPACE
        paint.textAlign = Paint.Align.RIGHT
        paint.textSize = height / 12f
        paint.color = Color.parseColor("#B0F800")
        canvas.drawText("CH 03", width - paint.textSize, paint.textSize * 1.5f, paint)
    }

    private fun drawShutOff(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val cy = h / 2f
        val cx = w / 2f
        paint.style = Paint.Style.FILL
        if (progress < .45f) {
            // black closes in from top and bottom
            val half = cy * (1f - progress / .45f) + 2f
            paint.color = Color.BLACK
            canvas.drawRect(0f, 0f, w, cy - half, paint)
            canvas.drawRect(0f, cy + half, w, h, paint)
            paint.color = Color.argb((progress / .45f * 230).toInt(), 255, 255, 255)
            canvas.drawRect(0f, cy - half, w, cy + half, paint)
        } else {
            canvas.drawColor(Color.BLACK)
            val p = (progress - .45f) / .55f
            paint.color = Color.WHITE
            if (p < .6f) {
                val half = cx * (1f - p / .6f) + 6f
                canvas.drawRoundRect(RectF(cx - half, cy - 3f, cx + half, cy + 3f), 3f, 3f, paint)
            } else {
                paint.alpha = (255 * (1f - (p - .6f) / .4f)).toInt()
                canvas.drawCircle(cx, cy, 9f * (1f - (p - .6f) / .4f) + 1f, paint)
                paint.alpha = 255
            }
        }
    }

    private fun drawPattern(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        paint.style = Paint.Style.FILL
        canvas.drawColor(Color.BLACK)
        val bars = intArrayOf(Color.LTGRAY, Color.YELLOW, Color.CYAN, Color.parseColor("#B0F800"),
                Color.MAGENTA, Color.RED, Color.BLUE, Color.parseColor("#6A1B9A"))
        val barW = w / bars.size
        bars.forEachIndexed { i, c ->
            paint.color = c
            canvas.drawRect(i * barW, 0f, (i + 1) * barW + 1f, h * .68f, paint)
        }
        for (i in 0 until 12) {
            val v = i * 255 / 11
            paint.color = Color.rgb(v, v, v)
            canvas.drawRect(i * w / 12f, h * .68f, (i + 1) * w / 12f + 1f, h * .76f, paint)
        }
        val size = minOf(w, h) * .42f
        val cx = w / 2f
        val cy = h * .36f
        paint.color = Color.BLACK
        canvas.drawCircle(cx, cy, size * .66f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = size * .03f
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, size * .66f, paint)
        paint.style = Paint.Style.FILL
        ContextCompat.getDrawable(context, R.drawable.icon)?.apply {
            setBounds((cx - size / 2).toInt(), (cy - size / 2).toInt(), (cx + size / 2).toInt(), (cy + size / 2).toInt())
            draw(canvas)
        }
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.color = Color.WHITE
        fit(context.getString(R.string.vt_please_stand_by), minOf(w, h) * .085f, w * .9f)
        canvas.drawText(context.getString(R.string.vt_please_stand_by), cx, h * .85f, paint)
        if (captions.isNotEmpty()) {
            val line = captions[(progress * captions.size).toInt().coerceAtMost(captions.size - 1)]
            paint.typeface = Typeface.DEFAULT
            paint.color = Color.parseColor("#B0F800")
            fit(line, minOf(w, h) * .05f, w * .94f)
            canvas.drawText(line, cx, h * .93f, paint)
        }
    }

    private fun fit(text: String, size: Float, maxWidth: Float) {
        paint.textSize = size
        val measured = paint.measureText(text)
        if (measured > maxWidth) paint.textSize = size * maxWidth / measured
    }

    private fun playHiss() {
        try {
            val rate = 22050
            val count = (rate * STATIC_MS / 1000).toInt()
            val samples = ShortArray(count) { i ->
                val fade = minOf(1f, i / 400f, (count - i) / 1200f)
                (Random.nextInt(-2600, 2600) * fade).toInt().toShort()
            }
            val track = AudioTrack.Builder()
                    .setAudioAttributes(AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(rate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(count * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            track.write(samples, 0, count)
            track.play()
            postDelayed({ track.release() }, STATIC_MS + 200)
        } catch (e: Exception) {
            android.util.Log.w("VideoThing", "static sound failed", e)
        }
    }

    companion object {
        private const val NOISE_W = 192
        private const val NOISE_H = 108
        private const val STATIC_MS = 420L
        private const val SHUTOFF_MS = 480L
    }
}
