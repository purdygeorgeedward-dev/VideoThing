/*
 * VideoThing additions (Dec 31, 2026): where the picture sits, how big it is, and its colors.
 */
package org.videolan.vlc.videothing

import android.content.SharedPreferences
import android.graphics.ColorMatrix
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.sin

/** Position, size and orientation of the video. panX/panY are fractions of the player size. */
data class VtPicture(
    val zoom: Float = 1f,
    val stretchX: Float = 1f,
    val stretchY: Float = 1f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val mirror: Boolean = false,
    val flip: Boolean = false,
    val rotation: Int = 0
) {
    val isPlain get() = this == VtPicture()

    fun toJson() = JSONObject().apply {
        put("zoom", zoom.toDouble()); put("sx", stretchX.toDouble()); put("sy", stretchY.toDouble())
        put("px", panX.toDouble()); put("py", panY.toDouble())
        put("mirror", mirror); put("flip", flip); put("rotation", rotation)
    }

    companion object {
        const val MIN_ZOOM = 0.25f
        const val MAX_ZOOM = 6f

        fun fromJson(o: JSONObject) = VtPicture(
            o.optDouble("zoom", 1.0).toFloat(), o.optDouble("sx", 1.0).toFloat(), o.optDouble("sy", 1.0).toFloat(),
            o.optDouble("px", 0.0).toFloat(), o.optDouble("py", 0.0).toFloat(),
            o.optBoolean("mirror"), o.optBoolean("flip"), o.optInt("rotation")
        )
    }
}

/** Color correction, each value -100..100 except hue, -180..180. */
data class VtColor(
    val brightness: Int = 0,
    val contrast: Int = 0,
    val saturation: Int = 0,
    val hue: Int = 0,
    val warmth: Int = 0
) {
    val isPlain get() = this == VtColor()

    fun matrix(): ColorMatrix {
        val result = ColorMatrix().apply { setSaturation(1f + saturation / 100f) }
        if (hue != 0) result.postConcat(hueMatrix(hue.toFloat()))
        val c = 1f + contrast / 125f
        val shift = 128f * (1f - c) + brightness * 1.1f
        val warm = warmth / 400f
        result.postConcat(ColorMatrix(floatArrayOf(
            c * (1f + warm), 0f, 0f, 0f, shift,
            0f, c, 0f, 0f, shift,
            0f, 0f, c * (1f - warm), 0f, shift,
            0f, 0f, 0f, 1f, 0f
        )))
        return result
    }

    /** Rotate the hue while keeping brightness (luminance weights .213/.715/.072). */
    private fun hueMatrix(degrees: Float): ColorMatrix {
        val a = Math.toRadians(degrees.toDouble())
        val c = cos(a).toFloat()
        val s = sin(a).toFloat()
        val r = .213f
        val g = .715f
        val b = .072f
        return ColorMatrix(floatArrayOf(
            r + c * (1 - r) - s * r, g - c * g - s * g, b - c * b + s * (1 - b), 0f, 0f,
            r - c * r + s * .143f, g + c * (1 - g) + s * .140f, b - c * b - s * .283f, 0f, 0f,
            r - c * r - s * (1 - r), g - c * g + s * g, b + c * (1 - b) + s * b, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ))
    }

    fun toJson() = JSONObject().apply {
        put("b", brightness); put("c", contrast); put("s", saturation); put("h", hue); put("w", warmth)
    }

    companion object {
        fun fromJson(o: JSONObject) = VtColor(o.optInt("b"), o.optInt("c"), o.optInt("s"), o.optInt("h"), o.optInt("w"))
    }
}

/** A saved screen setup: picture position/size plus the aspect ratio choice. */
data class VtSetup(val name: String, val picture: VtPicture, val scale: Int)

object VtSetups {
    fun load(settings: SharedPreferences): List<VtSetup> = try {
        val array = JSONArray(settings.getString(VtPrefs.SETUPS, "[]"))
        (0 until array.length()).map {
            val o = array.getJSONObject(it)
            VtSetup(o.getString("name"), VtPicture.fromJson(o.getJSONObject("picture")), o.optInt("scale"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun save(settings: SharedPreferences, setups: List<VtSetup>) {
        val array = JSONArray()
        setups.forEach { array.put(JSONObject().put("name", it.name).put("picture", it.picture.toJson()).put("scale", it.scale)) }
        settings.edit { putString(VtPrefs.SETUPS, array.toString()) }
    }

    fun default(settings: SharedPreferences): VtSetup? {
        val name = settings.getString(VtPrefs.DEFAULT_SETUP, null) ?: return null
        return load(settings).firstOrNull { it.name == name }
    }
}
