package app.netlify.zayntv.data

/**
 * Real UI strings in the three languages the preview offered.
 * "en" = English, "bn" = Bengali, "hi" = Hindi.
 */
object Strings {

    private val table: Map<String, Map<String, String>> = mapOf(
        "live_tv" to mapOf(
            "en" to "Live TV", "bn" to "লাইভ টিভি", "hi" to "लाइव टीवी"
        ),
        "tv_guide" to mapOf(
            "en" to "TV Guide", "bn" to "টিভি গাইড", "hi" to "टीवी गाइड"
        ),
        "channel_list" to mapOf(
            "en" to "Channel List", "bn" to "চ্যানেলের তালিকা", "hi" to "चैनल सूची"
        ),
        "favourites" to mapOf(
            "en" to "Favourites", "bn" to "পছন্দের", "hi" to "पसंदीदा"
        ),
        "settings" to mapOf(
            "en" to "Settings", "bn" to "সেটিংস", "hi" to "सेटिंग्स"
        ),
        "search" to mapOf(
            "en" to "Search", "bn" to "খুঁজুন", "hi" to "खोजें"
        ),
        "search_channels" to mapOf(
            "en" to "Search channels", "bn" to "চ্যানেল খুঁজুন", "hi" to "चैनल खोजें"
        ),
        "number_pad" to mapOf(
            "en" to "Number Pad", "bn" to "নাম্বার প্যাড", "hi" to "नंबर पैड"
        ),
        "now" to mapOf("en" to "NOW", "bn" to "এখন", "hi" to "अभी"),
        "next" to mapOf("en" to "NEXT", "bn" to "পরের", "hi" to "अगला"),
        "up_next" to mapOf(
            "en" to "Up Next", "bn" to "এরপর", "hi" to "आगे"
        ),
        "exit" to mapOf("en" to "Exit", "bn" to "বের হোন", "hi" to "बाहर निकलें"),
        "auto_start_tv" to mapOf(
            "en" to "Auto Start TV",
            "bn" to "টিভি চালু হলে অটো খুলবে",
            "hi" to "टीवी चालू होते ही खुलेगा"
        ),
        "audio" to mapOf("en" to "Audio", "bn" to "অডিও", "hi" to "ऑडियो"),
        "aspect_ratio" to mapOf(
            "en" to "Aspect Ratio", "bn" to "আসপেক্ট রেশিও", "hi" to "आस्पेक्ट रेशियो"
        ),
        "sleep_timer" to mapOf(
            "en" to "Sleep Timer", "bn" to "স্লিপ টাইমার", "hi" to "स्लीप टाइमर"
        ),
        "owner_setup" to mapOf(
            "en" to "Owner Setup", "bn" to "মালিকের সেটআপ", "hi" to "मालिक सेटअप"
        ),
        "loading_channels" to mapOf(
            "en" to "Loading Channels...",
            "bn" to "চ্যানেল লোড হচ্ছে...",
            "hi" to "चैनल लोड हो रहे हैं..."
        ),
        "channel_unavailable" to mapOf(
            "en" to "Channel unavailable – try another channel",
            "bn" to "চ্যানেলটি চলছে না – অন্য চ্যানেল চেষ্টা করুন",
            "hi" to "चैनल उपलब्ध नहीं है – दूसरा चैनल आज़माएँ"
        ),
        "menu" to mapOf("en" to "Menu", "bn" to "মেনু", "hi" to "मेनू"),
        "programme_guide" to mapOf(
            "en" to "Programme Guide",
            "bn" to "অনুষ্ঠানের গাইড",
            "hi" to "कार्यक्रम गाइड"
        ),
        "reminder_set" to mapOf(
            "en" to "Reminder set", "bn" to "রিমাইন্ডার দেওয়া হয়েছে", "hi" to "रिमाइंडर सेट है"
        ),
        "saved" to mapOf(
            "en" to "Saved", "bn" to "সেভ হয়েছে", "hi" to "सहेजा गया"
        )
    )

    fun get(lang: String, key: String): String =
        table[key]?.get(lang) ?: table[key]?.get("en") ?: key
}
