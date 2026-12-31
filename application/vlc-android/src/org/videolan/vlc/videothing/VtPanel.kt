/*
 * VideoThing additions (Dec 31, 2026): a plain, large-print control panel over the video.
 */
package org.videolan.vlc.videothing

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import org.videolan.vlc.R

class VtPanel(private val activity: Activity, private val root: ViewGroup, title: String, private val onClosed: () -> Unit) {

    private val scroll = ScrollView(activity)
    private val content = LinearLayout(activity)
    private val body = LinearLayout(activity)

    val isShowing get() = scroll.parent != null

    init {
        content.orientation = LinearLayout.VERTICAL
        content.setPadding(dp(16), dp(12), dp(16), dp(24))
        val header = LinearLayout(activity)
        header.gravity = Gravity.CENTER_VERTICAL
        header.addView(label(title, 22f, true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(pill(activity, activity.getString(R.string.vt_close)) { close() })
        content.addView(header)
        body.orientation = LinearLayout.VERTICAL
        content.addView(body)
        scroll.addView(content)
        scroll.background = GradientDrawable().apply {
            setColor(Color.parseColor("#F0101014"))
            cornerRadius = dp(18).toFloat()
            setStroke(dp(2), accent(activity))
        }
        scroll.isClickable = true
        scroll.elevation = dp(32).toFloat()
        val metrics = activity.resources.displayMetrics
        val landscape = metrics.widthPixels > metrics.heightPixels
        val params = FrameLayout.LayoutParams(
                if (landscape) min(dp(380), metrics.widthPixels / 2) else ViewGroup.LayoutParams.MATCH_PARENT,
                if (landscape) ViewGroup.LayoutParams.MATCH_PARENT else (metrics.heightPixels * .45f).toInt(),
                if (landscape) Gravity.END else Gravity.BOTTOM)
        params.setMargins(dp(6), dp(6), dp(6), dp(6))
        root.addView(scroll, params)
    }

    private fun min(a: Int, b: Int) = if (a < b) a else b

    fun close() {
        root.removeView(scroll)
        onClosed()
    }

    fun clear() = body.removeAllViews()

    fun title(text: String) {
        body.addView(label(text, 22f, true).apply { setTextColor(accent(activity)) })
    }

    fun text(text: String) {
        body.addView(label(text, 17f, false))
    }

    fun button(text: String, action: () -> Unit) {
        body.addView(pill(activity, text, action), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
    }

    fun row(vararg buttons: Pair<String, () -> Unit>) {
        val row = LinearLayout(activity)
        buttons.forEachIndexed { i, (text, action) ->
            row.addView(pill(activity, text, action), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply { if (i > 0) marginStart = dp(8) })
        }
        body.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
    }

    fun slider(name: Int, value: Int, low: Int, high: Int, format: String, changed: (Int) -> Unit) {
        val caption = label("", 17f, true)
        fun show(v: Int) {
            caption.text = activity.getString(R.string.vt_slider_value, activity.getString(name), String.format(format, v))
        }
        show(value)
        val bar = SeekBar(activity)
        bar.max = high - low
        bar.progress = value.coerceIn(low, high) - low
        bar.progressTintList = ColorStateList.valueOf(accent(activity))
        bar.thumbTintList = ColorStateList.valueOf(accent(activity))
        bar.contentDescription = activity.getString(name)
        bar.setPadding(dp(16), dp(10), dp(16), dp(10))
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                show(progress + low)
                changed(progress + low)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
        body.addView(caption)
        body.addView(bar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun label(text: String, size: Float, bold: Boolean) = TextView(activity).apply {
        this.text = text
        textSize = size
        setTextColor(Color.WHITE)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, dp(8), 0, 0)
    }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()

    companion object {
        fun accent(activity: Activity) = ContextCompat.getColor(activity, R.color.orange500)

        private fun pill(activity: Activity, text: String, action: () -> Unit) = TextView(activity).apply {
            val density = activity.resources.displayMetrics.density
            this.text = text
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            minHeight = (48 * density).toInt()
            setPadding((14 * density).toInt(), (8 * density).toInt(), (14 * density).toInt(), (8 * density).toInt())
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2A2A32"))
                cornerRadius = 24 * density
                setStroke((1.5f * density).toInt(), accent(activity))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        fun chip(activity: Activity, text: String, action: () -> Unit): View = pill(activity, text, action).apply { elevation = 24 * activity.resources.displayMetrics.density }

        fun chipParams(activity: Activity) = FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
            topMargin = (72 * activity.resources.displayMetrics.density).toInt()
        }

        fun askName(activity: Activity, suggestion: String, done: (String) -> Unit) {
            val input = EditText(activity).apply {
                setText(suggestion)
                selectAll()
                setSingleLine()
            }
            AlertDialog.Builder(activity)
                    .setTitle(R.string.vt_name_setup)
                    .setView(input)
                    .setPositiveButton(R.string.vt_save) { _, _ -> done(input.text.toString().trim().ifEmpty { suggestion }) }
                    .setNegativeButton(R.string.vt_cancel, null)
                    .show()
        }
    }
}
