package com.kemal.goldenhorn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// SF Symbol adını en yakın Material ikona çevir
fun sf(name: String): ImageVector = when (name) {
    "leaf.fill", "leaf" -> Icons.Filled.Eco
    "person.2.fill" -> Icons.Filled.Groups
    "sparkles" -> Icons.Filled.AutoAwesome
    "flag.checkered" -> Icons.Filled.SportsScore
    "flag.fill" -> Icons.Filled.Flag
    "cpu" -> Icons.Filled.Memory
    "questionmark.circle.fill" -> Icons.Filled.Help
    "lock.fill" -> Icons.Filled.Lock
    "lock.shield.fill" -> Icons.Filled.Security
    "info.circle.fill" -> Icons.Filled.Info
    "magnifyingglass" -> Icons.Filled.Search
    "xmark.circle.fill", "xmark.circle" -> Icons.Filled.Cancel
    "star" -> Icons.Filled.StarBorder
    "star.fill" -> Icons.Filled.Star
    "megaphone.fill" -> Icons.Filled.Campaign
    "pin.fill" -> Icons.Filled.PushPin
    "note.text" -> Icons.Filled.Description
    "chevron.up" -> Icons.Filled.KeyboardArrowUp
    "chevron.down" -> Icons.Filled.KeyboardArrowDown
    "checkmark.circle.fill" -> Icons.Filled.CheckCircle
    "person.badge.plus" -> Icons.Filled.PersonAdd
    "wrench.and.screwdriver.fill" -> Icons.Filled.Build
    "trash" -> Icons.Filled.Delete
    "arrow.triangle.2.circlepath" -> Icons.Filled.Sync
    "cpu.fill" -> Icons.Filled.Memory
    "brain" -> Icons.Filled.Psychology
    else -> Icons.Filled.Circle
}

// bgCard + yuvarlak köşe + honey kenarlık
fun Modifier.bioCard(corner: Dp = 14.dp, borderColor: Color = C.honey.copy(alpha = 0.15f)): Modifier =
    clip(RoundedCornerShape(corner)).background(C.bgCard).border(1.dp, borderColor, RoundedCornerShape(corner))

// Altıgen rozet (hexagon.fill arka plan + ortada içerik)
@Composable
fun HexBadge(hexSize: Dp, hexAlpha: Float = 0.12f, content: @Composable BoxScope.() -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        Box(Modifier.size(hexSize).clip(HexagonShape).background(C.honey.copy(alpha = hexAlpha)))
        content()
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(text.uppercase(), color = C.honey, fontSize = 11.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
}

@Composable
fun PageHeader(title: String, subtitle: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(top = 60.dp, bottom = 8.dp)
    ) {
        Text(title, color = C.honey, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text(subtitle, color = C.mutedG, fontSize = 13.sp)
    }
}

@Composable
fun StatCard(value: String, label: String, icon: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().bioCard().padding(14.dp)
    ) {
        Icon(sf(icon), null, tint = C.honey, modifier = Modifier.size(20.dp))
        Column {
            Text(value, color = C.honey, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Text(label, color = C.mutedG, fontSize = 11.sp, maxLines = 2)
        }
    }
}

@Composable
fun EmptyState(icon: String, message: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp)
    ) {
        Icon(sf(icon), null, tint = C.mutedG, modifier = Modifier.size(36.dp))
        Text(message, color = C.mutedG, fontSize = 14.sp)
    }
}

@Composable
fun RowScope.MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
        Text(value, color = C.cream, fontSize = 15.sp, fontWeight = FontWeight.Black)
        Text(label, color = C.mutedG, fontSize = 10.sp)
    }
}

@Composable
fun RowScope.PointBadge(label: String, value: Int, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.08f)).padding(vertical = 8.dp)
    ) {
        Text("$value", color = color, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Text(label, color = C.mutedG, fontSize = 10.sp)
    }
}

@Composable
fun AnnouncementCard(a: Announcement) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().bioCard(12.dp).padding(14.dp)
    ) {
        Icon(sf(if (a.pinned) "pin.fill" else "megaphone.fill"), null,
            tint = C.honey, modifier = Modifier.size(14.dp).padding(top = 2.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(a.title(), color = C.cream, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (a.body().isNotEmpty())
                Text(a.body(), color = C.mutedG, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
fun ProjectCard(p: Project, store: Store) {
    val color = p.color()
    val isFav = store.favoriteIds.contains(p.id)
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().bioCard(16.dp, color.copy(alpha = 0.15f)).padding(16.dp)
    ) {
        Box(contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.12f))) {
            Icon(sf(p.icon), null, tint = color, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(p.title, color = C.cream, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(sf(if (isFav) "star.fill" else "star"), null,
                    tint = if (isFav) C.honey else C.mutedG,
                    modifier = Modifier.size(18.dp).clickable { store.toggleFavorite(p.id) })
            }
            if (p.desc().isNotEmpty())
                Text(p.desc(), color = C.mutedG, fontSize = 13.sp, lineHeight = 18.sp)
            if (p.tags.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    p.tags.take(3).forEach { tag ->
                        Text(tag, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                .background(color.copy(alpha = 0.1f)).padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun TechCard(title: String, specs: List<Pair<String, String>>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().bioCard(14.dp, C.honey.copy(alpha = 0.12f)).padding(16.dp)
    ) {
        Text(title, color = C.cream, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        HorizontalDivider(color = C.honey.copy(alpha = 0.15f))
        specs.forEach { s ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.first, color = C.mutedG, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text(s.second, color = C.cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun AddButton(icon: String, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().bioCard(14.dp, color.copy(alpha = 0.2f))
            .clickable { onClick() }.padding(vertical = 20.dp)
    ) {
        Icon(sf(icon), null, tint = color, modifier = Modifier.size(26.dp))
        Text(label, color = C.cream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun AdminRow(primary: String, secondary: String, onDelete: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().bioCard(10.dp, C.honey.copy(alpha = 0.08f)).padding(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(primary, color = C.cream, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(secondary, color = C.mutedG, fontSize = 12.sp, maxLines = 1)
        }
        Icon(Icons.Filled.Delete, null, tint = C.bloodO.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp).clickable { onDelete() })
    }
}
