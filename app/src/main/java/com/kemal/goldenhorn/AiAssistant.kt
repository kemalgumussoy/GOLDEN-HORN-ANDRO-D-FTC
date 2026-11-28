package com.kemal.goldenhorn

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// AI asistanı, ilk FTC Türkiye yarışmasına kadar kilitli:
// 5 Aralık 2026, 00:00 (İstanbul) — 1. Hisar Turnuvası
const val AI_UNLOCK_MS = 1796418000000L

object AiService {
    private fun post(path: String, bodyJson: String): String {
        val conn = URL("${Config.SUPABASE_URL}/functions/v1/$path").openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("apikey", Config.SUPABASE_ANON_KEY)
        conn.setRequestProperty("Authorization", "Bearer ${Config.SUPABASE_ANON_KEY}")
        conn.doOutput = true
        conn.connectTimeout = 60000
        conn.readTimeout = 120000
        conn.outputStream.use { it.write(bodyJson.toByteArray(Charsets.UTF_8)) }
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        return stream.bufferedReader().use { it.readText() }
    }

    suspend fun ask(question: String): String = withContext(Dispatchers.IO) {
        try {
            val resp = post("ftc-ai", JSONObject().put("question", question).toString())
            val j = JSONObject(resp)
            j.optString("answer", j.optString("error", "Boş cevap"))
        } catch (e: Exception) { "Hata: ${e.message}" }
    }

    suspend fun syncManual(): String = withContext(Dispatchers.IO) {
        try {
            val resp = post("ftc-manual-sync", "{}")
            val j = JSONObject(resp)
            if (j.optBoolean("ok")) "Game manual yüklendi (${j.optInt("chars")} karakter)"
            else "Hata: ${j.optString("error", resp)}"
        } catch (e: Exception) { "Hata: ${e.message}" }
    }
}

@Composable
fun AiScreen() {
    LangManager.isTurkish
    if (System.currentTimeMillis() < AI_UNLOCK_MS) { AiLockedView(); return }

    val scope = rememberCoroutineScope()
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val examples = listOf(
        LangManager.t("Otonom periyot kaç saniye?", "How long is the autonomous period?"),
        LangManager.t("Robot boyut sınırı nedir?", "What is the robot size limit?"),
        LangManager.t("Pollen nasıl skorlanır?", "How is a pollen scored?")
    )

    fun send(q: String) {
        if (q.isBlank() || loading) return
        loading = true; answer = null
        scope.launch { answer = AiService.ask(q); loading = false }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 60.dp)
        ) {
            HexBadge(hexSize = 72.dp, hexAlpha = 0.12f) {
                Icon(sf("brain"), null, tint = C.honey, modifier = Modifier.size(30.dp))
            }
            Text(LangManager.t("AI Asistan", "AI Assistant"), color = C.honey, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(LangManager.t("Yalnızca BIOBUZZ Game Manual'a dayalı cevaplar", "Answers based only on the BIOBUZZ Game Manual"),
                color = C.mutedG, fontSize = 12.sp, textAlign = TextAlign.Center)
        }

        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().bioCard(14.dp).padding(14.dp)
            ) {
                Box(Modifier.weight(1f)) {
                    if (question.isEmpty())
                        Text(LangManager.t("Game manual hakkında sor...", "Ask about the game manual..."),
                            color = C.mutedG, fontSize = 15.sp)
                    BasicTextField(
                        value = question, onValueChange = { question = it },
                        textStyle = TextStyle(color = C.cream, fontSize = 15.sp),
                        cursorBrush = SolidColor(C.honey), modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Text(
                if (loading) LangManager.t("Düşünüyor...", "Thinking...") else LangManager.t("Sor", "Ask"),
                color = C.bark, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (loading) C.mutedG else C.honey)
                    .clickable(enabled = !loading) { send(question) }.padding(vertical = 14.dp)
            )

            if (answer == null && !loading) {
                SectionLabel(LangManager.t("Örnek sorular", "Example questions"))
                examples.forEach { ex ->
                    Text("• $ex", color = C.mutedG, fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .clickable { question = ex; send(ex) }.padding(vertical = 4.dp))
                }
            }
        }

        if (loading) Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = C.honey)
        }

        answer?.let { a ->
            Column(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().bioCard(16.dp, C.leaf.copy(alpha = 0.3f)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(sf("brain"), null, tint = C.leaf, modifier = Modifier.size(16.dp))
                    SectionLabel(LangManager.t("Cevap", "Answer"))
                }
                Text(a, color = C.cream, fontSize = 14.sp, lineHeight = 21.sp)
                Text(LangManager.t("Kaynak: FTC Competition Manual · AI üretimi, doğrulayın.",
                    "Source: FTC Competition Manual · AI-generated, please verify."),
                    color = C.mutedG, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun AiLockedView() {
    LangManager.isTurkish
    val daysLeft = ((AI_UNLOCK_MS - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0)
    Column(
        Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HexBadge(hexSize = 96.dp, hexAlpha = 0.12f) {
            Icon(sf("lock.fill"), null, tint = C.honey, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(LangManager.t("AI Asistan", "AI Assistant"), color = C.honey, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text(
            LangManager.t("İlk FTC Türkiye yarışmasında açılacak", "Unlocks at the first FTC Turkey event"),
            color = C.cream, fontSize = 15.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Column(
            Modifier.fillMaxWidth().bioCard(16.dp, C.honey.copy(alpha = 0.2f)).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("🗓️  5 Aralık 2026", color = C.cream, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("🏆  1. Hisar Turnuvası · İstanbul", color = C.mutedG, fontSize = 13.sp)
            Text(LangManager.t("⏳ $daysLeft gün kaldı", "⏳ $daysLeft days left"),
                color = C.honey, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
