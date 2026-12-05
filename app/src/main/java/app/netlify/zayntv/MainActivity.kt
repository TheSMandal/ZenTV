package app.netlify.zayntv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import app.netlify.zayntv.data.Channel
import app.netlify.zayntv.data.CrashLog
import app.netlify.zayntv.data.Prefs
import app.netlify.zayntv.data.Programme
import app.netlify.zayntv.data.SampleData
import app.netlify.zayntv.ui.ZaynTvRoot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

/**
 * ZaynTV v1.0.0 — single landscape Live TV experience.
 * Remote keys are handled here (Activity level) so behaviour is identical
 * on TV remotes, Fire TV remotes and keyboards. Full-screen panels
 * (Guide / EPG / Settings / Menu) use normal Compose focus navigation.
 */
class MainActivity : ComponentActivity() {

    lateinit var prefs: Prefs
    lateinit var player: ExoPlayer

    // ---- UI state ----
    var phase by mutableStateOf(0) // 0 splash, 1 loading, 2 live
    var channels by mutableStateOf(SampleData.channels)
    var channelIndex by mutableStateOf(0)
    // Empty-safe: an empty playlist must never crash the Live screen.
    val currentChannel: Channel get() = channels.getOrElse(channelIndex) {
        channels.firstOrNull() ?: SampleData.channels.first()
    }

    var showInfo by mutableStateOf(false)
    var showMiniGuide by mutableStateOf(false)
    var miniIndex by mutableStateOf(0)
    var showGuidePopup by mutableStateOf(false)
    var guideIndex by mutableStateOf(0)
    var showNumberPad by mutableStateOf(false)
    var typedNumber by mutableStateOf("")
    var showFullGuide by mutableStateOf(false)
    var guideCategory by mutableStateOf("All")
    var guideQuery by mutableStateOf("")
    var showEpg by mutableStateOf(false)
    var epgIndex by mutableStateOf(0)
    var epgSlot by mutableStateOf(0)
    var epgDayOffset by mutableStateOf(0)
    var showEpgDetails by mutableStateOf(false)
    var epgDetail by mutableStateOf<Programme?>(null)
    var showMenu by mutableStateOf(false)
    var showSettings by mutableStateOf(false)
    var showOwnerSetup by mutableStateOf(false)
    var pinUnlocked by mutableStateOf(false)
    var pinTyped by mutableStateOf("")
    var playlistField by mutableStateOf("")
    var epgField by mutableStateOf("")
    var showError by mutableStateOf(false)
    var showCrashReport by mutableStateOf(false)
    var crashText by mutableStateOf("")
    var isBuffering by mutableStateOf(false)
    var isPlaying by mutableStateOf(true)
    var toast by mutableStateOf<String?>(null)
    var favourites by mutableStateOf<Set<Int>>(emptySet())

    val audioLangs = listOf("hin", "eng", "ben")
    val audioNames = listOf("Hindi", "English", "Bengali")
    val aspectNames = listOf("Fit", "Fill", "Zoom")
    val sleepNames = listOf("Off", "30 min", "60 min", "90 min")
    val langCodes = listOf("en", "bn", "hi")
    val langNames = listOf("English", "বাংলা", "हिन्दी")

    var audioIndex by mutableStateOf(0)
    var aspectIndex by mutableStateOf(0)
    var sleepIndex by mutableStateOf(0)
    var langIndex by mutableStateOf(0)
    fun lang(): String = langCodes[langIndex]

    private val handler = Handler(Looper.getMainLooper())
    private var backArmed = false
    private var lastKeyCode = -1
    private var lastKeyTime = 0L
    private val infoRunnable = Runnable { showInfo = false }
    private val numberRunnable = Runnable { confirmNumber() }
    private var sleepRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Crash catcher first, before anything else can fail.
        CrashLog.install(this)
        CrashLog.phase = 0
        prefs = Prefs(this)
        favourites = prefs.favourites()
        langIndex = langCodes.indexOf(prefs.language).coerceAtLeast(0)
        audioIndex = audioLangs.indexOf(prefs.audioLanguage).coerceAtLeast(0)
        aspectIndex = prefs.aspectRatio

        player = ExoPlayer.Builder(this).build().apply {
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    showError = true
                    isBuffering = false
                }

                override fun onPlaybackStateChanged(state: Int) {
                    isBuffering = state == Player.STATE_BUFFERING
                }

                override fun onIsPlayingChanged(playing: Boolean) {
                    // Qualified: inside ExoPlayer.apply{} the bare name
                    // resolves to Player.isPlaying (a val), not this field.
                    this@MainActivity.isPlaying = playing
                }
            })
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent { ZaynTvRoot(this) }

        // If the previous run died, show the exact crash on screen so the
        // owner can screenshot it instead of the app exiting silently.
        CrashLog.read(this)?.let {
            crashText = it
            showCrashReport = true
        }

        lifecycleScope.launch {
            try {
                delay(2200)
                phase = 1
                CrashLog.phase = 1
                delay(1400)
                val startIdx =
                    channels.indexOfFirst { it.number == prefs.lastChannel }.coerceAtLeast(0)
                tuneTo(startIdx)
                phase = 2
                CrashLog.phase = 2
                if (prefs.playlistUrl.isNotBlank()) loadRemotePlaylist(prefs.playlistUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // A startup failure must show the error card, never exit.
                showError = true
                showToast("Could not start playback")
            }
        }
    }

    fun clearCrashReport() {
        CrashLog.clear(this)
        crashText = ""
        showCrashReport = false
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        if (::player.isInitialized) player.release()
        super.onDestroy()
    }

    // ---- playback ----

    fun tuneTo(index: Int) {
        if (channels.isEmpty()) return
        val i = ((index % channels.size) + channels.size) % channels.size
        channelIndex = i
        val ch = channels[i]
        prefs.lastChannel = ch.number
        showError = false
        showGuidePopup = false
        showMiniGuide = false
        showNumberPad = false
        typedNumber = ""
        try {
            player.setMediaItem(MediaItem.fromUri(ch.streamUrl))
            player.prepare()
            player.play()
        } catch (e: Exception) {
            // Player setup must never kill the app: show the error card.
            showError = true
        }
        isPlaying = true
        showInfo = true
        handler.removeCallbacks(infoRunnable)
        handler.postDelayed(infoRunnable, 5000)
    }

    fun tuneToNumber(n: Int) {
        val idx = channels.indexOfFirst { it.number == n }
        if (idx >= 0) tuneTo(idx) else showToast("No channel $n")
    }

    fun nextChannel() = tuneTo(channelIndex + 1)
    fun prevChannel() = tuneTo(channelIndex - 1)

    fun togglePlay() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun showToast(msg: String) {
        toast = msg
    }

    fun toggleFavourite(number: Int) {
        val fav = !favourites.contains(number)
        prefs.setFavourite(number, fav)
        favourites = prefs.favourites()
        showToast(if (fav) "Added to favourites" else "Removed from favourites")
    }

    fun cycleAudio() {
        audioIndex = (audioIndex + 1) % audioLangs.size
        prefs.audioLanguage = audioLangs[audioIndex]
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setPreferredAudioLanguage(audioLangs[audioIndex])
            .build()
        showToast("Audio: ${audioNames[audioIndex]}")
    }

    fun cycleAspect() {
        aspectIndex = (aspectIndex + 1) % aspectNames.size
        prefs.aspectRatio = aspectIndex
    }

    fun cycleSleep() {
        sleepIndex = (sleepIndex + 1) % sleepNames.size
        sleepRunnable?.let { handler.removeCallbacks(it) }
        sleepRunnable = null
        if (sleepIndex > 0) {
            val mins = listOf(0, 30, 60, 90)[sleepIndex]
            val r = Runnable {
                player.pause()
                isPlaying = false
                showToast("Sleep timer — playback paused")
            }
            sleepRunnable = r
            handler.postDelayed(r, mins * 60L * 1000L)
        }
    }

    fun cycleLang() {
        langIndex = (langIndex + 1) % langCodes.size
        prefs.language = langCodes[langIndex]
    }

    fun openOwnerSetup() {
        playlistField = prefs.playlistUrl
        epgField = prefs.epgUrl
        pinUnlocked = false
        pinTyped = ""
        showOwnerSetup = true
    }

    fun saveOwnerSetup() {
        prefs.playlistUrl = playlistField.trim()
        prefs.epgUrl = epgField.trim()
        showToast("Saved")
        if (playlistField.isNotBlank()) loadRemotePlaylist(playlistField.trim())
    }

    // ---- remote playlist (owner supplied M3U) ----

    fun loadRemotePlaylist(url: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val text = URL(url).readText()
                val parsed = parseM3u(text)
                withContext(Dispatchers.Main) {
                    if (parsed.isNotEmpty()) {
                        channels = parsed
                        tuneTo(0)
                        showToast("Playlist loaded: ${parsed.size} channels")
                    } else {
                        showToast("Playlist could not be loaded")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { showToast("Playlist could not be loaded") }
            }
        }
    }

    private fun parseM3u(text: String): List<Channel> {
        val out = mutableListOf<Channel>()
        var name = ""
        var group = "All"
        var num = 0
        for (raw in text.lines()) {
            val line = raw.trim()
            if (line.startsWith("#EXTINF")) {
                name = Regex("tvg-name=\"([^\"]*)\"").find(line)?.groupValues?.getOrNull(1)
                    ?.takeIf { it.isNotBlank() }
                    ?: Regex(",\\s*(.*)$").find(line)?.groupValues?.getOrNull(1)
                    ?: "Channel"
                group = Regex("group-title=\"([^\"]*)\"").find(line)?.groupValues?.getOrNull(1)
                    ?: "All"
            } else if (line.startsWith("http")) {
                num++
                val n = if (name.isBlank()) "Channel $num" else name
                out.add(
                    Channel(
                        num, n, group, line,
                        listOf(Programme("$n — Live", 0, 1439, "Playlist programme."))
                    )
                )
                name = ""
                group = "All"
            }
        }
        return out
    }

    // ---- overlays ----

    fun closeAllOverlays() {
        showInfo = false
        showMiniGuide = false
        showGuidePopup = false
        showNumberPad = false
        typedNumber = ""
        showFullGuide = false
        showEpg = false
        showEpgDetails = false
        showMenu = false
        showSettings = false
        showOwnerSetup = false
    }

    private fun closeTopOverlayOrArm() {
        when {
            showOwnerSetup -> {
                showOwnerSetup = false
                pinUnlocked = false
                pinTyped = ""
            }
            showSettings -> showSettings = false
            showEpgDetails -> showEpgDetails = false
            showEpg -> showEpg = false
            showFullGuide -> showFullGuide = false
            showMenu -> showMenu = false
            showNumberPad -> {
                showNumberPad = false
                typedNumber = ""
            }
            showGuidePopup -> showGuidePopup = false
            showMiniGuide -> showMiniGuide = false
            showInfo -> showInfo = false
            else -> {
                if (!backArmed) {
                    backArmed = true
                    showToast("Press back again to open TV Guide")
                    handler.postDelayed({ backArmed = false }, 2000)
                } else {
                    backArmed = false
                    guideCategory = "All"
                    guideQuery = ""
                    showFullGuide = true
                }
            }
        }
    }

    private fun onDigit(d: String) {
        if (!showNumberPad) {
            closeAllOverlays()
            showNumberPad = true
            typedNumber = ""
        }
        typedNumber = (typedNumber + d).take(3)
        handler.removeCallbacks(numberRunnable)
        handler.postDelayed(numberRunnable, 1500)
    }

    private fun confirmNumber() {
        val n = typedNumber.toIntOrNull()
        showNumberPad = false
        typedNumber = ""
        if (n != null) tuneToNumber(n)
    }

    // ---- remote / keyboard input ----

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (phase != 2) return super.onKeyDown(keyCode, event)
        if ((event?.repeatCount ?: 0) > 0) return true
        val now = System.currentTimeMillis()
        val isDouble = keyCode == lastKeyCode && now - lastKeyTime < 450
        lastKeyCode = keyCode
        lastKeyTime = now

        when (keyCode) {
            KeyEvent.KEYCODE_BACK -> {
                closeTopOverlayOrArm()
                return true
            }
            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_M -> {
                if (showMenu) showMenu = false
                else {
                    closeAllOverlays()
                    showMenu = true
                }
                return true
            }
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_VOLUME_MUTE -> return super.onKeyDown(keyCode, event)
        }

        // Inside full-screen panels, Compose focus navigation owns the keys.
        val formOpen = showFullGuide || showEpg || showSettings ||
            showOwnerSetup || showMenu
        if (formOpen) return super.onKeyDown(keyCode, event)

        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP -> {
                when {
                    showGuidePopup -> guideIndex =
                        (guideIndex - 1 + channels.size) % channels.size
                    showMiniGuide -> miniIndex =
                        (miniIndex - 1 + channels.size) % channels.size
                    else -> nextChannel()
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                when {
                    showGuidePopup -> guideIndex = (guideIndex + 1) % channels.size
                    showMiniGuide -> miniIndex = (miniIndex + 1) % channels.size
                    else -> prevChannel()
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                if (isDouble) {
                    closeAllOverlays()
                    guideIndex = channelIndex
                    showGuidePopup = true
                } else if (showMiniGuide) {
                    miniIndex = (miniIndex - 1 + channels.size) % channels.size
                } else {
                    showInfo = !showInfo
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (isDouble) {
                    closeAllOverlays()
                    typedNumber = ""
                    showNumberPad = true
                } else if (showMiniGuide) {
                    miniIndex = (miniIndex + 1) % channels.size
                } else {
                    showInfo = !showInfo
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                when {
                    showNumberPad -> confirmNumber()
                    showGuidePopup -> tuneTo(guideIndex)
                    showMiniGuide -> tuneTo(miniIndex)
                    else -> {
                        miniIndex = channelIndex
                        showMiniGuide = true
                    }
                }
                return true
            }
            KeyEvent.KEYCODE_G, KeyEvent.KEYCODE_GUIDE -> {
                closeAllOverlays()
                guideIndex = channelIndex
                showGuidePopup = true
                return true
            }
            KeyEvent.KEYCODE_E -> {
                closeAllOverlays()
                epgIndex = channelIndex
                epgSlot = 0
                showEpg = true
                return true
            }
            KeyEvent.KEYCODE_I, KeyEvent.KEYCODE_INFO -> {
                showInfo = !showInfo
                return true
            }
            KeyEvent.KEYCODE_F -> {
                toggleFavourite(currentChannel.number)
                return true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                togglePlay()
                return true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY -> {
                player.play()
                return true
            }
            KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                player.pause()
                return true
            }
            in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> {
                onDigit((keyCode - KeyEvent.KEYCODE_0).toString())
                return true
            }
            in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9 -> {
                onDigit((keyCode - KeyEvent.KEYCODE_NUMPAD_0).toString())
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
