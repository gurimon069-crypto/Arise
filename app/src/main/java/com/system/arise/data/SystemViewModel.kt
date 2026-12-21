package com.system.arise.data

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

enum class AppTab(val label: String, val glyph: String) {
    STATUS("STATUS", "◈"),
    STUDY("STUDY", "◎"),
    LIFE("LIFE", "✚"),
    GROWTH("GROWTH", "◬"),
    QUESTS("QUESTS", "▣"),
    SYSTEM("SYSTEM", "⚙")
}

sealed class ActiveModal {
    data object RankConstellation : ActiveModal()
    data object MultiplierBreakdown : ActiveModal()
    data class StatDetail(val attribute: AttributeType) : ActiveModal()
    data class QuestCreator(val presetCategory: QuestCategory = QuestCategory.STUDY) : ActiveModal()
    data object Achievements : ActiveModal()
    data object SkillTree : ActiveModal()
    data object BackupIo : ActiveModal()
    data object ResetConfirm : ActiveModal()
    data object AbandonFocusConfirm : ActiveModal()
}

@Immutable
data class FocusTimerState(
    val mode: FocusMode = FocusMode.POMODORO,
    val subjectId: String = "",
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val hasPausedThisSession: Boolean = false,
    val isFullscreenOverlay: Boolean = false
)

class SystemViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = SystemStorage(application.applicationContext)

    private val _state = MutableStateFlow(
        RpgEngine.ensureDailyRollover(storage.loadState()).also {
            storage.saveState(it)
        }
    )
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.STATUS)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _activeModal = MutableStateFlow<ActiveModal?>(null)
    val activeModal: StateFlow<ActiveModal?> = _activeModal.asStateFlow()

    private val _timer = MutableStateFlow(
        FocusTimerState(subjectId = _state.value.subjects.firstOrNull()?.id.orEmpty())
    )
    val timer: StateFlow<FocusTimerState> = _timer.asStateFlow()

    private val _toast = MutableStateFlow<SystemUiToast?>(null)
    val toast: StateFlow<SystemUiToast?> = _toast.asStateFlow()

    private var timerJob: Job? = null
    private var toastJob: Job? = null
    private var toastCounter = 0L

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun openModal(modal: ActiveModal) {
        _activeModal.value = modal
    }

    fun closeModal() {
        _activeModal.value = null
    }

    fun showToast(text: String, theme: CardThemePreset = CardThemePreset.BLUE) {
        toastCounter += 1
        val item = SystemUiToast(toastCounter, text, theme)
        _toast.value = item
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2600L)
            if (_toast.value?.id == item.id) {
                _toast.value = null
            }
        }
    }

    private fun updateState(transform: (AppState) -> AppState) {
        val nextRaw = transform(_state.value)
        val evaluated = nextRaw.copy(achievements = RpgEngine.evaluateAchievements(nextRaw))
        _state.value = evaluated
        storage.saveState(evaluated)
    }

    private fun grantXp(
        state: AppState,
        attribute: AttributeType,
        baseXp: Int,
        studyMinutesDelta: Int = 0,
        lifeTasksDelta: Int = 0,
        questsDoneDelta: Int = 0
    ): Pair<AppState, Int> {
        val mult = RpgEngine.globalMultiplier(state)
        val earned = (baseXp * mult).roundToInt().coerceAtLeast(1)
        val today = RpgEngine.todayKey()

        val updatedAttrs = state.attributes.map { attr ->
            if (attr.type == attribute) attr.copy(xp = attr.xp + earned) else attr
        }

        val hasToday = state.dailyLogs.any { it.date == today }
        val updatedLogs = if (hasToday) {
            state.dailyLogs.map { log ->
                if (log.date == today) {
                    val quality = if (studyMinutesDelta > 0) ((log.focusQuality + 8).coerceIn(0, 100)) else log.focusQuality
                    log.copy(
                        xpEarned = log.xpEarned + earned,
                        studyMinutes = log.studyMinutes + studyMinutesDelta,
                        lifeTasksCompleted = log.lifeTasksCompleted + lifeTasksDelta,
                        questsCompleted = log.questsCompleted + questsDoneDelta,
                        focusQuality = quality
                    )
                } else log
            }
        } else {
            (state.dailyLogs + DailyLogEntry(
                date = today,
                xpEarned = earned,
                studyMinutes = studyMinutesDelta,
                lifeTasksCompleted = lifeTasksDelta,
                focusQuality = if (studyMinutesDelta > 0) 75 else 0,
                energyLevel = state.todayEnergy,
                questsCompleted = questsDoneDelta
            )).takeLast(120)
        }

        val streakDays = if (state.lastActiveDate != today && state.dailyLogs.none { it.date == today && it.xpEarned > 0 }) {
            state.streakDays + 1
        } else if (state.streakDays == 0) {
            1
        } else state.streakDays

        return state.copy(
            totalXp = state.totalXp + earned,
            spendableXp = state.spendableXp + earned,
            streakDays = streakDays,
            lastActiveDate = today,
            attributes = updatedAttrs,
            dailyLogs = updatedLogs
        ) to earned
    }

    // --- QUESTS ---
    fun addQuest(
        title: String,
        description: String,
        category: QuestCategory,
        difficulty: QuestDifficulty,
        attribute: AttributeType,
        targetCount: Int = 1,
        isUrgentDaily: Boolean = false
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val newQuest = Quest(
            id = "q_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            description = description.trim().ifEmpty { "${category.label} objective" },
            category = category,
            difficulty = difficulty,
            attribute = attribute,
            xpReward = difficulty.xpReward,
            targetCount = targetCount.coerceAtLeast(1),
            isUrgentDaily = isUrgentDaily,
            createdDate = RpgEngine.todayKey()
        )
        updateState { it.copy(quests = listOf(newQuest) + it.quests) }
        showToast("+ QUEST REGISTERED: $cleanTitle", difficulty.theme)
    }

    fun addRecoveryQuest(area: ImprovementArea) {
        addQuest(
            title = area.suggestedQuestTitle,
            description = "Recovery quest generated from [ IMPROVEMENT AREAS ] diagnostic.",
            category = area.suggestedCategory,
            difficulty = area.suggestedDifficulty,
            attribute = area.suggestedAttribute
        )
    }

    fun progressOrCompleteQuest(questId: String) {
        var toastMsg: String? = null
        var toastTheme = CardThemePreset.BLUE
        updateState { current ->
            val q = current.quests.find { it.id == questId } ?: return@updateState current
            if (q.isCompleted) return@updateState current

            val nextCount = (q.currentCount + 1).coerceAtMost(q.targetCount)
            val nowDone = nextCount >= q.targetCount
            val updatedQuests = current.quests.map {
                if (it.id == questId) it.copy(
                    currentCount = nextCount,
                    isCompleted = nowDone,
                    completedDate = if (nowDone) RpgEngine.todayKey() else ""
                ) else it
            }

            if (nowDone) {
                val (afterXp, earned) = grantXp(
                    current.copy(quests = updatedQuests),
                    attribute = q.attribute,
                    baseXp = q.xpReward,
                    lifeTasksDelta = if (q.category == QuestCategory.LIFE) 1 else 0,
                    questsDoneDelta = 1
                )
                toastMsg = "+$earned XP  [${q.attribute.tag}]  QUEST CLEARED"
                toastTheme = CardThemePreset.AMBER
                afterXp
            } else {
                toastMsg = "PROGRESS [$nextCount / ${q.targetCount}]"
                current.copy(quests = updatedQuests)
            }
        }
        toastMsg?.let { showToast(it, toastTheme) }
    }

    fun deleteQuest(questId: String) {
        updateState { it.copy(quests = it.quests.filterNot { q -> q.id == questId }) }
        showToast("QUEST REMOVED", CardThemePreset.SLATE)
    }

    // --- HABITS & ENERGY ---
    fun toggleHabit(habitId: String) {
        var earnedMsg: String? = null
        updateState { current ->
            val h = current.habits.find { it.id == habitId } ?: return@updateState current
            if (h.completedToday) {
                val updated = current.habits.map {
                    if (it.id == habitId) it.copy(completedToday = false, streak = (it.streak - 1).coerceAtLeast(0))
                    else it
                }
                current.copy(habits = updated)
            } else {
                val updated = current.habits.map {
                    if (it.id == habitId) it.copy(completedToday = true, streak = it.streak + 1)
                    else it
                }
                // Advance any urgent daily life habit quest
                val updatedQuests = current.quests.map { q ->
                    if (q.id == "q_daily_life" && !q.isCompleted) {
                        val nc = (q.currentCount + 1).coerceAtMost(q.targetCount)
                        q.copy(
                            currentCount = nc,
                            isCompleted = nc >= q.targetCount,
                            completedDate = if (nc >= q.targetCount) RpgEngine.todayKey() else ""
                        )
                    } else q
                }
                val (afterXp, earned) = grantXp(
                    current.copy(habits = updated, quests = updatedQuests),
                    attribute = h.category.attribute,
                    baseXp = h.xpReward,
                    lifeTasksDelta = 1
                )
                earnedMsg = "+$earned XP  [${h.category.attribute.tag}]  +${h.streak + 1}d"
                afterXp
            }
        }
        earnedMsg?.let { showToast(it, CardThemePreset.AMBER) }
    }

    fun addHabit(title: String, category: LifeCategory, period: RoutinePeriod) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val newHabit = Habit(
            id = "h_${UUID.randomUUID().toString().take(8)}",
            title = clean,
            category = category,
            period = period,
            xpReward = 25
        )
        updateState { it.copy(habits = it.habits + newHabit) }
        showToast("+ HABIT LINKED: $clean", CardThemePreset.BLUE)
    }

    fun setDailyEnergy(level: Int, period: RoutinePeriod? = null) {
        val clamped = level.coerceIn(1, 5)
        updateState { current ->
            val today = RpgEngine.todayKey()
            val updatedLogs = current.dailyLogs.map {
                if (it.date == today) it.copy(energyLevel = clamped) else it
            }
            when (period) {
                RoutinePeriod.MORNING -> current.copy(todayEnergy = clamped, morningEnergy = clamped, dailyLogs = updatedLogs)
                RoutinePeriod.AFTERNOON -> current.copy(todayEnergy = clamped, afternoonEnergy = clamped, dailyLogs = updatedLogs)
                RoutinePeriod.NIGHT -> current.copy(todayEnergy = clamped, nightEnergy = clamped, dailyLogs = updatedLogs)
                null -> current.copy(todayEnergy = clamped, dailyLogs = updatedLogs)
            }
        }
        showToast("ENERGY LOGGED: [$clamped / 5]", CardThemePreset.BLUE)
    }

    // --- STUDY HUB ---
    fun addSubject(name: String, code: String, totalTopics: Int, daysToExam: Int) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val subject = StudySubject(
            id = "sub_${UUID.randomUUID().toString().take(6)}",
            name = cleanName,
            code = code.trim().uppercase().ifEmpty { "SUBJ" },
            totalTopics = totalTopics.coerceAtLeast(1),
            daysToExam = daysToExam.coerceAtLeast(1)
        )
        updateState { it.copy(subjects = it.subjects + subject) }
        showToast("+ SUBJECT REGISTERED: ${subject.code}", CardThemePreset.BLUE)
    }

    fun completeSubjectTopic(subjectId: String) {
        var msg: String? = null
        updateState { current ->
            val s = current.subjects.find { it.id == subjectId } ?: return@updateState current
            if (s.completedTopics >= s.totalTopics) return@updateState current
            val updated = current.subjects.map {
                if (it.id == subjectId) it.copy(completedTopics = it.completedTopics + 1, hoursLogged = it.hoursLogged + 0.5f)
                else it
            }
            val (afterXp, earned) = grantXp(
                current.copy(subjects = updated),
                attribute = AttributeType.INT,
                baseXp = 45,
                studyMinutesDelta = 30
            )
            msg = "+$earned XP  [INT]  ${s.code} +1 TOPIC"
            afterXp
        }
        msg?.let { showToast(it, CardThemePreset.BLUE) }
    }

    fun rateFlashcard(cardId: String, rating: FlashcardRating) {
        var msg: String? = null
        updateState { current ->
            val todayEpoch = RpgEngine.todayEpochDay()
            val updated = current.flashcards.map { c ->
                if (c.id == cardId) {
                    c.copy(
                        dueEpochDay = todayEpoch + rating.intervalDays,
                        reviewCount = c.reviewCount + 1,
                        lastRating = rating.label
                    )
                } else c
            }
            val (afterXp, earned) = grantXp(
                current.copy(flashcards = updated),
                attribute = AttributeType.INT,
                baseXp = rating.xp
            )
            msg = "+$earned XP  [INT]  RECALL: ${rating.label}"
            afterXp
        }
        msg?.let { showToast(it, CardThemePreset.MONARCH) }
    }

    fun addFlashcard(subjectId: String, front: String, back: String) {
        if (front.isBlank() || back.isBlank()) return
        val card = Flashcard(
            id = "fc_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            front = front.trim(),
            back = back.trim(),
            dueEpochDay = RpgEngine.todayEpochDay()
        )
        updateState { it.copy(flashcards = listOf(card) + it.flashcards) }
        showToast("+ CARD ARCHIVED", CardThemePreset.MONARCH)
    }

    // --- FOCUS TIMER ---
    fun setFocusMode(mode: FocusMode) {
        if (_timer.value.isRunning) return
        val secs = mode.defaultMinutes * 60
        _timer.value = _timer.value.copy(
            mode = mode,
            totalSeconds = secs,
            remainingSeconds = secs,
            elapsedSeconds = 0,
            isPaused = false,
            hasPausedThisSession = false
        )
    }

    fun setFocusSubject(subjectId: String) {
        _timer.value = _timer.value.copy(subjectId = subjectId)
    }

    fun setFocusFullscreen(fullscreen: Boolean) {
        _timer.value = _timer.value.copy(isFullscreenOverlay = fullscreen)
    }

    fun startOrResumeTimer() {
        if (_timer.value.isRunning) return
        _timer.value = _timer.value.copy(isRunning = true, isPaused = false)
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timer.value.isRunning) {
                delay(1000L)
                val t = _timer.value
                if (!t.isRunning) break
                val newElapsed = t.elapsedSeconds + 1
                if (t.mode == FocusMode.STOPWATCH) {
                    _timer.value = t.copy(elapsedSeconds = newElapsed)
                } else {
                    val newRem = (t.remainingSeconds - 1).coerceAtLeast(0)
                    _timer.value = t.copy(remainingSeconds = newRem, elapsedSeconds = newElapsed)
                    if (newRem == 0) {
                        completeFocusSession(auto = true)
                        break
                    }
                }
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _timer.value = _timer.value.copy(isRunning = false, isPaused = true, hasPausedThisSession = true)
    }

    fun requestAbandonTimer() {
        if (_timer.value.elapsedSeconds > 10) {
            openModal(ActiveModal.AbandonFocusConfirm)
        } else {
            abandonTimerConfirmed()
        }
    }

    fun abandonTimerConfirmed() {
        timerJob?.cancel()
        val mode = _timer.value.mode
        _timer.value = FocusTimerState(
            mode = mode,
            subjectId = _timer.value.subjectId,
            totalSeconds = mode.defaultMinutes * 60,
            remainingSeconds = mode.defaultMinutes * 60
        )
        closeModal()
        showToast("SESSION ABANDONED", CardThemePreset.CRIMSON)
    }

    fun completeFocusSession(auto: Boolean = false) {
        timerJob?.cancel()
        val t = _timer.value
        val mins = (t.elapsedSeconds / 60).coerceAtLeast(if (auto) t.mode.defaultMinutes else 1)
        val focusXp = (mins * 3).coerceAtLeast(25)
        val intXp = (mins * 2).coerceAtLeast(15)
        val zeroPause = !t.hasPausedThisSession

        var earnedTotal = 0
        updateState { current ->
            val updatedSubjects = current.subjects.map {
                if (it.id == t.subjectId) it.copy(hoursLogged = it.hoursLogged + (mins / 60f)) else it
            }
            val updatedQuests = current.quests.map { q ->
                if (q.id == "q_daily_study" && !q.isCompleted && mins >= 1) {
                    q.copy(isCompleted = true, currentCount = q.targetCount, completedDate = RpgEngine.todayKey())
                } else q
            }
            val (s1, e1) = grantXp(
                current.copy(
                    subjects = updatedSubjects,
                    quests = updatedQuests,
                    totalFocusMinutes = current.totalFocusMinutes + mins,
                    zeroPauseStreak = if (zeroPause) current.zeroPauseStreak + 1 else 0
                ),
                attribute = AttributeType.FOC,
                baseXp = focusXp,
                studyMinutesDelta = mins
            )
            val (s2, e2) = grantXp(s1, attribute = AttributeType.INT, baseXp = intXp)
            earnedTotal = e1 + e2
            s2
        }

        val mode = t.mode
        _timer.value = FocusTimerState(
            mode = mode,
            subjectId = t.subjectId,
            totalSeconds = mode.defaultMinutes * 60,
            remainingSeconds = mode.defaultMinutes * 60
        )
        showToast("+$earnedTotal XP  [FOC+INT]  ${mins}m LOCKED", CardThemePreset.AMBER)
    }

    // --- SKILL TREE ---
    fun unlockSkillNode(nodeId: String) {
        var toastMsg: String? = null
        var toastTheme = CardThemePreset.MONARCH
        updateState { current ->
            val node = current.skillNodes.find { it.id == nodeId } ?: return@updateState current
            if (node.unlocked) return@updateState current
            val parentsReady = node.parentIds.all { pid ->
                current.skillNodes.any { it.id == pid && it.unlocked }
            }
            if (!parentsReady) {
                toastMsg = "PREREQUISITE CONDUIT LOCKED"
                toastTheme = CardThemePreset.CRIMSON
                return@updateState current
            }
            if (current.spendableXp < node.costXp) {
                toastMsg = "INSUFFICIENT XP (${node.costXp} NEEDED)"
                toastTheme = CardThemePreset.CRIMSON
                return@updateState current
            }
            val updatedNodes = current.skillNodes.map {
                if (it.id == nodeId) it.copy(unlocked = true) else it
            }
            toastMsg = "CONDUIT UNLOCKED: ${node.title}"
            current.copy(
                spendableXp = current.spendableXp - node.costXp,
                skillNodes = updatedNodes
            )
        }
        toastMsg?.let { showToast(it, toastTheme) }
    }

    // --- SETTINGS & BACKUP ---
    fun updateSettings(transform: (HudSettings) -> HudSettings) {
        updateState { it.copy(settings = transform(it.settings)) }
    }

    fun exportBackupJson(): String = storage.exportJson(_state.value)

    fun importBackupJson(raw: String): Boolean {
        val result = storage.importJson(raw)
        return result.fold(
            onSuccess = { loaded ->
                _state.value = RpgEngine.ensureDailyRollover(loaded)
                showToast("SYSTEM BACKUP RESTORED", CardThemePreset.AMBER)
                true
            },
            onFailure = {
                showToast("INVALID JSON BACKUP", CardThemePreset.CRIMSON)
                false
            }
        )
    }

    fun resetToZero() {
        val today = RpgEngine.todayKey()
        val empty = AppState(
            playerName = "PLAYER",
            totalXp = 0,
            spendableXp = 0,
            streakDays = 0,
            streakFreezes = 1,
            lastActiveDate = today,
            attributes = AttributeType.entries.map { AttributeStat(it, xp = 0, prevWeekXp = 0) },
            quests = listOf(
                Quest(
                    id = "q_daily_study",
                    title = "Deep Focus Session (25m+)",
                    description = "Complete one uninterrupted focus block.",
                    category = QuestCategory.DAILY,
                    difficulty = QuestDifficulty.C,
                    attribute = AttributeType.FOC,
                    xpReward = 120,
                    isUrgentDaily = true,
                    createdDate = today
                )
            ),
            subjects = emptyList(),
            flashcards = emptyList(),
            habits = emptyList(),
            dailyLogs = listOf(DailyLogEntry(date = today)),
            skillNodes = RpgEngine.createStarterState().skillNodes.map {
                it.copy(unlocked = it.parentIds.isEmpty())
            },
            settings = _state.value.settings
        )
        val evaluated = empty.copy(achievements = RpgEngine.evaluateAchievements(empty))
        _state.value = evaluated
        storage.saveState(evaluated)
        closeModal()
        showToast("DATA WIPED — LV.1 E-RANK READY", CardThemePreset.CRIMSON)
    }

    fun resetAllData() {
        val fresh = RpgEngine.createStarterState()
        _state.value = fresh
        storage.saveState(fresh)
        closeModal()
        showToast("SYSTEM REINITIALIZED", CardThemePreset.CRIMSON)
    }

    override fun onCleared() {
        timerJob?.cancel()
        toastJob?.cancel()
        super.onCleared()
    }
}
