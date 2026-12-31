/*
 * VideoThing additions (Dec 31, 2026): accent color with ready-made swatches.
 *
 * The app's accent lives in the orange50..orange900 color resources (now neon green). On
 * Android 11 and later, Material's ColorResourcesOverride swaps those values per activity.
 */
package org.videolan.vlc.videothing

import android.app.Activity
import android.app.Application
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.core.graphics.ColorUtils
import com.google.android.material.color.ColorResourcesOverride
import org.videolan.tools.Settings
import org.videolan.vlc.R

object VtAccent {

    enum class Swatch(val key: String, val label: Int, val color: Int) {
        GREEN("green", R.string.vt_accent_green, Color.parseColor("#B0F800")),
        CYAN("cyan", R.string.vt_accent_cyan, Color.parseColor("#22E4FF")),
        BLUE("blue", R.string.vt_accent_blue, Color.parseColor("#6CB8FF")),
        PURPLE("purple", R.string.vt_accent_purple, Color.parseColor("#C29BFF")),
        PINK("pink", R.string.vt_accent_pink, Color.parseColor("#FF6BD6")),
        RED("red", R.string.vt_accent_red, Color.parseColor("#FF7070")),
        ORANGE("orange", R.string.vt_accent_orange, Color.parseColor("#FF9A1F")),
        YELLOW("yellow", R.string.vt_accent_yellow, Color.parseColor("#FFE234"))
    }

    val supported get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    fun current(key: String?) = Swatch.entries.firstOrNull { it.key == key } ?: Swatch.GREEN

    fun register(application: Application) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityPreCreated(activity: Activity, savedInstanceState: Bundle?) = applyTo(activity)
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun applyTo(activity: Activity) {
        val swatch = current(Settings.getInstance(activity).getString(VtPrefs.ACCENT, null))
        if (swatch == Swatch.GREEN) return
        ColorResourcesOverride.getInstance()?.applyIfPossible(activity, ramp(swatch.color))
    }

    private fun ramp(base: Int): Map<Int, Int> {
        fun light(amount: Float) = ColorUtils.blendARGB(base, Color.WHITE, amount)
        fun dark(amount: Float) = ColorUtils.blendARGB(base, Color.BLACK, amount)
        fun alpha(color: Int, a: Int) = ColorUtils.setAlphaComponent(color, a)
        return mapOf(
            R.color.orange50 to light(.87f),
            R.color.orange100 to light(.68f),
            R.color.orange200 to light(.50f),
            R.color.orange300 to light(.30f),
            R.color.orange400 to light(.10f),
            R.color.orange500 to base,
            R.color.orange600 to dark(.07f),
            R.color.orange700 to dark(.14f),
            R.color.orange800 to dark(.24f),
            R.color.orange900 to dark(.33f),
            R.color.orange500transparent to alpha(base, 0xB4),
            R.color.orange500focus to alpha(base, 0x86),
            R.color.orange200transparent to alpha(light(.50f), 0x64),
            R.color.orange_800_transparent_10 to alpha(dark(.24f), 0x1A),
            R.color.orange_800_transparent_20 to alpha(dark(.24f), 0x33),
            R.color.orange_500_transparent_20 to alpha(base, 0x33)
        )
    }
}
