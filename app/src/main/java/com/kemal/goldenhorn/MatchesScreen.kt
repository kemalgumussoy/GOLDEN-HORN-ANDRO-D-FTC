package com.kemal.goldenhorn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun MatchesScreen(store: Store) {
    LangManager.isTurkish
    var filter by remember { mutableStateOf("all") }
    val teamMatches = store.teamMatches
    val displayed = if (filter == "all") teamMatches else teamMatches.filter { it.result == filter }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 60.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(LangManager.t("Maçlar", "Matches"), color = C.honey, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text(
                    LangManager.t(
                        "${teamMatches.size} maç · ${store.wins}G ${store.losses}Y ${store.ties}B",
                        "${teamMatches.size} matches · ${store.wins}W ${store.losses}L ${store.ties}T"
                    ),
                    color = C.mutedG, fontSize = 13.sp
                )
            }
            FtcSyncButton(store)
        }

        Box(Modifier.padding(horizontal = 20.dp)) { TeamSelectorBar(store) }

        // Performans
        if (teamMatches.isNotEmpty()) {
            Column(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().bioCard(16.dp, C.honey.copy(alpha = 0.12f)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionLabel(LangManager.t("Performans", "Performance"))
                BarChart(
                    listOf(
                        Triple(LangManager.t("Galibiyet", "Wins"), store.wins, C.leaf),
                        Triple(LangManager.t("Yenilgi", "Losses"), store.losses, C.bloodO),
                        Triple(LangManager.t("Beraberlik", "Ties"), store.ties, C.honey)
                    ),
                    Modifier.fillMaxWidth().height(120.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat(LangManager.t("Toplam", "Total"), "${store.totalPoints}")
                    MiniStat(LangManager.t("Ort.", "Avg"), "%.1f".format(store.avgScore))
                    MiniStat(LangManager.t("En Yüksek", "Best"), "${teamMatches.maxOfOrNull { it.our_score } ?: 0}")
                    MiniStat(LangManager.t("En Düşük", "Worst"), "${teamMatches.minOfOrNull { it.our_score } ?: 0}")
                }
            }
        }

        // Filtre çipleri
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "all" to LangManager.t("Tümü", "All"),
                "win" to LangManager.t("Galibiyet", "Wins"),
                "loss" to LangManager.t("Yenilgi", "Losses"),
                "tie" to LangManager.t("Beraberlik", "Ties")
            ).forEach { (key, lbl) ->
                val on = filter == key
                Text(lbl, color = if (on) C.bark else C.cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .background(if (on) C.honey else C.bgCard)
                        .clickable { filter = key }.padding(horizontal = 16.dp, vertical = 8.dp))
            }
        }

        if (displayed.isEmpty()) {
            EmptyState("flag.checkered", LangManager.t("Maç sonucu yok", "No match results"))
        } else {
            displayed.forEach { m -> Box(Modifier.padding(horizontal = 20.dp)) { MatchCard(m) } }
        }
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun MatchCard(match: MatchResult) {
    LangManager.isTurkish
    var expanded by remember { mutableStateOf(false) }
    val rc = match.resultColor()
    Column(Modifier.fillMaxWidth().bioCard(16.dp, rc.copy(alpha = 0.2f))) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.clickable { expanded = !expanded }.padding(14.dp)
        ) {
            Box(contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(rc.copy(alpha = 0.15f))) {
                Text(match.emoji(), fontSize = 24.sp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(LangManager.t("Maç #${match.match_number}", "Match #${match.match_number}"),
                    color = C.cream, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(match.opponent, color = C.mutedG, fontSize = 12.sp)
                if (match.eventName().isNotEmpty())
                    Text(match.eventName(), color = C.mutedG.copy(alpha = 0.7f), fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${match.our_score}", color = rc, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Text("-", color = C.mutedG, fontSize = 16.sp)
                    Text("${match.opponent_score}", color = C.mutedG, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                Text(match.resultLabel(), color = rc, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Icon(sf(if (expanded) "chevron.up" else "chevron.down"), null, tint = C.mutedG, modifier = Modifier.size(12.dp))
        }
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(color = C.honey.copy(alpha = 0.12f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PointBadge(LangManager.t("Otonom", "Auto"), match.auto_points, C.leaf)
                    PointBadge("Teleop", match.teleop_points, C.honey)
                    PointBadge("Endgame", match.endgame_points, C.amber)
                    PointBadge(LangManager.t("Penaltı", "Penalty"), match.penalty_points, C.bloodO)
                }
                if (match.notes().isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(sf("note.text"), null, tint = C.mutedG, modifier = Modifier.size(12.dp))
                        Text(match.notes(), color = C.mutedG, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FtcSyncButton(store: Store) {
    LangManager.isTurkish
    val scope = rememberCoroutineScope()
    var syncing by remember { mutableStateOf(false) }
    var dialogMsg by remember { mutableStateOf<String?>(null) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(C.honey)
            .clickable(enabled = !syncing) {
                syncing = true
                scope.launch {
                    val (added, err) = store.syncFromFtc(TeamManager.selectedTeam.teamNumber)
                    syncing = false
                    dialogMsg = when {
                        err != null -> LangManager.t("Hata: $err", "Error: $err")
                        added == 0 -> LangManager.t("Güncel!", "Up to date!")
                        else -> LangManager.t("$added maç eklendi! 🎉", "$added matches added! 🎉")
                    }
                }
            }.padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        if (syncing) CircularProgressIndicator(color = C.bark, strokeWidth = 2.dp, modifier = Modifier.size(13.dp))
        else Icon(sf("arrow.triangle.2.circlepath"), null, tint = C.bark, modifier = Modifier.size(13.dp))
        Text(if (syncing) LangManager.t("Çekiliyor", "Syncing") else LangManager.t("FTC'den Çek", "Sync"),
            color = C.bark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }

    dialogMsg?.let { msg ->
        AlertDialog(
            onDismissRequest = { dialogMsg = null },
            confirmButton = { TextButton(onClick = { dialogMsg = null }) { Text("OK", color = C.honey) } },
            title = { Text(LangManager.t("FTC Senkronizasyon", "FTC Sync"), color = C.cream) },
            text = { Text(msg, color = C.mutedG) },
            containerColor = C.bgCard
        )
    }
}

@Composable
private fun BarChart(data: List<Triple<String, Int, Color>>, modifier: Modifier = Modifier) {
    val max = (data.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            val n = data.size
            val gap = size.width * 0.06f
            val barW = (size.width - gap * (n + 1)) / n
            data.forEachIndexed { i, (_, value, color) ->
                val h = size.height * (value.toFloat() / max)
                val x = gap + i * (barW + gap)
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            data.forEach { (label, _, _) ->
                Text(label, color = C.mutedG, fontSize = 10.sp, modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
