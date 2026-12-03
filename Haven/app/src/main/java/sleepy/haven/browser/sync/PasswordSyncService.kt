package sleepy.haven.browser.sync

import android.content.Context
import sleepy.haven.browser.data.AccountStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URI

/** How the last password sync went: records that could not be read, or why it failed outright. */
data class PasswordSyncStatus(val skipped: Int = 0, val error: String? = null)

/** Read-only Firefox Sync logins import. Page sessions and cookies are not part of this collection. */
object PasswordSyncService {
    const val COLLECTION = "passwords"

    private val _status = MutableStateFlow(PasswordSyncStatus())
    val status = _status.asStateFlow()

    private val _savedLogins = MutableStateFlow<List<SyncedLogin>>(emptyList())
    val savedLogins = _savedLogins.asStateFlow()
    @Volatile private var cacheLoaded = false

    suspend fun loadCached(context: Context) = withContext(Dispatchers.IO) {
        if (cacheLoaded) return@withContext
        val generation = AccountStore.currentGeneration
        val logins = AccountStore.loadSyncedPasswords(context)
        if (!AccountStore.isCurrent(generation)) throw SyncError.NotSignedIn
        _savedLogins.value = logins
        cacheLoaded = true
    }

    suspend fun refresh(context: Context): List<SyncedLogin> = withContext(Dispatchers.IO) {
        try {
            refreshOnce(context)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The menu shows why, instead of the logins just never turning up.
            val detail = e.message?.takeIf { it.isNotBlank() }?.take(120)
            _status.value = PasswordSyncStatus(error = e.javaClass.simpleName + (detail?.let { ": $it" } ?: ""))
            throw e
        }
    }

    private suspend fun refreshOnce(context: Context): List<SyncedLogin> {
        val generation = AccountStore.currentGeneration
        val account = AccountStore.load(context)?.takeUnless { it.isDemo }
            ?: throw SyncError.NotSignedIn
        loadCached(context)
        var skipped = 0
        var firstFailure: Exception? = null
        val refreshed = AccountStore.withClient(context) { client ->
            // A retry after an expired token runs this again: count from zero.
            skipped = 0
            firstFailure = null
            val records = client.getCollectionWithMetadata(COLLECTION).records
            val decoded = records.mapNotNull { record ->
                if (record.optBoolean("deleted")) return@mapNotNull null
                // One record that cannot be read must not lose the others.
                try {
                    decodeRecord(record.optString("id"), client.decryptRecord(COLLECTION, record))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    skipped++
                    if (firstFailure == null) firstFailure = e
                    null
                }
            }.distinctBy(SyncedLogin::id)
            val failure = firstFailure
            // Nothing readable at all is a failure, not an empty list.
            if (decoded.isEmpty() && failure != null) throw failure
            decoded
        }
        AccountStore.saveSyncedPasswords(context, refreshed, account.uid, generation)
        _savedLogins.value = refreshed
        _status.value = PasswordSyncStatus(skipped = skipped)
        return refreshed
    }

    fun clearMemory() {
        _savedLogins.value = emptyList()
        _status.value = PasswordSyncStatus()
        cacheLoaded = false
    }

    internal fun decodeRecord(recordId: String, cleartext: JSONObject): SyncedLogin? {
        if (cleartext.optBoolean("deleted")) return null
        val id = cleartext.optString("id").ifEmpty { recordId }
        val hostname = cleartext.optString("hostname")
        val uri = runCatching { URI(hostname) }.getOrNull() ?: return null
        if (id.isEmpty() || uri.scheme?.lowercase() !in setOf("http", "https") || uri.host.isNullOrEmpty()) {
            return null
        }
        val password = cleartext.optString("password")
        if (password.isEmpty()) return null

        fun optionalString(key: String): String? =
            cleartext.optString(key).takeIf { it.isNotEmpty() && it != "null" }

        return SyncedLogin(
            id = id,
            hostname = hostname,
            formSubmitUrl = optionalString("formSubmitURL"),
            httpRealm = optionalString("httpRealm"),
            username = cleartext.optString("username"),
            password = password,
            usernameField = cleartext.optString("usernameField"),
            passwordField = cleartext.optString("passwordField"),
        )
    }
}
