package com.northfield.mintloupe.data.firebase

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.mintloupe.BuildConfig
import com.northfield.mintloupe.domain.OpticalFilterMode
import com.northfield.mintloupe.domain.SpecimenKind
import com.northfield.mintloupe.domain.SpecimenRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseProvisioned: Boolean = false,
    val uid: String? = null,
    val displayEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncSummary: String = "Local offline vault active",
)

class CloudSyncRepository(private val context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudAuthState())
    val state: StateFlow<CloudAuthState> = _state.asStateFlow()

    fun refreshAuthState() {
        val provisioned = FirebaseApp.getApps(appContext).isNotEmpty()
        if (!provisioned) {
            _state.update {
                it.copy(
                    isFirebaseProvisioned = false,
                    uid = null,
                    displayEmail = null,
                    lastSyncSummary = "Offline preview (cloud config not bundled)",
                )
            }
            return
        }
        val auth = runCatching {
            FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }
        }.getOrNull()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseProvisioned = true,
                uid = user?.uid,
                displayEmail = user?.email,
                lastSyncSummary = if (user != null) {
                    "Tenant ${BuildConfig.FIREBASE_TENANT_ID} ready"
                } else {
                    "Optional sign-in ready"
                },
            )
        }
    }

    @SuppressLint("DiscouragedApi")
    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.Main) {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Firebase not provisioned in this build"))
        }
        runCatching {
            val webClientIdRes = appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
            val webClientId = if (webClientIdRes != 0) appContext.getString(webClientIdRes) else ""
            require(webClientId.isNotBlank()) { "Missing default_web_client_id for Google Sign-In" }

            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(activity, request)
            val tokenCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
            val auth = FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }
            val authResult = withContext(Dispatchers.IO) {
                auth.signInWithCredential(firebaseCred).await()
            }
            val user = authResult.user ?: error("Sign-in did not return user")
            _state.update {
                it.copy(
                    isFirebaseProvisioned = true,
                    uid = user.uid,
                    displayEmail = user.email ?: user.uid,
                    lastSyncSummary = "Signed in (${BuildConfig.FIREBASE_TENANT_ID})",
                )
            }
            user.email ?: user.uid
        }.onFailure { err ->
            _state.update { it.copy(lastSyncSummary = err.message ?: "Sign-in cancelled") }
        }
    }

    fun signOut() {
        if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            runCatching {
                FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }.signOut()
            }
        }
        _state.update {
            it.copy(
                uid = null,
                displayEmail = null,
                lastSyncSummary = "Signed out; local vault retained",
            )
        }
    }

    suspend fun syncSpecimensToCloud(localSpecimens: List<SpecimenRecord>): Result<List<SpecimenRecord>> =
        withContext(Dispatchers.IO) {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Cloud sync requires Firebase config"))
            }
            val auth = FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }
            val uid = auth.currentUser?.uid
                ?: return@withContext Result.failure(IllegalStateException("Sign in first to sync"))

            _state.update { it.copy(isSyncing = true) }
            runCatching {
                val db = FirebaseFirestore.getInstance(
                    FirebaseApp.getInstance(),
                    BuildConfig.FIRESTORE_DATABASE_ID,
                )
                val itemsRef = db.collection("users")
                    .document(uid)
                    .collection("records")
                    .document("coin_albums")
                    .collection("items")

                localSpecimens.forEach { record ->
                    val payload = mapOf(
                        "id" to record.id,
                        "title" to record.title,
                        "seriesId" to record.seriesId,
                        "mintMark" to record.mintMark,
                        "year" to record.year,
                        "kind" to record.kind.name,
                        "sheldonGrade" to record.sheldonGrade,
                        "metalSymbol" to record.metalSymbol,
                        "grossWeightGrams" to record.grossWeightGrams,
                        "netPurity" to record.netPurity,
                        "meltValueUsd" to record.meltValueUsd,
                        "filterUsed" to record.filterUsed.name,
                        "zoomLevel" to record.zoomLevel.toDouble(),
                        "rakingAngleDeg" to record.rakingAngleDeg,
                        "notes" to record.notes,
                        "varietyCode" to record.varietyCode,
                        "varietyVerified" to record.varietyVerified,
                        "updatedAtEpochMs" to record.updatedAtEpochMs,
                    )
                    itemsRef.document(record.id).set(payload, SetOptions.merge()).await()
                }

                val remoteSnap = itemsRef.get().await()
                val mergedById = localSpecimens.associateBy { it.id }.toMutableMap()
                remoteSnap.documents.forEach { doc ->
                    val id = doc.getString("id") ?: doc.id
                    val remoteUpdated = doc.getLong("updatedAtEpochMs") ?: 0L
                    val existing = mergedById[id]
                    if (existing == null || remoteUpdated > existing.updatedAtEpochMs) {
                        mergedById[id] = SpecimenRecord(
                            id = id,
                            title = doc.getString("title") ?: "Synced Specimen",
                            seriesId = doc.getString("seriesId") ?: "morgan_dollar",
                            mintMark = doc.getString("mintMark") ?: "P",
                            year = (doc.getLong("year") ?: 1921L).toInt(),
                            kind = runCatching {
                                SpecimenKind.valueOf(doc.getString("kind") ?: "COIN")
                            }.getOrDefault(SpecimenKind.COIN),
                            sheldonGrade = (doc.getLong("sheldonGrade") ?: 60L).toInt().coerceIn(1, 70),
                            metalSymbol = doc.getString("metalSymbol") ?: "Ag",
                            grossWeightGrams = doc.getDouble("grossWeightGrams") ?: 26.73,
                            netPurity = doc.getDouble("netPurity") ?: 0.90,
                            meltValueUsd = doc.getDouble("meltValueUsd") ?: 0.0,
                            filterUsed = runCatching {
                                OpticalFilterMode.valueOf(doc.getString("filterUsed") ?: "RAKING_CONTRAST")
                            }.getOrDefault(OpticalFilterMode.RAKING_CONTRAST),
                            zoomLevel = (doc.getDouble("zoomLevel") ?: 4.0).toFloat(),
                            rakingAngleDeg = (doc.getLong("rakingAngleDeg") ?: 45L).toInt(),
                            notes = doc.getString("notes") ?: "",
                            varietyCode = doc.getString("varietyCode") ?: "",
                            varietyVerified = doc.getBoolean("varietyVerified") ?: false,
                            updatedAtEpochMs = remoteUpdated,
                        )
                    }
                }
                val merged = mergedById.values.sortedByDescending { it.updatedAtEpochMs }
                _state.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncSummary = "Synced ${merged.size} items to ${BuildConfig.FIRESTORE_DATABASE_ID}",
                    )
                }
                merged
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncSummary = "Sync skipped: ${err.message ?: "offline"}",
                    )
                }
            }
        }
}
