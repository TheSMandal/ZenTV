package app.netlify.zayntv.ui

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import app.netlify.zayntv.MainActivity
import app.netlify.zayntv.data.SampleData
import app.netlify.zayntv.data.Strings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val BrandRed = Color(0xFFE53935)
private val AccentBlue = Color(0xFF1E88E5)

private fun nowMin(): Int {
    val c = Calendar.getInstance()
    return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
}

private fun fmtTime(min: Int): String {
    val h = min / 60
    val h12 = if (h % 12 == 0) 12 else h % 12
    val ampm = if (h < 12) "AM" else "PM"
    return "$h12:${(min % 60).toString().padStart(2, '0')} $ampm"
}

private fun dateStr(): String =
    SimpleDateFormat("EEE dd MMM, h:mm a", Locale.US).format(Calendar.getInstance().time)

@Composable
private fun GlassBox(modifier: Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
    ) { content() }
}

@Composable
fun ZaynTvRoot(act: MainActivity) {
    MaterialTheme(
        colorScheme = darkColorScheme(primary = BrandRed, secondary = AccentBlue)
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            when (act.phase) {
                0 -> SplashScreen()
                1 -> LoadingScreen(act)
                else -> LiveScreen(act)
            }
            if (act.showCrashReport) CrashReportDialog(act)
            act.toast?.let { msg ->
                LaunchedEffect(msg) {
                    delay(2000)
                    act.toast = null
                }
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 36.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(msg, color = Color.White, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun CrashReportDialog(act: MainActivity) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.94f))
            .padding(24.dp)
    ) {
        Column {
            Text(
                "Last crash report",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "The app closed by itself last time. Please take a screenshot of this screen and send it — it shows the exact error.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(12.dp)
            ) {
                Text(act.crashText, color = Color.White, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { act.clearCrashReport() }) {
                Text("Close")
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(BrandRed),
            contentAlignment = Alignment.Center
        ) {
            Text("Z", color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Text("ZaynTV", color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "DESIGN BY SAMIM",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 14.sp,
            letterSpacing = 4.sp
        )
    }
}

@Composable
private fun LoadingScreen(act: MainActivity) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = BrandRed)
        Spacer(Modifier.height(20.dp))
        Text(
            Strings.get(act.lang(), "loading_channels"),
            color = Color.White,
            fontSize = 18.sp
        )
    }
}

@Composable
private fun LiveScreen(act: MainActivity) {
    val ch = act.currentChannel
    val now = nowMin()
    val nowP = SampleData.programmeAt(ch, now)
    val nextP = SampleData.nextProgramme(ch, now)
    val progress = ((now - nowP.startMin).toFloat() / (nowP.endMin - nowP.startMin))
        .coerceIn(0f, 1f)
    var clock by remember { mutableStateOf(dateStr()) }
    LaunchedEffect(Unit) {
        while (true) {
            clock = dateStr()
            delay(1000)
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = act.player
                    useController = false
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                view.resizeMode = when (act.aspectIndex) {
                    1 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    2 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top-left watermark, top-right LIVE bug + clock.
        Text(
            "ZaynTV",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        )
        Row(
            Modifier.align(Alignment.TopEnd).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(BrandRed)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("LIVE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Text(clock, color = Color.White, fontSize = 14.sp)
        }

        if (act.isBuffering) {
            CircularProgressIndicator(
                color = BrandRed,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        if (act.isPlaying.not()) {
            IconButton(
                onClick = { act.togglePlay() },
                modifier = Modifier.align(Alignment.Center).size(72.dp)
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        if (act.showInfo) InfoPanel(act, clock, nowP, nextP, progress, Modifier.align(Alignment.CenterStart).padding(16.dp).width(400.dp))
        if (act.showMiniGuide) MiniGuide(act, Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth())
        if (act.showGuidePopup) GuidePopup(act, Modifier.align(Alignment.CenterStart).padding(16.dp).width(440.dp))
        if (act.showNumberPad) NumberPad(act, Modifier.align(Alignment.Center).width(340.dp))
        if (act.showFullGuide) FullGuide(act, clock)
        if (act.showEpg) EpgScreen(act)
        if (act.showMenu) StbMenu(act, Modifier.align(Alignment.Center).width(380.dp))
        if (act.showSettings) SettingsPanel(act, Modifier.align(Alignment.Center).width(440.dp))
        if (act.showOwnerSetup) OwnerSetupPanel(act, Modifier.align(Alignment.Center).width(480.dp))
        if (act.showError) ErrorCard(act, Modifier.align(Alignment.Center).width(420.dp))
        if (act.showEpgDetails) EpgDetailsDialog(act)
    }
}

@Composable
private fun InfoPanel(
    act: MainActivity,
    clock: String,
    nowP: app.netlify.zayntv.data.Programme,
    nextP: app.netlify.zayntv.data.Programme,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val ch = act.currentChannel
    val lang = act.lang()
    GlassBox(modifier) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "%03d".format(ch.number),
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(ch.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Live Program", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(AccentBlue)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(Strings.get(lang, "now"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text(nowP.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                "${fmtTime(nowP.startMin)} - ${fmtTime(nowP.endMin)}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = BrandRed,
                trackColor = Color.White.copy(alpha = 0.25f)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "${Strings.get(lang, "next")}  ${nextP.title}  ${fmtTime(nextP.startMin)} - ${fmtTime(nextP.endMin)}",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(clock, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Row {
                Button(onClick = {
                    act.showInfo = false
                    act.miniIndex = act.channelIndex
                    act.showMiniGuide = true
                }) { Text("OK") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = { act.cycleAudio() }) {
                    Text("HD • ${act.audioNames[act.audioIndex]}", color = Color.White)
                }
            }
            Text(
                "Long press for HD & Audio",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
            Row {
                TextButton(onClick = {
                    act.showInfo = false
                    act.typedNumber = ""
                    act.showNumberPad = true
                }) { Text(Strings.get(lang, "number_pad") + " >", color = Color.White) }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {
                    act.showInfo = false
                    act.guideCategory = "All"
                    act.guideQuery = ""
                    act.showFullGuide = true
                }) { Text("< ${Strings.get(lang, "tv_guide")}", color = Color.White) }
            }
        }
    }
}

@Composable
private fun MiniGuide(act: MainActivity, modifier: Modifier = Modifier) {
    val now = nowMin()
    val items = (-2..2).map {
        ((act.channelIndex + it) % act.channels.size + act.channels.size) % act.channels.size
    }
    GlassBox(modifier) {
        Column(Modifier.padding(14.dp)) {
            Row {
                items.forEach { idx ->
                    val ch = act.channels[idx]
                    val selected = idx == act.miniIndex
                    Column(
                        Modifier
                            .width(180.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) BrandRed.copy(alpha = 0.35f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                1.dp,
                                if (selected) BrandRed else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { act.tuneTo(idx) }
                            .padding(10.dp)
                    ) {
                        Text(
                            "%03d  ${ch.name}".format(ch.number),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            SampleData.programmeAt(ch, now).title,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "OK to watch  •  ← → to browse  •  ↑ ↓ to change channel",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun GuidePopup(act: MainActivity, modifier: Modifier = Modifier) {
    val now = nowMin()
    GlassBox(modifier) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Strings.get(act.lang(), "tv_guide"),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { act.showGuidePopup = false }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            LazyColumn(Modifier.height(320.dp)) {
                itemsIndexed(act.channels) { idx, ch ->
                    val selected = idx == act.guideIndex
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selected) BrandRed.copy(alpha = 0.35f)
                                else Color.Transparent
                            )
                            .clickable { act.tuneTo(idx) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "%03d".format(ch.number),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(44.dp)
                        )
                        Column {
                            Text(ch.name, color = Color.White, fontSize = 15.sp)
                            Text(
                                SampleData.programmeAt(ch, now).title,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        if (act.favourites.contains(ch.number)) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Text(
                "↑ ↓ to choose  •  OK to watch  •  Back to close",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun NumberPad(act: MainActivity, modifier: Modifier = Modifier) {
    GlassBox(modifier) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                Strings.get(act.lang(), "number_pad"),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                act.typedNumber.ifEmpty { "—" },
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "OK")
            keys.chunked(3).forEach { row ->
                Row {
                    row.forEach { k ->
                        Button(
                            onClick = {
                                when (k) {
                                    "C" -> act.typedNumber = ""
                                    "OK" -> {
                                        val n = act.typedNumber.toIntOrNull()
                                        act.showNumberPad = false
                                        act.typedNumber = ""
                                        if (n != null) act.tuneToNumber(n)
                                    }
                                    else -> act.typedNumber = (act.typedNumber + k).take(3)
                                }
                            },
                            modifier = Modifier
                                .size(88.dp)
                                .padding(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.12f)
                            )
                        ) {
                            Text(k, color = Color.White, fontSize = 20.sp)
                        }
                    }
                }
            }
            Text(
                "Type a channel number, e.g. 12 or 3",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun FullGuide(act: MainActivity, clock: String) {
    val lang = act.lang()
    val filtered = act.channels.filter { ch ->
        val catOk = when (act.guideCategory) {
            "All" -> true
            "Favourites" -> act.favourites.contains(ch.number)
            else -> ch.category == act.guideCategory
        }
        val q = act.guideQuery.trim()
        val qOk = q.isEmpty() || ch.name.contains(q, ignoreCase = true) ||
            ch.number.toString().contains(q)
        catOk && qOk
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.82f))
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Strings.get(lang, "tv_guide"),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    "NOW / ${act.channels.size} Channels",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
                Spacer(Modifier.weight(1f))
                Text(clock, color = Color.White, fontSize = 14.sp)
                Spacer(Modifier.width(12.dp))
                Button(onClick = { act.showFullGuide = false }) {
                    Text(Strings.get(lang, "exit"))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = act.guideQuery,
                    onValueChange = { act.guideQuery = it },
                    label = { Text(Strings.get(lang, "search_channels")) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                    },
                    singleLine = true,
                    modifier = Modifier.width(320.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SampleData.categories.size) { i ->
                    val cat = SampleData.categories[i]
                    val selected = act.guideCategory == cat
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) BrandRed else Color.White.copy(alpha = 0.12f)
                            )
                            .clickable { act.guideCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(cat, color = Color.White, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            val now = nowMin()
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered) { ch ->
                    val fav = act.favourites.contains(ch.number)
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(
                                1.dp,
                                if (ch.number == act.currentChannel.number) BrandRed
                                else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                act.tuneTo(act.channels.indexOf(ch))
                                act.showFullGuide = false
                            }
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "%03d".format(ch.number),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(
                                onClick = { act.toggleFavourite(ch.number) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    if (fav) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Favourite",
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(ch.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            SampleData.programmeAt(ch, now).title,
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EpgScreen(act: MainActivity) {
    val now = nowMin()
    val dayLabel = when (act.epgDayOffset) {
        0 -> "Today"
        1 -> "Tomorrow"
        -1 -> "Yesterday"
        else -> if (act.epgDayOffset > 0) "+${act.epgDayOffset} days" else "${act.epgDayOffset} days"
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Strings.get(act.lang(), "programme_guide"),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { act.epgDayOffset-- }) { Text("<", color = Color.White, fontSize = 20.sp) }
                Text(dayLabel, color = Color.White, fontSize = 16.sp)
                TextButton(onClick = { act.epgDayOffset++ }) { Text(">", color = Color.White, fontSize = 20.sp) }
                Spacer(Modifier.width(12.dp))
                Button(onClick = { act.showEpg = false }) { Text(Strings.get(act.lang(), "exit")) }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(act.channels) { ci, ch ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.width(150.dp)) {
                            Text(
                                "%03d".format(ch.number),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                ch.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row {
                            ch.programmes.forEachIndexed { pi, p ->
                                val selected = ci == act.epgIndex && pi == act.epgSlot
                                val isNow = now in p.startMin until p.endMin
                                Box(
                                    Modifier
                                        .width(((p.endMin - p.startMin).toFloat() * 0.9f).dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) BrandRed.copy(alpha = 0.45f)
                                            else Color.White.copy(alpha = 0.08f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isNow) AccentBlue else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            act.epgIndex = ci
                                            act.epgSlot = pi
                                            act.epgDetail = p
                                            act.showEpgDetails = true
                                        }
                                        .padding(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Column {
                                        Text(
                                            p.title,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${fmtTime(p.startMin)} - ${fmtTime(p.endMin)}",
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.width(6.dp))
                            }
                        }
                    }
                }
            }
            Text(
                "↑ ↓ channel  •  ← → programme  •  OK for details",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun EpgDetailsDialog(act: MainActivity) {
    val p = act.epgDetail ?: return
    val ch = act.channels.getOrElse(act.epgIndex) { act.currentChannel }
    val key = "${ch.number}:${p.title}"
    val hasReminder = act.prefs.reminders().contains(key)
    AlertDialog(
        onDismissRequest = { act.showEpgDetails = false },
        title = { Text(p.title) },
        text = {
            Text(
                "${ch.name}\n${fmtTime(p.startMin)} - ${fmtTime(p.endMin)}\n\n${p.description}"
            )
        },
        confirmButton = {
            TextButton(onClick = {
                act.prefs.toggleReminder(key)
                act.showToast(Strings.get(act.lang(), "reminder_set"))
                act.showEpgDetails = false
            }) {
                Text(if (hasReminder) "Remove reminder" else "Set reminder")
            }
        },
        dismissButton = {
            TextButton(onClick = { act.showEpgDetails = false }) { Text("Close") }
        }
    )
}

@Composable
private fun StbMenu(act: MainActivity, modifier: Modifier = Modifier) {
    val lang = act.lang()
    GlassBox(modifier) {
        Column(Modifier.padding(20.dp)) {
            Text(
                Strings.get(lang, "menu"),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            val items = listOf(
                Strings.get(lang, "tv_guide") to {
                    act.closeAllOverlays()
                    act.guideCategory = "All"
                    act.showFullGuide = true
                },
                Strings.get(lang, "channel_list") to {
                    act.closeAllOverlays()
                    act.guideCategory = "All"
                    act.showFullGuide = true
                },
                Strings.get(lang, "favourites") to {
                    act.closeAllOverlays()
                    act.guideCategory = "Favourites"
                    act.showFullGuide = true
                },
                Strings.get(lang, "settings") to {
                    act.closeAllOverlays()
                    act.showSettings = true
                },
                Strings.get(lang, "search") to {
                    act.closeAllOverlays()
                    act.guideCategory = "All"
                    act.showFullGuide = true
                }
            )
            items.forEach { (label, action) ->
                TextButton(
                    onClick = action,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(label, color = Color.White, fontSize = 17.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { act.showMenu = false },
                modifier = Modifier.fillMaxWidth()
            ) { Text(Strings.get(lang, "exit")) }
        }
    }
}

@Composable
private fun SettingsPanel(act: MainActivity, modifier: Modifier = Modifier) {
    val lang = act.lang()
    var autoStart by remember { mutableStateOf(act.prefs.autoStart) }
    GlassBox(modifier) {
        Column(
            Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Strings.get(lang, "settings"),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { act.showSettings = false }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Strings.get(lang, "auto_start_tv"), color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Switch(
                    checked = autoStart,
                    onCheckedChange = {
                        autoStart = it
                        act.prefs.autoStart = it
                    }
                )
            }
            SettingRow(Strings.get(lang, "audio"), act.audioNames[act.audioIndex]) { act.cycleAudio() }
            SettingRow(Strings.get(lang, "aspect_ratio"), act.aspectNames[act.aspectIndex]) { act.cycleAspect() }
            SettingRow(Strings.get(lang, "sleep_timer"), act.sleepNames[act.sleepIndex]) { act.cycleSleep() }
            SettingRow("Language", act.langNames[act.langIndex]) { act.cycleLang() }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    act.showSettings = false
                    act.openOwnerSetup()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(Strings.get(lang, "owner_setup")) }
            Spacer(Modifier.height(12.dp))
            Text(
                "Version 1.0.0  •  DESIGN BY SAMIM",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 6.dp)
    ) {
        Text(label, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
        TextButton(onClick = onClick) {
            Text(value, color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
private fun OwnerSetupPanel(act: MainActivity, modifier: Modifier = Modifier) {
    GlassBox(modifier) {
        Column(
            Modifier
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                Strings.get(act.lang(), "owner_setup"),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            if (!act.pinUnlocked) {
                Text("Enter PIN", color = Color.White, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "•".repeat(act.pinTyped.length) + "_".repeat((4 - act.pinTyped.length).coerceAtLeast(0)),
                    color = Color.White,
                    fontSize = 28.sp,
                    letterSpacing = 8.sp
                )
                Spacer(Modifier.height(8.dp))
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "X").chunked(3).forEach { row ->
                    Row {
                        row.forEach { k ->
                            Button(
                                onClick = {
                                    when (k) {
                                        "C" -> act.pinTyped = ""
                                        "X" -> act.showOwnerSetup = false
                                        else -> {
                                            val next = (act.pinTyped + k).take(4)
                                            act.pinTyped = next
                                            if (next.length == 4) {
                                                if (next == "1234") {
                                                    act.pinUnlocked = true
                                                } else {
                                                    act.showToast("Wrong PIN")
                                                    act.pinTyped = ""
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.size(72.dp).padding(4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.12f)
                                )
                            ) { Text(k, color = Color.White, fontSize = 18.sp) }
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = act.playlistField,
                    onValueChange = { act.playlistField = it },
                    label = { Text("Playlist URL (M3U)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = act.epgField,
                    onValueChange = { act.epgField = it },
                    label = { Text("EPG URL (XMLTV)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row {
                    Button(onClick = {
                        act.saveOwnerSetup()
                        act.showOwnerSetup = false
                    }) { Text(Strings.get(act.lang(), "saved")) }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { act.showOwnerSetup = false }) {
                        Text("Cancel", color = Color.White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Owner only. Viewers never see playlist settings.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(act: MainActivity, modifier: Modifier = Modifier) {
    GlassBox(modifier) {
        Column(
            Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(BrandRed),
                contentAlignment = Alignment.Center
            ) {
                Text("!", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                Strings.get(act.lang(), "channel_unavailable"),
                color = Color.White,
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Row {
                Button(onClick = {
                    act.showError = false
                    act.tuneTo(act.channelIndex)
                }) { Text("Retry") }
                Spacer(Modifier.width(10.dp))
                TextButton(onClick = { act.nextChannel() }) {
                    Text("Next Channel", color = Color.White)
                }
            }
        }
    }
}
