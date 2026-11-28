package com.kemal.goldenhorn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GoldenHornTheme { RootView() } }
    }
}

private enum class Tab(val icon: String) {
    HOME("leaf.fill"), TEAM("person.2.fill"), PROJ("sparkles"),
    MATCHES("flag.checkered"), TECH("cpu"), QUIZ("questionmark.circle.fill"),
    AI("brain"), ADMIN("lock.fill");

    fun label(): String = when (this) {
        HOME -> LangManager.t("Ana Sayfa", "Home")
        TEAM -> LangManager.t("Takım", "Team")
        PROJ -> LangManager.t("Projeler", "Projects")
        MATCHES -> LangManager.t("Maçlar", "Matches")
        TECH -> LangManager.t("Teknik", "Technical")
        QUIZ -> "Quiz"
        AI -> "AI"
        ADMIN -> LangManager.t("Giriş", "Login")
    }
}

@Composable
fun RootView(store: Store = viewModel()) {
    var tab by remember { mutableStateOf(Tab.HOME) }
    LangManager.isTurkish // recompose on language change
    LaunchedEffect(Unit) { store.fetchAll() }

    Box(Modifier.fillMaxSize().background(BiobuzzBackground)) {

        // İçerik
        Box(Modifier.fillMaxSize()) {
            when (tab) {
                Tab.HOME -> HomeScreen(store)
                Tab.TEAM -> TeamScreen(store)
                Tab.PROJ -> ProjectsScreen(store)
                Tab.MATCHES -> MatchesScreen(store)
                Tab.TECH -> TechScreen(store)
                Tab.QUIZ -> QuizScreen(store)
                Tab.AI -> AiScreen()
                Tab.ADMIN -> AdminScreen(store)
            }
        }

        // Floating alt menü — yatay kaydırılır
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(C.bgCard)
                .border(1.dp, C.honey.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp)
        ) {
            Tab.entries.forEach { t ->
                val active = tab == t
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { tab = t }
                        .widthIn(min = 60.dp)
                        .padding(vertical = 10.dp)
                ) {
                    Icon(sf(t.icon), null, tint = if (active) C.honey else C.mutedG,
                        modifier = Modifier.size(18.dp))
                    Text(t.label(), color = if (active) C.honey else C.mutedG,
                        fontSize = 9.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun LangToggle() {
    LangManager.isTurkish
    Text(
        text = if (LangManager.isTurkish) "TR" else "EN",
        color = C.bark, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(C.honey)
            .clickable { LangManager.toggle() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}
