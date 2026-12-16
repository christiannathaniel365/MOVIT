package com.example.movit.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
/**
 * Profil user di Firestore: `users/{uid}`.
 *
 * `uid` tidak disimpan sebagai field karena sudah menjadi nama dokumen.
 */
data class UserProfile(
    var nickname: String = "",
    /** Salah satu nilai dari [Level]. */
    var level: String = Level.BEGINNER,
    /** Target menit latihan per hari, dipakai di kartu Target Harian di Beranda. */
    var dailyTargetMin: Int = 15,
    /** "id" atau "en". */
    var language: String = "id",
    var createdAt: Timestamp = Timestamp.now(),
    /** Cache jumlah hari latihan berturut-turut. Diperbarui setiap exerciseLog disimpan. */
    var currentStreak: Int = 0,
    /** Tanggal latihan terakhir; null kalau user belum pernah latihan. */
    var lastWorkoutDate: Timestamp? = null,
)

/** Satu sesi latihan yang sudah selesai. */

/**
 * Hasil satu set dalam satu latihan.
 *
 * Disimpan sebagai elemen array `sets` di dalam dokumen [ExerciseLog], bukan koleksi
 * terpisah, supaya satu log beserta semua set-nya cukup dibaca satu kali.
 */
data class SetResult(
    /** Urutan set, dimulai dari 1. */
    var setNumber: Int = 0,
    /** Yang dilakukan: repetisi (gerakan REPS) atau detik (gerakan HOLD). */
    var totalAmount: Int = 0,
    /** Bagian dari [totalAmount] yang dinilai benar oleh model. */
    var correctAmount: Int = 0,
    /** Lama set ini dikerjakan, dalam detik. */
    var durationSec: Int = 0,
)

/**
 * Catatan satu gerakan yang dikerjakan user: `users/{uid}/exerciseLogs/{id}`.
 *
 * - Latihan bebas: field program bernilai null dan [targetSets] = 1.
 *   Setiap ronde (tombol Ulangi) disimpan sebagai dokumen baru.
 * - Latihan program: field program terisi, target disalin dari ProgramExercise.
 *
 * [level] dan semua nilai target adalah snapshot saat latihan dilakukan, supaya riwayat
 * tetap benar walaupun level user atau isi program berubah di kemudian hari.
 */
data class ExerciseLog(
    @DocumentId var id: String = "",
    /** id gerakan, sama dengan label kelas model ML (misalnya "push_up"). */
    var exerciseId: String = "",
    var programId: String? = null,
    var programDay: Int? = null,
    var programSequence: Int? = null,
    /** Level user saat latihan ini; salah satu nilai dari [Level]. */
    var level: String = Level.BEGINNER,
    var startedAt: Timestamp = Timestamp.now(),
    /** Lama seluruh latihan termasuk istirahat, dalam detik. */
    var durationSec: Int = 0,
    var targetSets: Int = 1,
    /** Target per set: repetisi (REPS) atau detik (HOLD). */
    var targetAmount: Int = 0,
    /** Batas waktu per set dalam detik, khusus gerakan REPS; null untuk HOLD. */
    var timeLimitSec: Int? = null,
    var sets: List<SetResult> = emptyList(),
) {
    /**
     * Skor 0–100 berdasarkan target. Dihitung di app, tidak disimpan ke Firestore.
     * Kelebihan di satu set tidak menutupi set lain yang kurang.
     */

    @get:Exclude

    val accuracyPercent: Int
        get() {
            val maxScore = targetSets * targetAmount
            if (maxScore == 0) return 0
            val achieved = sets.sumOf { minOf(it.correctAmount, targetAmount) }
            return achieved * 100 / maxScore
        }
}

/**
 * Kode level kebugaran user.
 *
 * Yang disimpan di Firestore adalah kode bahasa Inggris ini, bukan teks tampilan.
 * Teks "Pemula"/"Beginner" untuk UI diambil dari [MovitStrings] sesuai bahasa app.
 */
object Level {
    const val BEGINNER = "beginner"
    const val INTERMEDIATE = "intermediate"
    const val ADVANCED = "advanced"
}

