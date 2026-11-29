package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FinTrackRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for profile stream." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<Transaction>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for transactions stream." }
        val path = "users/$uid/transactions"
        emitAll(
            db.collection("users").document(uid).collection("transactions")
                .orderBy("occurredAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Transaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileAndSeedOnce(
        userId: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val profilePath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user initialization." }

            val profileRef = db.collection("users").document(uid)
            val existingSnapshot = profileRef.get().await()
            if (existingSnapshot.exists()) {
                return Result.success(Unit)
            }

            val safeName = displayName.trim().ifBlank { "FinTrack Member" }.take(80)
            val safeEmail = email?.trim()?.takeIf { it.isNotEmpty() }?.take(120)

            val profilePayload = buildMap<String, Any> {
                put("userId", uid)
                put("displayName", safeName)
                if (safeEmail != null) put("email", safeEmail)
                put("monthlyBudgetLimit", 2000.0)
                put("currencySymbol", "₹")
                put("seededDemoData", true)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            val batch = db.batch()
            batch.set(profileRef, profilePayload)

            val transactionsCol = profileRef.collection("transactions")
            FinTrackConstants.buildInitialSeedTransactions(uid).forEachIndexed { index, seed ->
                val docRef = transactionsCol.document("seed_txn_${index + 1}")
                batch.set(docRef, buildTransactionCreateMap(uid, seed))
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun updateMonthlyBudgetLimit(userId: String, newLimit: Double): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(newLimit > 0.0 && newLimit <= 10_000_000.0) {
                "Budget limit must be between ₹1 and ₹10,000,000."
            }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "monthlyBudgetLimit" to newLimit,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTransaction(userId: String, transaction: Transaction): Result<Unit> {
        var docPath = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            validateTransactionInput(transaction)

            val docRef = db.collection("users").document(uid).collection("transactions").document()
            docPath = docRef.path
            docRef.set(buildTransactionCreateMap(uid, transaction)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTransaction(
        userId: String,
        transactionId: String,
        updated: Transaction
    ): Result<Unit> {
        var docPath = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(transactionId.isNotBlank()) { "Transaction ID must not be blank." }
            validateTransactionInput(updated)

            val docRef = db.collection("users").document(uid)
                .collection("transactions").document(transactionId)
            docPath = docRef.path

            val updatePayload = buildMap<String, Any> {
                put("merchant", updated.merchant.trim().take(100))
                put("amount", updated.amount)
                put("category", updated.category.trim().take(40))
                put("paymentMethod", updated.paymentMethod.trim().take(60))
                put("statusTag", updated.statusTag.trim().take(30))
                put("monthKey", updated.monthKey.trim())
                put("dateLabel", updated.dateLabel.trim().take(40))
                put("timeLabel", updated.timeLabel.trim().take(20))
                put("occurredAtMillis", updated.occurredAtMillis)
                put("taxDeductible", updated.taxDeductible)
                put("recurring", updated.recurring)
                put("note", updated.note?.trim()?.take(300) ?: "")
                put("updatedAt", FieldValue.serverTimestamp())
            }

            docRef.update(updatePayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTaxDeductible(
        userId: String,
        transactionId: String,
        taxDeductible: Boolean,
        statusTag: String
    ): Result<Unit> {
        val docPath = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(transactionId.isNotBlank()) { "Transaction ID must not be blank." }
            require(statusTag.trim().isNotEmpty() && statusTag.trim().length <= 30) {
                "Status tag must be valid."
            }
            db.collection("users").document(uid)
                .collection("transactions").document(transactionId)
                .update(
                    mapOf(
                        "taxDeductible" to taxDeductible,
                        "statusTag" to statusTag.trim(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> {
        val docPath = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(transactionId.isNotBlank()) { "Transaction ID must not be blank." }
            db.collection("users").document(uid)
                .collection("transactions").document(transactionId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearSampleTransactions(userId: String, sampleIds: List<String>): Result<Int> {
        val collectionPath = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user batch delete." }
            val validatedIds = sampleIds.filter { it.startsWith(FinTrackConstants.SEED_TXN_PREFIX) }.distinct()
            if (validatedIds.isEmpty()) {
                return Result.success(0)
            }
            val collectionRef = db.collection("users").document(uid).collection("transactions")
            validatedIds.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { docId ->
                    batch.delete(collectionRef.document(docId))
                }
                batch.commit().await()
            }
            Result.success(validatedIds.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, collectionPath)
            Result.failure(e)
        }
    }

    private fun validateTransactionInput(t: Transaction) {
        require(t.merchant.trim().isNotEmpty() && t.merchant.trim().length <= 100) {
            "Merchant name must be between 1 and 100 characters."
        }
        require(t.amount > 0.0 && t.amount <= 10_000_000.0) {
            "Amount must be greater than ₹0 and at most ₹10,000,000."
        }
        require(t.category.trim().isNotEmpty() && t.category.trim().length <= 40) {
            "Category is required."
        }
        require(t.paymentMethod.trim().isNotEmpty() && t.paymentMethod.trim().length <= 60) {
            "Payment method is required."
        }
        require(t.statusTag.trim().isNotEmpty() && t.statusTag.trim().length <= 30) {
            "Status tag is required."
        }
        require(Regex("^[0-9]{4}-[0-9]{2}$").matches(t.monthKey.trim())) {
            "Month key must follow YYYY-MM format."
        }
        require(t.occurredAtMillis > 0L) {
            "Transaction timestamp must be valid."
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun buildTransactionCreateMap(uid: String, t: Transaction): Map<String, Any> {
        return mapOf(
            "userId" to uid,
            "merchant" to t.merchant.trim().take(100),
            "amount" to t.amount,
            "category" to t.category.trim().take(40),
            "paymentMethod" to t.paymentMethod.trim().take(60),
            "statusTag" to t.statusTag.trim().take(30),
            "monthKey" to t.monthKey.trim(),
            "dateLabel" to t.dateLabel.trim().take(40),
            "timeLabel" to t.timeLabel.trim().take(20),
            "occurredAtMillis" to t.occurredAtMillis,
            "taxDeductible" to t.taxDeductible,
            "recurring" to t.recurring,
            "note" to t.note?.trim()?.takeIf { it.isNotEmpty() }?.take(300),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
    }
}
