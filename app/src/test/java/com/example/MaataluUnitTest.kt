package com.example

import com.example.data.demo.DemoContactProvider
import com.example.data.demo.DemoIncomingMessageProvider
import com.example.data.demo.DemoNotificationProvider
import com.example.data.demo.SimulatedTranslationEngine
import com.example.domain.AppLanguage
import com.example.domain.AuthSessionMode
import com.example.domain.SpeechSpeed
import com.example.domain.UserPreferences
import com.example.domain.VoiceCommand
import com.example.localization.AppLocalization
import com.example.localization.AuthPermissionLocalization
import com.example.localization.Phase2Localization
import com.example.localization.Phase3Localization
import com.example.localization.ReadSpeakCommand
import com.example.localization.ReadSpeakCommandParser
import com.example.localization.ReadSpeakLocalization
import com.example.localization.VoiceCommandParser
import com.example.viewmodel.MaataluViewModel
import com.example.voice.VoiceController
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fast local JVM unit tests verifying Maatalu's multilingual localization packs,
 * voice command parsing across all 6 languages, simulated translation engine,
 * demo datasets, and corrupted/unknown preference fallback safety.
 */
class MaataluUnitTest {

    private val contacts = DemoContactProvider().getContacts()
    private val translator = SimulatedTranslationEngine()

    @Test
    fun `AppLanguage and SpeechSpeed handle null and corrupted codes safely`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(""))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("corrupted_lang_99"))
        assertEquals(AppLanguage.TELUGU, AppLanguage.fromCode("te"))
        assertEquals(AppLanguage.MALAYALAM, AppLanguage.fromCode("ml"))

        assertEquals(SpeechSpeed.NORMAL, SpeechSpeed.fromKey(null))
        assertEquals(SpeechSpeed.NORMAL, SpeechSpeed.fromKey("invalid_speed"))
        assertEquals(SpeechSpeed.SLOW, SpeechSpeed.fromKey("slow"))
        assertEquals(SpeechSpeed.FAST, SpeechSpeed.fromKey("fast"))
    }

    @Test
    fun `all 6 languages have complete localization packs and 4 tutorial chapters`() {
        for (lang in AppLanguage.entries) {
            val s1 = AppLocalization.stringsFor(lang)
            val s2 = Phase2Localization.forLanguage(lang)
            val s3 = Phase3Localization.forLanguage(lang)

            assertTrue("Missing greeting for $lang", s1.greeting.isNotBlank())
            assertTrue("Missing tapAndSpeak for $lang", s1.tapAndSpeak.isNotBlank())
            assertTrue("Missing sendMessageTitle for $lang", s1.sendMessageTitle.isNotBlank())
            assertTrue("Missing quickPhrases for $lang", s1.quickPhrases.size >= 3)

            assertEquals("Expected 4 tutorial chapters for $lang", 4, s2.tutorialChapters.size)
            s2.tutorialChapters.forEach { chapter ->
                assertTrue(chapter.title.isNotBlank())
                assertTrue(chapter.spokenNarration.isNotBlank())
            }

            assertTrue("Missing pauseAudio for $lang", s3.pauseAudio.isNotBlank())
            assertTrue("Missing notificationExplainerTitle for $lang", s3.notificationExplainerTitle.isNotBlank())
        }
    }

    @Test
    fun `demo incoming messages and notifications have translations and explanations in all 6 languages`() {
        val messages = DemoIncomingMessageProvider().getIncomingMessages()
        val notifications = DemoNotificationProvider().getNotifications()

        assertTrue(messages.isNotEmpty())
        assertTrue(notifications.isNotEmpty())

        for (lang in AppLanguage.entries) {
            for (msg in messages) {
                assertTrue(msg.translatedFor(lang).isNotBlank())
                assertTrue(msg.explanationFor(lang).isNotBlank())
                assertTrue(msg.relation(lang).isNotBlank())
            }
            for (notif in notifications) {
                assertTrue(notif.translatedFor(lang).isNotBlank())
                assertTrue(notif.explanationFor(lang).isNotBlank())
            }
        }
    }

    @Test
    fun `VoiceCommandParser recognizes core and contextual intents across languages`() {
        assertEquals(VoiceCommand.SendMessage, VoiceCommandParser.parse("Send a message", contacts))
        assertEquals(VoiceCommand.SendMessageTo("Lakshmi"), VoiceCommandParser.parse("Send a message to Lakshmi", contacts))
        assertEquals(VoiceCommand.SendMessageTo("Dr. Priya Sharma"), VoiceCommandParser.parse("Text doctor", contacts))
        assertEquals(VoiceCommand.ReadLatestMessage, VoiceCommandParser.parse("Read my latest message", contacts))
        assertEquals(VoiceCommand.ReadMessages, VoiceCommandParser.parse("Read my messages", contacts))
        assertEquals(VoiceCommand.ReadNotifications, VoiceCommandParser.parse("Read notifications", contacts))
        assertEquals(VoiceCommand.ExplainCurrentMessage, VoiceCommandParser.parse("What does this mean?", contacts))
        assertEquals(VoiceCommand.SpeakSlower, VoiceCommandParser.parse("Please speak slower", contacts))
        assertEquals(VoiceCommand.Help, VoiceCommandParser.parse("Help me", contacts))
        assertEquals(VoiceCommand.GoHome, VoiceCommandParser.parse("Go home", contacts))
        assertEquals(VoiceCommand.GoBack, VoiceCommandParser.parse("Go back", contacts))
        assertEquals(VoiceCommand.RepeatThat, VoiceCommandParser.parse("Repeat that", contacts))
        assertEquals(VoiceCommand.OpenHistory, VoiceCommandParser.parse("Open history", contacts))
        assertEquals(VoiceCommand.OpenSettings, VoiceCommandParser.parse("Open settings", contacts))

        // Native Indian language scripts
        assertEquals(VoiceCommand.SendMessage, VoiceCommandParser.parse("మెసేజ్ పంపు", contacts))
        assertEquals(VoiceCommand.ReadNotifications, VoiceCommandParser.parse("सूचनाएँ पढ़ो", contacts))
        assertEquals(VoiceCommand.SpeakSlower, VoiceCommandParser.parse("மெதுவாக", contacts))
        assertEquals(VoiceCommand.GoBack, VoiceCommandParser.parse("ಹಿಂದೆ", contacts))
        assertEquals(VoiceCommand.Help, VoiceCommandParser.parse("സഹായം", contacts))

        // Blank & unrecognized safely return Unrecognized
        assertTrue(VoiceCommandParser.parse("   ", contacts) is VoiceCommand.Unrecognized)
        assertTrue(VoiceCommandParser.parse("purple elephant dancing", contacts) is VoiceCommand.Unrecognized)
    }

    @Test
    fun `SimulatedTranslationEngine translates known phrases, handles keywords, and handles empty input`() = runBlocking {
        // Exact phrase match across scripts
        val enToTe = translator.translate("I reached home safely.", AppLanguage.ENGLISH, AppLanguage.TELUGU)
        assertEquals("నేను ఇంటికి క్షేమంగా చేరుకున్నాను.", enToTe.translatedText)
        assertTrue(enToTe.isSimulated)

        // Keyword match
        val kwToHi = translator.translate("Take your medicine on time", AppLanguage.ENGLISH, AppLanguage.HINDI)
        assertTrue(kwToHi.translatedText.contains("दवाई"))

        // Same language pass-through
        val same = translator.translate("Hello family", AppLanguage.ENGLISH, AppLanguage.ENGLISH)
        assertEquals("Hello family", same.translatedText)

        // Unknown text produces clear simulated label
        val unknown = translator.translate("Custom note 123", AppLanguage.ENGLISH, AppLanguage.TAMIL)
        assertNotEquals("Custom note 123", unknown.translatedText)
        assertTrue(unknown.translatedText.contains("Custom note 123"))

        // Empty input returns empty without crashing
        val empty = translator.translate("   ", AppLanguage.ENGLISH, AppLanguage.TELUGU)
        assertEquals("", empty.translatedText)
    }

    @Test
    fun `auth, privacy consent, and permission onboarding strings exist in all 6 languages`() {
        for (lang in AppLanguage.entries) {
            val s = AuthPermissionLocalization.forLanguage(lang)
            assertTrue("Missing authTitle for $lang", s.authTitle.isNotBlank())
            assertTrue("Missing continueWithGoogle for $lang", s.continueWithGoogle.isNotBlank())
            assertTrue("Missing privacyPolicySections for $lang", s.privacyPolicySections.size >= 5)
            assertTrue("Missing termsSections for $lang", s.termsSections.size >= 3)
            assertTrue("Missing micStep narration for $lang", s.micStep.narration.isNotBlank())
            assertTrue("Missing speechStep narration for $lang", s.speechStep.narration.isNotBlank())
            assertTrue("Missing notificationsStep narration for $lang", s.notificationsStep.narration.isNotBlank())
            assertTrue("Missing contactsStep narration for $lang", s.contactsStep.narration.isNotBlank())
            assertTrue("Missing ttsStep narration for $lang", s.ttsStep.narration.isNotBlank())
            assertTrue("Missing dashboardTitle for $lang", s.dashboardTitle.isNotBlank())
        }
    }

    @Test
    fun `resolveRequiredStartRoute strictly enforces onboarding, consent, auth, tutorial, and permission setup before Home`() {
        // Fresh user -> Language Onboarding
        val fresh = UserPreferences()
        assertEquals("onboarding", MaataluViewModel.resolveRequiredStartRoute(fresh, hasActiveGoogleUser = false))

        // Languages done, no consent/auth -> Auth screen
        val afterLangs = fresh.copy(onboardingCompleted = true)
        assertEquals("auth", MaataluViewModel.resolveRequiredStartRoute(afterLangs, hasActiveGoogleUser = false))

        // Only Privacy checked (Terms unchecked) -> STILL blocked at Auth screen
        val halfConsent = afterLangs.copy(
            privacyPolicyAccepted = true,
            termsAccepted = false,
            authMode = AuthSessionMode.DEMO
        )
        assertEquals("auth", MaataluViewModel.resolveRequiredStartRoute(halfConsent, hasActiveGoogleUser = false))

        // Google auth mode persisted, but active Firebase user signed out -> returns to Auth screen
        val staleGoogle = afterLangs.copy(
            privacyPolicyAccepted = true,
            termsAccepted = true,
            authMode = AuthSessionMode.GOOGLE
        )
        assertEquals("auth", MaataluViewModel.resolveRequiredStartRoute(staleGoogle, hasActiveGoogleUser = false))

        // Consent + active Google user, tutorial not done -> Tutorial
        assertEquals("tutorial", MaataluViewModel.resolveRequiredStartRoute(staleGoogle, hasActiveGoogleUser = true))

        // Tutorial done, permission onboarding not done -> Permission Setup
        val afterTutorial = staleGoogle.copy(tutorialCompleted = true)
        assertEquals(
            "permissions_onboarding",
            MaataluViewModel.resolveRequiredStartRoute(afterTutorial, hasActiveGoogleUser = true)
        )

        // Returning user with all steps complete -> Home directly
        val returningGoogle = afterTutorial.copy(permissionsOnboardingCompleted = true)
        assertEquals("home", MaataluViewModel.resolveRequiredStartRoute(returningGoogle, hasActiveGoogleUser = true))

        // Returning Demo Mode user with all steps complete -> Home directly
        val returningDemo = returningGoogle.copy(authMode = AuthSessionMode.DEMO)
        assertEquals("home", MaataluViewModel.resolveRequiredStartRoute(returningDemo, hasActiveGoogleUser = false))
    }

    @Test
    fun `Phase 7 ReadSpeakLocalization has complete strings in all 6 languages`() {
        for (lang in AppLanguage.entries) {
            val rs = ReadSpeakLocalization.forLanguage(lang)
            assertTrue("Missing screenTitle for $lang", rs.screenTitle.isNotBlank())
            assertTrue("Missing readAloudButton for $lang", rs.readAloudButton.isNotBlank())
            assertTrue("Missing pauseButton for $lang", rs.pauseButton.isNotBlank())
            assertTrue("Missing resumeButton for $lang", rs.resumeButton.isNotBlank())
            assertTrue("Missing repeatButton for $lang", rs.repeatButton.isNotBlank())
            assertTrue("Missing stopButton for $lang", rs.stopButton.isNotBlank())
            assertTrue("Missing clearTextButton for $lang", rs.clearTextButton.isNotBlank())
            assertTrue("Missing emptyTextError for $lang", rs.emptyTextError.isNotBlank())
            assertTrue("Missing missingVoiceTemplate for $lang", rs.missingVoiceTemplate.contains("%1\$s"))
            assertTrue("Missing ttsUnavailableError for $lang", rs.ttsUnavailableError.isNotBlank())
            assertTrue("Missing speechUnavailableNotice for $lang", rs.speechUnavailableNotice.isNotBlank())
        }
    }

    @Test
    fun `Phase 7 ReadSpeakCommandParser parses all rule-based commands across languages`() {
        // English commands
        assertEquals(ReadSpeakCommand.ReadThis, ReadSpeakCommandParser.parse("Read this"))
        assertEquals(ReadSpeakCommand.Pause, ReadSpeakCommandParser.parse("Pause"))
        assertEquals(ReadSpeakCommand.Resume, ReadSpeakCommandParser.parse("Resume"))
        assertEquals(ReadSpeakCommand.Repeat, ReadSpeakCommandParser.parse("Repeat"))
        assertEquals(ReadSpeakCommand.StopReading, ReadSpeakCommandParser.parse("Stop reading"))
        assertEquals(ReadSpeakCommand.ClearText, ReadSpeakCommandParser.parse("Clear text"))

        // Regional script commands
        assertEquals(ReadSpeakCommand.ReadThis, ReadSpeakCommandParser.parse("ఇది చదువు"))
        assertEquals(ReadSpeakCommand.Pause, ReadSpeakCommandParser.parse("रुको"))
        assertEquals(ReadSpeakCommand.Resume, ReadSpeakCommandParser.parse("தொடர்"))
        assertEquals(ReadSpeakCommand.Repeat, ReadSpeakCommandParser.parse("ಮತ್ತೆ ಓದು"))
        assertEquals(ReadSpeakCommand.StopReading, ReadSpeakCommandParser.parse("വായന നിർത്തൂ"))
        assertEquals(ReadSpeakCommand.ClearText, ReadSpeakCommandParser.parse("టెక్స్ట్ తొలగించు"))

        // Blank & unrecognized safely return Unrecognized
        assertTrue(ReadSpeakCommandParser.parse("   ") is ReadSpeakCommand.Unrecognized)
        assertTrue(ReadSpeakCommandParser.parse("something unrelated 42") is ReadSpeakCommand.Unrecognized)
    }

    @Test
    fun `VoiceController splitTextIntoSafeSegments handles empty, multi-sentence, and very long text`() {
        assertTrue(VoiceController.splitTextIntoSafeSegments("   ").isEmpty())

        val sentences = VoiceController.splitTextIntoSafeSegments("First sentence. Second sentence! Third sentence?")
        assertEquals(3, sentences.size)
        assertEquals("First sentence.", sentences[0])

        val longUnpunctuated = (1..250).joinToString(" ") { "word$it" }
        assertTrue(longUnpunctuated.length > 1400)
        val chunks = VoiceController.splitTextIntoSafeSegments(longUnpunctuated, maxChunkChars = 360)
        assertTrue("Long text must be split into multiple safe chunks", chunks.size >= 4)
        assertTrue("Every chunk must stay within safe Android TTS limit", chunks.all { it.length <= 360 })
        assertEquals(longUnpunctuated, chunks.joinToString(" "))
    }

    @Test
    fun `VoiceCommandParser routes Read and Speak without breaking existing commands`() {
        assertEquals(VoiceCommand.OpenReadSpeak, VoiceCommandParser.parse("Read and speak", contacts))
        assertEquals(VoiceCommand.OpenReadSpeak, VoiceCommandParser.parse("Read text", contacts))
        assertEquals(VoiceCommand.OpenReadSpeak, VoiceCommandParser.parse("చదువు & మాట్లాడు", contacts))
        // Ensure existing Phase 1-6 commands remain completely intact
        assertEquals(VoiceCommand.ReadMessages, VoiceCommandParser.parse("Read my messages", contacts))
        assertEquals(VoiceCommand.ReadLatestMessage, VoiceCommandParser.parse("Read my latest message", contacts))
        assertEquals(VoiceCommand.SendMessageTo("Dr. Priya Sharma"), VoiceCommandParser.parse("Text doctor", contacts))
    }
}
