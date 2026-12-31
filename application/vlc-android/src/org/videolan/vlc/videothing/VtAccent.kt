/*
 * VideoThing additions (Dec 31, 2026): accent color with ready-made swatches.
 *
 * The app's accent lives in the orange50..orange900 color resources (now neon green). On
 * Android 14 and later an app may lay a runtime overlay over its own resources, so a swatch
 * simply replaces those values. The system keeps the overlay across restarts.
 */
package org.videolan.vlc.videothing

import android.content.Context
import android.content.om.FabricatedOverlay
import android.content.om.OverlayManager
import android.content.om.OverlayManagerTransaction
import android.graphics.Color
import android.os.Build
import android.util.Log
import android.util.TypedValue
import androidx.annotation.RequiresApi
import androidx.core.content.edit
import androidx.core.graphics.ColorUtils
import org.videolan.tools.Settings
import org.videolan.vlc.R

object VtAccent {

    private const val OVERLAY = "vt_accent"
    private const val APPLIED = "vt_accent_applied"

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

    val supported get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    fun current(key: String?) = Swatch.entries.firstOrNull { it.key == key } ?: Swatch.GREEN

    /** Make the app's colors match the chosen swatch. Does nothing if they already do. */
    fun sync(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
        val settings = Settings.getInstance(context)
        val swatch = current(settings.getString(VtPrefs.ACCENT, null))
        if (swatch == current(settings.getString(APPLIED, null))) return
        try {
            commit(context, swatch)
            settings.edit { putString(APPLIED, swatch.key) }
        } catch (e: Exception) {
            Log.w("VideoThing", "could not change the accent color", e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun commit(context: Context, swatch: Swatch) {
        val manager = context.getSystemService(OverlayManager::class.java) ?: return
        val overlay = FabricatedOverlay(OVERLAY, context.packageName)
        val transaction = OverlayManagerTransaction.newInstance()
        if (swatch == Swatch.GREEN) {
            transaction.unregisterFabricatedOverlay(overlay.identifier)
        } else {
            ramp(swatch.color).forEach { (id, color) ->
                overlay.setResourceValue(context.resources.getResourceName(id), TypedValue.TYPE_INT_COLOR_ARGB8, color, null)
            }
            // the set of colors declared in app/res/values/overlayable_videothing.xml
            overlay.setTargetOverlayable("VtAccent")
            transaction.registerFabricatedOverlay(overlay)
        }
        manager.commit(transaction)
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
