/*
 * VideoThing additions (Dec 31, 2026): the first settings screen, with the everyday choices.
 */
package org.videolan.vlc.videothing

import android.app.Dialog
import android.content.SharedPreferences
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import androidx.preference.Preference
import org.videolan.libvlc.util.AndroidUtil
import org.videolan.tools.KEY_APP_THEME
import org.videolan.vlc.R
import org.videolan.vlc.gui.helpers.UiTools
import org.videolan.vlc.gui.preferences.BasePreferenceFragment
import org.videolan.vlc.gui.preferences.PreferencesFragment
import org.videolan.vlc.util.Permissions

class PreferencesEasy : BasePreferenceFragment(), SharedPreferences.OnSharedPreferenceChangeListener {

    override fun getXml() = R.xml.preferences_vt_easy

    override fun getTitleId() = R.string.vt_settings

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // accent swatches need Android 14 or later
        findPreference<Preference>(VtPrefs.ACCENT)?.isVisible = VtAccent.supported
    }

    override fun onStart() {
        super.onStart()
        preferenceScreen.sharedPreferences!!.registerOnSharedPreferenceChangeListener(this)
    }

    override fun onStop() {
        preferenceScreen.sharedPreferences!!.unregisterOnSharedPreferenceChangeListener(this)
        super.onStop()
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        when (preference.key) {
            "vt_all_settings" -> loadFragment(PreferencesFragment())
            "vt_test_pattern" -> showTestPattern()
            else -> return super.onPreferenceTreeClick(preference)
        }
        return true
    }

    private fun showTestPattern() {
        val dialog = Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val pattern = VtTvView(requireContext())
        dialog.setContentView(pattern, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        pattern.showTestPattern()
        pattern.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        val activity = activity ?: return
        when (key) {
            KEY_APP_THEME -> UiTools.restartDialog(activity)
            VtPrefs.ACCENT -> VtAccent.sync(activity.applicationContext) // screens redraw by themselves
            "video_action_switch" -> if (!AndroidUtil.isOOrLater && sharedPreferences?.getString(key, "0") == "2"
                    && !Permissions.canDrawOverlays(activity))
                Permissions.checkDrawOverlaysPermission(activity)
        }
    }
}
