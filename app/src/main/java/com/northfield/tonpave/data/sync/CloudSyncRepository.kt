package com.northfield.tonpave.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.tonpave.BuildConfig
import com.northfield.tonpave.domain.PavingQuote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class CloudAuthState(
    val isAvailable: Boolean = false,
    val uid: String? = null,
    val email: String? = null,
    val lastSyncMessage: String? = null,
    val isSyncing: Boolean = false,
)

class CloudSyncRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _authState = MutableStateFlow(CloudAuthState())
    val authState: StateFlow<CloudAuthState> = _authState.asStateFlow()

    fun refreshAuthState() {
        val available = hasFirebaseApp()
        if (!available) {
            _authState.value = CloudAuthState(isAvailable = false)
            return
        }
        val user = tenantAuth()?.currentUser
        _authState.value = CloudAuthState(
            isAvailable = true,
            uid = user?.uid,
            email = user?.email,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.Main) {
        if (!hasFirebaseApp()) {
            return@withContext Result.failure(IllegalStateException("Firebase not configured in offline build"))
        }
        val webClientId = resolveWebClientId()
        if (webClientId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Missing Google Web Client ID"))
        }
        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val auth = tenantAuth() ?: error("FirebaseAuth unavailable")
                auth.signInWithCredential(firebaseCred).await()
                refreshAuthState()
            } else {
                error("Unsupported credential type")
            }
        }
    }

    suspend fun syncQuotes(quotes: List<PavingQuote>): Result<Int> = withContext(Dispatchers.IO) {
        if (!hasFirebaseApp()) {
            return@withContext Result.failure(IllegalStateException("Offline build"))
        }
        val auth = tenantAuth()
        val uid = auth?.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Not signed in"))

        _authState.value = _authState.value.copy(isSyncing = true, lastSyncMessage = null)
        val result = runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            var count = 0
            quotes.take(100).forEach { quote ->
                val payload = mapOf(
                    "id" to quote.id,
                    "title" to quote.title,
                    "clientName" to quote.clientName,
                    "clientAddress" to quote.clientAddress,
                    "updatedAtEpochMs" to quote.updatedAtEpochMs,
                    "payloadJson" to json.encodeToString(quote),
                )
                db.collection("users")
                    .document(uid)
                    .collection("records")
                    .document("paving_quotes")
                    .collection("items")
                    .document(quote.id)
                    .set(payload, SetOptions.merge())
                    .await()
                count++
            }
            count
        }
        _authState.value = _authState.value.copy(
            isSyncing = false,
            lastSyncMessage = result.fold(
                onSuccess = { "Synced $it bid(s) to cloud" },
                onFailure = { it.localizedMessage ?: "Sync failed" },
            ),
        )
        result
    }

    fun signOut() {
        tenantAuth()?.signOut()
        refreshAuthState()
    }

    private fun hasFirebaseApp(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? =
        if (hasFirebaseApp()) {
            runCatching {
                FirebaseAuth.getInstance().apply {
                    setTenantId(BuildConfig.FIREBASE_TENANT_ID)
                }
            }.getOrNull()
        } else {
            null
        }

    private fun resolveWebClientId(): String {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        return if (resId != 0) context.getString(resId) else ""
    }
}
