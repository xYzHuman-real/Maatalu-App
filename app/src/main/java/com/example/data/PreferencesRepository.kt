package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.domain.SpeechSpeed
import com.example.domain.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.maataluDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "maatalu_preferences",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val NATIVE_LANGUAGE = stringPreferencesKey("native_language")
        val SENDING_LANGUAGE = stringPreferencesKey("sending_language")
        val SPEECH_SPEED = stringPreferencesKey("speech_speed")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PRIVACY_POLICY_ACCEPTED = booleanPreferencesKey("privacy_policy_accepted")
        val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")
        val AUTH_MODE = stringPreferencesKey("auth_mode")
        val AUTH_DISPLAY_NAME = stringPreferencesKey("auth_display_name")
        val AUTH_EMAIL = stringPreferencesKey("auth_email")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val PERMISSIONS_ONBOARDING_COMPLETED = booleanPreferencesKey("permissions_onboarding_completed")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val READ_NOTIFICATION_IDS = stringSetPreferencesKey("read_notification_ids")
        val CLEARED_NOTIFICATION_IDS = stringSetPreferencesKey("cleared_notification_ids")
        val READ_INCOMING_MESSAGE_IDS = stringSetPreferencesKey("read_incoming_message_ids")
        val RECENT_CONTACT_IDS = stringPreferencesKey("recent_contact_ids_csv")
    }

    val preferencesFlow: Flow<UserPreferences> = context.maataluDataStore.data
        .catch {
            // Gracefully handle corrupted or unreadable stored data without crashing
            emit(emptyPreferences())
        }
        .map { prefs ->
            val recentCsv = prefs[Keys.RECENT_CONTACT_IDS].orEmpty()
            val recentList = recentCsv
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(5)

            UserPreferences(
                nativeLanguage = AppLanguage.fromCode(prefs[Keys.NATIVE_LANGUAGE]),
                sendingLanguage = AppLanguage.fromCode(prefs[Keys.SENDING_LANGUAGE]),
                speechSpeed = SpeechSpeed.fromKey(prefs[Keys.SPEECH_SPEED]),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                privacyPolicyAccepted = prefs[Keys.PRIVACY_POLICY_ACCEPTED] ?: false,
                termsAccepted = prefs[Keys.TERMS_ACCEPTED] ?: false,
                authMode = com.example.domain.AuthSessionMode.fromKey(prefs[Keys.AUTH_MODE]),
                authDisplayName = prefs[Keys.AUTH_DISPLAY_NAME].orEmpty(),
                authEmail = prefs[Keys.AUTH_EMAIL].orEmpty(),
                tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
                permissionsOnboardingCompleted = prefs[Keys.PERMISSIONS_ONBOARDING_COMPLETED] ?: false,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
                readNotificationIds = prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet(),
                clearedNotificationIds = prefs[Keys.CLEARED_NOTIFICATION_IDS] ?: emptySet(),
                readIncomingMessageIds = prefs[Keys.READ_INCOMING_MESSAGE_IDS] ?: emptySet(),
                recentContactIds = recentList
            )
        }

    private suspend fun safeEdit(transform: (MutablePreferences) -> Unit) {
        runCatching {
            context.maataluDataStore.edit { prefs ->
                transform(prefs)
            }
        }
    }

    suspend fun setNativeLanguage(language: AppLanguage) {
        safeEdit { prefs ->
            prefs[Keys.NATIVE_LANGUAGE] = language.code
        }
    }

    suspend fun setSendingLanguage(language: AppLanguage) {
        safeEdit { prefs ->
            prefs[Keys.SENDING_LANGUAGE] = language.code
        }
    }

    suspend fun setSpeechSpeed(speed: SpeechSpeed) {
        safeEdit { prefs ->
            prefs[Keys.SPEECH_SPEED] = speed.key
        }
    }

    suspend fun completeOnboarding(nativeLanguage: AppLanguage, sendingLanguage: AppLanguage) {
        safeEdit { prefs ->
            prefs[Keys.NATIVE_LANGUAGE] = nativeLanguage.code
            prefs[Keys.SENDING_LANGUAGE] = sendingLanguage.code
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setConsentStatus(privacyAccepted: Boolean, termsAccepted: Boolean) {
        safeEdit { prefs ->
            prefs[Keys.PRIVACY_POLICY_ACCEPTED] = privacyAccepted
            prefs[Keys.TERMS_ACCEPTED] = termsAccepted
        }
    }

    suspend fun setAuthSession(
        mode: com.example.domain.AuthSessionMode,
        displayName: String = "",
        email: String = ""
    ) {
        safeEdit { prefs ->
            prefs[Keys.AUTH_MODE] = mode.key
            prefs[Keys.AUTH_DISPLAY_NAME] = displayName
            prefs[Keys.AUTH_EMAIL] = email
        }
    }

    suspend fun setTutorialCompleted(completed: Boolean) {
        safeEdit { prefs ->
            prefs[Keys.TUTORIAL_COMPLETED] = completed
        }
    }

    suspend fun setPermissionsOnboardingCompleted(completed: Boolean) {
        safeEdit { prefs ->
            prefs[Keys.PERMISSIONS_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        safeEdit { prefs ->
            prefs[Keys.REDUCED_MOTION] = enabled
        }
    }

    suspend fun markNotificationRead(id: String) {
        if (id.isBlank()) return
        safeEdit { prefs ->
            val current = prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()
            prefs[Keys.READ_NOTIFICATION_IDS] = current + id
        }
    }

    suspend fun markAllNotificationsRead(ids: Collection<String>) {
        if (ids.isEmpty()) return
        safeEdit { prefs ->
            val current = prefs[Keys.READ_NOTIFICATION_IDS] ?: emptySet()
            prefs[Keys.READ_NOTIFICATION_IDS] = current + ids
        }
    }

    suspend fun clearNotifications(ids: Collection<String>) {
        if (ids.isEmpty()) return
        safeEdit { prefs ->
            val current = prefs[Keys.CLEARED_NOTIFICATION_IDS] ?: emptySet()
            prefs[Keys.CLEARED_NOTIFICATION_IDS] = current + ids
        }
    }

    suspend fun restoreAllDemoNotifications() {
        safeEdit { prefs ->
            prefs[Keys.CLEARED_NOTIFICATION_IDS] = emptySet()
            prefs[Keys.READ_NOTIFICATION_IDS] = emptySet()
        }
    }

    suspend fun markIncomingMessageRead(id: String) {
        if (id.isBlank()) return
        safeEdit { prefs ->
            val current = prefs[Keys.READ_INCOMING_MESSAGE_IDS] ?: emptySet()
            prefs[Keys.READ_INCOMING_MESSAGE_IDS] = current + id
        }
    }

    suspend fun recordRecentContact(contactId: String) {
        if (contactId.isBlank()) return
        safeEdit { prefs ->
            val existing = prefs[Keys.RECENT_CONTACT_IDS]
                .orEmpty()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() && it != contactId }
            val updated = (listOf(contactId) + existing).take(5)
            prefs[Keys.RECENT_CONTACT_IDS] = updated.joinToString(",")
        }
    }
}
