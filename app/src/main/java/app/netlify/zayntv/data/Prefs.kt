package app.netlify.zayntv.data

import android.content.Context
import android.content.SharedPreferences

/** Small local settings store. No account, no cloud, everything on-device. */
class Prefs(context: Context) {

    private val sp: SharedPreferences =
        context.getSharedPreferences("zayntv", Context.MODE_PRIVATE)

    var autoStart: Boolean
        get() = sp.getBoolean("auto_start", false)
        set(v) = sp.edit().putBoolean("auto_start", v).apply()

    var lastChannel: Int
        get() = sp.getInt("last_channel", 1)
        set(v) = sp.edit().putInt("last_channel", v).apply()

    var playlistUrl: String
        get() = sp.getString("playlist_url", "") ?: ""
        set(v) = sp.edit().putString("playlist_url", v).apply()

    var epgUrl: String
        get() = sp.getString("epg_url", "") ?: ""
        set(v) = sp.edit().putString("epg_url", v).apply()

    var language: String
        get() = sp.getString("language", "en") ?: "en"
        set(v) = sp.edit().putString("language", v).apply()

    var audioLanguage: String
        get() = sp.getString("audio_language", "hin") ?: "hin"
        set(v) = sp.edit().putString("audio_language", v).apply()

    /** 0 = Fit, 1 = Fill, 2 = Zoom */
    var aspectRatio: Int
        get() = sp.getInt("aspect_ratio", 0)
        set(v) = sp.edit().putInt("aspect_ratio", v).apply()

    fun favourites(): Set<Int> =
        sp.getStringSet("favourites", emptySet())
            ?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()

    fun setFavourite(number: Int, fav: Boolean) {
        val s = favourites().toMutableSet()
        if (fav) s.add(number) else s.remove(number)
        sp.edit().putStringSet("favourites", s.map { it.toString() }.toSet()).apply()
    }

    fun reminders(): Set<String> =
        sp.getStringSet("reminders", emptySet()) ?: emptySet()

    /** Returns true when the reminder was added, false when removed. */
    fun toggleReminder(key: String): Boolean {
        val s = reminders().toMutableSet()
        val added = s.add(key)
        if (!added) s.remove(key)
        sp.edit().putStringSet("reminders", s).apply()
        return added
    }
}
