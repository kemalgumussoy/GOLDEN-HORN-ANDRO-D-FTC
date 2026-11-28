package com.kemal.goldenhorn

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProjectsScreen(store: Store) {
    LangManager.isTurkish
    var favOnly by remember { mutableStateOf(false) }
    val displayed = if (favOnly) store.projects.filter { store.favoriteIds.contains(it.id) } else store.projects

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 60.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(LangManager.t("Projeler", "Projects"), color = C.honey, fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text(LangManager.t("BIOBUZZ Sezonu", "BIOBUZZ Season"), color = C.mutedG, fontSize = 13.sp)
            }
            Icon(sf(if (favOnly) "star.fill" else "star"), null,
                tint = if (favOnly) C.honey else C.mutedG,
                modifier = Modifier.size(22.dp).clickable { favOnly = !favOnly })
        }

        if (displayed.isEmpty()) {
            EmptyState(if (favOnly) "star" else "leaf",
                if (favOnly) LangManager.t("Favori yok", "No favorites") else LangManager.t("Proje yok", "No projects"))
        } else {
            displayed.forEach { p ->
                Box(Modifier.padding(horizontal = 20.dp)) { ProjectCard(p, store) }
            }
        }
        Spacer(Modifier.height(100.dp))
    }
}
