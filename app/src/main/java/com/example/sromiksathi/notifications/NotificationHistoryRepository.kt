package com.example.sromiksathi.notifications

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.notificationStore by preferencesDataStore(name = "sromik_sathi_notification_history")

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val kind: String,
    val timestamp: Long,
    val isRead: Boolean
)

class NotificationHistoryRepository(private val context: Context) {
    private val historyKey = stringPreferencesKey("items")

    val notifications: Flow<List<AppNotification>> = context.notificationStore.data.map { prefs ->
        decode(prefs[historyKey].orEmpty())
    }

    suspend fun add(title: String, body: String, kind: String) {
        context.notificationStore.edit { prefs ->
            val existing = decode(prefs[historyKey].orEmpty())
            val now = System.currentTimeMillis()
            // A short deduplication window protects against a receiver retry writing twice.
            val duplicate = existing.any {
                it.kind == kind && it.title == title && it.body == body && now - it.timestamp < 60_000L
            }
            if (!duplicate) {
                val item = AppNotification(UUID.randomUUID().toString(), title, body, kind, now, false)
                prefs[historyKey] = encode((listOf(item) + existing).take(MAX_ITEMS))
            }
        }
    }

    suspend fun markRead(id: String) {
        update { items -> items.map { if (it.id == id) it.copy(isRead = true) else it } }
    }

    suspend fun markAllRead() {
        update { items -> items.map { it.copy(isRead = true) } }
    }

    suspend fun delete(id: String) {
        update { items -> items.filterNot { it.id == id } }
    }

    suspend fun clearRead() {
        update { items -> items.filterNot { it.isRead } }
    }

    private suspend fun update(transform: (List<AppNotification>) -> List<AppNotification>) {
        context.notificationStore.edit { prefs ->
            prefs[historyKey] = encode(transform(decode(prefs[historyKey].orEmpty())))
        }
    }

    private fun encode(items: List<AppNotification>): String = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("body", item.body)
                put("kind", item.kind)
                put("timestamp", item.timestamp)
                put("isRead", item.isRead)
            })
        }
    }.toString()

    private fun decode(raw: String): List<AppNotification> = runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            AppNotification(
                id = item.optString("id"),
                title = item.optString("title"),
                body = item.optString("body"),
                kind = item.optString("kind"),
                timestamp = item.optLong("timestamp"),
                isRead = item.optBoolean("isRead")
            )
        }.filter { it.id.isNotBlank() }.sortedByDescending { it.timestamp }
    }.getOrDefault(emptyList())

    companion object { private const val MAX_ITEMS = 100 }
}
