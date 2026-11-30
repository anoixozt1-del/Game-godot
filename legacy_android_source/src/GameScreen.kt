package com.zuryat.chickens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val VH = 250f
private const val TOPM = 22f
private val WATER = Color(0xFF4FC3F7)
private val FEED = Color(0xFFD9A441)
private val STEEL = Color(0xFF9AA3BF)
private val METAL = Color(0xFF7C84A6)
private val FLOOR = Color(0xFF55507E)
private val WALL = Color(0xFF3F3866)
private val HEN_RED = Color(0xFFE53935)
private val ORANGE = Color(0xFFFF9F1C)

private fun hhmm(s: Sim): String = String.format(Locale.US, "%02d:%02d", s.hour(), s.minute())
private fun f1(v: Double): String = String.format(Locale.US, "%.1f", v)
private fun compactMoney(v: Double): String = when {
    v >= 1_000_000_000 -> "${f1(v / 1e9)} mlrd"
    v >= 1_000_000 -> "${f1(v / 1e6)} mln"
    else -> fmtNum(v.toLong())
}

private val VIEW_NAMES = listOf("Kesim", "Uzynlyk", "Ýokardan")

// ======================= aýna (blur) fon =======================

private typealias Backdrop = DrawScope.(Offset) -> Unit

private val NoBackdrop: Backdrop = { }
private val LocalBackdrop = compositionLocalOf { NoBackdrop }

@Composable
private fun Glass(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    blurRadius: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val backdrop = LocalBackdrop.current
    var pos by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier
            .shadow(14.dp, shape, clip = false, ambientColor = Color(0x66000000), spotColor = Color(0x99000000))
            .clip(shape)
            .onGloballyPositioned { pos = it.positionInRoot() }
    ) {
        // arkasyndaky ferma suraty bulanyk görnüşde
        Canvas(Modifier.matchParentSize().blur(blurRadius)) { backdrop(this, pos) }
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(Color(0x66403A66), Color(0x55282340)))
            )
        )
        Box(
            Modifier.matchParentSize().border(
                1.dp, Brush.verticalGradient(listOf(Color(0x55FFFFFF), Color(0x11FFFFFF))), shape
            )
        )
        content()
    }
}

// ======================= ekran =======================

@Composable
fun GameScreen(store: Store, holder: MutableState<Sim?>) {
    val sim = holder.value
    if (sim == null) {
        SetupScreen { h, r, l -> holder.value = Sim(h, r, l) }
    } else {
        PlayScreen(store, sim) {
            store.sim = ""
            holder.value = null
        }
    }
}

@Composable
private fun SetupScreen(onStart: (Int, Int, Int) -> Unit) {
    var hens by remember { mutableIntStateOf(30000) }
    var rows by remember { mutableIntStateOf(4) }
    var len by remember { mutableIntStateOf(75) }
    val safe = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    Box(Modifier.fillMaxSize().windowInsetsPadding(safe), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GIcon(Ik.Hen, 32.dp, Egg)
                Text("Towuk ferma simulýatory", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Egg)
            }
            Text(
                "4 etajly setka ketekler, her bölekde 9–10 towuk. Howa, suw we iým awtomat. Ferma gurup başla.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Panel {
                Text("Towuk sany", fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(20000, 30000, 40000, 50000).forEach {
                        FilterChip(selected = hens == it, onClick = { hens = it }, label = { Text("${it / 1000} müň") })
                    }
                }
                Text("Hatar sany (4 etajly)", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4, 5).forEach {
                        FilterChip(selected = rows == it, onClick = { rows = it }, label = { Text("$it hatar") })
                    }
                }
                Text("Hataryň uzynlygy", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(70, 75, 80).forEach {
                        FilterChip(selected = len == it, onClick = { len = it }, label = { Text("$it m") })
                    }
                }
                val perRow = hens / rows
                Text(
                    "Her hatarda ≈ ${fmtNum(perRow.toLong())} towuk, ≈ ${fmtNum((perRow / 9.5).toLong() / 4)} bölek ketek (her etajda).",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp
                )
            }
            Button(onClick = { onStart(hens, rows, len) }, modifier = Modifier.fillMaxWidth()) {
                GIcon(Ik.Hen, 20.dp)
                Spacer(Modifier.width(8.dp))
                Text("Fermany başla")
            }
        }
    }
}

@Composable
private fun PlayScreen(store: Store, sim: Sim, onReset: () -> Unit) {
    LaunchedEffect(sim) {
        var last = 0L
        var saveT = 0f
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    sim.update(dt)
                    saveT += dt
                    if (saveT > 5f) {
                        saveT = 0f
                        store.sim = sim.serialize()
                    }
                }
                last = now
            }
        }
    }
    DisposableEffect(sim) { onDispose { store.sim = sim.serialize() } }

    var view by remember { mutableIntStateOf(0) }
    var dock by remember { mutableStateOf(false) }
    var panel by remember { mutableIntStateOf(-1) }
    var confirmReset by remember { mutableStateOf(false) }
    val safe = WindowInsets.systemBars.union(WindowInsets.displayCutout)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }
        val boxH = maxHeight
        val boxW = maxWidth
        val backdrop: Backdrop = { off -> translate(-off.x, -off.y) { drawFarm(sim, view, wPx, hPx) } }

        CompositionLocalProvider(LocalBackdrop provides backdrop) {
            Box(Modifier.fillMaxSize()) {
                // 1) doly ekran ferma
                Canvas(Modifier.fillMaxSize()) { drawFarm(sim, view, size.width, size.height) }

                // 2) boş ýere basylanda açyk zatlary ýapýar
                if (dock || panel >= 0) {
                    Box(
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { if (panel >= 0) panel = -1 else dock = false }
                    )
                }

                // 3) ýokarky ýagdaý zolagy
                Column(
                    Modifier.align(Alignment.TopCenter).windowInsetsPadding(safe).padding(top = 8.dp, start = 12.dp, end = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBar(sim)
                    AlertBar(sim)
                }

                // 4) açylýan panel
                if (panel >= 0) {
                    val titles = listOf("Mikroiklimat", "Iým bermek", "Damjaly suw ulgamy", "Ýumurtga we satyş")
                    val icons = listOf(Ik.Fan, Ik.Wheat, Ik.Drop, Ik.Tray)
                    val accents = listOf(Color(0xFF8FD8FF), FEED, WATER, Egg)
                    Glass(
                        Modifier.align(Alignment.CenterEnd).windowInsetsPadding(safe).imePadding()
                            .padding(top = 84.dp, bottom = 92.dp, start = 12.dp, end = 12.dp)
                            .width(min(340.dp.value, boxW.value - 24f).dp)
                            .heightIn(max = max(120f, boxH.value - 190f).dp),
                        RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PanelHeader(icons[panel], titles[panel], accents[panel]) { panel = -1 }
                            when (panel) {
                                0 -> ClimatePanel(sim)
                                1 -> FeedPanel(sim)
                                2 -> WaterPanel(sim)
                                else -> EggPanel(sim, store)
                            }
                        }
                    }
                }

                // 5) aşakdaky dolandyryş (diňe basylanda açylýar)
                Row(
                    Modifier.align(Alignment.BottomEnd).windowInsetsPadding(safe).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedVisibility(
                        visible = dock,
                        enter = fadeIn() + slideInHorizontally { it / 3 },
                        exit = fadeOut() + slideOutHorizontally { it / 3 }
                    ) {
                        Glass(shape = RoundedCornerShape(26.dp)) {
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DockBtn(Ik.Fan, "Howa", panel == 0, Color(0xFF8FD8FF)) { panel = if (panel == 0) -1 else 0 }
                                DockBtn(Ik.Wheat, "Iým", panel == 1, FEED) { panel = if (panel == 1) -1 else 1 }
                                DockBtn(Ik.Drop, "Suw", panel == 2, WATER) { panel = if (panel == 2) -1 else 2 }
                                DockBtn(Ik.Tray, "Ýumurtga", panel == 3, Egg) { panel = if (panel == 3) -1 else 3 }
                                Box(Modifier.padding(horizontal = 4.dp).width(1.dp).height(34.dp).background(Color(0x33FFFFFF)))
                                DockBtn(Ik.Eye, VIEW_NAMES[view]) { view = (view + 1) % 3 }
                                DockBtn(
                                    if (sim.paused) Ik.Play else Ik.Pause,
                                    if (sim.paused) "Dowam" else "Pauza",
                                    sim.paused
                                ) { sim.paused = !sim.paused }
                                DockBtn(Ik.Speed, "x${sim.speed}") {
                                    sim.speed = when (sim.speed) { 1 -> 2; 2 -> 4; else -> 1 }
                                }
                                DockBtn(Ik.Refresh, "Täze", false, Bad) { confirmReset = true }
                            }
                        }
                    }
                    Glass(shape = RoundedCornerShape(26.dp)) {
                        Row(
                            Modifier.clickable {
                                if (dock) { dock = false; panel = -1 } else dock = true
                            }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GIcon(if (dock) Ik.Close else Ik.Sliders, 20.dp, Egg)
                            Text(if (dock) "Ýap" else "Dolandyryş", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Cream)
                        }
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = Purple,
            title = { Text("Täze ferma?") },
            text = { Text("Häzirki ferma pozular.") },
            confirmButton = { TextButton(onClick = { confirmReset = false; onReset() }) { Text("Hawa", color = Bad) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Ýok") } }
        )
    }
}

// ======================= ýokarky zolak =======================

private class Stat(val icon: Ik, val value: String, val name: String, val tint: Color, val alert: Boolean)

@Composable
private fun StatusBar(sim: Sim) {
    @Suppress("UNUSED_VARIABLE") val tick = sim.ui
    val trough = sim.meanTrough()
    val tankP = (sim.tank / sim.tankCap).toFloat()
    val hopP = (sim.hopper / sim.hopperCap).toFloat()
    val items = listOf(
        Stat(Ik.Clock, hhmm(sim), "Gün ${sim.day}", Egg, false),
        Stat(Ik.Coin, compactMoney(sim.money), "Manat", Egg, sim.money < 0.0),
        Stat(Ik.Hen, fmtNum(sim.alive.toLong()), "Towuk", Color.White, false),
        Stat(Ik.Heart, "${(sim.health * 100).toInt()} %", "Saglyk", Pink, sim.health < 0.6),
        Stat(Ik.Egg, "${(sim.layRate * 100).toInt()} %", "Berijilik", Cream, false),
        Stat(Ik.Tray, fmtNum(sim.latok), "Latok", Cream, false),
        Stat(Ik.Thermo, "${f1(sim.inTemp)}°", "Içerde", Good, sim.inTemp > 28 || sim.inTemp < 16),
        Stat(Ik.Cloud, f1(sim.ammonia), "Ammiak", Color(0xFFB8A9FF), sim.ammonia > 25),
        Stat(Ik.Fan, "${(sim.fan * 100).toInt()} %", "Ventilýator", Color(0xFF8FD8FF), false),
        Stat(Ik.Hopper, "${(hopP * 100).toInt()} %", "Bunker", ORANGE, sim.empty || (sim.cState == 0 && sim.hopper < 1.0)),
        Stat(Ik.Silo, "${f1(sim.silo / 1000)} t", "Silo", FEED, sim.silo < sim.hopperCap * sim.rows),
        Stat(Ik.Wheat, "${(trough * 100).toInt()} %", "Çelek", FEED, trough < 0.03f),
        Stat(Ik.Drop, "${(tankP * 100).toInt()} %", "Suw", WATER, tankP < 0.15f)
    )
    Glass(shape = RoundedCornerShape(22.dp)) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { st ->
                Column(
                    Modifier.widthIn(min = 54.dp).padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GIcon(st.icon, 18.dp, if (st.alert) Bad else st.tint)
                    Text(
                        st.value, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        color = if (st.alert) Bad else Color.White, maxLines = 1
                    )
                    Text(
                        st.name, fontSize = 9.sp, color = Cream.copy(alpha = 0.65f),
                        maxLines = 1, overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}

private class Warn(val icon: Ik, val text: String, val color: Color)

@Composable
private fun AlertBar(sim: Sim) {
    @Suppress("UNUSED_VARIABLE") val tick = sim.ui
    val warns = buildList {
        if (sim.paused) add(Warn(Ik.Pause, "Pauza", Egg))
        if (sim.inTemp > 28) add(Warn(Ik.Thermo, "Fermada gyzgyn: ${f1(sim.inTemp)}°C", Bad))
        if (sim.inTemp < 16) add(Warn(Ik.Thermo, "Fermada sowuk: ${f1(sim.inTemp)}°C", Bad))
        if (sim.ammonia > 25) add(Warn(Ik.Cloud, "Ammiak ýokary: ${f1(sim.ammonia)} ppm", Bad))
        if (sim.empty || (sim.cState == 0 && sim.hopper < 1.0)) add(Warn(Ik.Hopper, "Iým gutardy – yzyna gaýt", Bad))
        if (sim.silo < sim.hopperCap * sim.rows) add(Warn(Ik.Silo, "Silosda iým az – iým getir", Bad))
        if (sim.tank <= 0.0) add(Warn(Ik.Drop, "Suw gutardy!", Bad))
        else if (sim.tank < sim.tankCap * 0.15) add(Warn(Ik.Drop, "Suw tanki az", Bad))
        if (sim.meanTrough() < 0.03f && sim.cState == 0) add(Warn(Ik.Wheat, "Towuklar aç – iým ber", Bad))
    }
    if (warns.isEmpty()) return
    Glass(shape = RoundedCornerShape(18.dp), blurRadius = 14.dp) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            warns.forEach { w ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    GIcon(w.icon, 14.dp, w.color)
                    Text(w.text, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = w.color, maxLines = 1)
                }
            }
        }
    }
}

// ======================= dolandyryş düwmeleri we panelleri =======================

@Composable
private fun DockBtn(icon: Ik, label: String, selected: Boolean = false, tint: Color = Cream, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(16.dp))
            .background(if (selected) Egg.copy(alpha = 0.20f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .widthIn(min = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GIcon(icon, 24.dp, if (selected) Egg else tint)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 10.sp, color = if (selected) Egg else Cream.copy(alpha = 0.85f), maxLines = 1)
    }
}

@Composable
private fun PanelHeader(icon: Ik, title: String, accent: Color, onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GIcon(icon, 24.dp, accent)
        Text(title, fontWeight = FontWeight.Black, fontSize = 18.sp, color = accent, modifier = Modifier.weight(1f))
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Color(0x22FFFFFF)).clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) { GIcon(Ik.Close, 16.dp, Cream) }
    }
}

@Composable
private fun ClimatePanel(sim: Sim) {
    @Suppress("UNUSED_VARIABLE") val tick = sim.ui
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Awto režim", modifier = Modifier.weight(1f))
        Switch(checked = sim.autoClimate, onCheckedChange = { sim.autoClimate = it })
    }
    Text("Içerde ${f1(sim.inTemp)}°C · Daşarda ${f1(sim.outTemp)}°C")
    Text(
        "Ventilýator ${(sim.fan * 100).toInt()} %" + (if (sim.pad) " · sowadyjy panel" else "") +
            (if (sim.heat > 0.2) " · gyzdyryjy" else ""),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text("Ammiak: ${f1(sim.ammonia)} ppm", color = if (sim.ammonia > 25) Bad else Good)
    if (sim.autoClimate) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Maksat temperatura:", modifier = Modifier.weight(1f))
            TextButton(onClick = { sim.targetTemp = (sim.targetTemp - 1).coerceAtLeast(18.0) }) { Text("−", fontSize = 20.sp) }
            Text("${sim.targetTemp.toInt()}°C", fontWeight = FontWeight.Bold, color = Egg)
            TextButton(onClick = { sim.targetTemp = (sim.targetTemp + 1).coerceAtMost(28.0) }) { Text("+", fontSize = 20.sp) }
        }
    } else {
        Text("Ventilýator (el bilen)")
        Slider(value = sim.manualFan.toFloat(), onValueChange = { sim.manualFan = it.toDouble() })
    }
}

@Composable
private fun FeedPanel(sim: Sim) {
    @Suppress("UNUSED_VARIABLE") val tick = sim.ui
    val st = when (sim.cState) {
        0 -> "Stansiýada, taýyn"
        1 -> "Iým berip barýar ▶"
        2 -> if (sim.empty) "⚠ Iým gutardy, durdy" else "Hataryň ahyrynda"
        3 -> "Yzyna gaýdýar ◀"
        else -> "Zapravka: bunker iým bilen doldurylýar"
    }
    Text("Awtomat arabaçy", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
    Text(st, color = Egg, fontWeight = FontWeight.Medium)
    Text("Bunker: ${fmtNum(sim.hopper.toLong())} / ${fmtNum(sim.hopperCap.toLong())} kg (her hatarda)", fontSize = 13.sp)
    LinearProgressIndicator(
        progress = { (sim.hopper / sim.hopperCap).toFloat().coerceIn(0f, 1f) },
        color = ORANGE, trackColor = PurpleLight, modifier = Modifier.fillMaxWidth()
    )
    Text("Silo: ${f1(sim.silo / 1000)} / ${f1(sim.siloCap / 1000)} t", fontSize = 13.sp)
    LinearProgressIndicator(
        progress = { (sim.silo / sim.siloCap).toFloat().coerceIn(0f, 1f) },
        color = FEED, trackColor = PurpleLight, modifier = Modifier.fillMaxWidth()
    )
    Text("Çelekdäki iým: ${(sim.meanTrough() * 100).toInt()} %", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { sim.startFeed() }, enabled = sim.cState == 0 && sim.hopper > 1.0, modifier = Modifier.weight(1f)) {
            GIcon(Ik.Play, 16.dp)
            Spacer(Modifier.width(6.dp))
            Text("Iým ber")
        }
        OutlinedButton(onClick = { sim.returnHome() }, enabled = sim.cState == 1 || sim.cState == 2, modifier = Modifier.weight(1f)) {
            Text("↩ Yzyna gaýt")
        }
    }
    OutlinedButton(onClick = { sim.buyFeed() }, enabled = sim.canBuyFeed(), modifier = Modifier.fillMaxWidth()) {
        GIcon(Ik.Truck, 18.dp)
        Spacer(Modifier.width(8.dp))
        Text("Iým getir +10 t (${fmtNum((FEED_TRUCK_KG * FEED_PRICE_KG).toLong())} manat)")
    }
}

@Composable
private fun WaterPanel(sim: Sim) {
    @Suppress("UNUSED_VARIABLE") val tick = sim.ui
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Awto nasos", modifier = Modifier.weight(1f))
        Switch(checked = sim.waterAuto, onCheckedChange = { sim.waterAuto = it })
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Damja ventili (niplel)", modifier = Modifier.weight(1f))
        Switch(checked = sim.valve, onCheckedChange = { sim.valve = it })
    }
    Text("Tank: ${fmtNum(sim.tank.toLong())} / ${fmtNum(sim.tankCap.toLong())} L" + if (sim.pumping) " · nasos işleýär" else "", fontSize = 13.sp)
    LinearProgressIndicator(
        progress = { (sim.tank / sim.tankCap).toFloat().coerceIn(0f, 1f) },
        color = WATER, trackColor = PurpleLight, modifier = Modifier.fillMaxWidth()
    )
    if (!sim.waterAuto) {
        OutlinedButton(onClick = { sim.tank = min(sim.tankCap, sim.tank + sim.tankCap * 0.25) }, modifier = Modifier.fillMaxWidth()) {
            Text("Tanky el bilen dolduryp (+25 %)")
        }
    }
}

@Composable
private fun EggPanel(sim: Sim, store: Store) {
    @Suppress("UNUSED_VARIABLE") val tick = sim.ui
    var priceText by remember { mutableStateOf(store.price) }
    var lastSale by remember { mutableStateOf("") }
    Text(
        "Ammarda: ${fmtNum(sim.latok)} latok (${fmtNum(sim.eggs.toLong())} ýumurtga)",
        fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Egg
    )
    Text(
        "Şu gün: ${fmtNum((sim.eggsToday / 30).toLong())} latok · Berijilik ${(sim.layRate * 100).toInt()} % · Saglyk ${(sim.health * 100).toInt()} %",
        fontSize = 13.sp
    )
    NumField(
        priceText,
        { s -> priceText = s.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(10); store.price = priceText },
        "1 latok bahasy (manat)", Modifier.fillMaxWidth(), decimal = true
    )
    Button(
        onClick = {
            val price = priceText.toBD()
            val n = sim.sell(price.toDouble())
            lastSale = "Satyldy: ${fmtNum(n)} latok = ${fmtMoney(price.multiply(java.math.BigDecimal(n)))} manat"
        },
        enabled = sim.latok > 0 && priceText.toBD().signum() > 0,
        modifier = Modifier.fillMaxWidth()
    ) {
        GIcon(Ik.Coin, 18.dp)
        Spacer(Modifier.width(8.dp))
        Text("Hemmesini sat")
    }
    if (lastSale.isNotEmpty()) Text(lastSale, color = Good, fontSize = 13.sp)
}

// ======================= çyzmak =======================

private fun DrawScope.drawFarm(sim: Sim, view: Int, w: Float, h: Float) {
    @Suppress("UNUSED_VARIABLE") val fr = sim.frame
    val s = min(h / (VH + TOPM), w / 300f)
    val vw = w / s
    val vh = h / s
    drawRect(
        Brush.verticalGradient(listOf(Color(0xFF241F3A), Color(0xFF2E2849))),
        Offset.Zero, Size(w, h)
    )
    scale(s, Offset.Zero) {
        translate(0f, vh - VH) {
            when (view) {
                0 -> drawCross(sim, vw)
                1 -> drawLong(sim, vw)
                else -> drawPlan(sim, vw)
            }
        }
    }
}

private fun DrawScope.miniHen(x: Float, y: Float, t: Float, peck: Boolean, k: Float, sc: Float) {
    scale(sc, Offset(x, y)) {
        val bob = if (peck) abs(sin(t * 6f + k)) * 1.8f else sin(t * 2f + k) * 0.4f
        drawOval(Color.White, Offset(x - 6f, y - 4f), Size(12f, 8f))
        drawOval(Color(0xFFE3E3EE), Offset(x - 3f, y - 2f), Size(7f, 4f))
        drawCircle(Color.White, 2.7f, Offset(x + 5f, y - 5f + bob))
        drawCircle(HEN_RED, 1.5f, Offset(x + 5.4f, y - 8f + bob))
        drawCircle(HEN_RED, 1.1f, Offset(x + 3.8f, y - 7.6f + bob))
        drawCircle(ORANGE, 0.9f, Offset(x + 8f, y - 5f + bob))
        drawCircle(Color(0xFF2A2542), 0.6f, Offset(x + 5.9f, y - 5.4f + bob))
    }
}

private fun DrawScope.fanBlades(cx: Float, cy: Float, r: Float, angle: Float) {
    drawCircle(Color(0xFF2A2542), r, Offset(cx, cy))
    drawCircle(STEEL, r, Offset(cx, cy), style = Stroke(1.5f))
    rotate(angle, Offset(cx, cy)) {
        for (b in 0 until 3) {
            rotate(b * 120f, Offset(cx, cy)) {
                drawLine(Cream, Offset(cx, cy), Offset(cx, cy - r + 2f), 2.4f)
            }
        }
    }
}

private fun DrawScope.drawCross(sim: Sim, vw: Float) {
    val t = sim.time
    val mean = sim.meanTrough()
    val peck = mean > 0.03f
    // bina
    val roof = Path().apply {
        moveTo(-4f, 50f); lineTo(vw / 2f, 4f); lineTo(vw + 4f, 50f); close()
    }
    drawPath(roof, Color(0xFF2A2542))
    drawLine(Color(0xFF8E85B8), Offset(-4f, 50f), Offset(vw / 2f, 4f), 2f)
    drawLine(Color(0xFF8E85B8), Offset(vw + 4f, 50f), Offset(vw / 2f, 4f), 2f)
    drawRect(WALL, Offset(0f, 50f), Size(vw, 164f))
    drawRect(FLOOR, Offset(0f, 214f), Size(vw, 36f))

    // howa girişi (çep) / sowadyjy panel
    if (sim.pad) drawRect(WATER.copy(alpha = 0.55f), Offset(0f, 80f), Size(8f, 110f))
    else for (i in 0 until 6) drawLine(STEEL, Offset(1f, 84f + i * 18f), Offset(8f, 90f + i * 18f), 2f)

    val rows = sim.rows
    val area = vw - 64f
    val cw = min(96f, area / rows * 0.66f)
    val gap = (area - rows * cw) / (rows + 1)
    val nHens = max(2, (cw / 20f).toInt())
    for (i in 0 until rows) {
        val x0 = 14f + gap + i * (cw + gap)
        // reler we bunker
        drawLine(STEEL, Offset(x0 - 2f, 60f), Offset(x0 + cw + 2f, 60f), 2f)
        val moving = sim.cState == 1 || sim.cState == 3
        drawRoundRect(if (moving) ORANGE else METAL, Offset(x0 + cw * 0.13f, 44f), Size(cw * 0.74f, 14f), CornerRadius(3f, 3f))
        val fill = (sim.hopper / sim.hopperCap).toFloat().coerceIn(0f, 1f)
        drawRect(FEED, Offset(x0 + cw * 0.17f, 56f - 10f * fill), Size(cw * 0.66f, 10f * fill))
        for (k in 0 until 4) {
            val y0 = 70f + k * 36f
            drawRect(Color(0x22FFFFFF), Offset(x0, y0), Size(cw, 32f))
            for (m in 1 until 8) drawLine(Color(0x33FFFFFF), Offset(x0 + m * cw / 8f, y0), Offset(x0 + m * cw / 8f, y0 + 30f), 0.6f)
            drawRect(STEEL, Offset(x0, y0), Size(cw, 32f), style = Stroke(1f))
            // suw turbasy + damjalar
            drawLine(WATER, Offset(x0 + 2f, y0 + 3f), Offset(x0 + cw - 2f, y0 + 3f), 1.6f)
            val flowing = sim.valve && sim.tank > 0.0
            for (n in 0 until 2) {
                val nx = x0 + cw * (0.26f + n * 0.43f)
                drawCircle(WATER, 1.1f, Offset(nx, y0 + 4.5f))
                if (flowing) {
                    val dy = (t * 14f + k * 3f + i * 2f + n * 5f) % 12f
                    drawCircle(WATER, 1f, Offset(nx, y0 + 5f + dy))
                }
            }
            for (hn in 0 until nHens) {
                miniHen(x0 + cw * (hn + 0.5f) / nHens, y0 + 25f, t, peck, i * 1.3f + k + hn * 0.9f, 1.1f)
            }
            // iým çelegi
            drawRect(lerp(FLOOR, FEED, mean), Offset(x0, y0 + 28.5f), Size(cw, 3.5f))
            // ýumurtga lentasy
            drawLine(Cream.copy(alpha = 0.5f), Offset(x0 + 2f, y0 + 34f), Offset(x0 + cw - 2f, y0 + 34f), 1.2f)
            val ex = x0 + 3f + (t * 6f + i * 9f + k * 13f) % (cw - 6f)
            drawCircle(Cream, 1.5f, Offset(ex, y0 + 33.2f))
        }
    }

    // ventilýatorlar (sag)
    val ang = t * 360f * (0.3f + sim.fan.toFloat() * 2f)
    for (j in 0 until 3) fanBlades(vw - 22f, 88f + j * 44f, 12f, ang)

    // howa akymy
    if (sim.fan > 0.05) {
        for (a in 0 until 7) {
            val y = 80f + a * 20f
            val x = (t * 60f * sim.fan.toFloat() + a * 53f) % (vw - 40f) + 8f
            drawLine(WATER.copy(alpha = 0.4f), Offset(x, y), Offset(x + 9f, y), 1.2f)
        }
    }
    // temperatura tony
    val tint = when {
        sim.inTemp > 27 -> Color(0xFFFF5252).copy(alpha = min(0.18f, ((sim.inTemp - 27) * 0.04).toFloat()))
        sim.inTemp < 18 -> Color(0xFF40C4FF).copy(alpha = min(0.18f, ((18 - sim.inTemp) * 0.04).toFloat()))
        else -> Color.Transparent
    }
    drawRect(tint, Offset(0f, 0f), Size(vw, VH))
}

private fun DrawScope.drawLong(sim: Sim, vw: Float) {
    val t = sim.time
    val x0 = 74f
    val w = vw - 84f
    val peck = sim.meanTrough() > 0.03f
    drawRect(WALL, Offset(0f, 30f), Size(vw, 184f))
    drawRect(FLOOR, Offset(0f, 214f), Size(vw, 36f))
    drawRect(Color(0xFF2A2542), Offset(0f, 0f), Size(vw, 30f))

    // silo
    drawRoundRect(METAL, Offset(8f, 22f), Size(36f, 148f), CornerRadius(4f, 4f))
    val sf = (sim.silo / sim.siloCap).toFloat().coerceIn(0f, 1f)
    drawRect(FEED, Offset(10f, 168f - 144f * sf), Size(32f, 144f * sf))
    drawRoundRect(STEEL, Offset(8f, 22f), Size(36f, 148f), CornerRadius(4f, 4f), style = Stroke(1.5f))
    val cone = Path().apply { moveTo(8f, 170f); lineTo(44f, 170f); lineTo(31f, 196f); lineTo(21f, 196f); close() }
    drawPath(cone, METAL)
    drawLine(STEEL, Offset(26f, 196f), Offset(26f, 204f), 3f)
    // zapravka stansiýasy
    drawRoundRect(METAL, Offset(46f, 176f), Size(24f, 38f), CornerRadius(3f, 3f))
    drawRect(if (sim.cState == 4) ORANGE else STEEL, Offset(50f, 184f), Size(16f, 6f))
    drawLine(STEEL, Offset(26f, 204f), Offset(58f, 204f), 3f)

    // rels
    drawLine(STEEL, Offset(x0 - 6f, 58f), Offset(x0 + w, 58f), 2.5f)

    val segW = w / SEGS
    val cageN = max(6, (w / 21f).toInt())
    val cageW = w / cageN
    for (k in 0 until 4) {
        val y0 = 62f + k * 38f
        for (c in 0 until cageN) {
            val cx0 = x0 + c * cageW
            drawRect(Color(0x22FFFFFF), Offset(cx0 + 0.5f, y0), Size(cageW - 1f, 32f))
            drawRect(STEEL, Offset(cx0 + 0.5f, y0), Size(cageW - 1f, 32f), style = Stroke(0.8f))
            miniHen(cx0 + cageW * 0.3f, y0 + 25f, t, peck, c * 0.9f + k, 0.85f)
            miniHen(cx0 + cageW * 0.72f, y0 + 25f, t, peck, c * 0.5f + k * 2f, 0.85f)
        }
        // suw turbasy
        drawLine(WATER, Offset(x0, y0 + 2f), Offset(x0 + w, y0 + 2f), 1.5f)
        if (sim.valve && sim.tank > 0.0) {
            val dn = (w / 10f).toInt()
            for (n in 0 until dn) {
                val dx = x0 + 5f + n * (w / dn)
                val dy = (t * 12f + n * 1.7f + k * 3f) % 10f
                drawCircle(WATER, 0.9f, Offset(dx, y0 + 4f + dy))
            }
        }
        // çelek
        for (i in 0 until SEGS) {
            drawRect(lerp(FLOOR, FEED, sim.trough[i]), Offset(x0 + i * segW, y0 + 28.5f), Size(segW + 0.3f, 3.5f))
        }
    }

    // arabaçy
    val cxp = x0 + sim.cx * w
    val drop = Path().apply { moveTo(cxp - 11f, 36f); lineTo(cxp + 11f, 36f); lineTo(cxp + 6f, 56f); lineTo(cxp - 6f, 56f); close() }
    drawPath(drop, ORANGE)
    val fill = (sim.hopper / sim.hopperCap).toFloat().coerceIn(0f, 1f)
    if (fill > 0f) drawRect(FEED, Offset(cxp - 8f, 54f - 16f * fill), Size(16f, 16f * fill))
    drawCircle(Color(0xFF2A2542), 3f, Offset(cxp - 7f, 58f))
    drawCircle(Color(0xFF2A2542), 3f, Offset(cxp + 7f, 58f))
    drawLine(ORANGE.copy(alpha = 0.6f), Offset(cxp, 56f), Offset(cxp, 62f + 3 * 38f + 30f), 1.2f)
    if (sim.cState == 1 && !sim.empty) {
        for (a in 0 until 6) {
            val y = 60f + (t * 70f + a * 29f) % 170f
            drawCircle(FEED, 1.4f, Offset(cxp + (a % 2) * 2f - 1f, y))
        }
    }
}

private fun DrawScope.drawPlan(sim: Sim, vw: Float) {
    val t = sim.time
    val x0 = 70f
    val w = vw - 98f
    drawRect(WALL, Offset(0f, 14f), Size(vw, 208f))
    val rows = sim.rows
    val rh = 196f / rows
    val ang = t * 360f * (0.3f + sim.fan.toFloat() * 2f)
    val dots = (w / 13f).toInt()
    for (i in 0 until rows) {
        val y = 20f + i * rh
        val bh = rh - 8f
        drawRoundRect(FLOOR, Offset(x0, y), Size(w, bh), CornerRadius(4f, 4f))
        for (j in 0 until dots) {
            drawCircle(Color.White, 1.8f, Offset(x0 + 8f + j * 13f, y + bh * 0.22f))
            drawCircle(Color.White, 1.8f, Offset(x0 + 8f + j * 13f, y + bh * 0.78f))
        }
        for (j in 0 until SEGS) {
            drawRect(lerp(METAL, FEED, sim.trough[j]), Offset(x0 + j * w / SEGS, y + bh / 2f - 2f), Size(w / SEGS + 0.3f, 4f))
        }
        val cxp = x0 + sim.cx * w
        drawRoundRect(ORANGE, Offset(cxp - 4f, y + 1f), Size(8f, bh - 2f), CornerRadius(2f, 2f))
        drawRoundRect(METAL, Offset(48f, y + 2f), Size(20f, bh - 4f), CornerRadius(3f, 3f))
        fanBlades(vw - 14f, y + bh / 2f, min(9f, bh / 2f - 1f), ang)
    }
    // silo (ýokardan)
    val sf = (sim.silo / sim.siloCap).toFloat().coerceIn(0f, 1f)
    drawCircle(METAL, 20f, Offset(24f, 60f))
    drawCircle(FEED, 18f * sf, Offset(24f, 60f))
    drawCircle(STEEL, 20f, Offset(24f, 60f), style = Stroke(1.5f))
    // suw tanky
    val wf = (sim.tank / sim.tankCap).toFloat().coerceIn(0f, 1f)
    drawRoundRect(METAL, Offset(6f, 130f), Size(40f, 70f), CornerRadius(6f, 6f))
    drawRect(WATER, Offset(8f, 198f - 66f * wf), Size(36f, 66f * wf))
    drawRoundRect(STEEL, Offset(6f, 130f), Size(40f, 70f), CornerRadius(6f, 6f), style = Stroke(1.5f))
    // suw liniýasy
    for (i in 0 until rows) {
        val y = 20f + i * rh + (rh - 8f) / 2f
        drawLine(WATER.copy(alpha = 0.5f), Offset(46f, 165f), Offset(52f, y), 1f)
    }
}
