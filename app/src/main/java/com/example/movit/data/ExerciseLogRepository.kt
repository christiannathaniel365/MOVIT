package com.example.movit.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Akses ke koleksi `users/{uid}/exerciseLogs` milik user yang sedang login.
 */
class ExerciseLogRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {

    /** Koleksi log milik user yang sedang login, atau null kalau belum login. */
    private fun logsCollection(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return db.collection("users").document(uid).collection("exerciseLogs")
    }

    /**
     * Menyimpan satu log latihan.
     *
     * Tidak menunggu jawaban server supaya tetap jalan saat offline;
     * Firestore mengirim datanya otomatis begitu koneksi kembali.
     *
     * @return false kalau user belum login, true kalau penyimpanan sudah dijadwalkan.
     */
    fun save(log: ExerciseLog): Boolean {
        val collection = logsCollection() ?: return false
        collection.add(log)
            .addOnFailureListener { Log.e(TAG, "Gagal menyimpan exerciseLog", it) }
        return true
    }

    /**
     * Memantau log terbaru secara realtime, urut dari yang paling baru.
     * Daftar otomatis diperbarui setiap ada log baru tersimpan.
     */
    fun observeRecent(limit: Long = 50): Flow<List<ExerciseLog>> = callbackFlow {
        val collection = logsCollection()
        if (collection == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = collection
            .orderBy("startedAt", Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Gagal membaca exerciseLogs", error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(ExerciseLog::class.java).orEmpty())
            }
        awaitClose { registration.remove() }
    }

    private companion object {
        const val TAG = "MOVIT-ExerciseLog"
    }
}