package com.kemal.goldenhorn

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class Store(app: Application) : AndroidViewModel(app) {

    var members by mutableStateOf<List<Member>>(emptyList()); private set
    var projects by mutableStateOf<List<Project>>(emptyList()); private set
    var techNotes by mutableStateOf<List<TechNote>>(emptyList()); private set
    var announcements by mutableStateOf<List<Announcement>>(emptyList()); private set
    var matchResults by mutableStateOf<List<MatchResult>>(emptyList()); private set
    var loading by mutableStateOf(false); private set

    val favoriteIds = mutableStateListOf<String>()

    private val prefs = app.getSharedPreferences("gh", 0)
    var quizHighScore by mutableStateOf(prefs.getInt("quizHS", 0)); private set
    fun saveHighScore(s: Int) { if (s > quizHighScore) { quizHighScore = s; prefs.edit().putInt("quizHS", s).apply() } }

    private val client = createSupabaseClient(Config.SUPABASE_URL, Config.SUPABASE_ANON_KEY) {
        install(Postgrest)
        defaultSerializer = KotlinXSerializer(Json { ignoreUnknownKeys = true; coerceInputValues = true })
    }

    // ---- Seçili takımın maçları (takıma özel) ----
    val teamMatches: List<MatchResult>
        get() {
            val tn = TeamManager.selectedTeam.teamNumber
            return matchResults.filter { it.team_number == tn }
        }

    // ---- İstatistikler (seçili takım bazında) ----
    val wins get() = teamMatches.count { it.result == "win" }
    val losses get() = teamMatches.count { it.result == "loss" }
    val ties get() = teamMatches.count { it.result == "tie" }
    val totalPoints get() = teamMatches.sumOf { it.our_score }
    val avgScore get() = if (teamMatches.isEmpty()) 0.0 else totalPoints.toDouble() / teamMatches.size

    val groupedTechNotes get() = techNotes.groupBy { it.subsystem }

    val budgetData: List<Triple<String, Double, Color>> = listOf(
        Triple("Ulaşım", 38000.0, C.honey),
        Triple("Genel", 36000.0, C.mutedG),
        Triple("Tişört", 31500.0, C.amber),
        Triple("Robot", 27496.0, C.leaf)
    )

    fun fetchAll() {
        viewModelScope.launch {
            loading = true
            try { members = client.from("members").select { order("created_at", Order.ASCENDING) }.decodeList() } catch (_: Exception) {}
            try { projects = client.from("projects").select { order("created_at", Order.ASCENDING) }.decodeList() } catch (_: Exception) {}
            try { techNotes = client.from("tech_notes").select { order("created_at", Order.ASCENDING) }.decodeList() } catch (_: Exception) {}
            try { announcements = client.from("announcements").select { order("created_at", Order.ASCENDING) }.decodeList() } catch (_: Exception) {}
            try { matchResults = client.from("match_results").select { order("created_at", Order.ASCENDING) }.decodeList() } catch (_: Exception) {}
            loading = false
        }
    }

    fun toggleFavorite(id: String) { if (favoriteIds.contains(id)) favoriteIds.remove(id) else favoriteIds.add(id) }

    suspend fun addMember(v: NewMember) { client.from("members").insert(v); fetchAll() }
    suspend fun addProject(v: NewProject) { client.from("projects").insert(v); fetchAll() }
    suspend fun addTechNote(v: NewTechNote) { client.from("tech_notes").insert(v); fetchAll() }
    suspend fun addAnnouncement(v: NewAnnouncement) { client.from("announcements").insert(v); fetchAll() }
    suspend fun addMatchResult(v: NewMatchResult) { client.from("match_results").insert(v); fetchAll() }

    suspend fun deleteRow(table: String, id: String) {
        client.from(table).delete { filter { eq("id", id) } }; fetchAll()
    }

    suspend fun syncFromFtc(teamNumber: Int): Pair<Int, String?> {
        return try {
            val matches = FtcApi.fetchAllMatches(teamNumber)
            // Dedup: aynı takım + maç no + rakip
            val existing = matchResults
                .filter { it.team_number == teamNumber }
                .map { "${it.match_number}-${it.opponent}" }.toSet()
            var added = 0
            for (pm in matches) {
                if ("${pm.matchNumber}-${pm.opponent}" in existing) continue
                client.from("match_results").insert(
                    NewMatchResult(
                        match_number = pm.matchNumber,
                        event_name_tr = pm.eventName, event_name_en = pm.eventName,
                        opponent = pm.opponent, our_score = pm.ourScore, opponent_score = pm.opponentScore,
                        result = pm.result, auto_points = pm.autoPoints,
                        teleop_points = maxOf(0, pm.ourScore - pm.autoPoints),
                        endgame_points = 0, penalty_points = 0,
                        notes_tr = "FTC API'den çekildi", notes_en = "From FTC API",
                        team_number = teamNumber
                    )
                )
                added++
            }
            fetchAll()
            Pair(added, null)
        } catch (e: Exception) { Pair(0, e.message) }
    }
}
