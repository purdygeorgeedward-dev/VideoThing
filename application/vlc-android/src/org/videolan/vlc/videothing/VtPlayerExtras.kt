/*
 * VideoThing additions (Dec 31, 2026): everything the player gained.
 * Two-finger move and zoom, screen setups, color correction, sound sync, and the TV effects.
 */
package org.videolan.vlc.videothing

import android.graphics.Bitmap
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.SystemClock
import android.view.MotionEvent
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import androidx.core.content.edit
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout
import org.videolan.tools.AUDIO_DELAY_GLOBAL
import org.videolan.tools.ENABLE_SCALE_GESTURE
import org.videolan.tools.Settings
import org.videolan.vlc.R
import org.videolan.vlc.gui.video.VideoPlayerActivity
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

class VtPlayerExtras(private val player: VideoPlayerActivity) {

    private val settings by lazy { Settings.getInstance(player) }

    var picture = VtPicture()
        private set
    var color = VtColor()
        private set

    /** True once the current video layout was attached with a TextureView. */
    var textureInUse = false
        private set

    private var defaultScale: Int? = null
    private var staticView: VtTvView? = null
    private var topView: VtTvView? = null
    private var panel: VtPanel? = null
    private var lastUri: Uri? = null
    private var shutOffStarted = false
    private var resetChip: View? = null
    private val hideChip = Runnable { resetChip?.visibility = View.GONE }

    private val layoutListener = View.OnLayoutChangeListener { _, l, t, r, b, ol, ot, orr, ob ->
        if (r - l != orr - ol || b - t != ob - ot) player.videoLayout?.post { apply() }
    }

    /** Call once the player layout exists. */
    fun setup() {
        VtSetups.default(settings)?.let {
            picture = it.picture
            defaultScale = it.scale
        }
        settings.getString(VtPrefs.DEFAULT_COLOR, null)?.let {
            try {
                color = VtColor.fromJson(JSONObject(it))
            } catch (ignored: Exception) {
            }
        }
        val root = player.findViewById<ViewGroup>(R.id.player_root) ?: return
        val videoIndex = root.indexOfChild(player.videoLayout)
        staticView = VtTvView(player).also { root.addView(it, videoIndex + 1, matchParent()) }
        topView = VtTvView(player).also {
            it.elevation = 64f * player.resources.displayMetrics.density
            root.addView(it, matchParent())
        }
        player.videoLayout?.addOnLayoutChangeListener(layoutListener)
    }

    private fun matchParent() = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

    //region video surface

    /** Whether to ask libVLC for a TextureView: colors and quarter turns need one. */
    fun useTextureForAttach(): Boolean {
        if (!color.isPlain || picture.rotation != 0) textureInUse = true
        return textureInUse
    }

    /** Swap the running video over to a TextureView. */
    private fun ensureTexture() {
        if (textureInUse) return
        val service = player.service ?: return
        if (!player.displayManager.isPrimary || player.displayManager.isOnRenderer) return
        val old = player.videoLayout ?: return
        val parent = old.parent as? ViewGroup ?: return
        val index = parent.indexOfChild(old)
        val fresh = VLCVideoLayout(player)
        fresh.id = old.id
        val mediaPlayer = service.mediaplayer
        val scale = mediaPlayer.videoScale
        val time = service.getTime()
        mediaPlayer.setVideoTrackEnabled(false)
        mediaPlayer.detachViews()
        old.removeOnLayoutChangeListener(layoutListener)
        parent.removeViewAt(index)
        parent.addView(fresh, index, old.layoutParams)
        fresh.addOnLayoutChangeListener(layoutListener)
        player.videoLayout = fresh
        textureInUse = true
        mediaPlayer.attachViews(fresh, player.displayManager, true, true)
        mediaPlayer.videoScale = scale
        // switch the picture back on once the new surface exists, and seek in place
        // so the decoder has a full frame to show right away
        fresh.postDelayed({
            if (player.videoLayout !== fresh || mediaPlayer.isReleased) return@postDelayed
            mediaPlayer.setVideoTrackEnabled(true)
            mediaPlayer.updateVideoSurfaces()
            if (service.isSeekable) player.seek(time)
            apply()
        }, 350)
    }

    /** The view libVLC draws the picture on (not the subtitle surface). */
    fun videoView(): View? {
        fun find(view: View): View? {
            if (view.id != View.NO_ID) {
                val name = try {
                    view.resources.getResourceEntryName(view.id)
                } catch (e: Exception) {
                    ""
                }
                if (name.endsWith("_video") && name != "video_layout" && (view is TextureView || view is android.view.SurfaceView)) return view
            }
            if (view is ViewGroup) for (i in 0 until view.childCount) find(view.getChildAt(i))?.let { return it }
            return null
        }
        return player.videoLayout?.let { find(it) }
    }

    /** Put position, size, turn and colors onto the video. */
    fun apply() {
        val layout = player.videoLayout ?: return
        val video = videoView() ?: return
        val p = picture
        val w = layout.width.toFloat()
        val h = layout.height.toFloat()
        val quarter = p.rotation % 180 != 0
        val fit = if (quarter && video.width > 0 && video.height > 0) min(w / video.height, h / video.width) else 1f
        val stretchX = if (quarter) p.stretchY else p.stretchX
        val stretchY = if (quarter) p.stretchX else p.stretchY
        val mirrorX = if (quarter) p.flip else p.mirror
        val mirrorY = if (quarter) p.mirror else p.flip
        video.scaleX = p.zoom * stretchX * fit * if (mirrorX) -1f else 1f
        video.scaleY = p.zoom * stretchY * fit * if (mirrorY) -1f else 1f
        video.translationX = p.panX * w
        video.translationY = p.panY * h
        video.rotation = p.rotation.toFloat()
        // worked out here: inside Paint().apply, "color" would mean the Paint's own color
        val filter = if (color.isPlain) null else ColorMatrixColorFilter(color.matrix())
        (video as? TextureView)?.setLayerPaint(filter?.let { Paint().apply { colorFilter = it } })
    }

    private fun update(newPicture: VtPicture) {
        picture = newPicture
        if (picture.rotation != 0) ensureTexture()
        apply()
    }

    private fun updateColor(newColor: VtColor) {
        color = newColor
        if (!color.isPlain) ensureTexture()
        apply()
    }

    fun textureBitmap(): Bitmap? = (videoView() as? TextureView)?.bitmap

    //endregion
    //region gestures

    private var twoFingers = false
    private var moreFingers = false
    private var moved = false
    private var paused = false
    private var startX = 0f
    private var startY = 0f
    private var startSpan = 1f
    private var startPicture = VtPicture()

    private val gesturesEnabled get() = settings.getBoolean(ENABLE_SCALE_GESTURE, true)

    /** Returns true when the touch belongs to a two-finger move or zoom. */
    fun onTouch(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                twoFingers = false
                moreFingers = false
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount == 2 && gesturesEnabled && !moreFingers && player.displayManager.isPrimary) {
                    twoFingers = true
                    moved = false
                    paused = false
                    startX = (event.getX(0) + event.getX(1)) / 2f
                    startY = (event.getY(0) + event.getY(1)) / 2f
                    startSpan = span(event)
                    startPicture = picture
                    return true
                }
                // three fingers is VLC's screenshot gesture
                if (event.pointerCount >= 3) moreFingers = true
            }
            MotionEvent.ACTION_MOVE -> if (twoFingers && !moreFingers) {
                if (!paused && event.pointerCount == 2) drag(event)
                return true
            }
            MotionEvent.ACTION_POINTER_UP -> if (twoFingers && !moreFingers) {
                paused = true
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (twoFingers && !moreFingers) {
                twoFingers = false
                if (moved) finishGesture()
                return true
            }
        }
        return false
    }

    private fun span(event: MotionEvent) = hypot(event.getX(0) - event.getX(1), event.getY(0) - event.getY(1)).coerceAtLeast(1f)

    private fun drag(event: MotionEvent) {
        val layout = player.videoLayout ?: return
        val w = layout.width.toFloat()
        val h = layout.height.toFloat()
        if (w == 0f || h == 0f) return
        val x = (event.getX(0) + event.getX(1)) / 2f
        val y = (event.getY(0) + event.getY(1)) / 2f
        val distance = span(event)
        val slop = 12f * player.resources.displayMetrics.density
        if (!moved && abs(distance - startSpan) < slop && hypot(x - startX, y - startY) < slop) return
        moved = true
        val zoom = (startPicture.zoom * distance / startSpan).coerceIn(VtPicture.MIN_ZOOM, VtPicture.MAX_ZOOM)
        val ratio = zoom / startPicture.zoom
        // keep the spot that was between the fingers between the fingers
        val tx = x - w / 2f - ratio * (startX - w / 2f - startPicture.panX * w)
        val ty = y - h / 2f - ratio * (startY - h / 2f - startPicture.panY * h)
        val limit = maxOf(1f, zoom)
        update(picture.copy(zoom = zoom, panX = (tx / w).coerceIn(-limit, limit), panY = (ty / h).coerceIn(-limit, limit)))
        player.overlayDelegate.showInfo(player.getString(R.string.vt_zoom_info, (zoom * 100).roundToInt()), 800)
    }

    private fun finishGesture() {
        var p = picture
        if (p.zoom in .94f..1.06f) p = p.copy(zoom = 1f)
        if (p.zoom == 1f && abs(p.panX) < .04f && abs(p.panY) < .04f) p = p.copy(panX = 0f, panY = 0f)
        update(p)
        showResetChip()
    }

    private fun showResetChip() {
        val root = player.findViewById<ViewGroup>(R.id.player_root) ?: return
        val chip = resetChip ?: VtPanel.chip(player, player.getString(R.string.vt_reset_picture)) {
            update(VtPicture())
            resetChip?.visibility = View.GONE
        }.also {
            resetChip = it
            root.addView(it, VtPanel.chipParams(player))
        }
        chip.removeCallbacks(hideChip)
        chip.visibility = if (picture.isPlain) View.GONE else View.VISIBLE
        chip.postDelayed(hideChip, 4000)
    }

    //endregion
    //region player events

    fun onPlaying() {
        defaultScale?.let { ordinal ->
            MediaPlayer.ScaleType.entries.getOrNull(ordinal)?.let { player.service?.mediaplayer?.videoScale = it }
            defaultScale = null
        }
        player.videoLayout?.post { apply() }
    }

    /** A new video is opening: if it replaces another one, change the channel. */
    fun onMediaOpening(uri: Uri?) {
        if (uri == null) return
        val previous = lastUri
        lastUri = uri
        if (previous != null && previous != uri && settings.getBoolean(VtPrefs.TV_STATIC, true) && !player.isInPictureInPictureMode)
            staticView?.playStatic(settings.getBoolean(VtPrefs.TV_STATIC_SOUND, true))
    }

    /** Play the tube shut-off before leaving. Returns true if [leave] will be called later. */
    fun interceptExit(leave: () -> Unit): Boolean {
        val view = topView ?: return false
        if (shutOffStarted || !settings.getBoolean(VtPrefs.TV_SHUTOFF, true) || player.isInPictureInPictureMode
                || !player.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) return false
        shutOffStarted = true
        closePanel()
        view.playShutOff {
            leave()
            // if the player did not close after all, give the picture back
            view.postDelayed({
                if (!player.isFinishing) {
                    view.hide()
                    shutOffStarted = false
                }
            }, 400)
        }
        return true
    }

    fun onBack(): Boolean {
        if (topView?.isShowingPattern == true) {
            topView?.hide()
            return true
        }
        if (panel?.isShowing == true) {
            closePanel()
            return true
        }
        return false
    }

    fun closePanel() {
        panel?.close()
        panel = null
    }

    fun showTestPattern() {
        closePanel()
        topView?.showTestPattern()
    }

    private fun openPanel(title: Int): VtPanel? {
        closePanel()
        val root = player.findViewById<ViewGroup>(R.id.player_root) ?: return null
        player.overlayDelegate.hideOverlay(true)
        return VtPanel(player, root, player.getString(title)) { panel = null }.also { panel = it }
    }

    //endregion
    //region panels

    fun showScreenPanel() {
        val panel = openPanel(R.string.vt_screen_setup) ?: return
        buildScreenPanel(panel)
    }

    private fun buildScreenPanel(panel: VtPanel) {
        panel.clear()
        panel.text(player.getString(R.string.vt_screen_help))
        val rebuild = { buildScreenPanel(panel) }
        panel.slider(R.string.vt_zoom, (picture.zoom * 100).roundToInt(), 25, 600, "%d%%") { update(picture.copy(zoom = it / 100f)) }
        panel.slider(R.string.vt_width, (picture.stretchX * 100).roundToInt(), 50, 200, "%d%%") { update(picture.copy(stretchX = it / 100f)) }
        panel.slider(R.string.vt_height, (picture.stretchY * 100).roundToInt(), 50, 200, "%d%%") { update(picture.copy(stretchY = it / 100f)) }
        panel.slider(R.string.vt_left_right, (picture.panX * 100).roundToInt(), -100, 100, "%d") { update(picture.copy(panX = it / 100f)) }
        panel.slider(R.string.vt_up_down, (picture.panY * 100).roundToInt(), -100, 100, "%d") { update(picture.copy(panY = it / 100f)) }
        panel.row(
                player.getString(R.string.vt_mirror) to { update(picture.copy(mirror = !picture.mirror)) },
                player.getString(R.string.vt_upside_down) to { update(picture.copy(flip = !picture.flip)) },
                player.getString(R.string.vt_turn) to { update(picture.copy(rotation = (picture.rotation + 90) % 360)) })
        panel.row(
                player.getString(R.string.vt_aspect_ratio) to {
                    closePanel()
                    player.displayResize()
                    Unit
                },
                player.getString(R.string.vt_reset) to {
                    update(VtPicture())
                    rebuild()
                })
        panel.button(player.getString(R.string.vt_save_setup)) { askSetupName(rebuild) }
        val setups = VtSetups.load(settings)
        val defaultName = settings.getString(VtPrefs.DEFAULT_SETUP, null)
        if (setups.isNotEmpty()) panel.text(player.getString(R.string.vt_saved_setups))
        setups.forEach { setup ->
            val isDefault = setup.name == defaultName
            panel.text(if (isDefault) player.getString(R.string.vt_setup_default, setup.name) else setup.name)
            panel.row(
                    player.getString(R.string.vt_use) to {
                        update(setup.picture)
                        MediaPlayer.ScaleType.entries.getOrNull(setup.scale)?.let { player.service?.mediaplayer?.videoScale = it }
                        rebuild()
                    },
                    player.getString(if (isDefault) R.string.vt_stop_always else R.string.vt_always) to {
                        settings.edit { if (isDefault) remove(VtPrefs.DEFAULT_SETUP) else putString(VtPrefs.DEFAULT_SETUP, setup.name) }
                        rebuild()
                    },
                    player.getString(R.string.vt_delete) to {
                        VtSetups.save(settings, VtSetups.load(settings).filterNot { it.name == setup.name })
                        if (isDefault) settings.edit { remove(VtPrefs.DEFAULT_SETUP) }
                        rebuild()
                    })
        }
    }

    private fun askSetupName(done: () -> Unit) {
        var number = VtSetups.load(settings).size + 1
        val taken = VtSetups.load(settings).map { it.name }
        while (player.getString(R.string.vt_setup_number, number) in taken) number++
        VtPanel.askName(player, player.getString(R.string.vt_setup_number, number)) { name ->
            val scale = player.service?.mediaplayer?.videoScale?.ordinal ?: 0
            VtSetups.save(settings, VtSetups.load(settings).filterNot { it.name == name } + VtSetup(name, picture, scale))
            done()
        }
    }

    fun showColorPanel() {
        val panel = openPanel(R.string.vt_color) ?: return
        buildColorPanel(panel)
    }

    private fun buildColorPanel(panel: VtPanel) {
        panel.clear()
        panel.slider(R.string.vt_brightness, color.brightness, -100, 100, "%+d") { updateColor(color.copy(brightness = it)) }
        panel.slider(R.string.vt_contrast, color.contrast, -100, 100, "%+d") { updateColor(color.copy(contrast = it)) }
        panel.slider(R.string.vt_saturation, color.saturation, -100, 100, "%+d") { updateColor(color.copy(saturation = it)) }
        panel.slider(R.string.vt_hue, color.hue, -180, 180, "%+d") { updateColor(color.copy(hue = it)) }
        panel.slider(R.string.vt_warmth, color.warmth, -100, 100, "%+d") { updateColor(color.copy(warmth = it)) }
        val kept = settings.contains(VtPrefs.DEFAULT_COLOR)
        panel.button(player.getString(if (kept) R.string.vt_color_kept else R.string.vt_color_keep)) {
            settings.edit { if (kept) remove(VtPrefs.DEFAULT_COLOR) else putString(VtPrefs.DEFAULT_COLOR, color.toJson().toString()) }
            buildColorPanel(panel)
        }
        panel.button(player.getString(R.string.vt_reset)) {
            updateColor(VtColor())
            settings.edit { remove(VtPrefs.DEFAULT_COLOR) }
            buildColorPanel(panel)
        }
    }

    private var sawAt = 0L
    private var heardAt = 0L

    fun showSyncPanel() {
        val panel = openPanel(R.string.vt_sync) ?: return
        sawAt = 0L
        heardAt = 0L
        buildSyncPanel(panel, null)
    }

    private fun buildSyncPanel(panel: VtPanel, note: String?) {
        val service = player.service ?: return
        panel.clear()
        val ms = service.audioDelay / 1000L
        panel.title(when {
            ms > 0 -> player.getString(R.string.vt_sync_later, ms)
            ms < 0 -> player.getString(R.string.vt_sync_earlier, -ms)
            else -> player.getString(R.string.vt_sync_none)
        })
        fun nudge(amount: Long) {
            service.setAudioDelay(service.audioDelay + amount * 1000L)
            buildSyncPanel(panel, null)
        }
        panel.text(player.getString(R.string.vt_sync_sound_late))
        panel.row("-50 ms" to { nudge(-50) }, "-250 ms" to { nudge(-250) })
        panel.text(player.getString(R.string.vt_sync_sound_early))
        panel.row("+50 ms" to { nudge(50) }, "+250 ms" to { nudge(250) })
        panel.text(note ?: player.getString(R.string.vt_sync_tap_help))
        panel.row(
                player.getString(R.string.vt_sync_see) to {
                    sawAt = SystemClock.elapsedRealtime()
                    finishTapSync(panel)
                },
                player.getString(R.string.vt_sync_hear) to {
                    heardAt = SystemClock.elapsedRealtime()
                    finishTapSync(panel)
                })
        panel.row(
                player.getString(R.string.vt_reset) to {
                    service.setAudioDelay(0L)
                    buildSyncPanel(panel, null)
                })
        panel.button(player.getString(R.string.vt_sync_all)) {
            settings.edit { putLong(AUDIO_DELAY_GLOBAL, service.audioDelay) }
            buildSyncPanel(panel, player.getString(R.string.vt_saved))
        }
        panel.button(player.getString(R.string.vt_sync_bluetooth)) {
            settings.edit { putLong(VideoPlayerActivity.KEY_BLUETOOTH_DELAY, service.audioDelay) }
            buildSyncPanel(panel, player.getString(R.string.vt_saved))
        }
    }

    private fun finishTapSync(panel: VtPanel) {
        val service = player.service ?: return
        if (sawAt == 0L || heardAt == 0L) return
        val late = ((heardAt - sawAt) * service.rate).toLong()
        sawAt = 0L
        heardAt = 0L
        // taps far apart were about two different things
        if (abs(late) > 3000) return
        service.setAudioDelay(service.audioDelay - late * 1000L)
        buildSyncPanel(panel, player.getString(R.string.vt_sync_adjusted, -late))
    }

    //endregion
}
