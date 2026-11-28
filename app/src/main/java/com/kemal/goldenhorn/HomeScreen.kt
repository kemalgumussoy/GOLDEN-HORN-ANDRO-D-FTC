package com.kemal.goldenhorn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun formatTR(n: Int): String =
    n.toString().reversed().chunked(3).joinToString(".").reversed()

@Composable
fun HomeScreen(store: Store) {
    LangManager.isTurkish
    val isDefault = TeamManager.isDefaultTeam
    val team = TeamManager.selectedTeam

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // HERO
        Box(Modifier.fillMaxWidth().padding(top = 60.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                HexBadge(hexSize = 96.dp, hexAlpha = 0.12f) {
                    Icon(sf(if (isDefault) "flag.checkered" else "flag.fill"), null,
                        tint = C.honey, modifier = Modifier.size(38.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        if (isDefault) "FTC TRACKER" else team.name.uppercase(),
                        color = C.honey, fontSize = 22.sp, fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp, textAlign = TextAlign.Center
                    )
                    Text(
                        if (isDefault) LangManager.t("Dünyadaki tüm FTC takımları", "Every FTC team worldwide")
                        else LangManager.t("Takım #${team.teamNumber}", "Team #${team.teamNumber}"),
                        color = C.mutedG, fontSize = 13.sp
                    )
                }
                Text(
                    LangManager.t("Golden Horn Jr #25039 tarafından geliştirildi", "Developed by Golden Horn Jr #25039"),
                    color = C.cream.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Light
                )
            }
            Box(Modifier.align(Alignment.TopEnd).padding(end = 20.dp)) { LangToggle() }
        }

        // Takım seçici
        Box(Modifier.padding(horizontal = 20.dp)) { TeamSelectorBar(store) }

        // Disclaimer
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)).background(C.honey.copy(alpha = 0.08f))
                .border(1.dp, C.honey.copy(alpha = 0.3f), RoundedCornerShape(12.dp)).padding(13.dp)
        ) {
            Icon(sf("info.circle.fill"), null, tint = C.honey, modifier = Modifier.size(15.dp).padding(top = 1.dp))
            Text(
                LangManager.t(
                    "Bu uygulamadaki projeler, teknik bilgiler ve takım içeriği Golden Horn Jr #25039'a aittir ve bilgi paylaşımı amacıyla sunulmuştur. Maç sonuçları tüm FTC takımları için resmi FTC Events API'den gelir.",
                    "The projects, technical details and team content in this app belong to Golden Horn Jr #25039 and are shared for informational purposes. Match results for every FTC team come from the official FTC Events API."
                ),
                color = C.cream.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 17.sp
            )
        }

        // Maç özeti (seçili takım)
        if (store.teamMatches.isNotEmpty()) MatchSummaryBanner(store)

        // İstatistik grid (2 sütun)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { StatCard("${store.members.count()}", LangManager.t("Takım Üyesi", "Team Members"), "person.2.fill") }
                Box(Modifier.weight(1f)) { StatCard("${store.projects.count()}", LangManager.t("Aktif Proje", "Active Projects"), "leaf.fill") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { StatCard("${store.wins}W ${store.losses}L", LangManager.t("Maç Skoru", "Match Score"), "flag.checkered") }
                Box(Modifier.weight(1f)) { StatCard("422K", LangManager.t("STEM Fest Erişim", "STEM Fest Reach"), "megaphone.fill") }
            }
        }

        // Bütçe donut
        Column(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth()
                .bioCard(16.dp, C.honey.copy(alpha = 0.12f)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(LangManager.t("Bütçe Dağılımı", "Budget Breakdown"))
                Spacer(Modifier.weight(1f))
                Text("₺132.996", color = C.honey, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            DonutChart(store.budgetData, Modifier.fillMaxWidth().height(150.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                store.budgetData.forEach { (name, value, color) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(color))
                        Text(name, color = C.mutedG, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("₺${formatTR(value.toInt())}", color = C.cream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Sabitlenmiş duyurular
        val pinned = store.announcements.filter { it.pinned }
        if (pinned.isNotEmpty()) {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(LangManager.t("📌 Duyurular", "📌 Announcements"))
                pinned.forEach { AnnouncementCard(it) }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
fun MatchSummaryBanner(store: Store) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()
            .bioCard(16.dp, C.honey.copy(alpha = 0.15f)).padding(vertical = 16.dp)
    ) {
        summaryItem("${store.wins}", LangManager.t("Galibiyet", "Wins"), C.leaf)
        divider(); summaryItem("${store.losses}", LangManager.t("Yenilgi", "Losses"), C.bloodO)
        divider(); summaryItem("${store.ties}", LangManager.t("Beraberlik", "Ties"), C.honey)
        divider(); summaryItem("%.0f".format(store.avgScore), LangManager.t("Ort.", "Avg"), C.cream)
    }
}

@Composable
private fun RowScope.summaryItem(v: String, l: String, c: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
        Text(v, color = c, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(l, color = C.mutedG, fontSize = 11.sp)
    }
}

@Composable
private fun divider() {
    Box(Modifier.width(1.dp).height(40.dp).background(C.honey.copy(alpha = 0.2f)))
}

@Composable
fun DonutChart(data: List<Triple<String, Double, Color>>, modifier: Modifier = Modifier) {
    val total = data.sumOf { it.second }.toFloat()
    Canvas(modifier) {
        if (total <= 0f) return@Canvas
        val d = size.minDimension
        val outerR = d / 2f
        val ringWidth = outerR * (1f - 0.55f)
        val midR = outerR - ringWidth / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val topLeft = Offset(center.x - midR, center.y - midR)
        val arcSize = Size(midR * 2f, midR * 2f)
        var start = -90f
        data.forEach { (_, value, color) ->
            val sweep = (value.toFloat() / total) * 360f
            drawArc(
                color = color,
                startAngle = start + 2f,
                sweepAngle = (sweep - 4f).coerceAtLeast(0f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = ringWidth)
            )
            start += sweep
        }
    }
}
