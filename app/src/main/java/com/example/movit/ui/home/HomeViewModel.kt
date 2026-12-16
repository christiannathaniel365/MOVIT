package com.example.movit.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movit.data.ExerciseLog
import com.example.movit.data.ExerciseLogRepository
import com.example.movit.data.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

/** Semua data yang ditampilkan di Beranda. */
data class HomeUiState(
    val nickname: String = "",
    val streak: Int = 0,
    val dailyTargetMin: Int = 15,
    /** Total menit latihan hari ini, dari semua exerciseLog hari ini. */
    val minutesToday: Int = 0,
    /** Log paling baru; null kalau user belum pernah latihan. */
    val lastLog: ExerciseLog? = null,
    val isLoading: Boolean = true,
    /**
     * Skor 5 log terakhir untuk gerakan yang sama dengan [lastLog],
     * urut dari yang paling lama ke yang paling baru (untuk grafik batang).
     */
    val recentScores: List<Int> = emptyList(),
)

/**
 * Menyiapkan data Beranda dari profil user dan riwayat exerciseLogs.
 *
 * [load] dipanggil setiap kali Beranda tampil, supaya data selalu milik akun yang sedang
 * login (ViewModel bisa hidup lebih lama dari satu sesi login).
 */
class HomeViewModel(
    private val userRepo: UserRepository = UserRepository(),
    private val logRepo: ExerciseLogRepository = ExerciseLogRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Pemantau log yang sedang berjalan; dihentikan sebelum memulai yang baru. */
    private var logsJob: Job? = null

    fun load() {
        // 1. Profil: dibaca sekali
        viewModelScope.launch {
            val profile = userRepo.getProfile().getOrNull()
            _uiState.update {
                it.copy(
                    nickname = profile?.nickname.orEmpty(),
                    streak = profile?.currentStreak ?: 0,
                    dailyTargetMin = profile?.dailyTargetMin ?: 15,
                )
            }
        }

        // 2. Log: dipantau realtime, Beranda otomatis update setelah latihan baru tersimpan
        logsJob?.cancel()
        logsJob = viewModelScope.launch {
            logRepo.observeRecent(limit = 50).collect { logs ->
                _uiState.update {
                    it.copy(
                        lastLog = logs.firstOrNull(),
                        minutesToday = minutesToday(logs),
                        recentScores = recentScores(logs),
                        isLoading = false,
                    )
                }
            }
        }
    }

    /** Jumlah menit dari log yang dimulai sejak pukul 00:00 hari ini. */
    private fun minutesToday(logs: List<ExerciseLog>): Int {
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        val seconds = logs
            .filter { !it.startedAt.toDate().before(startOfToday) }
            .sumOf { it.durationSec }
        return seconds / 60
    }
    /** Skor 5 log terakhir untuk gerakan yang sama dengan log terbaru, dari lama ke baru. */
    private fun recentScores(logs: List<ExerciseLog>): List<Int> {
        val latest = logs.firstOrNull() ?: return emptyList()
        return logs
            .filter { it.exerciseId == latest.exerciseId }
            .take(5)
            .map { it.accuracyPercent }
            .reversed()
    }
}