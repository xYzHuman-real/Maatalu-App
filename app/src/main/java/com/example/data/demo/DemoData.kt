package com.example.data.demo

import com.example.domain.AppLanguage
import com.example.domain.ContactProvider
import com.example.domain.DemoContact
import com.example.domain.DemoNotification
import com.example.domain.IncomingMessage
import com.example.domain.IncomingMessageProvider
import com.example.domain.MessageTone
import com.example.domain.MessagingTransport
import com.example.domain.NotificationCategory
import com.example.domain.NotificationProvider
import com.example.domain.SendMessageOutcome
import com.example.domain.TranslationEngine
import com.example.domain.TranslationResult
import kotlinx.coroutines.delay

class DemoContactProvider : ContactProvider {
    override fun getContacts(): List<DemoContact> = listOf(
        DemoContact(
            id = "demo_1",
            name = "Lakshmi",
            relationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Daughter",
                AppLanguage.TELUGU to "కూతురు",
                AppLanguage.HINDI to "बेटी",
                AppLanguage.TAMIL to "மகள்",
                AppLanguage.KANNADA to "ಮಗಳು",
                AppLanguage.MALAYALAM to "മകൾ"
            ),
            phoneLabel = "+91 98XXX XX210 · Demo",
            initials = "LK",
            preferredLanguage = AppLanguage.ENGLISH
        ),
        DemoContact(
            id = "demo_2",
            name = "Ramesh",
            relationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Son",
                AppLanguage.TELUGU to "కొడుకు",
                AppLanguage.HINDI to "बेटा",
                AppLanguage.TAMIL to "மகன்",
                AppLanguage.KANNADA to "ಮಗ",
                AppLanguage.MALAYALAM to "മകൻ"
            ),
            phoneLabel = "+91 97XXX XX441 · Demo",
            initials = "RM",
            preferredLanguage = AppLanguage.ENGLISH
        ),
        DemoContact(
            id = "demo_3",
            name = "Dr. Priya Sharma",
            relationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Family Doctor",
                AppLanguage.TELUGU to "కుటుంబ డాక్టర్",
                AppLanguage.HINDI to "पारिवारिक डॉक्टर",
                AppLanguage.TAMIL to "குடும்ப மருத்துவர்",
                AppLanguage.KANNADA to "ಕುಟುಂಬ ವೈದ್ಯರು",
                AppLanguage.MALAYALAM to "കുടുംബ ഡോക്ടർ"
            ),
            phoneLabel = "+91 99XXX XX802 · Demo",
            initials = "PS",
            preferredLanguage = AppLanguage.ENGLISH
        ),
        DemoContact(
            id = "demo_4",
            name = "Ananya",
            relationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Granddaughter",
                AppLanguage.TELUGU to "మనవరాలు",
                AppLanguage.HINDI to "पोती",
                AppLanguage.TAMIL to "பேத்தி",
                AppLanguage.KANNADA to "ಮೊಮ್ಮಗಳು",
                AppLanguage.MALAYALAM to "ചെറുമകൾ"
            ),
            phoneLabel = "+91 96XXX XX115 · Demo",
            initials = "AN",
            preferredLanguage = AppLanguage.ENGLISH
        ),
        DemoContact(
            id = "demo_5",
            name = "Suresh",
            relationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Brother",
                AppLanguage.TELUGU to "సోదరుడు",
                AppLanguage.HINDI to "भाई",
                AppLanguage.TAMIL to "சகோதரர்",
                AppLanguage.KANNADA to "ಸಹೋದರ",
                AppLanguage.MALAYALAM to "സഹോദരൻ"
            ),
            phoneLabel = "+91 94XXX XX609 · Demo",
            initials = "SR",
            preferredLanguage = AppLanguage.TELUGU
        )
    )
}

class SimulatedTranslationEngine : TranslationEngine {

    private val phraseTable: List<Map<AppLanguage, String>> = listOf(
        mapOf(
            AppLanguage.ENGLISH to "I reached home safely.",
            AppLanguage.TELUGU to "నేను ఇంటికి క్షేమంగా చేరుకున్నాను.",
            AppLanguage.HINDI to "मैं सुरक्षित घर पहुँच गया हूँ।",
            AppLanguage.TAMIL to "நான் பாதுகாப்பாக வீட்டிற்கு வந்துவிட்டேன்.",
            AppLanguage.KANNADA to "ನಾನು ಕ್ಷೇಮವಾಗಿ ಮನೆಗೆ ತಲುಪಿದ್ದೇನೆ.",
            AppLanguage.MALAYALAM to "ഞാൻ സുരക്ഷിതമായി വീട്ടിലെത്തി."
        ),
        mapOf(
            AppLanguage.ENGLISH to "Have you eaten lunch?",
            AppLanguage.TELUGU to "భోజనం చేశావా?",
            AppLanguage.HINDI to "क्या आपने खाना खा लिया?",
            AppLanguage.TAMIL to "சாப்பிட்டாயா?",
            AppLanguage.KANNADA to "ಊಟ ಆಯಿತಾ?",
            AppLanguage.MALAYALAM to "ഭക്ഷണം കഴിച്ചോ?"
        ),
        mapOf(
            AppLanguage.ENGLISH to "Please call me when you are free.",
            AppLanguage.TELUGU to "ఖాళీగా ఉన్నప్పుడు నాకు ఫోన్ చేయి.",
            AppLanguage.HINDI to "फ़ुर्सत मिले तो मुझे फ़ोन करना।",
            AppLanguage.TAMIL to "நேரம் கிடைக்கும்போது எனக்கு போன் செய்.",
            AppLanguage.KANNADA to "ಬಿಡುವಾದಾಗ ನನಗೆ ಫೋನ್ ಮಾಡು.",
            AppLanguage.MALAYALAM to "ഒഴിവുള്ളപ്പോൾ എന്നെ വിളിക്കണേ."
        ),
        mapOf(
            AppLanguage.ENGLISH to "Did you take your medicine?",
            AppLanguage.TELUGU to "మందులు వేసుకున్నావా?",
            AppLanguage.HINDI to "क्या आपने समय पर दवाई ले ली?",
            AppLanguage.TAMIL to "மருந்து சாப்பிட்டாயா?",
            AppLanguage.KANNADA to "ಔಷಧಿ ತೆಗೆದುಕೊಂಡೆಯಾ?",
            AppLanguage.MALAYALAM to "മരുന്ന് കഴിച്ചോ?"
        ),
        mapOf(
            AppLanguage.ENGLISH to "Good morning! How are you?",
            AppLanguage.TELUGU to "శుభోదయం! మీరు ఎలా ఉన్నారు?",
            AppLanguage.HINDI to "सुप्रभात! आप कैसे हैं?",
            AppLanguage.TAMIL to "காலை வணக்கம்! எப்படி இருக்கிறீர்கள்?",
            AppLanguage.KANNADA to "ಶುಭೋದಯ! ನೀವು ಹೇಗಿದ್ದೀರಿ?",
            AppLanguage.MALAYALAM to "സുപ്രഭാതം! സുഖമാണോ?"
        ),
        mapOf(
            AppLanguage.ENGLISH to "Thank you very much.",
            AppLanguage.TELUGU to "చాలా ధన్యవాదాలు.",
            AppLanguage.HINDI to "बहुत-बहुत धन्यवाद।",
            AppLanguage.TAMIL to "மிக்க நன்றி.",
            AppLanguage.KANNADA to "ತುಂಬಾ ಧನ್ಯವಾದಗಳು.",
            AppLanguage.MALAYALAM to "വളരെ നന്ദി."
        ),
        mapOf(
            AppLanguage.ENGLISH to "I am coming home soon.",
            AppLanguage.TELUGU to "నేను త్వరలోనే ఇంటికి వస్తున్నాను.",
            AppLanguage.HINDI to "मैं जल्द ही घर आ रहा हूँ।",
            AppLanguage.TAMIL to "நான் விரைவில் வீட்டிற்கு வருகிறேன்.",
            AppLanguage.KANNADA to "ನಾನು ಬೇಗ ಮನೆಗೆ ಬರುತ್ತಿದ್ದೇನೆ.",
            AppLanguage.MALAYALAM to "ഞാൻ ഉടൻ വീട്ടിലേക്ക് വരുന്നുണ്ട്."
        )
    )

    override suspend fun translate(
        text: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage
    ): TranslationResult {
        delay(380) // Brief calm transition to show loading state clearly
        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            return TranslationResult("", sourceLanguage, "", targetLanguage, isSimulated = true)
        }
        if (sourceLanguage == targetLanguage) {
            return TranslationResult(cleaned, sourceLanguage, cleaned, targetLanguage, isSimulated = true)
        }

        // Exact or near phrase match across all 6 languages
        val normalized = cleaned.lowercase().replace(Regex("[.?!।]"), "").trim()
        for (entry in phraseTable) {
            val matched = entry.values.any { phrase ->
                val pNorm = phrase.lowercase().replace(Regex("[.?!।]"), "").trim()
                pNorm == normalized || normalized.contains(pNorm) || pNorm.contains(normalized)
            }
            if (matched) {
                val translated = entry[targetLanguage] ?: cleaned
                return TranslationResult(
                    originalText = cleaned,
                    sourceLanguage = sourceLanguage,
                    translatedText = translated,
                    targetLanguage = targetLanguage,
                    isSimulated = true
                )
            }
        }

        // Keyword-guided simulated translation for common everyday words
        val keywordHit = detectKeywordTranslation(normalized, targetLanguage)
        val finalTranslated = keywordHit ?: buildFallbackSimulation(cleaned, targetLanguage)

        return TranslationResult(
            originalText = cleaned,
            sourceLanguage = sourceLanguage,
            translatedText = finalTranslated,
            targetLanguage = targetLanguage,
            isSimulated = true
        )
    }

    private fun detectKeywordTranslation(normalized: String, target: AppLanguage): String? {
        return when {
            listOf("call", "phone", "ఫోన్", "फ़ोन", "போன்", "ಫೋನ್", "വിളിക്ക").any { normalized.contains(it) } ->
                phraseTable[2][target]
            listOf("eat", "lunch", "dinner", "food", "భోజనం", "खाना", "சாப்பிட்", "ಊಟ", "ഭക്ഷണം").any { normalized.contains(it) } ->
                phraseTable[1][target]
            listOf("medicine", "tablet", "doctor", "మందు", "दवाई", "மருந்து", "ಔಷಧಿ", "മരുന്ന്").any { normalized.contains(it) } ->
                phraseTable[3][target]
            listOf("reached", "safe", "home", "ఇంటికి", "घर", "வீட்டிற்கு", "ಮನೆಗೆ", "വീട്ടിലെത്തി").any { normalized.contains(it) } ->
                phraseTable[0][target]
            listOf("morning", "hello", "namaste", "నమస్కారం", "नमस्ते", "வணக்கம்", "ನಮಸ್ಕಾರ", "നമസ്കാരം").any { normalized.contains(it) } ->
                phraseTable[4][target]
            listOf("thank", "ధన్యవాదాలు", "धन्यवाद", "நன்றி", "ಧನ್ಯವಾದ", "നന്ദി").any { normalized.contains(it) } ->
                phraseTable[5][target]
            else -> null
        }
    }

    private fun buildFallbackSimulation(original: String, target: AppLanguage): String {
        val prefix = when (target) {
            AppLanguage.ENGLISH -> "[English Demo Translation]"
            AppLanguage.TELUGU -> "[తెలుగు డెమో అనువాదం]"
            AppLanguage.HINDI -> "[हिन्दी डेमो अनुवाद]"
            AppLanguage.TAMIL -> "[தமிழ் டெமோ மொழிபெயர்ப்பு]"
            AppLanguage.KANNADA -> "[ಕನ್ನಡ ಡೆಮೋ ಅನುವಾದ]"
            AppLanguage.MALAYALAM -> "[മലയാളം ഡെമോ വിവർത്തനം]"
        }
        return "$prefix $original"
    }
}

class SimulatedMessagingTransport : MessagingTransport {
    override val isPrototypeSimulation: Boolean = true

    override suspend fun sendMessage(
        contact: DemoContact,
        originalText: String,
        translatedText: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage
    ): SendMessageOutcome {
        delay(350)
        return SendMessageOutcome(
            success = true,
            isSimulated = true,
            timestampMillis = System.currentTimeMillis()
        )
    }
}

class DemoIncomingMessageProvider : IncomingMessageProvider {
    override fun getIncomingMessages(): List<IncomingMessage> = listOf(
        IncomingMessage(
            id = "msg_1",
            senderName = "Lakshmi",
            senderRelationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Daughter",
                AppLanguage.TELUGU to "కూతురు",
                AppLanguage.HINDI to "बेटी",
                AppLanguage.TAMIL to "மகள்",
                AppLanguage.KANNADA to "ಮಗಳು",
                AppLanguage.MALAYALAM to "മകൾ"
            ),
            channelLabel = "Demo Chat",
            timeLabel = "10:15 AM",
            originalLanguage = AppLanguage.ENGLISH,
            originalText = "Amma, I ordered your BP tablets online. The delivery person will arrive around 4 PM today. No need to pay cash, I already paid.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Amma, I ordered your BP tablets online. The delivery person will arrive around 4 PM today. No need to pay cash, I already paid.",
                AppLanguage.TELUGU to "అమ్మా, నీ బీపీ మందులు ఆన్‌లైన్‌లో ఆర్డర్ చేశాను. డెలివరీ వ్యక్తి ఈరోజు సాయంత్రం 4 గంటలకు వస్తారు. డబ్బు ఇవ్వాల్సిన అవసరం లేదు, నేను ముందే చెల్లించాను.",
                AppLanguage.HINDI to "अम्मा, मैंने आपकी बीपी की दवाइयाँ ऑनलाइन मँगवा दी हैं। डिलीवरी वाला आज शाम 4 बजे आएगा। पैसे देने की ज़रूरत नहीं है, मैंने पहले ही भुगतान कर दिया है।",
                AppLanguage.TAMIL to "அம்மா, உங்கள் பிபி மாத்திரைகளை ஆன்லைனில் ஆர்டர் செய்துவிட்டேன். இன்று மாலை 4 மணிக்கு டெலிவரி வருவார்கள். பணம் கொடுக்க வேண்டாம், நான் முன்பே செலுத்திவிட்டேன்.",
                AppLanguage.KANNADA to "ಅಮ್ಮ, ನಿಮ್ಮ ಬಿಪಿ ಮಾತ್ರೆಗಳನ್ನು ಆನ್‌ಲೈನ್‌ನಲ್ಲಿ ಆರ್ಡರ್ ಮಾಡಿದ್ದೇನೆ. ಇಂದು ಸಂಜೆ 4 ಗಂಟೆಗೆ ಡೆಲಿವರಿ ಬರುತ್ತದೆ. ಹಣ ಕೊಡುವ ಅಗತ್ಯವಿಲ್ಲ, ನಾನು ಈಗಾಗಲೇ ಪಾವತಿಸಿದ್ದೇನೆ.",
                AppLanguage.MALAYALAM to "അമ്മേ, നിങ്ങളുടെ ബിപി ഗുളികകൾ ഓൺലൈനിൽ ഓർഡർ ചെയ്തിട്ടുണ്ട്. ഇന്ന് വൈകുന്നേരം 4 മണിക്ക് ഡെലിവറി എത്തും. പണം കൊടുക്കേണ്ടതില്ല, ഞാൻ മുൻകൂട്ടി അടച്ചു."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Your daughter Lakshmi already paid for your blood pressure medicines. Just receive the parcel at 4 PM today—do not give any money.",
                AppLanguage.TELUGU to "మీ కూతురు లక్ష్మి మీ మందులకు డబ్బు ముందే కట్టేసింది. సాయంత్రం 4 గంటలకు ప్యాకెట్ తీసుకుంటే సరిపోతుంది — ఎవరికీ డబ్బు ఇవ్వకండి.",
                AppLanguage.HINDI to "आपकी बेटी लक्ष्मी ने दवाइयों के पैसे पहले ही दे दिए हैं। शाम 4 बजे बस पैकेट ले लेना — किसी को पैसे नहीं देने हैं।",
                AppLanguage.TAMIL to "உங்கள் மகள் லட்சுமி மருந்துக்கு ஏற்கனவே பணம் செலுத்திவிட்டார். மாலை 4 மணிக்கு பார்சலை மட்டும் வாங்கிக் கொள்ளுங்கள் — பணம் கொடுக்க வேண்டாம்.",
                AppLanguage.KANNADA to "ನಿಮ್ಮ ಮಗಳು ಲಕ್ಷ್ಮಿ ಔಷಧಿಗೆ ಈಗಾಗಲೇ ಹಣ ಕೊಟ್ಟಿದ್ದಾಳೆ. ಸಂಜೆ 4 ಗಂಟೆಗೆ ಪಾರ್ಸೆಲ್ ಮಾತ್ರ ತೆಗೆದುಕೊಳ್ಳಿ — ಯಾರಿಗೂ ಹಣ ಕೊಡಬೇಡಿ.",
                AppLanguage.MALAYALAM to "നിങ്ങളുടെ മകൾ ലക്ഷ്മി മരുന്നിന്റെ പണം മുൻകൂട്ടി നൽകിയിട്ടുണ്ട്. വൈകുന്നേരം 4 മണിക്ക് പാഴ്സൽ വാങ്ങിയാൽ മാത്രം മതി — പണം കൊടുക്കരുത്."
            ),
            tone = MessageTone.CARING,
            toneContextByLanguage = mapOf(
                AppLanguage.ENGLISH to "Warm & Helpful · Already paid, no money needed",
                AppLanguage.TELUGU to "ప్రేమతో సహాయం · డబ్బు చెల్లించబడింది, ఏమీ ఇవ్వకండి",
                AppLanguage.HINDI to "स्नेह और मदद · भुगतान हो चुका है, पैसे न दें",
                AppLanguage.TAMIL to "அன்பான உதவி · பணம் செலுத்தப்பட்டது",
                AppLanguage.KANNADA to "ಪ್ರೀತಿಯ ಸಹಾಯ · ಹಣ ಈಗಾಗಲೇ ಪಾವತಿಯಾಗಿದೆ",
                AppLanguage.MALAYALAM to "സ്നേഹത്തോടെയുള്ള സഹായം · പണം അടച്ചിട്ടുണ്ട്"
            ),
            isUnread = true
        ),
        IncomingMessage(
            id = "msg_4",
            senderName = "Ramesh",
            senderRelationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Son",
                AppLanguage.TELUGU to "కొడుకు",
                AppLanguage.HINDI to "बेटा",
                AppLanguage.TAMIL to "மகன்",
                AppLanguage.KANNADA to "ಮಗ",
                AppLanguage.MALAYALAM to "മകൻ"
            ),
            channelLabel = "Demo Chat",
            timeLabel = "11:25 AM",
            originalLanguage = AppLanguage.ENGLISH,
            originalText = "Nanna, I tried calling earlier. My train tickets for next week are confirmed. Let us talk on video call at 7 PM tonight.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Nanna, I tried calling earlier. My train tickets for next week are confirmed. Let us talk on video call at 7 PM tonight.",
                AppLanguage.TELUGU to "నాన్న, ఇందాక ఫోన్ చేశాను. వచ్చే వారం నా రైలు టికెట్లు కన్ఫర్మ్ అయ్యాయి. ఈరోజు రాత్రి 7 గంటలకు వీడియో కాల్‌లో మాట్లాడుకుందాం.",
                AppLanguage.HINDI to "पिताजी, मैंने पहले फ़ोन किया था। अगले हफ़्ते की ट्रेन टिकट पक्की हो गई हैं। आज शाम 7 बजे वीडियो कॉल पर बात करते हैं।",
                AppLanguage.TAMIL to "அப்பா, முன்பு அழைத்தேன். அடுத்த வார ரயில் டிக்கெட் உறுதியாகிவிட்டது. இன்று இரவு 7 மணிக்கு வீடியோ காலில் பேசலாம்.",
                AppLanguage.KANNADA to "ಅಪ್ಪ, ಸ್ವಲ್ಪ ಹಿಂದೆ ಕರೆ ಮಾಡಿದ್ದೆ. ಮುಂದಿನ ವಾರದ ರೈಲು ಟಿಕೆಟ್ ಖಚಿತವಾಗಿದೆ. ಇಂದು ರಾತ್ರಿ 7 ಗಂಟೆಗೆ ವಿಡಿಯೋ ಕಾಲ್‌ನಲ್ಲಿ ಮಾತನಾಡೋಣ.",
                AppLanguage.MALAYALAM to "അച്ഛാ, നേരത്തെ വിളിച്ചിരുന്നു. അടുത്ത ആഴ്ചത്തെ ട്രെയിൻ ടിക്കറ്റ് ഉറപ്പായി. ഇന്ന് രാത്രി 7 മണിക്ക് വീഡിയോ കോളിൽ സംസാരിക്കാം."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Good news from your son Ramesh! His train trip next week is confirmed, and he wants to chat with you tonight at 7 PM.",
                AppLanguage.TELUGU to "మీ కొడుకు రమేష్ నుండి మంచి వార్త! వచ్చే వారం ప్రయాణం ఖరారైంది, రాత్రి 7 గంటలకు వీడియో కాల్‌లో మాట్లాడాలనుకుంటున్నారు.",
                AppLanguage.HINDI to "आपके बेटे रमेश से अच्छी ख़बर! अगले हफ़्ते की यात्रा पक्की हो गई है और वे आज शाम 7 बजे बात करना चाहते हैं।",
                AppLanguage.TAMIL to "உங்கள் மகன் ரமேஷிடமிருந்து நல்ல செய்தி! அடுத்த வார பயணம் உறுதியானது, இரவு 7 மணிக்கு பேச விரும்புகிறார்.",
                AppLanguage.KANNADA to "ನಿಮ್ಮ ಮಗ ರಮೇಶ್ ಅವರಿಂದ ಒಳ್ಳೆಯ ಸುದ್ದಿ! ಮುಂದಿನ ವಾರದ ಪ್ರಯಾಣ ಖಚಿತವಾಗಿದೆ, ರಾತ್ರಿ 7 ಗಂಟೆಗೆ ಮಾತನಾಡಲು ಕೇಳಿದ್ದಾರೆ.",
                AppLanguage.MALAYALAM to "മകൻ രമേശിൽ നിന്നുള്ള നല്ല വാർത്ത! അടുത്ത ആഴ്ചത്തെ യാത്ര ഉറപ്പായി, രാത്രി 7 മണിക്ക് സംസാരിക്കാൻ ആഗ്രഹിക്കുന്നു."
            ),
            tone = MessageTone.HAPPY,
            toneContextByLanguage = mapOf(
                AppLanguage.ENGLISH to "Reassuring & Warm · Evening call at 7 PM",
                AppLanguage.TELUGU to "సంతోష వార్త · రాత్రి 7 గంటలకు కాల్",
                AppLanguage.HINDI to "अच्छी ख़बर · शाम 7 बजे कॉल",
                AppLanguage.TAMIL to "நல்ல செய்தி · இரவு 7 மணிக்கு அழைப்பு",
                AppLanguage.KANNADA to "ಒಳ್ಳೆಯ ಸುದ್ದಿ · ರಾತ್ರಿ 7ಕ್ಕೆ ಕರೆ",
                AppLanguage.MALAYALAM to "നല്ല വാർത്ത · രാത്രി 7 മണിക്ക് കോൾ"
            ),
            isUnread = true
        ),
        IncomingMessage(
            id = "msg_2",
            senderName = "Dr. Priya Sharma",
            senderRelationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Family Doctor",
                AppLanguage.TELUGU to "కుటుంబ డాక్టర్",
                AppLanguage.HINDI to "पारिवारिक डॉक्टर",
                AppLanguage.TAMIL to "குடும்ப மருத்துவர்",
                AppLanguage.KANNADA to "ಕುಟುಂಬ ವೈದ್ಯರು",
                AppLanguage.MALAYALAM to "കുടുംബ ഡോക്ടർ"
            ),
            channelLabel = "Clinic SMS (Demo)",
            timeLabel = "Yesterday",
            originalLanguage = AppLanguage.ENGLISH,
            originalText = "Reminder: Your routine health checkup is confirmed for Friday at 10:30 AM. Please bring your previous prescription.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Reminder: Your routine health checkup is confirmed for Friday at 10:30 AM. Please bring your previous prescription.",
                AppLanguage.TELUGU to "గుర్తుచేస్తున్నాము: మీ సాధారణ ఆరోగ్య పరీక్ష శుక్రవారం ఉదయం 10:30 గంటలకు ఖరారైంది. దయచేసి మీ పాత మందుల చీటీని తీసుకురండి.",
                AppLanguage.HINDI to "याद दिला रहे हैं: आपकी नियमित स्वास्थ्य जांच शुक्रवार सुबह 10:30 बजे तय है। कृपया अपना पुराना पर्चा साथ लाएँ।",
                AppLanguage.TAMIL to "நினைவூட்டல்: உங்கள் வழக்கமான மருத்துவப் பரிசோதனை வெள்ளிக்கிழமை காலை 10:30 மணிக்கு உறுதியாகியுள்ளது. பழைய மருந்துச் சீட்டை கொண்டு வாருங்கள்.",
                AppLanguage.KANNADA to "ನೆನಪಿಸುವಿಕೆ: ನಿಮ್ಮ ಸಾಮಾನ್ಯ ಆರೋಗ್ಯ ತಪಾಸಣೆ ಶುಕ್ರವಾರ ಬೆಳಿಗ್ಗೆ 10:30ಕ್ಕೆ ನಿಗದಿಯಾಗಿದೆ. ದಯವಿಟ್ಟು ನಿಮ್ಮ ಹಳೆಯ ಚೀಟಿಯನ್ನು ತನ್ನಿ.",
                AppLanguage.MALAYALAM to "ഓർമ്മപ്പെടുത്തൽ: നിങ്ങളുടെ പതിവ് ആരോഗ്യ പരിശോധന വെള്ളിയാഴ്ച രാവിലെ 10:30-ന് ഉറപ്പാക്കിയിട്ടുണ്ട്. പഴയ കുറിപ്പടി കൊണ്ടുവരിക."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "This is a friendly clinic reminder. Your doctor visit is on Friday morning at 10:30 AM. Keep your old prescription paper ready.",
                AppLanguage.TELUGU to "ఇది డాక్టర్ గారి క్లినిక్ నుండి సాధారణ రిమైండర్ మాత్రమే. శుక్రవారం ఉదయం 10:30కు వెళ్ళాలి. పాత మందుల చీటీని దగ్గర పెట్టుకోండి.",
                AppLanguage.HINDI to "यह डॉक्टर के क्लिनिक से एक सामान्य याद दिलाने वाला संदेश है। शुक्रवार सुबह 10:30 बजे जाना है और पुराना पर्चा साथ रखना है।",
                AppLanguage.TAMIL to "இது மருத்துவமனையில் இருந்து வந்த சாதாரண நினைவூட்டல். வெள்ளிக்கிழமை காலை 10:30 மணிக்கு பழைய சீட்டுடன் செல்ல வேண்டும்.",
                AppLanguage.KANNADA to "ಇದು ಕ್ಲಿನಿಕ್‌ನಿಂದ ಬಂದ ಸಾಮಾನ್ಯ ನೆನಪಿನ ಸಂದೇಶ. ಶುಕ್ರವಾರ ಬೆಳಿಗ್ಗೆ 10:30ಕ್ಕೆ ಹಳೆಯ ಚೀಟಿಯೊಂದಿಗೆ ಹೋಗಬೇಕು.",
                AppLanguage.MALAYALAM to "ഇത് ക്ലിനിക്കിൽ നിന്നുള്ള സാധാരണ ഓർമ്മപ്പെടുത്തലാണ്. വെള്ളിയാഴ്ച രാവിലെ 10:30-ന് പഴയ കുറിപ്പടിയുമായി പോകണം."
            ),
            tone = MessageTone.REMINDER,
            toneContextByLanguage = mapOf(
                AppLanguage.ENGLISH to "Routine Reminder · Nothing urgent",
                AppLanguage.TELUGU to "సాధారణ రిమైండర్ · ఆందోళన అవసరం లేదు",
                AppLanguage.HINDI to "सामान्य याद दिलाना · कोई चिंता की बात नहीं",
                AppLanguage.TAMIL to "வழக்கமான நினைவூட்டல் · அவசரமில்லை",
                AppLanguage.KANNADA to "ಸಾಮಾನ್ಯ ನೆನಪಿಸುವಿಕೆ · ಆತಂಕ ಬೇಡ",
                AppLanguage.MALAYALAM to "സാധാരണ ഓർമ്മപ്പെടുത്തൽ · ആശങ്ക വേണ്ട"
            ),
            isUnread = true
        ),
        IncomingMessage(
            id = "msg_3",
            senderName = "Ananya",
            senderRelationByLanguage = mapOf(
                AppLanguage.ENGLISH to "Granddaughter",
                AppLanguage.TELUGU to "మనవరాలు",
                AppLanguage.HINDI to "पोती",
                AppLanguage.TAMIL to "பேத்தி",
                AppLanguage.KANNADA to "ಮೊಮ್ಮಗಳು",
                AppLanguage.MALAYALAM to "ചെറുമകൾ"
            ),
            channelLabel = "Demo Chat",
            timeLabel = "Yesterday",
            originalLanguage = AppLanguage.ENGLISH,
            originalText = "I passed my semester exams with distinction! I am visiting you this Sunday and bringing your favorite sweets.",
            translations = mapOf(
                AppLanguage.ENGLISH to "I passed my semester exams with distinction! I am visiting you this Sunday and bringing your favorite sweets.",
                AppLanguage.TELUGU to "నా పరీక్షలలో చాలా మంచి మార్కులతో పాస్ అయ్యాను! ఈ ఆదివారం మిమ్మల్ని చూడటానికి వస్తున్నాను, మీకు ఇష్టమైన స్వీట్లు తెస్తాను.",
                AppLanguage.HINDI to "मैं अपनी परीक्षा में बहुत अच्छे अंकों से पास हो गई हूँ! इस रविवार आपसे मिलने आ रही हूँ और आपकी पसंदीदा मिठाई लाऊँगी।",
                AppLanguage.TAMIL to "எனது தேர்வில் முதல் தரத்தில் தேர்ச்சி பெற்றுவிட்டேன்! இந்த ஞாயிற்றுக்கிழமை உங்களைப் பார்க்க வருகிறேன், உங்களுக்குப் பிடித்த இனிப்புகளை எடுத்து வருகிறேன்.",
                AppLanguage.KANNADA to "ನಾನು ಪರೀಕ್ಷೆಯಲ್ಲಿ ಉತ್ತಮ ಅಂಕಗಳೊಂದಿಗೆ ಪಾಸ್ ಆಗಿದ್ದೇನೆ! ಈ ಭಾನುವಾರ ನಿಮ್ಮನ್ನು ನೋಡಲು ಬರುತ್ತಿದ್ದೇನೆ, ನಿಮ್ಮ ಇಷ್ಟದ ಸಿಹಿ ತರುತ್ತೇನೆ.",
                AppLanguage.MALAYALAM to "ഞാൻ പരീക്ഷയിൽ മികച്ച വിജയം നേടി! ഈ ഞായറാഴ്ച നിങ്ങളെ കാണാൻ വരുന്നുണ്ട്, നിങ്ങളുടെ ഇഷ്ടപ്പെട്ട മധുരപലഹാരങ്ങളും കൊണ്ടുവരാം."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Happy news! Your granddaughter Ananya passed her exams with top marks and is coming to visit you this Sunday with sweets.",
                AppLanguage.TELUGU to "శుభవార్త! మీ మనవరాలు అనన్య పరీక్షలో మంచి మార్కులతో పాస్ అయింది. ఈ ఆదివారం స్వీట్లు తీసుకుని మిమ్మల్ని కలవడానికి వస్తోంది.",
                AppLanguage.HINDI to "खुशखबरी! आपकी पोती अनन्या परीक्षा में अच्छे नंबरों से पास हो गई है और इस रविवार मिठाई लेकर आपसे मिलने आ रही है।",
                AppLanguage.TAMIL to "மகிழ்ச்சியான செய்தி! உங்கள் பேத்தி அனன்யா தேர்வில் சிறப்பாக வெற்றி பெற்றுள்ளார். இந்த ஞாயிறு இனிப்புடன் உங்களைப் பார்க்க வருகிறார்.",
                AppLanguage.KANNADA to "ಸಂತೋಷದ ಸುದ್ದಿ! ನಿಮ್ಮ ಮೊಮ್ಮಗಳು ಅನನ್ಯಾ ಪರೀಕ್ಷೆಯಲ್ಲಿ ಉತ್ತಮವಾಗಿ ಪಾಸ್ ಆಗಿದ್ದಾಳೆ. ಈ ಭಾನುವಾರ ಸಿಹಿ ತೆಗೆದುಕೊಂಡು ಬರುತ್ತಿದ್ದಾಳೆ.",
                AppLanguage.MALAYALAM to "സന്തോഷവാർത്ത! നിങ്ങളുടെ ചെറുമകൾ അനന്യ പരീക്ഷയിൽ മികച്ച വിജയം നേടി, ഈ ഞായറാഴ്ച മധുരവുമായി നിങ്ങളെ കാണാൻ വരുന്നുണ്ട്."
            ),
            tone = MessageTone.HAPPY,
            toneContextByLanguage = mapOf(
                AppLanguage.ENGLISH to "Joyful Celebration · Visiting Sunday",
                AppLanguage.TELUGU to "శుభవార్త · ఆదివారం వస్తోంది",
                AppLanguage.HINDI to "खुशखबरी · रविवार को मिलेंगी",
                AppLanguage.TAMIL to "மகிழ்ச்சி செய்தி · ஞாயிறு வருகை",
                AppLanguage.KANNADA to "ಸಂತೋಷದ ಸುದ್ದಿ · ಭಾನುವಾರ ಭೇಟಿ",
                AppLanguage.MALAYALAM to "സന്തോഷവാർത്ത · ഞായറാഴ്ച വരുന്നു"
            ),
            isUnread = false
        )
    )
}

class DemoNotificationProvider : NotificationProvider {
    override fun getNotifications(): List<DemoNotification> = listOf(
        DemoNotification(
            id = "notif_1",
            appName = "Phone Calls (Demo)",
            category = NotificationCategory.CALL,
            title = "Missed Call · Ramesh (Son)",
            timeLabel = "12 min ago",
            originalLanguage = AppLanguage.ENGLISH,
            body = "You have 1 missed voice call from Ramesh at 11:20 AM.",
            translations = mapOf(
                AppLanguage.ENGLISH to "You have 1 missed voice call from Ramesh at 11:20 AM.",
                AppLanguage.TELUGU to "ఉదయం 11:20 గంటలకు మీ కొడుకు రమేష్ నుండి 1 మిస్డ్ కాల్ వచ్చింది.",
                AppLanguage.HINDI to "सुबह 11:20 बजे आपके बेटे रमेश का 1 मिस्ड कॉल आया है।",
                AppLanguage.TAMIL to "காலை 11:20 மணிக்கு உங்கள் மகன் ரமேஷிடமிருந்து 1 தவறிய அழைப்பு உள்ளது.",
                AppLanguage.KANNADA to "ಬೆಳಿಗ್ಗೆ 11:20ಕ್ಕೆ ನಿಮ್ಮ ಮಗ ರಮೇಶ್ ಅವರಿಂದ 1 ಮಿಸ್ಡ್ ಕಾಲ್ ಬಂದಿದೆ.",
                AppLanguage.MALAYALAM to "രാവിലെ 11:20-ന് നിങ്ങളുടെ മകൻ രമേശിൽ നിന്ന് 1 മിസ്ഡ് കോൾ വന്നു."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Your son Ramesh tried calling you a few minutes ago. You can call him back or send him a quick message whenever you are ready.",
                AppLanguage.TELUGU to "మీ కొడుకు రమేష్ కొద్దిసేపటి క్రితం ఫోన్ చేశారు. మీకు వీలైనప్పుడు తిరిగి ఫోన్ చేయండి లేదా మెసేజ్ పంపండి.",
                AppLanguage.HINDI to "आपके बेटे रमेश ने थोड़ी देर पहले फ़ोन किया था। जब आप आराम से हों, तब उन्हें वापस कॉल या संदेश कर सकते हैं।",
                AppLanguage.TAMIL to "உங்கள் மகன் ரமேஷ் சிறிது நேரத்திற்கு முன் அழைத்தார். உங்களுக்கு வசதியானபோது திரும்ப அழைக்கலாம் அல்லது செய்தி அனுப்பலாம்.",
                AppLanguage.KANNADA to "ನಿಮ್ಮ ಮಗ ರಮೇಶ್ ಸ್ವಲ್ಪ ಸಮಯದ ಹಿಂದೆ ಕರೆ ಮಾಡಿದ್ದರು. ನಿಮಗೆ ಅನುಕೂಲವಾದಾಗ ಮರಳಿ ಕರೆ ಮಾಡಿ ಅಥವಾ ಸಂದೇಶ ಕಳುಹಿಸಿ.",
                AppLanguage.MALAYALAM to "നിങ്ങളുടെ മകൻ രമേശ് അല്പം മുമ്പ് വിളിച്ചിരുന്നു. നിങ്ങൾക്ക് സൗകര്യമുള്ളപ്പോൾ തിരിച്ചു വിളിക്കുകയോ സന്ദേശം അയയ്ക്കുകയോ ചെയ്യാം."
            ),
            isImportant = true
        ),
        DemoNotification(
            id = "notif_2",
            appName = "Messages (Demo)",
            category = NotificationCategory.MESSAGE,
            title = "New Message · Lakshmi",
            timeLabel = "35 min ago",
            originalLanguage = AppLanguage.ENGLISH,
            body = "Amma, I ordered your BP tablets online. Delivery arrives at 4 PM today.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Amma, I ordered your BP tablets online. Delivery arrives at 4 PM today.",
                AppLanguage.TELUGU to "అమ్మా, నీ బీపీ మందులు ఆర్డర్ చేశాను. ఈరోజు సాయంత్రం 4 గంటలకు డెలివరీ వస్తుంది.",
                AppLanguage.HINDI to "अम्मा, मैंने आपकी बीपी की दवाइयाँ ऑर्डर की हैं। आज शाम 4 बजे डिलीवरी आएगी।",
                AppLanguage.TAMIL to "அம்மா, பிபி மாத்திரைகளை ஆர்டர் செய்தேன். இன்று மாலை 4 மணிக்கு டெலிவரி வரும்.",
                AppLanguage.KANNADA to "ಅಮ್ಮ, ನಿಮ್ಮ ಬಿಪಿ ಮಾತ್ರೆಗಳನ್ನು ಆರ್ಡರ್ ಮಾಡಿದ್ದೇನೆ. ಇಂದು ಸಂಜೆ 4 ಗಂಟೆಗೆ ಬರುತ್ತದೆ.",
                AppLanguage.MALAYALAM to "അമ്മേ, ബിപി ഗുളികകൾ ഓർഡർ ചെയ്തിട്ടുണ്ട്. ഇന്ന് വൈകുന്നേരം 4 മണിക്ക് ഡെലിവറി എത്തും."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Your daughter sent a message about your medicine delivery at 4 PM today. Everything is already paid for.",
                AppLanguage.TELUGU to "మీ కూతురు ఈరోజు సాయంత్రం 4 గంటలకు మందుల డెలివరీ గురించి మెసేజ్ పంపింది. డబ్బు ముందే చెల్లించబడింది.",
                AppLanguage.HINDI to "आपकी बेटी ने आज शाम 4 बजे दवाई की डिलीवरी के बारे में संदेश भेजा है। पैसे पहले ही दिए जा चुके हैं।",
                AppLanguage.TAMIL to "இன்று மாலை 4 மணிக்கு மருந்து டெலிவரி வருவது குறித்து உங்கள் மகள் செய்தி அனுப்பியுள்ளார்.",
                AppLanguage.KANNADA to "ಇಂದು ಸಂಜೆ 4 ಗಂಟೆಗೆ ಔಷಧಿ ಬರುವ ಬಗ್ಗೆ ನಿಮ್ಮ ಮಗಳು ಸಂದೇಶ ಕಳುಹಿಸಿದ್ದಾಳೆ.",
                AppLanguage.MALAYALAM to "ഇന്ന് വൈകുന്നേരം 4 മണിക്ക് മരുന്ന് എത്തുന്നതിനെക്കുറിച്ച് മകൾ അയച്ച സന്ദേശമാണിത്."
            ),
            isImportant = true
        ),
        DemoNotification(
            id = "notif_3",
            appName = "Electricity Board (Demo)",
            category = NotificationCategory.OTHER,
            title = "Monthly Bill Paid",
            timeLabel = "2 hrs ago",
            originalLanguage = AppLanguage.ENGLISH,
            body = "Electricity bill of Rs. 840 for Account #4092 has been paid via Auto-Pay. Thank you.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Electricity bill of Rs. 840 for Account #4092 has been paid via Auto-Pay. Thank you.",
                AppLanguage.TELUGU to "మీ రూ. 840 కరెంట్ బిల్లు ఆటో-పే ద్వారా చెల్లించబడింది. ధన్యవాదాలు.",
                AppLanguage.HINDI to "खाता #4092 का ₹840 का बिजली बिल ऑटो-पे द्वारा जमा हो गया है। धन्यवाद।",
                AppLanguage.TAMIL to "கணக்கு #4092-க்கான ரூ. 840 மின் கட்டணம் தானாகவே செலுத்தப்பட்டது. நன்றி.",
                AppLanguage.KANNADA to "ಖಾತೆ #4092 ರ ರೂ. 840 ವಿದ್ಯುತ್ ಬಿಲ್ ಆಟೋ-ಪೇ ಮೂಲಕ ಪಾವತಿಯಾಗಿದೆ. ಧನ್ಯವಾದಗಳು.",
                AppLanguage.MALAYALAM to "അക്കൗണ്ട് #4092-ന്റെ 840 രൂപ കറന്റ് ബിൽ ഓട്ടോ-പേ വഴി അടച്ചു. നന്ദി."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "No action needed. Your electricity bill of 840 rupees was already paid automatically. Everything is completely fine.",
                AppLanguage.TELUGU to "మీరు ఏమీ చేయాల్సిన అవసరం లేదు. మీ రూ. 840 కరెంట్ బిల్లు ఇప్పటికే చెల్లించబడింది. అంతా బాగానే ఉంది.",
                AppLanguage.HINDI to "आपको कुछ करने की ज़रूरत नहीं है। आपका 840 रुपये का बिजली बिल अपने आप जमा हो चुका है। सब ठीक है।",
                AppLanguage.TAMIL to "நீங்கள் எதுவும் செய்ய வேண்டாம். ரூ. 840 மின் கட்டணம் ஏற்கனவே செலுத்தப்பட்டுவிட்டது. கவலைப்பட வேண்டாம்.",
                AppLanguage.KANNADA to "ನೀವು ಏನೂ ಮಾಡುವ ಅಗತ್ಯವಿಲ್ಲ. ರೂ. 840 ವಿದ್ಯುತ್ ಬಿಲ್ ಈಗಾಗಲೇ ಪಾವತಿಯಾಗಿದೆ. ಎಲ್ಲವೂ ಸರಿಯಾಗಿದೆ.",
                AppLanguage.MALAYALAM to "നിങ്ങൾ ഒന്നും ചെയ്യേണ്ടതില്ല. 840 രൂപയുടെ കറന്റ് ബിൽ ഇതിനകം അടച്ചു കഴിഞ്ഞു. എല്ലാം ശരിയാണ്."
            ),
            isImportant = false
        ),
        DemoNotification(
            id = "notif_4",
            appName = "Health Reminder (Demo)",
            category = NotificationCategory.OTHER,
            title = "Evening Walk & Water",
            timeLabel = "Yesterday",
            originalLanguage = AppLanguage.ENGLISH,
            body = "Time for a gentle 15-minute walk and a glass of warm water.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Time for a gentle 15-minute walk and a glass of warm water.",
                AppLanguage.TELUGU to "15 నిమిషాల పాటు నెమ్మదిగా నడవడానికి మరియు ఒక గ్లాసు గోరువెచ్చని నీరు తాగడానికి సమయం అయింది.",
                AppLanguage.HINDI to "15 मिनट हल्की सैर करने और एक गिलास गुनगुना पानी पीने का समय हो गया है।",
                AppLanguage.TAMIL to "15 நிமிட மெதுவான நடைப்பயிற்சி மற்றும் ஒரு டம்ளர் வெதுவெதுப்பான தண்ணீர் குடிக்க நேரம் ஆகிவிட்டது.",
                AppLanguage.KANNADA to "15 ನಿಮಿಷ ನಿಧಾನವಾಗಿ ನಡೆಯಲು ಮತ್ತು ಒಂದು ಲೋಟ ಉಗುರುಬೆಚ್ಚಗಿನ ನೀರು ಕುಡಿಯಲು ಸಮಯವಾಗಿದೆ.",
                AppLanguage.MALAYALAM to "15 മിനിറ്റ് പതുക്കെ നടക്കാനും ഒരു ഗ്ലാസ് ഇളം ചൂടുവെള്ളം കുടിക്കാനും സമയമായി."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Just a gentle daily health reminder to drink some water and take a short, comfortable walk.",
                AppLanguage.TELUGU to "ఇది సాధారణ ఆరోగ్య సూచన మాత్రమే — కొంచెం నీరు తాగి, వీలైతే కాసేపు నెమ్మదిగా నడవండి.",
                AppLanguage.HINDI to "यह केवल एक सामान्य स्वास्थ्य याद दिलाना है — थोड़ा पानी पिएँ और आराम से थोड़ी देर टहलें।",
                AppLanguage.TAMIL to "இது சாதாரண ஆரோக்கிய நினைவூட்டல் மட்டுமே — தண்ணீர் குடித்துவிட்டு சிறிது நேரம் நடக்கவும்.",
                AppLanguage.KANNADA to "ಇದು ಸಾಮಾನ್ಯ ಆರೋಗ್ಯ ನೆನಪಿನ ಸೂಚನೆ — ಸ್ವಲ್ಪ ನೀರು ಕುಡಿದು ನಿಧಾನವಾಗಿ ಸ್ವಲ್ಪ ನಡೆಯಿರಿ.",
                AppLanguage.MALAYALAM to "ഇതൊരു സാധാരണ ആരോഗ്യ ഓർമ്മപ്പെടുത്തലാണ് — അല്പം വെള്ളം കുടിക്കുകയും പതുക്കെ നടക്കുകയും ചെയ്യുക."
            ),
            isImportant = false
        ),
        DemoNotification(
            id = "notif_5",
            appName = "Bank Alert (Demo)",
            category = NotificationCategory.OTHER,
            title = "Monthly Pension Credited",
            timeLabel = "Yesterday",
            originalLanguage = AppLanguage.ENGLISH,
            body = "Your monthly pension amount has been safely credited to your savings account ending in 3821.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Your monthly pension amount has been safely credited to your savings account ending in 3821.",
                AppLanguage.TELUGU to "మీ నెలవారీ పెన్షన్ మొత్తం 3821 తో ముగిసే మీ బ్యాంకు ఖాతాలో సురక్షితంగా జమ చేయబడింది.",
                AppLanguage.HINDI to "आपकी मासिक पेंशन राशि आपके 3821 नंबर वाले बचत खाते में सुरक्षित रूप से जमा हो गई है।",
                AppLanguage.TAMIL to "உங்கள் மாதாந்திர ஓய்வூதியத் தொகை 3821 என்ற வங்கிக் கணக்கில் பாதுகாப்பாக வரவு வைக்கப்பட்டது.",
                AppLanguage.KANNADA to "ನಿಮ್ಮ ಮಾಸಿಕ ಪಿಂಚಣಿ ಮೊತ್ತ 3821 ಖಾತೆಗೆ ಸುರಕ್ಷಿತವಾಗಿ ಜಮೆಯಾಗಿದೆ.",
                AppLanguage.MALAYALAM to "നിങ്ങളുടെ പ്രതിമാസ പെൻഷൻ തുക 3821 എന്ന ബാങ്ക് അക്കൗണ്ടിൽ സുരക്ഷിതമായി ക്രെഡിറ്റ് ചെയ്തു."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Good news—your pension money has arrived safely in your bank account. No action is needed.",
                AppLanguage.TELUGU to "మంచి వార్త — మీ పెన్షన్ డబ్బు మీ బ్యాంకు ఖాతాలో సురక్షితంగా జమ అయింది. మీరు ఏమీ చేయాల్సిన అవసరం లేదు.",
                AppLanguage.HINDI to "अच्छी ख़बर — आपकी पेंशन सुरक्षित रूप से खाते में आ गई है। कुछ करने की ज़रूरत नहीं है।",
                AppLanguage.TAMIL to "நல்ல செய்தி — உங்கள் ஓய்வூதியம் வங்கிக் கணக்கில் சேர்ந்துவிட்டது. எதுவும் செய்ய வேண்டாம்.",
                AppLanguage.KANNADA to "ಒಳ್ಳೆಯ ಸುದ್ದಿ — ನಿಮ್ಮ ಪಿಂಚಣಿ ಹಣ ಖಾತೆಗೆ ಸುರಕ್ಷಿತವಾಗಿ ಬಂದಿದೆ. ಏನೂ ಮಾಡುವ ಅಗತ್ಯವಿಲ್ಲ.",
                AppLanguage.MALAYALAM to "നല്ല വാർത്ത — നിങ്ങളുടെ പെൻഷൻ അക്കൗണ്ടിൽ സുരക്ഷിതമായി എത്തിയിട്ടുണ്ട്. ഒന്നും ചെയ്യേണ്ടതില്ല."
            ),
            isImportant = false
        ),
        DemoNotification(
            id = "notif_6",
            appName = "City Pharmacy (Demo)",
            category = NotificationCategory.MESSAGE,
            title = "Order Out for Delivery",
            timeLabel = "1 hr ago",
            originalLanguage = AppLanguage.ENGLISH,
            body = "Prepaid order #MP204 (BP Tablets) is out for delivery. Arriving around 4:00 PM today.",
            translations = mapOf(
                AppLanguage.ENGLISH to "Prepaid order #MP204 (BP Tablets) is out for delivery. Arriving around 4:00 PM today.",
                AppLanguage.TELUGU to "ముందే డబ్బు చెల్లించిన మీ బీపీ మందుల ఆర్డర్ డెలివరీకి బయలుదేరింది. ఈరోజు సాయంత్రం 4 గంటలకు వస్తుంది.",
                AppLanguage.HINDI to "आपका पहले से भुगतान किया गया बीपी दवाई ऑर्डर डिलीवरी के लिए निकल गया है। आज शाम 4 बजे पहुँचेगा।",
                AppLanguage.TAMIL to "முன்பே பணம் செலுத்தப்பட்ட பிபி மாத்திரை ஆர்டர் டெலிவரிக்கு புறப்பட்டுவிட்டது. இன்று மாலை 4 மணிக்கு வரும்.",
                AppLanguage.KANNADA to "ಈಗಾಗಲೇ ಹಣ ಪಾವತಿಸಿದ ಬಿಪಿ ಮಾತ್ರೆ ಆರ್ಡರ್ ಡೆಲಿವರಿಗೆ ಹೊರಟಿದೆ. ಇಂದು ಸಂಜೆ 4 ಗಂಟೆಗೆ ಬರುತ್ತದೆ.",
                AppLanguage.MALAYALAM to "മുൻകൂട്ടി പണം നൽകിയ ബിപി ഗുളിക ഓർഡർ ഡെലിവറിക്ക് പുറപ്പെട്ടു. ഇന്ന് വൈകുന്നേരം 4 മണിക്ക് എത്തും."
            ),
            simpleExplanations = mapOf(
                AppLanguage.ENGLISH to "Your blood pressure tablets are on the way and will reach around 4 PM today. They are already paid for.",
                AppLanguage.TELUGU to "మీ బీపీ మందులు దారిలో ఉన్నాయి, సాయంత్రం 4 గంటలకు చేరుతాయి. డబ్బు ముందే చెల్లించబడింది.",
                AppLanguage.HINDI to "आपकी बीपी की दवाइयाँ रास्ते में हैं और शाम 4 बजे पहुँच जाएँगी। पैसे पहले ही दिए जा चुके हैं।",
                AppLanguage.TAMIL to "உங்கள் பிபி மாத்திரைகள் வழியில் உள்ளன, மாலை 4 மணிக்கு வரும். பணம் ஏற்கனவே செலுத்தப்பட்டது.",
                AppLanguage.KANNADA to "ನಿಮ್ಮ ಬಿಪಿ ಮಾತ್ರೆಗಳು ದಾರಿಯಲ್ಲಿವೆ, ಸಂಜೆ 4 ಗಂಟೆಗೆ ತಲುಪುತ್ತವೆ. ಹಣ ಈಗಾಗಲೇ ಪಾವತಿಯಾಗಿದೆ.",
                AppLanguage.MALAYALAM to "നിങ്ങളുടെ ബിപി ഗുളികകൾ വഴിയിലാണ്, വൈകുന്നേരം 4 മണിക്ക് എത്തും. പണം മുൻകൂട്ടി നൽകിയിട്ടുണ്ട്."
            ),
            isImportant = true
        )
    )
}
