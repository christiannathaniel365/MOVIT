package com.example.movit.data.catalog

import com.example.movit.data.Level

/** Cara sebuah gerakan diukur. */
enum class ExerciseType {
    /** Dihitung per repetisi, misalnya push-up. */
    REPS,
    /** Dihitung per detik tahan, misalnya plank. */
    HOLD,
}

/**
 * Target latihan bebas untuk satu level.
 *
 * @property targetAmount repetisi (REPS) atau detik (HOLD) yang harus dicapai.
 * @property timeLimitSec batas waktu dalam detik, khusus REPS; null untuk HOLD.
 */
data class ExerciseTarget(
    val targetAmount: Int,
    val timeLimitSec: Int? = null,
)

/**
 * Info satu gerakan. Katalog ini disimpan di kode app, bukan di Firestore.
 *
 * [id] harus sama dengan label kelas model ML dan **tidak boleh diganti** setelah dipakai,
 * karena dirujuk oleh `exerciseLogs.exerciseId` milik user.
 */
data class ExerciseInfo(
    val id: String,
    /** Nama tampilan; tetap bahasa Inggris di kedua bahasa app. */
    val name: String,
    val type: ExerciseType,
    /** Salah satu nilai dari [Level]. */
    val recommendedLevel: String,
    val description: String,
    /** Path model di folder assets. */
    val modelFile: String,
    /** Target latihan bebas per level. Key = nilai dari [Level]. */
    val targets: Map<String, ExerciseTarget>,
)

/** Daftar semua gerakan yang didukung MOVIT. */
object Exercises {

    val all: List<ExerciseInfo> = listOf(
        ExerciseInfo(
            id = "push_up_on_knees",
            name = "Knee Push-up",
            type = ExerciseType.REPS,
            recommendedLevel = Level.BEGINNER,
            description = "Push-up dengan lutut menempel di lantai. Cocok untuk pemula.",
            modelFile = "models/push_up_on_knees.tflite",
            targets = mapOf(
                Level.BEGINNER to ExerciseTarget(targetAmount = 8, timeLimitSec = 60),
                Level.INTERMEDIATE to ExerciseTarget(targetAmount = 12, timeLimitSec = 60),
                Level.ADVANCED to ExerciseTarget(targetAmount = 15, timeLimitSec = 60),
            ),
        ),
        ExerciseInfo(
            id = "push_up",
            name = "Push-up",
            type = ExerciseType.REPS,
            recommendedLevel = Level.INTERMEDIATE,
            description = "Push-up standar dengan tubuh lurus dari kepala sampai tumit.",
            modelFile = "models/push_up.tflite",
            targets = mapOf(
                Level.BEGINNER to ExerciseTarget(targetAmount = 5, timeLimitSec = 60),
                Level.INTERMEDIATE to ExerciseTarget(targetAmount = 10, timeLimitSec = 60),
                Level.ADVANCED to ExerciseTarget(targetAmount = 15, timeLimitSec = 60),
            ),
        ),
        ExerciseInfo(
            id = "elbow_plank",
            name = "Elbow Plank",
            type = ExerciseType.HOLD,
            recommendedLevel = Level.BEGINNER,
            description = "Tahan tubuh lurus dengan bertumpu pada siku dan ujung kaki.",
            modelFile = "models/elbow_plank.tflite",
            targets = mapOf(
                Level.BEGINNER to ExerciseTarget(targetAmount = 20),
                Level.INTERMEDIATE to ExerciseTarget(targetAmount = 30),
                Level.ADVANCED to ExerciseTarget(targetAmount = 45),
            ),
        ),
        // TODO: high_plank dan side_plank (lihat tantangan)
        ExerciseInfo(
            id = "high_plank",
            name = "High Plank",
            type = ExerciseType.HOLD,
            recommendedLevel = Level.BEGINNER,
            description = "Tahan tubuh lurus dengan bertumpu pada telapak tangan dan ujung kaki.",
            modelFile = "models/high_plank.tflite",
            targets = mapOf(
                Level.BEGINNER to ExerciseTarget(targetAmount = 15),
                Level.INTERMEDIATE to ExerciseTarget(targetAmount = 25),
                Level.ADVANCED to ExerciseTarget(targetAmount = 40),
            ),
        ),
        ExerciseInfo(
            id = "side_plank",
            name = "Side Plank",
            type = ExerciseType.HOLD,
            recommendedLevel = Level.INTERMEDIATE,
            description = "Tahan tubuh lurus ke samping dengan bertumpu pada siku dan ujung kaki.",
            modelFile = "models/side_plank.tflite",
            targets = mapOf(
                Level.BEGINNER to ExerciseTarget(targetAmount = 10),
                Level.INTERMEDIATE to ExerciseTarget(targetAmount = 20),
                Level.ADVANCED to ExerciseTarget(targetAmount = 30),
            ),
        ),
    )

    /** Cari gerakan berdasarkan [id]; null kalau tidak ditemukan. */
    fun byId(id: String): ExerciseInfo? = all.firstOrNull { it.id == id }
}