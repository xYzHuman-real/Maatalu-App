package com.example.localization

import java.util.Locale

sealed interface ReadSpeakCommand {
    data object ReadThis : ReadSpeakCommand
    data object Pause : ReadSpeakCommand
    data object Resume : ReadSpeakCommand
    data object Repeat : ReadSpeakCommand
    data object StopReading : ReadSpeakCommand
    data object ClearText : ReadSpeakCommand
    data class Unrecognized(val rawText: String) : ReadSpeakCommand
}

/**
 * Pure rule-based command parser (no AI, no network) for Phase 7 Read & Speak voice controls.
 * Supports English and all 5 Maatalu regional languages.
 */
object ReadSpeakCommandParser {

    fun parse(rawInput: String): ReadSpeakCommand {
        val text = rawInput.trim().lowercase(Locale.ROOT)
        if (text.isBlank()) return ReadSpeakCommand.Unrecognized(rawInput)

        // Check Clear text first so "clear text" never collides with other verbs
        if (
            containsAny(
                text,
                "clear text", "clear all", "erase text", "delete text", "wipe text",
                "టెక్స్ట్ తొలగించు", "క్లియర్", "అన్నీ తొలగించు",
                "टेक्स्ट मिटाओ", "साफ़ करो", "साफ करो", "टेक्स्ट हटाओ",
                "உரையை அழி", "அழி", "நீக்கு",
                "ಪಠ್ಯ ಅಳಿಸು", "ಅಳಿಸು",
                "ടെക്സ്റ്റ് മായ്ക്കൂ", "മായ്ക്കൂ"
            ) || text == "clear"
        ) {
            return ReadSpeakCommand.ClearText
        }

        // Stop reading
        if (
            containsAny(
                text,
                "stop reading", "stop aloud", "cancel reading", "quiet", "be quiet",
                "చదవడం ఆపు", "ఆపేయ్", "నిలిపివేయి",
                "पढ़ना बंद", "बंद करो", "रोक दो",
                "வாசிப்பதை நிறுத்து", "படிப்பதை நிறுத்து",
                "ಓದುವುದನ್ನು ನಿಲ್ಲಿಸು", "ನಿಲ್ಲಿಸಿ",
                "വായന നിർത്തൂ", "നിർത്തൂ"
            ) || text == "stop"
        ) {
            return ReadSpeakCommand.StopReading
        }

        // Pause
        if (
            containsAny(
                text,
                "pause reading", "pause", "hold on", "wait a second",
                "పాజ్", "కొంచెం ఆపు", "ఆపు",
                "रुको", "पॉज़", "रोको",
                "இடைநிறுத்து", "நிறுத்து",
                "ವಿರಾಮ", "ನಿಲ್ಲಿಸು",
                "താൽക്കാലികമായി നിർത്തൂ", "പോസ്"
            )
        ) {
            return ReadSpeakCommand.Pause
        }

        // Resume
        if (
            containsAny(
                text,
                "resume reading", "resume", "continue reading", "keep reading", "play again",
                "కొనసాగించు", "మళ్లీ కొనసాగించు",
                "जारी रखो", "फिर शुरू", "आगे पढ़ो",
                "தொடர்", "மீண்டும் தொடர்",
                "ಮುಂದುವರಿಸು",
                "തുടരൂ"
            ) || text == "continue"
        ) {
            return ReadSpeakCommand.Resume
        }

        // Repeat
        if (
            containsAny(
                text,
                "repeat", "read again", "say again", "play from start", "start over",
                "మళ్లీ చదువు", "మళ్ళీ చదువు", "మళ్లీ చెప్పు",
                "दोहराओ", "फिर से पढ़ो", "दुबारा पढ़ो",
                "மீண்டும் படி", "மறுபடியும் படி",
                "ಮತ್ತೆ ಓದು", "ಮತ್ತೊಮ್ಮೆ ಓದು",
                "വീണ്ടും വായിക്കൂ", "ആവർത്തിക്കൂ"
            )
        ) {
            return ReadSpeakCommand.Repeat
        }

        // Read this / Read aloud
        if (
            containsAny(
                text,
                "read this", "read aloud", "read it", "read text", "start reading", "speak this",
                "ఇది చదువు", "చదువు", "బిగ్గరగా చదువు",
                "इसे पढ़ो", "पढ़कर सुनाओ", "यह पढ़ो", "पढ़ो",
                "இதைப் படி", "இதை படி", "வாசி",
                "ಇದನ್ನು ಓದು", "ಓದು",
                "ഇത് വായിക്കൂ", "വായിക്കൂ"
            ) || text == "read"
        ) {
            return ReadSpeakCommand.ReadThis
        }

        return ReadSpeakCommand.Unrecognized(rawInput)
    }

    private fun containsAny(haystack: String, vararg needles: String): Boolean =
        needles.any { haystack.contains(it) }
}
