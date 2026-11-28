package com.kemal.goldenhorn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch

@Composable
private fun SearchBar(value: String, onValue: (String) -> Unit, placeholder: String, numeric: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().bioCard(12.dp).padding(12.dp)
    ) {
        Icon(sf("magnifyingglass"), null, tint = C.mutedG, modifier = Modifier.size(18.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(placeholder, color = C.mutedG, fontSize = 15.sp)
            BasicTextField(
                value = value, onValueChange = onValue,
                singleLine = true,
                textStyle = TextStyle(color = C.cream, fontSize = 15.sp),
                cursorBrush = SolidColor(C.honey),
                keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty())
            Icon(sf("xmark.circle.fill"), null, tint = C.mutedG,
                modifier = Modifier.size(18.dp).clickable { onValue("") })
    }
}

@Composable
fun TeamScreen(store: Store) {
    LangManager.isTurkish
    var search by remember { mutableStateOf("") }
    val filtered = if (search.isBlank()) store.members
    else store.members.filter { it.name.contains(search, ignoreCase = true) }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.padding(horizontal = 20.dp, vertical = 0.dp).padding(top = 60.dp, bottom = 12.dp)) {
            SearchBar(search, { search = it }, LangManager.t("Üye ara...", "Search..."))
        }
        Text("${filtered.size} ${LangManager.t("üye", "members")}",
            color = C.mutedG, fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Center)

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            items(filtered) { m ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().bioCard(14.dp, C.honey.copy(alpha = 0.12f))
                        .padding(vertical = 14.dp, horizontal = 8.dp)
                ) {
                    HexBadge(hexSize = 56.dp, hexAlpha = 0.1f) { Text(m.emoji, fontSize = 24.sp) }
                    Text(m.name, color = C.cream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center, maxLines = 2)
                    Text(m.role(), color = C.mutedG, fontSize = 10.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun TeamSelectorBar(store: Store) {
    LangManager.isTurkish
    var show by remember { mutableStateOf(false) }
    val team = TeamManager.selectedTeam

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().bioCard(12.dp, C.honey.copy(alpha = 0.2f))
            .clickable { show = true }.padding(12.dp)
    ) {
        Box(contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(50)).background(C.honey.copy(alpha = 0.15f))) {
            Text("#", color = C.honey, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
        Column(Modifier.weight(1f)) {
            Text("${team.teamNumber} · ${team.name}", color = C.cream, fontSize = 14.sp,
                fontWeight = FontWeight.Bold, maxLines = 1)
            Text(LangManager.t("Takım değiştir / ara", "Change / search team"), color = C.mutedG, fontSize = 11.sp)
        }
        Icon(sf("chevron.down"), null, tint = C.honey, modifier = Modifier.size(12.dp))
    }

    if (show) TeamDiscoveryDialog(store) { show = false }
}

@Composable
private fun TeamDiscoveryDialog(store: Store, onClose: () -> Unit) {
    LangManager.isTurkish
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<FtcTeam?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(C.bark).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(LangManager.t("Takım Keşfet", "Discover Teams"), color = C.cream,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(LangManager.t("Kapat", "Close"), color = C.honey, fontSize = 14.sp,
                    modifier = Modifier.clickable { onClose() })
            }

            SectionLabel(LangManager.t("Takım Numarası ile Ara", "Search by Team Number"))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().bioCard(12.dp).padding(12.dp)) {
                Icon(sf("magnifyingglass"), null, tint = C.mutedG, modifier = Modifier.size(18.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text(LangManager.t("Örn: 25039", "e.g. 25039"), color = C.mutedG, fontSize = 15.sp)
                    BasicTextField(query, { query = it }, singleLine = true,
                        textStyle = TextStyle(color = C.cream, fontSize = 15.sp), cursorBrush = SolidColor(C.honey),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth())
                }
                Text(LangManager.t("Ara", "Search"), color = C.bark, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(C.honey)
                        .clickable {
                            val num = query.toIntOrNull()
                            if (num == null) { error = LangManager.t("Geçerli bir numara gir", "Enter a valid number"); return@clickable }
                            searching = true; error = null; result = null
                            scope.launch {
                                try {
                                    result = FtcApi.searchTeam(num)
                                    if (result == null) error = LangManager.t("Takım bulunamadı", "Team not found")
                                } catch (e: Exception) { error = e.message }
                                searching = false
                            }
                        }.padding(horizontal = 14.dp, vertical = 7.dp))
            }

            if (searching) CircularProgressIndicator(color = C.honey, modifier = Modifier.size(24.dp))
            error?.let { Text(it, color = C.bloodO, fontSize = 13.sp) }

            result?.let { t ->
                val following = TeamManager.followedTeams.any { it.teamNumber == t.teamNumber }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().bioCard(14.dp, C.leaf.copy(alpha = 0.3f)).padding(14.dp)) {
                    HexBadge(hexSize = 44.dp, hexAlpha = 0.15f) {
                        Text("${t.teamNumber}", color = C.honey, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(t.displayName, color = C.cream, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        if (t.location.isNotEmpty()) Text(t.location, color = C.mutedG, fontSize = 12.sp)
                    }
                    Text(if (following) LangManager.t("Seç", "Select") else LangManager.t("Takip Et", "Follow"),
                        color = C.bark, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(C.leaf)
                            .clickable {
                                val ft = FollowedTeam(t.teamNumber, t.displayName, t.location)
                                if (following) TeamManager.select(ft) else TeamManager.follow(ft)
                                onClose()
                            }.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }

            SectionLabel(LangManager.t("Takip Ettiklerim", "My Teams") + " (${TeamManager.followedTeams.size})")
            TeamManager.followedTeams.forEach { ft ->
                val selected = TeamManager.selectedTeam.teamNumber == ft.teamNumber
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().bioCard(12.dp, C.honey.copy(alpha = 0.1f)).padding(12.dp)) {
                    Box(contentAlignment = Alignment.Center,
                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(50))
                            .background(if (selected) C.honey.copy(alpha = 0.2f) else C.bgCard)) {
                        Text("#", color = C.honey, fontSize = 14.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${ft.teamNumber} · ${ft.name}", color = C.cream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        if (ft.location.isNotBlank()) Text(ft.location, color = C.mutedG, fontSize = 11.sp)
                    }
                    if (selected) Icon(sf("checkmark.circle.fill"), null, tint = C.leaf, modifier = Modifier.size(20.dp))
                    else Text(LangManager.t("Seç", "Select"), color = C.honey, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { TeamManager.select(ft); onClose() })
                    if (TeamManager.followedTeams.size > 1 && ft.teamNumber != Config.DEFAULT_TEAM_NUMBER)
                        Icon(sf("xmark.circle"), null, tint = C.mutedG,
                            modifier = Modifier.size(16.dp).clickable { TeamManager.unfollow(ft) })
                }
            }
        }
    }
}
