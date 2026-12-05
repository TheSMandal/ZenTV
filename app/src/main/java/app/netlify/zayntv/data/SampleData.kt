package app.netlify.zayntv.data

/**
 * Sample channels for the v1.0.0 test build. The owner will supply his real
 * M3U playlist later (Settings -> Owner Setup, PIN 1234). Until then these
 * openly playable public HLS test streams let him test playback, channel
 * switching, the guide and the number pad on a real device. Nothing here
 * pretends to be a real broadcast channel.
 */
data class Programme(
    val title: String,
    val startMin: Int,
    val endMin: Int,
    val description: String
)

data class Channel(
    val number: Int,
    val name: String,
    val category: String,
    val streamUrl: String,
    val programmes: List<Programme>
)

object SampleData {

    const val STREAM_MUX_BBB =
        "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    const val STREAM_TEARS_OF_STEEL =
        "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
    const val STREAM_BIPBOP =
        "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_hevc/master.m3u8"
    const val STREAM_APPLE_TEST =
        "https://cph-p2p-msl.akamaized.net/hls/live/2000341/test/master.m3u8"

    // Channel 009 is intentionally unreachable: it demonstrates the
    // "Channel unavailable – try another channel" error card.
    const val STREAM_DEAD_009 = "https://example.invalid/zayntv-009.m3u8"

    private fun dayProgrammes(base: String): List<Programme> = listOf(
        // Overnight first: previously nothing covered 00:00–06:00, so the
        // guide fell back to the morning programme all night.
        Programme("$base — Overnight", 0, 360, "Sample overnight programme."),
        Programme("$base — Morning Show", 360, 540, "Sample morning programme."),
        Programme("$base — Afternoon Live", 540, 900, "Sample afternoon programme."),
        Programme("$base — Prime Time", 900, 1140, "Sample prime-time programme."),
        Programme("$base — Late Night", 1140, 1439, "Sample late-night programme.")
    )

    val channels: List<Channel> = listOf(
        Channel(1, "Zayn Sports HD", "Sports", STREAM_MUX_BBB, dayProgrammes("Sports Centre")),
        Channel(2, "Zayn Movies HD", "Movies", STREAM_TEARS_OF_STEEL, dayProgrammes("Movie Time")),
        Channel(3, "Zayn News 24", "News", STREAM_BIPBOP, dayProgrammes("News Hour")),
        Channel(4, "Bangla TV", "BANGLA-TV", STREAM_APPLE_TEST, dayProgrammes("Bangla Live")),
        Channel(5, "Cricket Replays", "CRICKET-REPLAYS", STREAM_MUX_BBB, dayProgrammes("Cricket Classics")),
        Channel(6, "English 24x7", "ENGLISH-24/7", STREAM_TEARS_OF_STEEL, dayProgrammes("English Live")),
        Channel(7, "Animation World", "ANIMATION", STREAM_BIPBOP, dayProgrammes("Toon Time")),
        Channel(8, "Zayn Music HD", "Music", STREAM_APPLE_TEST, dayProgrammes("Music Live")),
        Channel(9, "Zayn Classic", "Movies", STREAM_DEAD_009, dayProgrammes("Classic Cinema")),
        Channel(10, "Zayn Kids", "Kids", STREAM_MUX_BBB, dayProgrammes("Kids Zone")),
        Channel(11, "Zayn Drama HD", "Drama", STREAM_TEARS_OF_STEEL, dayProgrammes("Drama Hour")),
        Channel(12, "Zayn Live HD", "News", STREAM_BIPBOP, dayProgrammes("Live Now"))
    )

    val categories: List<String> = listOf(
        "All", "Favourites", "BANGLA-TV", "CRICKET-REPLAYS", "ENGLISH-24/7",
        "ANIMATION", "Sports", "Movies", "News", "Music", "Kids", "Drama"
    )

    fun programmeAt(channel: Channel, nowMin: Int): Programme =
        channel.programmes.firstOrNull { nowMin in it.startMin until it.endMin }
            ?: channel.programmes.first()

    fun nextProgramme(channel: Channel, nowMin: Int): Programme =
        channel.programmes.firstOrNull { it.startMin > nowMin }
            ?: channel.programmes.first()

    fun channelByNumber(number: Int): Channel? =
        channels.firstOrNull { it.number == number }
}
