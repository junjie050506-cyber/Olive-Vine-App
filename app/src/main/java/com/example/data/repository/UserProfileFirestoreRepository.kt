package com.example.data.repository

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE,
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

/**
 * Syncs the authenticated user's profile with the provisioned custom Firestore database.
 */
class UserProfileFirestoreRepository(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val db: FirebaseFirestore by lazy {
        val databaseId = appContext.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(databaseId)
    }

    private fun usersCollection() = db.collection("users")

    private fun handleFirestoreError(
        error: Exception,
        operationType: OperationType,
        path: String?,
    ) {
        val currentUser = Firebase.auth.currentUser
        val providerArray = JSONArray().apply {
            currentUser?.providerData?.forEach { info ->
                put(
                    JSONObject().apply {
                        put("providerId", info.providerId)
                        put("displayName", info.displayName)
                        put("email", info.email)
                    },
                )
            }
        }
        val payload = JSONObject().apply {
            put("error", error.message ?: error.toString())
            put("operationType", operationType.name.lowercase())
            put("path", path ?: JSONObject.NULL)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid ?: JSONObject.NULL)
                    put("email", currentUser?.email ?: JSONObject.NULL)
                    put("emailVerified", currentUser?.isEmailVerified ?: false)
                    put("providerInfo", providerArray)
                },
            )
        }
        Log.e(TAG, "Firestore Error: $payload", error)
    }

    suspend fun syncSignedInUserProfile(
        user: FirebaseUser,
        fallbackName: String,
    ): Result<UserProfileDoc> {
        val docPath = "users/${user.uid}"
        val docRef = usersCollection().document(user.uid)
        val googleProvider = user.providerData.firstOrNull { it.providerId == "google.com" }
        val googleName = (user.displayName ?: googleProvider?.displayName)
            ?.trim()
            ?.take(MAX_NAME_LENGTH)
            ?.takeIf { it.isNotBlank() }
        val resolvedEmail = (user.email ?: googleProvider?.email)
            ?.trim()
            ?.take(MAX_EMAIL_LENGTH)
            ?.takeIf { it.isNotBlank() }

        return try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val initialName = (googleName ?: fallbackName.trim().take(MAX_NAME_LENGTH))
                    .ifBlank { DEFAULT_USER_NAME }
                val createPayload = buildMap<String, Any> {
                    put("userId", user.uid)
                    put("displayName", initialName)
                    if (resolvedEmail != null) {
                        put("email", resolvedEmail)
                    }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
                Result.success(
                    UserProfileDoc(
                        userId = user.uid,
                        displayName = initialName,
                        email = resolvedEmail,
                    ),
                )
            } else {
                val existingDoc = snapshot.toObject(UserProfileDoc::class.java)
                val effectiveName = googleName
                    ?: existingDoc?.displayName
                        ?.trim()
                        ?.take(MAX_NAME_LENGTH)
                        ?.takeIf { it.isNotBlank() }
                    ?: fallbackName.trim().take(MAX_NAME_LENGTH).ifBlank { DEFAULT_USER_NAME }

                val updates = buildMap<String, Any> {
                    put("displayName", effectiveName)
                    if (resolvedEmail != null) {
                        put("email", resolvedEmail)
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
                Result.success(
                    UserProfileDoc(
                        userId = user.uid,
                        displayName = effectiveName,
                        email = resolvedEmail ?: existingDoc?.email,
                        createdAt = existingDoc?.createdAt,
                        updatedAt = existingDoc?.updatedAt,
                    ),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(
        userId: String,
        displayName: String,
    ): Result<Unit> {
        val cleaned = displayName.trim().take(MAX_NAME_LENGTH)
        if (cleaned.isEmpty()) return Result.success(Unit)

        val docPath = "users/$userId"
        val docRef = usersCollection().document(userId)
        return try {
            val updates = mapOf<String, Any>(
                "displayName" to cleaned,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "UserProfileFirestore"
        const val DEFAULT_USER_NAME = "Friend"
        const val MAX_NAME_LENGTH = 80
        const val MAX_EMAIL_LENGTH = 254
    }
}
