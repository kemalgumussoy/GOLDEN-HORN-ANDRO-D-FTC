package com.kemal.goldenhorn

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

// Supabase kolonları snake_case — property adları da öyle, birebir eşleşir.
// Okuma modelleri nullable/defaultlu (ignoreUnknownKeys = true ile çökmez).

@Serializable
data class Member(
    val id: String = "",
    val name: String = "",
    val role_tr: String = "",
    val role_en: String = "",
    val emoji: String = "🐝"
) {
    fun role() = if (LangManager.isTurkish) role_tr else role_en
}

@Serializable
data class Project(
    val id: String = "",
    val title: String = "",
    val description_tr: String = "",
    val description_en: String = "",
    val icon: String = "leaf.fill",
    val accent: String = "#FAC81A",
    val tags: List<String> = emptyList()
) {
    fun desc() = if (LangManager.isTurkish) description_tr else description_en
    fun color() = C.hex(accent)
}

@Serializable
data class TechNote(
    val id: String = "",
    val subsystem: String = "",
    val key: String = "",
    val value: String = ""
)

@Serializable
data class Announcement(
    val id: String = "",
    val title_tr: String = "",
    val title_en: String = "",
    val body_tr: String = "",
    val body_en: String = "",
    val pinned: Boolean = false,
    val created_at: String? = null
) {
    fun title() = if (LangManager.isTurkish) title_tr else title_en
    fun body() = if (LangManager.isTurkish) body_tr else body_en
}

@Serializable
data class MatchResult(
    val id: String = "",
    val match_number: Int = 0,
    val event_name_tr: String = "",
    val event_name_en: String = "",
    val opponent: String = "",
    val our_score: Int = 0,
    val opponent_score: Int = 0,
    val result: String = "tie",
    val auto_points: Int = 0,
    val teleop_points: Int = 0,
    val endgame_points: Int = 0,
    val penalty_points: Int = 0,
    val notes_tr: String = "",
    val notes_en: String = "",
    val team_number: Int? = null,
    val match_date: String? = null,
    val created_at: String? = null
) {
    fun eventName() = if (LangManager.isTurkish) event_name_tr else event_name_en
    fun notes() = if (LangManager.isTurkish) notes_tr else notes_en
    fun resultColor(): Color = when (result) {
        "win" -> C.leaf; "loss" -> C.bloodO; else -> C.honey
    }
    fun emoji() = when (result) { "win" -> "🏆"; "loss" -> "💪"; else -> "🤝" }
    fun resultLabel() = when (result) {
        "win" -> if (LangManager.isTurkish) "🏆 Zafer" else "🏆 Win"
        "loss" -> if (LangManager.isTurkish) "💪 Yenilgi" else "💪 Loss"
        else -> if (LangManager.isTurkish) "🤝 Beraberlik" else "🤝 Tie"
    }
}

// ---- Insert modelleri (snake_case anahtarlar) ----
@Serializable
data class NewMember(val name: String, val role_tr: String, val role_en: String, val emoji: String)

@Serializable
data class NewProject(
    val title: String, val description_tr: String, val description_en: String,
    val icon: String, val accent: String, val tags: List<String>
)

@Serializable
data class NewTechNote(val subsystem: String, val key: String, val value: String)

@Serializable
data class NewAnnouncement(
    val title_tr: String, val title_en: String,
    val body_tr: String, val body_en: String, val pinned: Boolean
)

@Serializable
data class NewMatchResult(
    val match_number: Int, val event_name_tr: String, val event_name_en: String,
    val opponent: String, val our_score: Int, val opponent_score: Int, val result: String,
    val auto_points: Int, val teleop_points: Int, val endgame_points: Int, val penalty_points: Int,
    val notes_tr: String, val notes_en: String, val team_number: Int
)

// ---- Takım modelleri ----
data class FollowedTeam(val teamNumber: Int, val name: String, val location: String = "")
data class FtcTeam(val teamNumber: Int, val displayName: String, val location: String)
