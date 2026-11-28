package com.kemal.goldenhorn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private data class QQ(val q: String, val opts: List<String>, val correct: Int)

private val QUIZ = listOf(
    QQ("BIOBUZZ oyun elemanı? / BIOBUZZ game element?", listOf("Pollen (Polen)", "Artifact", "Cone", "Cube"), 0),
    QQ("BIOBUZZ hangi FIRST sezonu? / BIOBUZZ FIRST season?", listOf("AGE", "CANOPY", "DIVE", "RISE"), 1),
    QQ("Polen topu çapı? / Pollen diameter?", listOf("2.8 inch", "3.5 inch", "2.0 inch", "4.0 inch"), 0),
    QQ("FTC sahası? / FTC field?", listOf("3.6×3.6m", "4.0×4.0m", "3.0×3.0m", "5.0×5.0m"), 0),
    QQ("Teorik ivme? / Accel?", listOf("8.5 m/s²", "12.3 m/s²", "10.96 m/s²", "9.8 m/s²"), 2),
    QQ("GoldenChat AI?", listOf("Gemini", "ChatGPT", "Claude", "Llama"), 1),
    QQ("Intake RPM?", listOf("3000", "4500", "6000", "8000"), 2),
    QQ("Shooter motor?", listOf("1", "2", "3", "4"), 1),
    QQ("Sprint 2m?", listOf("0.80s", "1.05s", "1.30s", "1.50s"), 1),
    QQ("BIOBUZZ sunucusu? / Presented by?", listOf("Qualcomm", "RTX", "Google", "Apple"), 1),
)

@Composable
fun QuizScreen(store: Store) {
    LangManager.isTurkish
    var idx by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(selected) {
        if (selected != null) {
            delay(900)
            if (idx + 1 < QUIZ.size) { idx++; selected = null } else finished = true
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        PageHeader("Quiz Bowl", LangManager.t("En Yüksek: ${store.quizHighScore}/${QUIZ.size}", "High: ${store.quizHighScore}/${QUIZ.size}"))

        if (finished) {
            Column(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().bioCard(16.dp, C.honey.copy(alpha = 0.15f)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HexBadge(hexSize = 140.dp, hexAlpha = 0.12f) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$score/${QUIZ.size}", color = C.honey, fontSize = 34.sp, fontWeight = FontWeight.Black)
                        Text(LangManager.t("Puan", "Score"), color = C.mutedG, fontSize = 13.sp)
                    }
                }
                Text(
                    if (score >= 7) LangManager.t("Mükemmel! 🐝", "Excellent! 🐝") else LangManager.t("Tekrar dene! 🌿", "Try again! 🌿"),
                    color = C.cream, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                )
                ProgressBar(score.toFloat() / QUIZ.size, 14.dp)
                Text(LangManager.t("Tekrar Oyna", "Play Again"), color = C.bark, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.honey)
                        .clickable { store.saveHighScore(score); idx = 0; score = 0; selected = null; finished = false }
                        .padding(vertical = 14.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        } else {
            val cur = QUIZ[idx]
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(LangManager.t("Soru", "Q") + " ${idx + 1}/${QUIZ.size}", color = C.mutedG, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("✅ $score", color = C.honey, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                ProgressBar(idx.toFloat() / QUIZ.size, 6.dp)
            }
            Column(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().bioCard(16.dp, C.honey.copy(alpha = 0.12f)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(cur.q, color = C.cream, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    cur.opts.forEachIndexed { i, opt ->
                        val sel = selected
                        val bg = when { sel == null -> C.bark; i == cur.correct -> C.leaf.copy(alpha = 0.15f); i == sel -> C.bloodO.copy(alpha = 0.15f); else -> C.bark }
                        val border = when { sel == null -> C.honey.copy(alpha = 0.15f); i == cur.correct -> C.leaf; i == sel -> C.bloodO; else -> C.honey.copy(alpha = 0.08f) }
                        val fg = when { sel == null -> C.cream; i == cur.correct -> C.leaf; i == sel -> C.bloodO; else -> C.mutedG }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(bg)
                                .border(1.5.dp, border, RoundedCornerShape(12.dp))
                                .clickable(enabled = sel == null) { if (selected == null) { selected = i; if (i == cur.correct) score++ } }
                                .padding(14.dp)
                        ) {
                            Text(opt, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            if (sel != null) {
                                if (i == cur.correct) Icon(sf("checkmark.circle.fill"), null, tint = C.leaf, modifier = Modifier.size(18.dp))
                                else if (i == sel) Icon(sf("xmark.circle.fill"), null, tint = C.bloodO, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun ProgressBar(fraction: Float, height: androidx.compose.ui.unit.Dp) {
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(C.bgCard)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(height).clip(RoundedCornerShape(50)).background(C.honey))
    }
}
