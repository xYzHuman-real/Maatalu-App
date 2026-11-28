package com.example.localization

import com.example.domain.DemoContact
import com.example.domain.VoiceCommand

/**
 * Context-aware multilingual voice command parser supporting English plus Telugu,
 * Hindi, Tamil, Kannada, and Malayalam (both native script and common transliterated speech).
 */
object VoiceCommandParser {

    private val sendKeywords = listOf(
        "send", "write", "compose", "text", "whatsapp", "reply",
        "పంపు", "పంపండి", "పంపాలి", "pampu", "sandesham", "మెసేజ్ పంపు",
        "भेज", "भेजो", "भेजें", "bhejo", "bhejna", "संदेश भेज",
        "அனுப்பு", "அனுப்ப", "anuppu", "செய்தி அனுப்பு",
        "ಕಳುಹಿಸು", "ಕಳುಹಿಸಿ", "kaluhisu", "ಸಂದೇಶ ಕಳುಹಿಸು",
        "അയയ്ക്കുക", "അയക്കൂ", "ayakkuka", "സന്ദേശം അയയ്ക്കുക"
    )

    private val latestMessageKeywords = listOf(
        "latest message", "newest message", "last message", "recent message", "read latest",
        "చివరి మెసేజ్", "కొత్త మెసేజ్", "ताज़ा संदेश", "आखिरी संदेश", "नया संदेश",
        "புதிய செய்தி", "கடைசி செய்தி", "ಹೊಸ ಸಂದೇಶ", "ಕೊನೆಯ ಸಂದೇಶ", "പുതിയ സന്ദേശം"
    )

    private val explainKeywords = listOf(
        "explain", "what does this mean", "what does it mean", "meaning", "simple words", "simplify",
        "వివరించు", "అర్థం ఏమిటి", "దీని అర్థం", "ardham", "vivarinchu",
        "समझाओ", "मतलब क्या है", "इसका मतलब", "matlab", "samjhao",
        "விளக்கு", "அர்த்தம் என்ன", "பொருள்",
        "ವಿವರಿಸಿ", "ಅರ್ಥ ಏನು", "ಅರ್ಥವೇನು",
        "വിശദീകരിക്കുക", "അർത്ഥം എന്താണ്"
    )

    private val speakSlowerKeywords = listOf(
        "slower", "slowly", "slow down", "speak slow", "read slow",
        "నెమ్మదిగా", "nemmadiga",
        "धीरे", "धीमा", "dheere", "dhire",
        "மெதுவாக", "methuvaga",
        "ನಿಧಾನವಾಗಿ", "nidhanavagi",
        "പതുക്കെ", "pathukke"
    )

    private val notificationKeywords = listOf(
        "notification", "notifications", "alert", "alerts", "missed call", "calls",
        "నోటిఫికేషన్", "అలర్ట్", "నోటిఫికేషన్లు",
        "सूचना", "सूचनाएँ", "नोटिफिकेशन", "अलर्ट", "suchna",
        "அறிவிப்பு", "அறிவிப்புகள்", "arivippu",
        "ಸೂಚನೆ", "ಸೂಚನೆಗಳು", "ನೋಟಿಫಿಕೇಶನ್",
        "അറിയിപ്പ്", "അറിയിപ്പുകൾ", "ariyippu"
    )

    private val readSpeakKeywords = listOf(
        "read and speak", "read & speak", "read text", "speak text", "read aloud screen",
        "చదువు & మాట్లాడు", "టెక్స్ట్ చదువు",
        "पढ़ें और सुनें", "टेक्स्ट पढ़ो",
        "படி & பேசு", "உரையைப் படி",
        "ಓದು & ಮಾತಾಡು", "ಪಠ್ಯ ಓದು",
        "വായിക്കൂ & കേൾക്കൂ", "ടെക്സ്റ്റ് വായിക്കൂ"
    )

    private val readMessagesKeywords = listOf(
        "read", "listen", "inbox", "messages", "message", "check message",
        "చదువు", "వినండి", "విను", "మెసేజ్‌లు", "chaduvu", "vinu",
        "पढ़ो", "पढ़ें", "सुनो", "सुनें", "मेरे संदेश", "padho", "suno",
        "படி", "கேள்", "செய்திகள்", "செய்திகளை", "padi", "kel",
        "ಓದು", "ಓದಿ", "ಕೇಳಿ", "ಸಂದೇಶಗಳು", "ಸಂದೇಶಗಳನ್ನು", "odu", "keli",
        "വായിക്കുക", "കേൾക്കുക", "സന്ദേശങ്ങൾ", "vayikkuka"
    )

    private val historyKeywords = listOf(
        "history", "sent messages", "past messages",
        "చరిత్ర", "పంపిన", "इतिहास", "भेजे गए", "வரலாறு", "ಇತಿಹಾಸ", "ചരിത്രം"
    )

    private val settingsKeywords = listOf(
        "setting", "settings", "language", "speed", "preferences",
        "సెట్టింగ్", "భాష", "सेटिंग", "भाषा", "அமைப்பு", "மொழி", "ಸೆಟ್ಟಿಂಗ್", "ಭಾಷೆ", "സെറ്റിംഗ്", "ഭാഷ"
    )

    private val helpKeywords = listOf(
        "help", "assist", "guide", "tutorial", "how to", "what can",
        "సహాయం", "sahayam", "मदद", "सहायता", "madad", "உதவி", "udhavi",
        "ಸಹಾಯ", "sahaya", "സഹായം"
    )

    private val goHomeKeywords = listOf(
        "go home", "home screen", "main screen", "start screen", "home",
        "హోమ్", "హోమ్‌కు", "होम", "मुख्य स्क्रीन", "முகப்பு", "ಹೋಮ್", "ഹോം"
    )

    private val goBackKeywords = listOf(
        "go back", "back", "previous", "return",
        "వెనక్కి", "వెనక్కు", "venakki", "venakku",
        "पीछे", "वापस", "peeche", "wapas", "vapas",
        "பின்செல்", "திரும்பு", "pincel", "thirumbu",
        "ಹಿಂದೆ", "hinde",
        "പിന്നിലേക്ക്", "തിരികെ", "pinnilekku"
    )

    private val repeatKeywords = listOf(
        "repeat", "repeat that", "repeat it", "say again", "again", "one more time",
        "మళ్ళీ", "మళ్లీ", "malli", "మళ్ళీ చెప్పు",
        "फिर से", "दोबारा", "phir se", "dobara",
        "மீண்டும்", "மறுபடி", "meendum",
        "ಮತ್ತೆ", "ಮತ್ತೊಮ್ಮೆ", "matte",
        "വീണ്ടും", "ഒരിക്കൽ കൂടി", "veendum"
    )

    // Common multilingual aliases for demo contacts so "Send message to Lakshmi / Doctor / Son" works naturally
    private val contactAliases: Map<String, List<String>> = mapOf(
        "demo_1" to listOf("lakshmi", "laxmi", "లక్ష్మి", "लक्ष्मी", "லட்சுமி", "ಲಕ್ಷ್ಮಿ", "ലക്ഷ്മി", "daughter", "కూతురు", "बेटी"),
        "demo_2" to listOf("ramesh", "రమేష్", "रमेश", "ரமேஷ்", "ರಮೇಶ್", "രമേശ്", "son", "కొడుకు", "बेटा"),
        "demo_3" to listOf("priya", "sharma", "doctor", "డాక్టర్", "डॉक्टर", "மருத்துவர்", "ವೈದ್ಯರು", "ഡോക്ടർ"),
        "demo_4" to listOf("ananya", "అనన్య", "अनन्या", "அனன்யா", "ಅನನ್ಯಾ", "അനന്യ", "granddaughter"),
        "demo_5" to listOf("suresh", "సురేష్", "सुरेश", "சுரேஷ்", "ಸುರೇಶ್", "സുരേഷ്", "brother")
    )

    fun parse(rawText: String, contacts: List<DemoContact> = emptyList()): VoiceCommand {
        val text = rawText.trim().lowercase()
        if (text.isBlank()) return VoiceCommand.Unrecognized(rawText)

        // Most specific conversational intents first
        if (speakSlowerKeywords.any { text.contains(it) }) {
            return VoiceCommand.SpeakSlower
        }
        if (explainKeywords.any { text.contains(it) }) {
            return VoiceCommand.ExplainCurrentMessage
        }
        if (repeatKeywords.any { text.contains(it) }) {
            return VoiceCommand.RepeatThat
        }
        if (goHomeKeywords.any { text.contains(it) }) {
            return VoiceCommand.GoHome
        }
        if (goBackKeywords.any { text.contains(it) }) {
            return VoiceCommand.GoBack
        }
        if (helpKeywords.any { text.contains(it) }) {
            return VoiceCommand.Help
        }
        if (latestMessageKeywords.any { text.contains(it) }) {
            return VoiceCommand.ReadLatestMessage
        }
        if (notificationKeywords.any { text.contains(it) }) {
            return VoiceCommand.ReadNotifications
        }
        if (historyKeywords.any { text.contains(it) }) {
            return VoiceCommand.OpenHistory
        }
        if (settingsKeywords.any { text.contains(it) }) {
            return VoiceCommand.OpenSettings
        }
        if (readSpeakKeywords.any { text.contains(it) }) {
            return VoiceCommand.OpenReadSpeak
        }

        // Detect "Send a message to [Contact]" before generic SendMessage
        if (sendKeywords.any { text.contains(it) }) {
            val matchedContact = findContactInTranscript(text, contacts)
            if (matchedContact != null) {
                return VoiceCommand.SendMessageTo(matchedContact.name)
            }
            // Fallback extract name after "to " in English (e.g. "send message to lakshmi")
            val toRegex = Regex("""\bto\s+([a-zA-Z. ]{2,25})""")
            val extracted = toRegex.find(text)?.groupValues?.getOrNull(1)?.trim()
            if (!extracted.isNullOrBlank()) {
                return VoiceCommand.SendMessageTo(extracted)
            }
            return VoiceCommand.SendMessage
        }

        if (readMessagesKeywords.any { text.contains(it) }) {
            return VoiceCommand.ReadMessages
        }
        return VoiceCommand.Unrecognized(rawText)
    }

    fun findContactInTranscript(normalizedText: String, contacts: List<DemoContact>): DemoContact? {
        for (contact in contacts) {
            if (normalizedText.contains(contact.name.lowercase())) return contact
            val firstWord = contact.name.lowercase().substringBefore(" ")
            if (firstWord.length >= 3 && normalizedText.contains(firstWord)) return contact
            val aliases = contactAliases[contact.id].orEmpty()
            if (aliases.any { normalizedText.contains(it) }) return contact
        }
        return null
    }
}
