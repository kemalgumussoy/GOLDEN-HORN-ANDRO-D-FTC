package com.kemal.goldenhorn

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sqrt

@Composable
fun TechScreen(store: Store) {
    LangManager.isTurkish
    // Mühendislik defteri ilk FTC Türkiye yarışmasına kadar kilitli (5 Aralık 2026).
    if (System.currentTimeMillis() < NOTEBOOK_UNLOCK_MS) {
        LockedView(LangManager.t("Mühendislik Defteri", "Engineering Notebook")); return
    }
    var mass by remember { mutableFloatStateOf(14f) }
    var force by remember { mutableFloatStateOf(153.5f) }
    var showCalc by remember { mutableStateOf(true) }
    val accel = force / mass
    val sprint = sqrt(4f / accel)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageHeader(LangManager.t("Teknik", "Technical"), "Technical Binder · BIOBUZZ")

        Column(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().bioCard(16.dp, C.honey.copy(alpha = 0.15f)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(LangManager.t("🔧 Sprint Hesaplayıcı", "🔧 Sprint Calculator"))
                Spacer(Modifier.weight(1f))
                Icon(sf(if (showCalc) "chevron.up" else "chevron.down"), null, tint = C.honey,
                    modifier = Modifier.size(14.dp).clickable { showCalc = !showCalc })
            }
            if (showCalc) {
                SliderRow(LangManager.t("Kütle", "Mass"), mass, 5f..25f, "kg") { mass = it }
                SliderRow(LangManager.t("İtiş Kuvveti", "Drive Force"), force, 50f..300f, "N") { force = it }
                HorizontalDivider(color = C.honey.copy(alpha = 0.2f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ResultBox(LangManager.t("İvme", "Accel."), "%.2f m/s²".format(accel), C.honey)
                    Spacer(Modifier.weight(1f))
                    ResultBox("2m Sprint", "%.2f s".format(sprint), C.leaf)
                }
            }
        }

        if (store.techNotes.isEmpty()) {
            EmptyState("cpu", LangManager.t("Teknik not yok", "No tech notes"))
        } else {
            store.groupedTechNotes.keys.sorted().forEach { sub ->
                Box(Modifier.padding(horizontal = 20.dp)) {
                    TechCard(sub, (store.groupedTechNotes[sub] ?: emptyList()).map { it.key to it.value })
                }
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, unit: String, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = C.mutedG, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text("%.1f %s".format(value, unit), color = C.honey, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range,
            colors = SliderDefaults.colors(thumbColor = C.honey, activeTrackColor = C.honey, inactiveTrackColor = C.bgCard))
    }
}

@Composable
private fun RowScope.ResultBox(label: String, value: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = C.mutedG, fontSize = 11.sp)
        Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}
