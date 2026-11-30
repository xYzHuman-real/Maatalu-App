package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.domain.AppLanguage
import com.example.domain.AuthSessionMode
import com.example.domain.SpeechSpeed
import com.example.permissions.PermissionStatusChecker
import com.example.viewmodel.MaataluViewModel
import com.example.viewmodel.NavigationEvent
import com.example.viewmodel.SendStep
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    /**
     * Pumps Robolectric's Main Looper (including delayed Handler posts used by Dispatchers.Main
     * and ViewModel coroutines) while waiting for asynchronous DataStore/Room/Flow updates.
     */
    private fun awaitCondition(
        timeoutMs: Long = 15_000L,
        failureMessage: String = "Condition was not satisfied within ${timeoutMs}ms",
        predicate: () -> Boolean
    ) {
        val mainLooper = shadowOf(Looper.getMainLooper())
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            mainLooper.idle()
            if (predicate()) return
            mainLooper.idleFor(Duration.ofMillis(50))
            Thread.sleep(25)
        }
        mainLooper.idle()
        assertTrue(failureMessage, predicate())
    }

    @Test
    fun `app name string resource matches Maatalu`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Maatalu", appName)
    }

    @Test
    fun `MainActivity launches cleanly without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).create().start().resume()
        val activity = controller.get()
        assertNotNull(activity)
        shadowOf(Looper.getMainLooper()).idle()
        controller.pause().stop().destroy()
    }

    @Test
    fun `ViewModel voice commands route correctly and handle unrecognized speech safely`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MaataluViewModel(app)
        val emittedEvents = mutableListOf<NavigationEvent>()
        val testScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

        try {
            testScope.launch {
                viewModel.navEvents.collect { emittedEvents.add(it) }
            }
            shadowOf(Looper.getMainLooper()).idle()

            // 1. Send message directly to a named demo contact
            viewModel.handleVoiceCommandText("Send a message to Lakshmi", currentRoute = "home")
            awaitCondition(failureMessage = "Expected SendMessage navigation event for Lakshmi") {
                emittedEvents.contains(NavigationEvent.ToSendMessage) &&
                    viewModel.sendUiState.value.selectedContact?.name == "Lakshmi"
            }
            assertEquals(SendStep.COMPOSE_MESSAGE, viewModel.sendUiState.value.step)

            // 2. Read latest message opens an incoming message & navigates to Listen Messages
            viewModel.handleVoiceCommandText("Read my latest message", currentRoute = "home")
            awaitCondition(failureMessage = "Expected ListenMessages navigation event") {
                emittedEvents.contains(NavigationEvent.ToListenMessages) &&
                    viewModel.activeIncomingMessageId.value != null
            }

            // 3. Speak slower updates speech speed preference
            viewModel.handleVoiceCommandText("Speak slower", currentRoute = "listen_messages")
            awaitCondition(failureMessage = "Expected SpeechSpeed.SLOW preference update") {
                viewModel.preferences.value.speechSpeed == SpeechSpeed.SLOW
            }
            assertEquals(SpeechSpeed.SLOW, viewModel.preferences.value.speechSpeed)

            // 4. Unrecognized speech shows friendly error feedback without crashing
            viewModel.handleVoiceCommandText("xyzzy unknown gibberish", currentRoute = "home")
            awaitCondition(failureMessage = "Expected friendly error feedback for unrecognized speech") {
                viewModel.homeVoiceFeedback.value.isError &&
                    viewModel.homeVoiceFeedback.value.assistantMessage.isNotBlank()
            }
        } finally {
            testScope.cancel()
            viewModel.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `send message workflow validates empty drafts, translates, and prevents duplicate sends`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MaataluViewModel(app)
        val contact = viewModel.demoContacts.first()

        try {
            // Step 1: Select contact
            viewModel.selectContactForMessage(contact)
            assertEquals(SendStep.COMPOSE_MESSAGE, viewModel.sendUiState.value.step)

            // Step 2: Blank message validation
            viewModel.translateAndPreviewMessage()
            assertNotNull(viewModel.sendUiState.value.validationError)
            assertEquals(SendStep.COMPOSE_MESSAGE, viewModel.sendUiState.value.step)

            // Step 3: Enter phrase and translate to Hindi
            viewModel.updateDraftMessage("I reached home safely.")
            assertNull(viewModel.sendUiState.value.validationError)
            viewModel.translateAndPreviewMessage(AppLanguage.HINDI)

            awaitCondition(failureMessage = "Expected translation to complete in REVIEW_TRANSLATION step") {
                !viewModel.sendUiState.value.isTranslating &&
                    viewModel.sendUiState.value.step == SendStep.REVIEW_TRANSLATION &&
                    viewModel.sendUiState.value.translatedMessage.isNotBlank()
            }
            assertTrue(viewModel.sendUiState.value.translatedMessage.contains("घर"))

            // Step 4: Confirm send (invoke twice rapidly to test duplicate-send protection)
            viewModel.confirmAndSendDemoMessage()
            viewModel.confirmAndSendDemoMessage()

            awaitCondition(failureMessage = "Expected simulated send to reach SENT_SUCCESS") {
                viewModel.sendUiState.value.step == SendStep.SENT_SUCCESS &&
                    !viewModel.sendUiState.value.isSending
            }
            assertFalse(viewModel.sendUiState.value.isSending)
            assertTrue(viewModel.sendUiState.value.lastSentTimestamp > 0L)

            // Recent contact should be persisted in preferences
            awaitCondition(failureMessage = "Expected sent contact to appear in recentContactIds") {
                viewModel.preferences.value.recentContactIds.firstOrNull() == contact.id
            }
            assertEquals(contact.id, viewModel.preferences.value.recentContactIds.first())
        } finally {
            viewModel.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `notification center mark read, clear read, and restore demo alerts work reliably`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MaataluViewModel(app)

        try {
            val initialCount = viewModel.demoNotifications.size
            assertTrue(initialCount > 0)

            // Ensure clean starting state
            viewModel.restoreDemoNotifications()
            awaitCondition(failureMessage = "Expected restored notifications count to match demo set") {
                viewModel.visibleNotifications.value.size == initialCount
            }

            // Mark all read -> unread count becomes 0
            viewModel.markAllNotificationsRead()
            awaitCondition(failureMessage = "Expected unreadNotificationsCount to reach 0") {
                viewModel.unreadNotificationsCount.value == 0
            }
            assertEquals(0, viewModel.unreadNotificationsCount.value)

            // Clear read -> visible notifications becomes empty
            viewModel.clearReadNotifications()
            awaitCondition(failureMessage = "Expected visibleNotifications to be empty after clearing read") {
                viewModel.visibleNotifications.value.isEmpty()
            }
            assertTrue(viewModel.visibleNotifications.value.isEmpty())

            // Restore demo alerts -> all notifications return cleanly
            viewModel.restoreDemoNotifications()
            awaitCondition(failureMessage = "Expected restoreDemoNotifications to bring back all alerts") {
                viewModel.visibleNotifications.value.size == initialCount
            }
            assertEquals(initialCount, viewModel.visibleNotifications.value.size)
        } finally {
            viewModel.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `language preferences switch cleanly without crashing`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MaataluViewModel(app)

        try {
            viewModel.selectNativeLanguage(AppLanguage.TELUGU, speakFeedback = false)
            viewModel.selectSendingLanguage(AppLanguage.ENGLISH, speakFeedback = false)

            awaitCondition(failureMessage = "Expected Telugu native and English sending preferences") {
                viewModel.preferences.value.nativeLanguage == AppLanguage.TELUGU &&
                    viewModel.preferences.value.sendingLanguage == AppLanguage.ENGLISH
            }
            assertEquals(AppLanguage.TELUGU, viewModel.preferences.value.nativeLanguage)
            assertEquals(AppLanguage.ENGLISH, viewModel.preferences.value.sendingLanguage)
        } finally {
            viewModel.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `PermissionStatusChecker honestly reports ungranted permissions on a fresh context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val snapshot = PermissionStatusChecker.inspect(context, ttsAvailable = false)
        assertFalse("Microphone should not appear granted unless Android confirms it", snapshot.micGranted)
        assertFalse("Contacts should not appear granted unless Android confirms it", snapshot.contactsGranted)
        assertFalse("Notification Access should not appear enabled unless enabled in Settings", snapshot.notificationAccessEnabled)
        assertFalse("TTS should reflect real VoiceController readiness", snapshot.ttsAvailable)
    }

    @Test
    fun `consent, auth session, permission onboarding completion, and sign out persist cleanly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MaataluViewModel(app)

        try {
            viewModel.completeOnboarding(AppLanguage.HINDI, AppLanguage.ENGLISH)
            viewModel.updateConsentStatus(privacyAccepted = true, termsAccepted = true)
            viewModel.enterDemoAuthMode()
            viewModel.completeTutorial()
            viewModel.completePermissionsOnboarding()

            awaitCondition(failureMessage = "Expected full onboarding & demo auth state to persist") {
                val p = viewModel.preferences.value
                p.onboardingCompleted &&
                    p.hasRequiredConsent &&
                    p.authMode == AuthSessionMode.DEMO &&
                    p.tutorialCompleted &&
                    p.permissionsOnboardingCompleted
            }
            assertEquals(
                "home",
                MaataluViewModel.resolveRequiredStartRoute(viewModel.preferences.value, hasActiveGoogleUser = false)
            )

            // Sign out clears auth session so user returns to Auth screen without losing language preferences
            viewModel.signOutAccount()
            awaitCondition(failureMessage = "Expected signOutAccount to reset authMode to NONE") {
                viewModel.preferences.value.authMode == AuthSessionMode.NONE
            }
            assertEquals(
                "auth",
                MaataluViewModel.resolveRequiredStartRoute(viewModel.preferences.value, hasActiveGoogleUser = false)
            )
            assertEquals(AppLanguage.HINDI, viewModel.preferences.value.nativeLanguage)
        } finally {
            viewModel.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `Phase 7 Read and Speak handles empty text, paste, edit, clear, language switch, and unavailable TTS honestly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MaataluViewModel(app)

        try {
            // 1. Empty text validation
            viewModel.clearReadSpeakText()
            viewModel.readSpeakAloud(allowRapidRepeat = true)
            assertTrue(viewModel.readSpeakUiState.value.isError)
            assertEquals(viewModel.currentReadSpeakStrings().emptyTextError, viewModel.readSpeakUiState.value.statusMessage)
            assertFalse(viewModel.voiceController.isSpeaking.value)

            // 2. Empty clipboard paste shows clear hint
            viewModel.pasteReadSpeakText("   ")
            assertTrue(viewModel.readSpeakUiState.value.isError)
            assertEquals(viewModel.currentReadSpeakStrings().clipboardEmptyHint, viewModel.readSpeakUiState.value.statusMessage)

            // 3. Valid paste + user edit preserves editable text and clears error
            viewModel.pasteReadSpeakText("Take two tablets after lunch.")
            assertFalse(viewModel.readSpeakUiState.value.isError)
            assertEquals("Take two tablets after lunch.", viewModel.readSpeakUiState.value.text)

            viewModel.updateReadSpeakText("Take two tablets after lunch and drink water.")
            assertEquals("Take two tablets after lunch and drink water.", viewModel.readSpeakUiState.value.text)

            // 4. Language selection updates active Read & Speak language cleanly
            viewModel.selectReadSpeakLanguage(AppLanguage.TELUGU)
            assertEquals(AppLanguage.TELUGU, viewModel.effectiveReadSpeakLanguage())
            viewModel.selectReadSpeakLanguage(AppLanguage.ENGLISH)
            assertEquals(AppLanguage.ENGLISH, viewModel.effectiveReadSpeakLanguage())

            // 5. Honest TTS unavailable handling in Robolectric (never fakes speaking)
            viewModel.readSpeakAloud(allowRapidRepeat = true)
            assertTrue(viewModel.readSpeakUiState.value.isError)
            assertEquals(viewModel.currentReadSpeakStrings().ttsUnavailableError, viewModel.readSpeakUiState.value.statusMessage)
            assertFalse(viewModel.voiceController.isSpeaking.value)

            // 6. Rapid repeated playback buttons do not crash and keep consistent stopped state
            repeat(5) {
                viewModel.readSpeakAloud()
                viewModel.pauseReadSpeak()
                viewModel.resumeReadSpeak()
                viewModel.repeatReadSpeak()
                viewModel.stopReadSpeak()
            }
            assertFalse(viewModel.voiceController.isSpeaking.value)
            assertFalse(viewModel.voiceController.isPaused.value)

            // 7. Clear resets text and errors cleanly
            viewModel.clearReadSpeakText()
            assertEquals("", viewModel.readSpeakUiState.value.text)
            assertNull(viewModel.readSpeakUiState.value.statusMessage)
            assertFalse(viewModel.readSpeakUiState.value.isError)
        } finally {
            viewModel.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `Phase 7 Read and Speak rule-based voice commands trigger real actions and navigation`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MaataluViewModel(app)
        val emittedEvents = mutableListOf<NavigationEvent>()
        val testScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)

        try {
            testScope.launch {
                viewModel.navEvents.collect { emittedEvents.add(it) }
            }
            shadowOf(Looper.getMainLooper()).idle()

            // Navigating from Home via voice command
            viewModel.handleVoiceCommandText("Read and speak", currentRoute = "home")
            awaitCondition(failureMessage = "Expected NavigationEvent.ToReadSpeak") {
                emittedEvents.contains(NavigationEvent.ToReadSpeak)
            }

            // Prepare editable text
            viewModel.updateReadSpeakText("Clinic opens at 9 AM tomorrow.")

            // Rule-based commands trigger real actions and show clear localized command feedback
            val rs = viewModel.currentReadSpeakStrings()
            viewModel.handleReadSpeakVoiceCommand("Read this")
            assertEquals("${rs.commandExecutedPrefix} ${rs.cmdReadThis}", viewModel.readSpeakUiState.value.commandFeedback)

            viewModel.handleReadSpeakVoiceCommand("Pause")
            assertEquals("${rs.commandExecutedPrefix} ${rs.cmdPause}", viewModel.readSpeakUiState.value.commandFeedback)

            viewModel.handleReadSpeakVoiceCommand("Resume")
            assertEquals("${rs.commandExecutedPrefix} ${rs.cmdResume}", viewModel.readSpeakUiState.value.commandFeedback)

            viewModel.handleReadSpeakVoiceCommand("Repeat")
            assertEquals("${rs.commandExecutedPrefix} ${rs.cmdRepeat}", viewModel.readSpeakUiState.value.commandFeedback)

            viewModel.handleReadSpeakVoiceCommand("Stop reading")
            assertEquals("${rs.commandExecutedPrefix} ${rs.cmdStopReading}", viewModel.readSpeakUiState.value.commandFeedback)
            assertFalse(viewModel.voiceController.isSpeaking.value)

            viewModel.handleReadSpeakVoiceCommand("Clear text")
            assertEquals("", viewModel.readSpeakUiState.value.text)
            assertEquals("${rs.commandExecutedPrefix} ${rs.cmdClearText}", viewModel.readSpeakUiState.value.commandFeedback)

            // Unrecognized voice command sets clear localized notice
            viewModel.handleReadSpeakVoiceCommand("unrecognized banana command")
            assertTrue(viewModel.readSpeakUiState.value.isError)
            assertEquals(
                rs.commandUnrecognizedNotice,
                viewModel.readSpeakUiState.value.statusMessage
            )
        } finally {
            testScope.cancel()
            viewModel.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }
}
