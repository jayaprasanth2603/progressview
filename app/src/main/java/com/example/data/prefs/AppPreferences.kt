package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.PerformanceMode
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.pvDataStore: DataStore<Preferences> by preferencesDataStore(name = "progressview_prefs")

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.INDIGO_PURPLE,
    val performanceMode: PerformanceMode = PerformanceMode.HIGH_QUALITY,
    val splashEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val rememberMe: Boolean = true,
    val savedEmail: String = "",
    val savedRole: String = "STUDENT",
    val prepChecklistDone: Set<String> = setOf("resume", "aptitude"),
    // Engagement & Goals (persisted locally without altering Room schema v1)
    val streakDays: Int = 14,
    val streakBest: Int = 21,
    val streakLastDate: String = "",
    val weeklyHoursLogged: Int = 18,
    val weeklyHoursTarget: Int = 24,
    val gradeTargetPct: Int = 90,
    val guardianName: String = "Rajesh Sharma",
    val guardianPhone: String = "+91 98400 98765",
    val joinedRoomIds: Set<String> = setOf("room_bca_dbms"),
    val verifiedNoteIds: Set<String> = setOf("note_cs601_u4", "note_cs602_k8s"),
    val customRoomsRaw: Set<String> = emptySet(),
    val upvotedQuestionIds: Set<String> = emptySet(),
    val customQuestionsRaw: Set<String> = emptySet()
) {
    val streakCheckedInToday: Boolean
        get() = streakLastDate == todayIsoDate()
}

fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

class AppPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent_preset")
        val PERF_MODE = stringPreferencesKey("perf_mode")
        val SPLASH_ENABLED = booleanPreferencesKey("splash_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val SAVED_EMAIL = stringPreferencesKey("saved_email")
        val SAVED_ROLE = stringPreferencesKey("saved_role")
        val PREP_CHECKLIST = stringSetPreferencesKey("prep_checklist")

        val STREAK_DAYS = intPreferencesKey("streak_days")
        val STREAK_BEST = intPreferencesKey("streak_best")
        val STREAK_LAST_DATE = stringPreferencesKey("streak_last_date")
        val WEEKLY_HOURS_LOGGED = intPreferencesKey("weekly_hours_logged")
        val WEEKLY_HOURS_TARGET = intPreferencesKey("weekly_hours_target")
        val GRADE_TARGET_PCT = intPreferencesKey("grade_target_pct")
        val GUARDIAN_NAME = stringPreferencesKey("guardian_name")
        val GUARDIAN_PHONE = stringPreferencesKey("guardian_phone")
        val JOINED_ROOM_IDS = stringSetPreferencesKey("joined_room_ids")
        val VERIFIED_NOTE_IDS = stringSetPreferencesKey("verified_note_ids")
        val CUSTOM_ROOMS_RAW = stringSetPreferencesKey("custom_rooms_raw")
        val UPVOTED_QUESTION_IDS = stringSetPreferencesKey("upvoted_question_ids")
        val CUSTOM_QUESTIONS_RAW = stringSetPreferencesKey("custom_questions_raw")
    }

    val settingsFlow: Flow<UserSettings> = context.pvDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            UserSettings(
                themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: "DARK") }
                    .getOrDefault(ThemeMode.DARK),
                accentPreset = runCatching { AccentPreset.valueOf(prefs[Keys.ACCENT] ?: "INDIGO_PURPLE") }
                    .getOrDefault(AccentPreset.INDIGO_PURPLE),
                performanceMode = runCatching { PerformanceMode.valueOf(prefs[Keys.PERF_MODE] ?: "HIGH_QUALITY") }
                    .getOrDefault(PerformanceMode.HIGH_QUALITY),
                splashEnabled = prefs[Keys.SPLASH_ENABLED] ?: true,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
                rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
                savedEmail = prefs[Keys.SAVED_EMAIL] ?: "",
                savedRole = prefs[Keys.SAVED_ROLE] ?: "STUDENT",
                prepChecklistDone = prefs[Keys.PREP_CHECKLIST] ?: setOf("resume", "aptitude"),
                streakDays = (prefs[Keys.STREAK_DAYS] ?: 14).coerceIn(0, 3650),
                streakBest = (prefs[Keys.STREAK_BEST] ?: 21).coerceIn(0, 3650),
                streakLastDate = prefs[Keys.STREAK_LAST_DATE] ?: "",
                weeklyHoursLogged = (prefs[Keys.WEEKLY_HOURS_LOGGED] ?: 18).coerceIn(0, 120),
                weeklyHoursTarget = (prefs[Keys.WEEKLY_HOURS_TARGET] ?: 24).coerceIn(5, 60),
                gradeTargetPct = (prefs[Keys.GRADE_TARGET_PCT] ?: 90).coerceIn(60, 100),
                guardianName = prefs[Keys.GUARDIAN_NAME]?.takeIf { it.isNotBlank() } ?: "Rajesh Sharma",
                guardianPhone = prefs[Keys.GUARDIAN_PHONE]?.takeIf { it.isNotBlank() } ?: "+91 98400 98765",
                joinedRoomIds = prefs[Keys.JOINED_ROOM_IDS] ?: setOf("room_bca_dbms"),
                verifiedNoteIds = prefs[Keys.VERIFIED_NOTE_IDS] ?: setOf("note_cs601_u4", "note_cs602_k8s"),
                customRoomsRaw = prefs[Keys.CUSTOM_ROOMS_RAW] ?: emptySet(),
                upvotedQuestionIds = prefs[Keys.UPVOTED_QUESTION_IDS] ?: emptySet(),
                customQuestionsRaw = prefs[Keys.CUSTOM_QUESTIONS_RAW] ?: emptySet()
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.pvDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.pvDataStore.edit { it[Keys.ACCENT] = preset.name }
    }

    suspend fun setPerformanceMode(mode: PerformanceMode) {
        context.pvDataStore.edit { it[Keys.PERF_MODE] = mode.name }
    }

    suspend fun setSplashEnabled(enabled: Boolean) {
        context.pvDataStore.edit { it[Keys.SPLASH_ENABLED] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.pvDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun saveLoginPreference(remember: Boolean, email: String, role: String) {
        context.pvDataStore.edit {
            it[Keys.REMEMBER_ME] = remember
            it[Keys.SAVED_EMAIL] = if (remember) email else ""
            it[Keys.SAVED_ROLE] = role
        }
    }

    suspend fun togglePrepTask(taskKey: String) {
        context.pvDataStore.edit { prefs ->
            val current = (prefs[Keys.PREP_CHECKLIST] ?: setOf("resume", "aptitude")).toMutableSet()
            if (!current.add(taskKey)) current.remove(taskKey)
            prefs[Keys.PREP_CHECKLIST] = current
        }
    }

    suspend fun logTodayStreak(): Boolean {
        val today = todayIsoDate()
        var incremented = false
        context.pvDataStore.edit { prefs ->
            val last = prefs[Keys.STREAK_LAST_DATE] ?: ""
            if (last != today) {
                val nextDays = ((prefs[Keys.STREAK_DAYS] ?: 14) + 1).coerceIn(1, 3650)
                val nextBest = maxOf(prefs[Keys.STREAK_BEST] ?: 21, nextDays)
                prefs[Keys.STREAK_DAYS] = nextDays
                prefs[Keys.STREAK_BEST] = nextBest
                prefs[Keys.STREAK_LAST_DATE] = today
                incremented = true
            }
        }
        return incremented
    }

    suspend fun logStudyHours(delta: Int) {
        context.pvDataStore.edit { prefs ->
            val cur = prefs[Keys.WEEKLY_HOURS_LOGGED] ?: 18
            prefs[Keys.WEEKLY_HOURS_LOGGED] = (cur + delta).coerceIn(0, 120)
        }
    }

    suspend fun updateGoalTargets(hoursTarget: Int, gradeTarget: Int) {
        context.pvDataStore.edit { prefs ->
            prefs[Keys.WEEKLY_HOURS_TARGET] = hoursTarget.coerceIn(5, 60)
            prefs[Keys.GRADE_TARGET_PCT] = gradeTarget.coerceIn(60, 100)
        }
    }

    suspend fun updateGuardianInfo(name: String, phone: String) {
        context.pvDataStore.edit { prefs ->
            prefs[Keys.GUARDIAN_NAME] = name.trim().take(80)
            prefs[Keys.GUARDIAN_PHONE] = phone.trim().take(24)
        }
    }

    suspend fun toggleJoinRoom(roomId: String) {
        context.pvDataStore.edit { prefs ->
            val current = (prefs[Keys.JOINED_ROOM_IDS] ?: setOf("room_bca_dbms")).toMutableSet()
            if (!current.add(roomId)) current.remove(roomId)
            prefs[Keys.JOINED_ROOM_IDS] = current
        }
    }

    suspend fun addCustomRoom(title: String, subject: String) {
        val cleanTitle = title.replace("|", " ").trim().take(60)
        val cleanSub = subject.replace("|", " ").trim().take(30).ifEmpty { "General" }
        if (cleanTitle.isEmpty()) return
        val id = "room_custom_${System.currentTimeMillis()}"
        context.pvDataStore.edit { prefs ->
            val rooms = (prefs[Keys.CUSTOM_ROOMS_RAW] ?: emptySet()).toMutableSet()
            rooms.add("$id|$cleanTitle|$cleanSub|1")
            prefs[Keys.CUSTOM_ROOMS_RAW] = rooms
            val joined = (prefs[Keys.JOINED_ROOM_IDS] ?: setOf("room_bca_dbms")).toMutableSet()
            joined.add(id)
            prefs[Keys.JOINED_ROOM_IDS] = joined
        }
    }

    suspend fun toggleVerifyNote(noteId: String) {
        context.pvDataStore.edit { prefs ->
            val current = (prefs[Keys.VERIFIED_NOTE_IDS] ?: setOf("note_cs601_u4", "note_cs602_k8s")).toMutableSet()
            if (!current.add(noteId)) current.remove(noteId)
            prefs[Keys.VERIFIED_NOTE_IDS] = current
        }
    }

    suspend fun toggleUpvoteQuestion(questionId: String) {
        context.pvDataStore.edit { prefs ->
            val current = (prefs[Keys.UPVOTED_QUESTION_IDS] ?: emptySet()).toMutableSet()
            if (!current.add(questionId)) current.remove(questionId)
            prefs[Keys.UPVOTED_QUESTION_IDS] = current
        }
    }

    suspend fun addCustomQuestion(question: String, author: String) {
        val cleanQ = question.replace("|", " ").trim().take(180)
        val cleanA = author.replace("|", " ").trim().take(40).ifEmpty { "Student" }
        if (cleanQ.isEmpty()) return
        val id = "qa_custom_${System.currentTimeMillis()}"
        context.pvDataStore.edit { prefs ->
            val current = (prefs[Keys.CUSTOM_QUESTIONS_RAW] ?: emptySet()).toMutableSet()
            current.add("$id|$cleanQ|$cleanA|1")
            prefs[Keys.CUSTOM_QUESTIONS_RAW] = current
        }
    }
}
