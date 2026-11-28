package com.kemal.goldenhorn

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AdminScreen(store: Store) {
    var unlocked by remember { mutableStateOf(false) }
    if (unlocked) AdminDashboard(store) else LoginView { unlocked = true }
}

@Composable
private fun LoginView(onUnlock: () -> Unit) {
    LangManager.isTurkish
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HexBadge(hexSize = 92.dp, hexAlpha = 0.12f) {
                Icon(sf("lock.shield.fill"), null, tint = C.honey, modifier = Modifier.size(34.dp))
            }
            Text(LangManager.t("Takım Girişi", "Team Login"), color = C.honey, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Text(LangManager.t("Yalnızca takım üyeleri", "Only team members"), color = C.mutedG, fontSize = 14.sp)
        }
        Spacer(Modifier.height(40.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset { IntOffset(shake.value.roundToInt(), 0) }.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)).background(C.bgCard)
                    .border(1.dp, if (showError) C.bloodO.copy(alpha = 0.7f) else C.honey.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Box(Modifier.weight(1f)) {
                    if (password.isEmpty()) Text(LangManager.t("Şifre", "Password"), color = C.mutedG, fontSize = 16.sp)
                    BasicTextField(password, { password = it; showError = false }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        textStyle = TextStyle(color = C.cream, fontSize = 16.sp), cursorBrush = SolidColor(C.honey),
                        modifier = Modifier.fillMaxWidth())
                }
            }
            if (showError) Text(LangManager.t("Yanlış şifre", "Wrong password"), color = C.bloodO, fontSize = 13.sp)
            Text(LangManager.t("Giriş Yap", "Login"), color = C.bark, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.honey)
                    .clickable {
                        if (password == Config.TEAM_PASSWORD) onUnlock()
                        else {
                            showError = true
                            scope.launch {
                                repeat(6) { shake.animateTo(if (it % 2 == 0) 10f else -10f,
                                    androidx.compose.animation.core.tween(60)) }
                                shake.animateTo(0f, androidx.compose.animation.core.tween(60))
                            }
                        }
                    }.padding(vertical = 16.dp))
            Box(Modifier.align(Alignment.CenterHorizontally)) { LangToggle() }
        }
    }
}

private enum class Sheet { MEMBER, PROJECT, TECH, ANNOUNCEMENT, MATCH }

@Composable
private fun AdminDashboard(store: Store) {
    LangManager.isTurkish
    val scope = rememberCoroutineScope()
    var sheet by remember { mutableStateOf<Sheet?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        PageHeader(LangManager.t("Yönetim", "Admin"), LangManager.t("Takım Paneli", "Team Panel"))

        // AI · Game Manual yükleme
        var manualStatus by remember { mutableStateOf<String?>(null) }
        var manualSyncing by remember { mutableStateOf(false) }
        Column(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().bioCard(14.dp).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionLabel("AI · Game Manual")
            Text(LangManager.t("Resmi FTC game manual'ını çekip AI asistanına yükler.",
                "Fetches the official FTC game manual for the AI assistant."), color = C.mutedG, fontSize = 12.sp)
            Text(
                if (manualSyncing) LangManager.t("Yükleniyor...", "Loading...")
                else LangManager.t("Game Manual'ı Yükle / Güncelle", "Load / Update Game Manual"),
                color = C.bark, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (manualSyncing) C.mutedG else C.leaf)
                    .clickable(enabled = !manualSyncing) {
                        manualSyncing = true; manualStatus = null
                        scope.launch { manualStatus = AiService.syncManual(); manualSyncing = false }
                    }.padding(vertical = 12.dp)
            )
            manualStatus?.let { Text(it, color = C.leaf, fontSize = 12.sp) }
        }

        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) { AddButton("person.badge.plus", LangManager.t("Üye Ekle", "Add Member"), C.honey) { sheet = Sheet.MEMBER } }
                Box(Modifier.weight(1f)) { AddButton("leaf.fill", LangManager.t("Proje Ekle", "Add Project"), C.leaf) { sheet = Sheet.PROJECT } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) { AddButton("flag.checkered", LangManager.t("Maç Sonucu", "Match Result"), C.amber) { sheet = Sheet.MATCH } }
                Box(Modifier.weight(1f)) { AddButton("megaphone.fill", LangManager.t("Duyuru", "Announcement"), C.bloodO) { sheet = Sheet.ANNOUNCEMENT } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) { AddButton("wrench.and.screwdriver.fill", LangManager.t("Teknik Not", "Tech Note"), C.mutedG) { sheet = Sheet.TECH } }
                Box(Modifier.weight(1f)) {}
            }
        }

        AdminSection(LangManager.t("Maç Sonuçları", "Match Results") + " (${store.matchResults.size})") {
            store.matchResults.reversed().forEach { m ->
                AdminRow("${m.emoji()} ${LangManager.t("Maç", "Match")} #${m.match_number} vs ${m.opponent}", "${m.our_score} - ${m.opponent_score}") {
                    scope.launch { runCatching { store.deleteRow("match_results", m.id) } }
                }
            }
        }
        AdminSection(LangManager.t("Üyeler", "Members") + " (${store.members.size})") {
            store.members.forEach { m -> AdminRow("${m.emoji}  ${m.name}", m.role()) { scope.launch { runCatching { store.deleteRow("members", m.id) } } } }
        }
        AdminSection(LangManager.t("Projeler", "Projects") + " (${store.projects.size})") {
            store.projects.forEach { p -> AdminRow(p.title, p.tags.joinToString(" · ")) { scope.launch { runCatching { store.deleteRow("projects", p.id) } } } }
        }
        AdminSection(LangManager.t("Teknik Notlar", "Tech Notes") + " (${store.techNotes.size})") {
            store.techNotes.forEach { t -> AdminRow("${t.subsystem} · ${t.key}", t.value) { scope.launch { runCatching { store.deleteRow("tech_notes", t.id) } } } }
        }
        AdminSection(LangManager.t("Duyurular", "Announcements") + " (${store.announcements.size})") {
            store.announcements.forEach { a -> AdminRow((if (a.pinned) "📌 " else "") + a.title(), a.body()) { scope.launch { runCatching { store.deleteRow("announcements", a.id) } } } }
        }
        Spacer(Modifier.height(100.dp))
    }

    when (sheet) {
        Sheet.MEMBER -> AddMemberDialog(store) { sheet = null }
        Sheet.PROJECT -> AddProjectDialog(store) { sheet = null }
        Sheet.TECH -> AddTechNoteDialog(store) { sheet = null }
        Sheet.ANNOUNCEMENT -> AddAnnouncementDialog(store) { sheet = null }
        Sheet.MATCH -> AddMatchDialog(store) { sheet = null }
        null -> {}
    }
}

@Composable
private fun AdminSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(title)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

// ---- Ortak diyalog kabuğu ----
@Composable
private fun SheetShell(title: String, saving: Boolean, onClose: () -> Unit, onSave: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    LangManager.isTurkish
    Dialog(onDismissRequest = onClose) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(C.bark)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().background(C.bgCard).padding(16.dp)) {
                Text(LangManager.t("İptal", "Cancel"), color = C.mutedG, fontSize = 14.sp, modifier = Modifier.clickable { onClose() })
                Text(title, color = C.cream, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                if (saving) CircularProgressIndicator(color = C.honey, modifier = Modifier.size(20.dp))
                else Text(LangManager.t("Kaydet", "Save"), color = C.honey, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onSave() })
            }
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(20.dp).heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp), content = content
            )
        }
    }
}

@Composable
private fun FieldRow(label: String, value: String, onValue: (String) -> Unit, placeholder: String, numeric: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(label)
        Box(Modifier.fillMaxWidth().bioCard(12.dp).padding(14.dp)) {
            if (value.isEmpty()) Text(placeholder, color = C.mutedG, fontSize = 15.sp)
            BasicTextField(value, onValue, singleLine = !label.contains("Not") && !label.contains("İçerik") && !label.contains("Açıklama") && !label.contains("Description") && !label.contains("Content"),
                textStyle = TextStyle(color = C.cream, fontSize = 15.sp), cursorBrush = SolidColor(C.honey),
                keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
                modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun AddMemberDialog(store: Store, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var roleTr by remember { mutableStateOf("Takım Üyesi") }
    var roleEn by remember { mutableStateOf("Team Member") }
    var emoji by remember { mutableStateOf("🐝") }
    var saving by remember { mutableStateOf(false) }
    val emojis = listOf("🐝","🌿","🍃","🌸","🌻","🐛","🦋","🌱","🍯","🌳","🐞","🌼","⚙️","🔧","💻","🤖","🔬")
    SheetShell(LangManager.t("Yeni Üye", "New Member"), saving, onClose, {
        if (name.isBlank()) return@SheetShell
        saving = true
        scope.launch { runCatching { store.addMember(NewMember(name, roleTr, roleEn, emoji)) }; onClose() }
    }) {
        FieldRow(LangManager.t("Ad Soyad", "Full Name"), name, { name = it }, "Ali Özgür")
        FieldRow("Rol (TR)", roleTr, { roleTr = it }, "Takım Üyesi")
        FieldRow("Role (EN)", roleEn, { roleEn = it }, "Team Member")
        SectionLabel("Emoji")
        LazyVerticalGrid(columns = GridCells.Fixed(6), modifier = Modifier.height(120.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(emojis) { e ->
                Box(contentAlignment = Alignment.Center,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .background(if (emoji == e) C.honey.copy(alpha = 0.2f) else C.bgCard)
                        .border(1.5.dp, if (emoji == e) C.honey else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { emoji = e }.padding(8.dp)) {
                    Text(e, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun AddProjectDialog(store: Store, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var dTr by remember { mutableStateOf("") }
    var dEn by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    SheetShell(LangManager.t("Yeni Proje", "New Project"), saving, onClose, {
        if (title.isBlank()) return@SheetShell
        saving = true
        val tl = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        scope.launch { runCatching { store.addProject(NewProject(title, dTr, dEn, "leaf.fill", "#FAC81A", tl)) }; onClose() }
    }) {
        FieldRow(LangManager.t("Başlık", "Title"), title, { title = it }, LangManager.t("Proje adı", "Project name"))
        FieldRow("Açıklama (TR)", dTr, { dTr = it }, "Türkçe...")
        FieldRow("Description (EN)", dEn, { dEn = it }, "English...")
        FieldRow(LangManager.t("Etiketler", "Tags"), tags, { tags = it }, "AI, FTC, BIOBUZZ")
    }
}

@Composable
private fun AddTechNoteDialog(store: Store, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val subs = listOf("Chassis / Şase", "Intake", "Shooter", "Software / Yazılım", "General / Genel")
    var sub by remember { mutableStateOf(subs[0]) }
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    SheetShell(LangManager.t("Teknik Not", "Tech Note"), saving, onClose, {
        if (key.isBlank() || value.isBlank()) return@SheetShell
        saving = true
        scope.launch { runCatching { store.addTechNote(NewTechNote(sub, key, value)) }; onClose() }
    }) {
        SectionLabel("Subsystem")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            subs.forEach { opt ->
                val on = sub == opt
                Text(opt, color = if (on) C.bark else C.cream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(if (on) C.honey else C.bgCard)
                        .clickable { sub = opt }.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
        FieldRow(LangManager.t("Alan", "Field"), key, { key = it }, "Motor Torque")
        FieldRow(LangManager.t("Değer", "Value"), value, { value = it }, "0.144 Nm")
    }
}

@Composable
private fun AddAnnouncementDialog(store: Store, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var tTr by remember { mutableStateOf("") }
    var tEn by remember { mutableStateOf("") }
    var bTr by remember { mutableStateOf("") }
    var bEn by remember { mutableStateOf("") }
    var pinned by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    SheetShell(LangManager.t("Yeni Duyuru", "New Announcement"), saving, onClose, {
        if (tTr.isBlank() || tEn.isBlank()) return@SheetShell
        saving = true
        scope.launch { runCatching { store.addAnnouncement(NewAnnouncement(tTr, tEn, bTr, bEn, pinned)) }; onClose() }
    }) {
        FieldRow("Başlık (TR)", tTr, { tTr = it }, "Türkçe başlık")
        FieldRow("Title (EN)", tEn, { tEn = it }, "English title")
        FieldRow("İçerik (TR)", bTr, { bTr = it }, "Türkçe metin...")
        FieldRow("Content (EN)", bEn, { bEn = it }, "English text...")
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().bioCard(12.dp).padding(14.dp)) {
            Text(LangManager.t("Sabitle", "Pin"), color = C.cream, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Switch(checked = pinned, onCheckedChange = { pinned = it },
                colors = SwitchDefaults.colors(checkedTrackColor = C.honey, checkedThumbColor = C.cream))
        }
    }
}

@Composable
private fun AddMatchDialog(store: Store, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var matchNum by remember { mutableStateOf("") }
    var eventTr by remember { mutableStateOf("") }
    var eventEn by remember { mutableStateOf("") }
    var opponent by remember { mutableStateOf("") }
    var ourScore by remember { mutableStateOf("") }
    var oppScore by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("win") }
    var autoP by remember { mutableStateOf("") }
    var teleopP by remember { mutableStateOf("") }
    var endgameP by remember { mutableStateOf("") }
    var penaltyP by remember { mutableStateOf("") }
    var notesTr by remember { mutableStateOf("") }
    var notesEn by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val results = listOf("win" to "🏆 Galibiyet", "loss" to "💪 Yenilgi", "tie" to "🤝 Beraberlik")

    SheetShell(LangManager.t("Maç Sonucu", "Match Result"), saving, onClose, {
        val mNum = matchNum.toIntOrNull() ?: return@SheetShell
        val our = ourScore.toIntOrNull() ?: return@SheetShell
        val opp = oppScore.toIntOrNull() ?: return@SheetShell
        saving = true
        scope.launch {
            runCatching {
                store.addMatchResult(NewMatchResult(mNum, eventTr, eventEn, opponent, our, opp, result,
                    autoP.toIntOrNull() ?: 0, teleopP.toIntOrNull() ?: 0, endgameP.toIntOrNull() ?: 0, penaltyP.toIntOrNull() ?: 0, notesTr, notesEn))
            }; onClose()
        }
    }) {
        FieldRow(LangManager.t("Maç Numarası", "Match Number"), matchNum, { matchNum = it }, "1", numeric = true)
        FieldRow(LangManager.t("Etkinlik (TR)", "Event (TR)"), eventTr, { eventTr = it }, "FTC Türkiye")
        FieldRow(LangManager.t("Etkinlik (EN)", "Event (EN)"), eventEn, { eventEn = it }, "FTC Turkey")
        FieldRow(LangManager.t("Rakip Takım", "Opponent"), opponent, { opponent = it }, "12345")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f)) { FieldRow(LangManager.t("Bizim", "Our Score"), ourScore, { ourScore = it }, "0", numeric = true) }
            Box(Modifier.weight(1f)) { FieldRow(LangManager.t("Rakip", "Opp."), oppScore, { oppScore = it }, "0", numeric = true) }
        }
        SectionLabel(LangManager.t("Sonuç", "Result"))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            results.forEach { (k, lbl) ->
                val on = result == k
                Text(lbl, color = if (on) C.bark else C.cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(if (on) C.honey else C.bgCard)
                        .clickable { result = k }.padding(horizontal = 12.dp, vertical = 10.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { FieldRow(LangManager.t("Otonom", "Auto"), autoP, { autoP = it }, "0", numeric = true) }
            Box(Modifier.weight(1f)) { FieldRow("Teleop", teleopP, { teleopP = it }, "0", numeric = true) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { FieldRow("Endgame", endgameP, { endgameP = it }, "0", numeric = true) }
            Box(Modifier.weight(1f)) { FieldRow(LangManager.t("Penaltı", "Penalty"), penaltyP, { penaltyP = it }, "0", numeric = true) }
        }
        FieldRow(LangManager.t("Notlar (TR)", "Notes (TR)"), notesTr, { notesTr = it }, "Maç notu...")
        FieldRow(LangManager.t("Notlar (EN)", "Notes (EN)"), notesEn, { notesEn = it }, "Match notes...")
    }
}
