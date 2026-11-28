package com.example.localization

import com.example.domain.AppLanguage

data class Phase2ChapterStrings(
    val chapterCode: String,
    val title: String,
    val subtitle: String,
    val spokenNarration: String,
    val interactivePrompt: String
)

data class Phase2LocalizedStrings(
    // Extended Voice Commands & Feedback
    val cmdGoBack: String,
    val cmdRepeatThat: String,
    val goingBackVoice: String,
    val alreadyOnHomeVoice: String,
    val repeatingLastVoice: String,
    val nothingToRepeatVoice: String,
    val voiceErrorNoMatch: String,
    val voiceErrorUnavailable: String,
    val voiceErrorPermission: String,
    val voiceCommandHintExtended: String,

    // Message Experience Improvements
    val speakToEditButton: String,
    val clearDraftButton: String,
    val listenDraftButton: String,
    val dictatingNowHint: String,
    val confirmSendDialogTitle: String,
    val confirmSendDialogBody: String,
    val confirmSendDialogYes: String,
    val confirmSendDialogCancel: String,
    val listenEverythingButton: String,
    val replyToSenderButton: String,

    // History Safety Dialog
    val clearHistoryDialogTitle: String,
    val clearHistoryDialogBody: String,
    val confirmClearButton: String,
    val cancelButton: String,

    // Reduced Motion Accessibility Setting
    val accessibilityMotionSection: String,
    val reducedMotionLabel: String,
    val reducedMotionDesc: String,

    // Upgraded Interactive Tutorial
    val tutorialPrevious: String,
    val tutorialReplayAnim: String,
    val tutorialReducedMotionChip: String,
    val tutorialChapters: List<Phase2ChapterStrings>,
    val demoTapContact: String,
    val demoSpeakingNow: String,
    val demoTranslating: String,
    val demoPreviewAudio: String,
    val demoSentSaved: String,
    val demoTapMessage: String,
    val demoTapNotification: String,
    val demoTapMicToTry: String,
    val demoNavigatingTo: String,
    val demoSampleSpokenPhrase: String,
    val demoSampleTranslatedPhrase: String,
    val demoSampleIncomingText: String,
    val demoSampleIncomingSimple: String,
    val tutorialCompleteTitle: String,
    val tutorialCompleteSubtitle: String,
    val tutorialCompleteSpokenWelcome: String,
    val tutorialReplayFromStart: String
)

object Phase2Localization {
    fun forLanguage(language: AppLanguage): Phase2LocalizedStrings = when (language) {
        AppLanguage.ENGLISH -> EnglishPhase2
        AppLanguage.TELUGU -> TeluguPhase2
        AppLanguage.HINDI -> HindiPhase2
        AppLanguage.TAMIL -> TamilPhase2
        AppLanguage.KANNADA -> KannadaPhase2
        AppLanguage.MALAYALAM -> MalayalamPhase2
    }
}

private val EnglishPhase2 = Phase2LocalizedStrings(
    cmdGoBack = "Go back",
    cmdRepeatThat = "Repeat that",
    goingBackVoice = "Going back.",
    alreadyOnHomeVoice = "You are already on the Home screen.",
    repeatingLastVoice = "Repeating that for you.",
    nothingToRepeatVoice = "Nothing was spoken yet. Tap the blue microphone and say Help me.",
    voiceErrorNoMatch = "I didn't hear a clear voice command. Please try again or tap a button below.",
    voiceErrorUnavailable = "Voice recognition is unavailable right now. You can type or tap a quick command instead.",
    voiceErrorPermission = "Microphone permission is off. Allow microphone access or use the buttons below.",
    voiceCommandHintExtended = "Try: \"Send a message\", \"Read my messages\", \"Read notifications\", \"Help me\", \"Go back\", or \"Repeat that\".",

    speakToEditButton = "Speak to edit",
    clearDraftButton = "Clear",
    listenDraftButton = "Hear draft",
    dictatingNowHint = "Listening for your message... speak naturally",
    confirmSendDialogTitle = "Confirm Demo Send",
    confirmSendDialogBody = "This will save your translated message to local history as a prototype simulation. No real WhatsApp message will be sent.",
    confirmSendDialogYes = "Yes, Save & Send (Demo)",
    confirmSendDialogCancel = "Review Again",
    listenEverythingButton = "Read Full Summary",
    replyToSenderButton = "Reply to sender",

    clearHistoryDialogTitle = "Clear all history?",
    clearHistoryDialogBody = "This will remove all saved demo messages from this phone.",
    confirmClearButton = "Yes, Clear All",
    cancelButton = "Cancel",

    accessibilityMotionSection = "Comfort & Motion",
    reducedMotionLabel = "Reduced Motion",
    reducedMotionDesc = "Uses calmer, simpler transitions in the interactive tutorial and animations.",

    tutorialPrevious = "Previous",
    tutorialReplayAnim = "Replay animation",
    tutorialReducedMotionChip = "Calm motion",
    tutorialChapters = listOf(
        Phase2ChapterStrings(
            chapterCode = "A",
            title = "Send a message",
            subtitle = "Pick a contact, speak in your language, hear the translation, and confirm before sending.",
            spokenNarration = "Chapter 1: Send a message. Tap a contact like Lakshmi, speak naturally in your own language, watch Maatalu translate it, listen to the preview, and send safely.",
            interactivePrompt = "Tap any highlighted step inside the phone to try it yourself."
        ),
        Phase2ChapterStrings(
            chapterCode = "B",
            title = "Listen to messages",
            subtitle = "Incoming messages appear clearly, translate into your language, and explain their meaning aloud.",
            spokenNarration = "Chapter 2: Listen to messages. When a message arrives, tap it to see it in your language, get a simple reassuring explanation, and hear it spoken clearly.",
            interactivePrompt = "Tap the incoming message or speaker button to hear it aloud."
        ),
        Phase2ChapterStrings(
            chapterCode = "C",
            title = "Notifications",
            subtitle = "Phone alerts float in calmly. Tap any alert to hear it in your language with a simple explanation.",
            spokenNarration = "Chapter 3: Notifications. Missed calls, messages, and bill alerts appear as clear cards. Tap any card to understand if action is needed.",
            interactivePrompt = "Tap any floating alert card to inspect and hear it."
        ),
        Phase2ChapterStrings(
            chapterCode = "D",
            title = "Tap and speak",
            subtitle = "Tap the big blue microphone anytime and tell Maatalu where you want to go.",
            spokenNarration = "Chapter 4: Tap and speak. Press the large microphone button and say Send a message, Read my messages, Read notifications, Go back, or Repeat that.",
            interactivePrompt = "Tap the glowing microphone or any command pill to see Maatalu respond."
        )
    ),
    demoTapContact = "Tap Lakshmi",
    demoSpeakingNow = "Listening...",
    demoTranslating = "Translating...",
    demoPreviewAudio = "Tap to hear preview",
    demoSentSaved = "Sent & Saved (Demo)",
    demoTapMessage = "Tap message",
    demoTapNotification = "Tap any alert card",
    demoTapMicToTry = "Tap mic to try",
    demoNavigatingTo = "Opening",
    demoSampleSpokenPhrase = "I reached home safely.",
    demoSampleTranslatedPhrase = "I reached home safely.",
    demoSampleIncomingText = "Your BP tablets arrive at 4 PM today. Already paid!",
    demoSampleIncomingSimple = "Simple meaning: Just receive the parcel at 4 PM. Do not pay cash.",
    tutorialCompleteTitle = "You're all set!",
    tutorialCompleteSubtitle = "You now know how to speak, listen, and navigate calmly with Maatalu. You can replay this guide anytime in Settings.",
    tutorialCompleteSpokenWelcome = "Wonderful! You are ready to use Maatalu. Welcome to your phone, in your language.",
    tutorialReplayFromStart = "Replay Tutorial"
)

private val TeluguPhase2 = Phase2LocalizedStrings(
    cmdGoBack = "వెనక్కి వెళ్ళు",
    cmdRepeatThat = "మళ్ళీ చెప్పు",
    goingBackVoice = "వెనక్కి వెళుతున్నాను.",
    alreadyOnHomeVoice = "మీరు ఇప్పటికే హోమ్ స్క్రీన్‌లో ఉన్నారు.",
    repeatingLastVoice = "మీ కోసం మళ్ళీ చెబుతున్నాను.",
    nothingToRepeatVoice = "ఇంకా ఏమీ చెప్పబడలేదు. నీలి మైక్రోఫోన్ నొక్కి సహాయం అని చెప్పండి.",
    voiceErrorNoMatch = "మీ మాట స్పష్టంగా వినిపించలేదు. దయచేసి మళ్ళీ ప్రయత్నించండి లేదా కింది బటన్ నొక్కండి.",
    voiceErrorUnavailable = "వాయిస్ గుర్తింపు ప్రస్తుతం అందుబాటులో లేదు. మీరు టైప్ చేయవచ్చు లేదా బటన్ నొక్కవచ్చు.",
    voiceErrorPermission = "మైక్రోఫోన్ అనుమతి ఆఫ్‌లో ఉంది. అనుమతి ఇవ్వండి లేదా కింది బటన్లను వాడండి.",
    voiceCommandHintExtended = "ఇలా చెప్పండి: \"మెసేజ్ పంపు\", \"నా మెసేజ్‌లు చదువు\", \"నోటిఫికేషన్లు చదువు\", \"సహాయం\", \"వెనక్కి వెళ్ళు\", \"మళ్ళీ చెప్పు\".",

    speakToEditButton = "మాట్లాడి మార్చండి",
    clearDraftButton = "తుడుచు",
    listenDraftButton = "వ్రాసినది వినండి",
    dictatingNowHint = "మీ మెసేజ్ వింటున్నాను... నెమ్మదిగా చెప్పండి",
    confirmSendDialogTitle = "డెమో పంపడం నిర్ధారించండి",
    confirmSendDialogBody = "ఈ అనువదించిన మెసేజ్ ఫోన్ చరిత్రలో డెమోగా సేవ్ అవుతుంది. నిజమైన వాట్సాప్ మెసేజ్ పంపబడదు.",
    confirmSendDialogYes = "అవును, సేవ్ చేసి పంపు (డెమో)",
    confirmSendDialogCancel = "మళ్ళీ చూడు",
    listenEverythingButton = "పూర్తి సారాంశం వినండి",
    replyToSenderButton = "సమాధానం పంపండి",

    clearHistoryDialogTitle = "చరిత్ర మొత్తం తొలగించాలా?",
    clearHistoryDialogBody = "ఈ ఫోన్‌లో సేవ్ అయిన అన్ని డెమో మెసేజ్‌లు తొలగించబడతాయి.",
    confirmClearButton = "అవును, అన్నీ తొలగించు",
    cancelButton = "రద్దు చేయండి",

    accessibilityMotionSection = "సౌకర్యం & యానిమేషన్",
    reducedMotionLabel = "తక్కువ యానిమేషన్",
    reducedMotionDesc = "ట్యుటోరియల్‌లో నెమ్మదైన, సులభమైన కదలికలను ఉపయోగిస్తుంది.",

    tutorialPrevious = "మునుపటి",
    tutorialReplayAnim = "యానిమేషన్ మళ్ళీ చూడు",
    tutorialReducedMotionChip = "నెమ్మదైన కదలిక",
    tutorialChapters = listOf(
        Phase2ChapterStrings(
            chapterCode = "A",
            title = "మెసేజ్ పంపండి",
            subtitle = "వ్యక్తిని ఎంచుకుని, మీ భాషలో మాట్లాడి, అనువాదం విని సులభంగా పంపండి.",
            spokenNarration = "అధ్యాయం 1: మెసేజ్ పంపడం. లక్ష్మి వంటి వ్యక్తిని ఎంచుకోండి, మీ భాషలో మాట్లాడండి, అనువాదం విని నిర్ధారించి పంపండి.",
            interactivePrompt = "ఫోన్ లోపల హైలైట్ అయిన దశపై నొక్కి మీరే ప్రయత్నించండి."
        ),
        Phase2ChapterStrings(
            chapterCode = "B",
            title = "మెసేజ్‌లు వినండి",
            subtitle = "వచ్చిన మెసేజ్‌లు మీ భాషలోకి మారి, సులభ వివరణతో గట్టిగా వినిపిస్తాయి.",
            spokenNarration = "అధ్యాయం 2: మెసేజ్‌లు వినడం. మెసేజ్ వచ్చినప్పుడు దానిపై నొక్కి మీ భాషలో అనువాదం మరియు సులభ వివరణ వినండి.",
            interactivePrompt = "మెసేజ్ లేదా స్పీకర్ బటన్‌పై నొక్కి వినండి."
        ),
        Phase2ChapterStrings(
            chapterCode = "C",
            title = "నోటిఫికేషన్లు",
            subtitle = "ఫోన్ అలర్ట్‌లు కార్డులుగా కనిపిస్తాయి. ఏ కార్డునైనా నొక్కి సులభంగా అర్థం చేసుకోండి.",
            spokenNarration = "అధ్యాయం 3: నోటిఫికేషన్లు. మిస్డ్ కాల్స్, మెసేజ్‌లు మరియు బిల్లు అలర్ట్‌లు స్పష్టంగా కనిపిస్తాయి. ఏదైనా కార్డు నొక్కి గట్టిగా వినండి.",
            interactivePrompt = "కనిపిస్తున్న ఏ అలర్ట్ కార్డుపైనైనా నొక్కండి."
        ),
        Phase2ChapterStrings(
            chapterCode = "D",
            title = "నొక్కి మాట్లాడండి",
            subtitle = "ఎప్పుడైనా పెద్ద నీలి మైక్రోఫోన్ నొక్కి మీకు కావాల్సినది చెప్పండి.",
            spokenNarration = "అధ్యాయం 4: నొక్కి మాట్లాడటం. మైక్రోఫోన్ నొక్కి మెసేజ్ పంపు, నా మెసేజ్‌లు చదువు, వెనక్కి వెళ్ళు, లేదా మళ్ళీ చెప్పు అని చెప్పవచ్చు.",
            interactivePrompt = "మైక్రోఫోన్ లేదా కింది ఆదేశం బటన్‌పై నొక్కి చూడండి."
        )
    ),
    demoTapContact = "లక్ష్మిని నొక్కండి",
    demoSpeakingNow = "వింటున్నాను...",
    demoTranslating = "అనువదిస్తున్నాము...",
    demoPreviewAudio = "వినడానికి నొక్కండి",
    demoSentSaved = "పంపబడింది & సేవ్ అయింది (డెమో)",
    demoTapMessage = "మెసేజ్ నొక్కండి",
    demoTapNotification = "ఏదైనా అలర్ట్ నొక్కండి",
    demoTapMicToTry = "మైక్ నొక్కి ప్రయత్నించండి",
    demoNavigatingTo = "తెరుస్తున్నాము",
    demoSampleSpokenPhrase = "నేను ఇంటికి క్షేమంగా చేరుకున్నాను.",
    demoSampleTranslatedPhrase = "I reached home safely.",
    demoSampleIncomingText = "అమ్మా, నీ బీపీ మందులు సాయంత్రం 4 గంటలకు వస్తాయి. డబ్బు కట్టేశాను.",
    demoSampleIncomingSimple = "సులభ అర్థం: సాయంత్రం 4 గంటలకు ప్యాకెట్ తీసుకోండి. డబ్బు ఇవ్వకండి.",
    tutorialCompleteTitle = "మీరు సిద్ధంగా ఉన్నారు!",
    tutorialCompleteSubtitle = "మాటలు తో మాట్లాడటం, వినడం మరియు ఫోన్ వాడటం ఇప్పుడు చాలా సులభం. ఈ పరిచయాన్ని సెట్టింగ్స్‌లో ఎప్పుడైనా మళ్ళీ చూడవచ్చు.",
    tutorialCompleteSpokenWelcome = "అద్భుతం! మీరు మాటలు ఉపయోగించడానికి సిద్ధంగా ఉన్నారు. మీ ఫోన్, మీ భాషలోకి స్వాగతం.",
    tutorialReplayFromStart = "మళ్ళీ చూడండి"
)

private val HindiPhase2 = Phase2LocalizedStrings(
    cmdGoBack = "पीछे जाओ",
    cmdRepeatThat = "फिर से बोलो",
    goingBackVoice = "पीछे जा रहा हूँ।",
    alreadyOnHomeVoice = "आप पहले से ही होम स्क्रीन पर हैं।",
    repeatingLastVoice = "आपके लिए फिर से दोहरा रहा हूँ।",
    nothingToRepeatVoice = "अभी तक कुछ नहीं बोला गया है। नीला माइक्रोफ़ोन दबाएँ और मदद करो बोलें।",
    voiceErrorNoMatch = "आवाज़ साफ़ सुनाई नहीं दी। कृपया फिर से कोशिश करें या नीचे बटन दबाएँ।",
    voiceErrorUnavailable = "आवाज़ पहचान अभी उपलब्ध नहीं है। आप टाइप कर सकते हैं या बटन दबा सकते हैं।",
    voiceErrorPermission = "माइक्रोफ़ोन अनुमति बंद है। अनुमति दें या नीचे दिए बटन इस्तेमाल करें।",
    voiceCommandHintExtended = "बोलें: \"संदेश भेजो\", \"मेरे संदेश पढ़ो\", \"सूचनाएँ पढ़ो\", \"मदद करो\", \"पीछे जाओ\", या \"फिर से बोलो\"।",

    speakToEditButton = "बोलकर बदलें",
    clearDraftButton = "साफ़ करें",
    listenDraftButton = "लिखा सुनें",
    dictatingNowHint = "आपका संदेश सुन रहा हूँ... आराम से बोलें",
    confirmSendDialogTitle = "डेमो भेजने की पुष्टि करें",
    confirmSendDialogBody = "यह अनुवादित संदेश फ़ोन इतिहास में डेमो के रूप में सहेजा जाएगा। कोई असली व्हाट्सएप संदेश नहीं भेजा जाएगा।",
    confirmSendDialogYes = "हाँ, सहेजें और भेजें (डेमो)",
    confirmSendDialogCancel = "फिर से देखें",
    listenEverythingButton = "पूरा सारांश सुनें",
    replyToSenderButton = "जवाब भेजें",

    clearHistoryDialogTitle = "सारा इतिहास हटाएँ?",
    clearHistoryDialogBody = "इससे इस फ़ोन से सभी सहेजे गए डेमो संदेश हट जाएँगे।",
    confirmClearButton = "हाँ, सभी हटाएँ",
    cancelButton = "रद्द करें",

    accessibilityMotionSection = "सुविधा और गति",
    reducedMotionLabel = "कम एनीमेशन",
    reducedMotionDesc = "ट्यूटोरियल में शांत और सरल बदलाव दिखाता है।",

    tutorialPrevious = "पिछला",
    tutorialReplayAnim = "एनीमेशन फिर देखें",
    tutorialReducedMotionChip = "शांत गति",
    tutorialChapters = listOf(
        Phase2ChapterStrings(
            chapterCode = "A",
            title = "संदेश भेजें",
            subtitle = "संपर्क चुनें, अपनी भाषा में बोलें, अनुवाद सुनें और पुष्टि करके भेजें।",
            spokenNarration = "अध्याय 1: संदेश भेजना। लक्ष्मी जैसे संपर्क को चुनें, अपनी भाषा में बोलें, अनुवाद सुनें और सुरक्षित रूप से भेजें।",
            interactivePrompt = "फ़ोन के अंदर चमकते चरण पर टैप करके खुद आज़माएँ।"
        ),
        Phase2ChapterStrings(
            chapterCode = "B",
            title = "संदेश सुनें",
            subtitle = "आए हुए संदेश आपकी भाषा में बदलते हैं और सरल अर्थ के साथ सुनाई देते हैं।",
            spokenNarration = "अध्याय 2: संदेश सुनना। कोई संदेश आने पर उस पर टैप करें, अपनी भाषा में अनुवाद और सरल अर्थ सुनें।",
            interactivePrompt = "संदेश या स्पीकर बटन पर टैप करके सुनें।"
        ),
        Phase2ChapterStrings(
            chapterCode = "C",
            title = "सूचनाएँ",
            subtitle = "फ़ोन अलर्ट कार्ड की तरह आते हैं। किसी भी कार्ड को टैप करके सरल भाषा में सुनें।",
            spokenNarration = "अध्याय 3: सूचनाएँ। मिस्ड कॉल, संदेश और बिल अलर्ट साफ़ कार्ड में दिखते हैं। किसी भी कार्ड पर टैप करके सुनें।",
            interactivePrompt = "किसी भी तैरते अलर्ट कार्ड पर टैप करें।"
        ),
        Phase2ChapterStrings(
            chapterCode = "D",
            title = "दबाएँ और बोलें",
            subtitle = "कभी भी बड़ा नीला माइक्रोफ़ोन दबाएँ और माटलू को बताएँ कि कहाँ जाना है।",
            spokenNarration = "अध्याय 4: दबाएँ और बोलें। बड़ा माइक्रोफ़ोन दबाएँ और बोलें संदेश भेजो, मेरे संदेश पढ़ो, पीछे जाओ, या फिर से बोलो।",
            interactivePrompt = "चमकते माइक्रोफ़ोन या किसी भी कमांड बटन पर टैप करें।"
        )
    ),
    demoTapContact = "लक्ष्मी चुनें",
    demoSpeakingNow = "सुन रहा हूँ...",
    demoTranslating = "अनुवाद हो रहा है...",
    demoPreviewAudio = "सुनने के लिए टैप करें",
    demoSentSaved = "भेजा और सहेजा गया (डेमो)",
    demoTapMessage = "संदेश टैप करें",
    demoTapNotification = "कोई अलर्ट कार्ड टैप करें",
    demoTapMicToTry = "माइक टैप करके आज़माएँ",
    demoNavigatingTo = "खोल रहा हूँ",
    demoSampleSpokenPhrase = "मैं सुरक्षित घर पहुँच गया हूँ।",
    demoSampleTranslatedPhrase = "I reached home safely.",
    demoSampleIncomingText = "अम्मा, आपकी बीपी की दवाइयाँ शाम 4 बजे आएँगी। पैसे दे दिए हैं।",
    demoSampleIncomingSimple = "सरल अर्थ: शाम 4 बजे पैकेट ले लें। पैसे नहीं देने हैं।",
    tutorialCompleteTitle = "आप तैयार हैं!",
    tutorialCompleteSubtitle = "अब आप माटलू के साथ आराम से बोलना, सुनना और फ़ोन चलाना जानते हैं। आप इसे सेटिंग्स से कभी भी फिर देख सकते हैं।",
    tutorialCompleteSpokenWelcome = "बहुत बढ़िया! आप माटलू चलाने के लिए तैयार हैं। आपका फ़ोन, आपकी भाषा में आपका स्वागत है।",
    tutorialReplayFromStart = "फिर से देखें"
)

private val TamilPhase2 = Phase2LocalizedStrings(
    cmdGoBack = "பின்செல்",
    cmdRepeatThat = "மீண்டும் சொல்",
    goingBackVoice = "பின்செல்கிறேன்.",
    alreadyOnHomeVoice = "நீங்கள் ஏற்கனவே முகப்புத் திரையில் உள்ளீர்கள்.",
    repeatingLastVoice = "உங்களுக்காக மீண்டும் சொல்கிறேன்.",
    nothingToRepeatVoice = "இதுவரை எதுவும் சொல்லப்படவில்லை. நீல மைக்ரோஃபோனைத் தொட்டு உதவி எனச் சொல்லுங்கள்.",
    voiceErrorNoMatch = "குரல் தெளிவாகக் கேட்கவில்லை. மீண்டும் முயற்சிக்கவும் அல்லது கீழே உள்ள பொத்தானைத் தொடவும்.",
    voiceErrorUnavailable = "குரல் அறிதல் இப்போது இல்லை. கீழே தட்டச்சு செய்யலாம் அல்லது பொத்தானைத் தொடலாம்.",
    voiceErrorPermission = "மைக்ரோஃபோன் அனுமதி இல்லை. அனுமதி வழங்கவும் அல்லது கீழே உள்ள பொத்தான்களைப் பயன்படுத்தவும்.",
    voiceCommandHintExtended = "சொல்லுங்கள்: \"செய்தி அனுப்பு\", \"செய்திகளைப் படி\", \"அறிவிப்புகளைப் படி\", \"உதவி\", \"பின்செல்\", \"மீண்டும் சொல்\".",

    speakToEditButton = "பேசித் திருத்து",
    clearDraftButton = "அழி",
    listenDraftButton = "எழுதியதைக் கேள்",
    dictatingNowHint = "உங்கள் செய்தியைக் கேட்கிறேன்... தெளிவாகப் பேசுங்கள்",
    confirmSendDialogTitle = "டெமோ அனுப்புதலை உறுதிசெய்",
    confirmSendDialogBody = "மொழிபெயர்த்த செய்தி வரலாற்றில் டெமோவாக சேமிக்கப்படும். உண்மையான வாட்ஸ்அப் செய்தி அனுப்பப்படாது.",
    confirmSendDialogYes = "ஆம், சேமித்து அனுப்பு (டெமோ)",
    confirmSendDialogCancel = "மீண்டும் பார்",
    listenEverythingButton = "முழு சுருக்கத்தைக் கேள்",
    replyToSenderButton = "பதில் அனுப்பு",

    clearHistoryDialogTitle = "அனைத்து வரலாற்றையும் அழிக்கவா?",
    clearHistoryDialogBody = "சேமிக்கப்பட்ட அனைத்து டெமோ செய்திகளும் நீக்கப்படும்.",
    confirmClearButton = "ஆம், அனைத்தையும் அழி",
    cancelButton = "ரத்து",

    accessibilityMotionSection = "வசதி & அசைவு",
    reducedMotionLabel = "குறைந்த அசைவு",
    reducedMotionDesc = "வழிகாட்டியில் மெதுவான, அமைதியான மாற்றங்களைப் பயன்படுத்தும்.",

    tutorialPrevious = "முந்தைய",
    tutorialReplayAnim = "மீண்டும் இயக்கு",
    tutorialReducedMotionChip = "அமைதி அசைவு",
    tutorialChapters = listOf(
        Phase2ChapterStrings(
            chapterCode = "A",
            title = "செய்தி அனுப்பு",
            subtitle = "தொடர்பைத் தேர்ந்து, உங்கள் மொழியில் பேசி, மொழிபெயர்ப்பைக் கேட்டு அனுப்புங்கள்.",
            spokenNarration = "பாடம் 1: செய்தி அனுப்புதல். லட்சுமியைத் தேர்ந்தெடுத்து, உங்கள் மொழியில் பேசி, மொழிபெயர்ப்பைக் கேட்டு உறுதி செய்யுங்கள்.",
            interactivePrompt = "போன் திரையில் ஒளிரும் படிகளைத் தொட்டு முயற்சிக்கவும்."
        ),
        Phase2ChapterStrings(
            chapterCode = "B",
            title = "செய்திகளைக் கேள்",
            subtitle = "வந்த செய்திகள் உங்கள் மொழியில் மொழிபெயர்க்கப்பட்டு எளிதாக விளக்கப்படும்.",
            spokenNarration = "பாடம் 2: செய்திகளைக் கேட்டல். வந்த செய்தியைத் தொட்டு உங்கள் மொழியில் மொழிபெயர்ப்பு மற்றும் எளிய விளக்கத்தைக் கேளுங்கள்.",
            interactivePrompt = "செய்தி அல்லது ஒலி பொத்தானைத் தொட்டுக் கேளுங்கள்."
        ),
        Phase2ChapterStrings(
            chapterCode = "C",
            title = "அறிவிப்புகள்",
            subtitle = "அறிவிப்புகள் அட்டைகளாக வரும். எதைத் தொட்டாலும் உங்கள் மொழியில் விளக்கும்.",
            spokenNarration = "பாடம் 3: அறிவிப்புகள். தவறிய அழைப்புகள், செய்திகள் மற்றும் பில் தகவல்களைத் தொட்டு சத்தமாகக் கேளுங்கள்.",
            interactivePrompt = "எந்த அறிவிப்பு அட்டையையும் தொட்டுப் பாருங்கள்."
        ),
        Phase2ChapterStrings(
            chapterCode = "D",
            title = "தொட்டுப் பேசுங்கள்",
            subtitle = "பெரிய நீல மைக்ரோஃபோனைத் தொட்டு மாட்டலுவிடம் செல்ல வேண்டிய இடத்தைச் சொல்லுங்கள்.",
            spokenNarration = "பாடம் 4: தொட்டுப் பேசுங்கள். மைக்ரோஃபோனைத் தொட்டு செய்தி அனுப்பு, செய்திகளைப் படி, பின்செல் அல்லது மீண்டும் சொல் எனக் கூறுங்கள்.",
            interactivePrompt = "மைக்ரோஃபோன் அல்லது கட்டளைப் பொத்தானைத் தொட்டுப் பாருங்கள்."
        )
    ),
    demoTapContact = "லட்சுமியைத் தொடு",
    demoSpeakingNow = "கேட்கிறேன்...",
    demoTranslating = "மொழிபெயர்க்கிறேன்...",
    demoPreviewAudio = "கேட்கத் தொடவும்",
    demoSentSaved = "அனுப்பப்பட்டு சேமிக்கப்பட்டது (டெமோ)",
    demoTapMessage = "செய்தியைத் தொடு",
    demoTapNotification = "அறிவிப்பு அட்டையைத் தொடு",
    demoTapMicToTry = "மைக்கைத் தொட்டு முயற்சி",
    demoNavigatingTo = "திறக்கிறது",
    demoSampleSpokenPhrase = "நான் பாதுகாப்பாக வீட்டிற்கு வந்துவிட்டேன்.",
    demoSampleTranslatedPhrase = "I reached home safely.",
    demoSampleIncomingText = "அம்மா, பிபி மாத்திரை மாலை 4 மணிக்கு வரும். பணம் கட்டிவிட்டேன்.",
    demoSampleIncomingSimple = "எளிய பொருள்: மாலை 4 மணிக்கு பார்சல் வாங்குங்கள். பணம் கொடுக்க வேண்டாம்.",
    tutorialCompleteTitle = "நீங்கள் தயார்!",
    tutorialCompleteSubtitle = "மாட்டலுவுடன் பேசியும் கேட்டும் போனை எளிதாகப் பயன்படுத்தலாம். அமைப்புகளில் எப்போதும் மீண்டும் பார்க்கலாம்.",
    tutorialCompleteSpokenWelcome = "அருமை! மாட்டலுவைப் பயன்படுத்த நீங்கள் தயாராகிவிட்டீர்கள். உங்கள் போன், உங்கள் மொழியில் வரவேற்கிறோம்.",
    tutorialReplayFromStart = "மீண்டும் பார்"
)

private val KannadaPhase2 = Phase2LocalizedStrings(
    cmdGoBack = "ಹಿಂದೆ ಹೋಗು",
    cmdRepeatThat = "ಮತ್ತೆ ಹೇಳು",
    goingBackVoice = "ಹಿಂದೆ ಹೋಗುತ್ತಿದ್ದೇನೆ.",
    alreadyOnHomeVoice = "ನೀವು ಈಗಾಗಲೇ ಹೋಮ್ ಪರದೆಯಲ್ಲಿದ್ದೀರಿ.",
    repeatingLastVoice = "ನಿಮಗಾಗಿ ಮತ್ತೆ ಹೇಳುತ್ತಿದ್ದೇನೆ.",
    nothingToRepeatVoice = "ಇನ್ನೂ ಏನೂ ಹೇಳಿಲ್ಲ. ನೀಲಿ ಮೈಕ್ರೋಫೋನ್ ಒತ್ತಿ ಸಹಾಯ ಎಂದು ಹೇಳಿ.",
    voiceErrorNoMatch = "ಧ್ವನಿ ಸ್ಪಷ್ಟವಾಗಿ ಕೇಳಿಸಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ ಅಥವಾ ಕೆಳಗಿನ ಬಟನ್ ಒತ್ತಿರಿ.",
    voiceErrorUnavailable = "ಧ್ವನಿ ಗುರುತಿಸುವಿಕೆ ಈಗ ಲಭ್ಯವಿಲ್ಲ. ಕೆಳಗೆ ಟೈಪ್ ಮಾಡಿ ಅಥವಾ ಬಟನ್ ಒತ್ತಿರಿ.",
    voiceErrorPermission = "ಮೈಕ್ರೋಫೋನ್ ಅನುಮತಿ ಆಫ್ ಆಗಿದೆ. ಅನುಮತಿ ನೀಡಿ ಅಥವಾ ಕೆಳಗಿನ ಬಟನ್ ಬಳಸಿ.",
    voiceCommandHintExtended = "ಹೇಳಿ: \"ಸಂದೇಶ ಕಳುಹಿಸು\", \"ಸಂದೇಶಗಳನ್ನು ಓದು\", \"ಸೂಚನೆಗಳನ್ನು ಓದು\", \"ಸಹಾಯ\", \"ಹಿಂದೆ ಹೋಗು\", \"ಮತ್ತೆ ಹೇಳು\".",

    speakToEditButton = "ಮಾತನಾಡಿ ತಿದ್ದಿ",
    clearDraftButton = "ಅಳಿಸಿ",
    listenDraftButton = "ಬರೆದದ್ದು ಕೇಳಿ",
    dictatingNowHint = "ನಿಮ್ಮ ಸಂದೇಶ ಕೇಳಿಸಿಕೊಳ್ಳುತ್ತಿದ್ದೇನೆ... ಸ್ಪಷ್ಟವಾಗಿ ಹೇಳಿ",
    confirmSendDialogTitle = "ಡೆಮೋ ಕಳುಹಿಸಲು ದೃಢೀಕರಿಸಿ",
    confirmSendDialogBody = "ಈ ಅನುವಾದಿತ ಸಂದೇಶವು ಇತಿಹಾಸದಲ್ಲಿ ಡೆಮೋ ಆಗಿ ಉಳಿಯುತ್ತದೆ. ನಿಜವಾದ ವಾಟ್ಸಾಪ್ ಸಂದೇಶ ಕಳುಹಿಸುವುದಿಲ್ಲ.",
    confirmSendDialogYes = "ಹೌದು, ಉಳಿಸಿ ಕಳುಹಿಸಿ (ಡೆಮೋ)",
    confirmSendDialogCancel = "ಮತ್ತೆ ನೋಡಿ",
    listenEverythingButton = "ಪೂರ್ತಿ ಸಾರಾಂಶ ಕೇಳಿ",
    replyToSenderButton = "ಉತ್ತರ ಕಳುಹಿಸಿ",

    clearHistoryDialogTitle = "ಎಲ್ಲಾ ಇತಿಹಾಸ ಅಳಿಸಬೇಕೇ?",
    clearHistoryDialogBody = "ಈ ಫೋನ್‌ನಲ್ಲಿ ಉಳಿಸಿದ ಎಲ್ಲಾ ಡೆಮೋ ಸಂದೇಶಗಳು ಅಳಿಸಲ್ಪಡುತ್ತವೆ.",
    confirmClearButton = "ಹೌದು, ಎಲ್ಲಾ ಅಳಿಸಿ",
    cancelButton = "ರದ್ದು",

    accessibilityMotionSection = "ಸೌಕರ್ಯ ಮತ್ತು ಚಲನೆ",
    reducedMotionLabel = "ಕಡಿಮೆ ಅನಿಮೇಷನ್",
    reducedMotionDesc = "ಟ್ಯುಟೋರಿಯಲ್‌ನಲ್ಲಿ ಶಾಂತ ಮತ್ತು ಸರಳ ಬದಲಾವಣೆಗಳನ್ನು ಬಳಸುತ್ತದೆ.",

    tutorialPrevious = "ಹಿಂದಿನ",
    tutorialReplayAnim = "ಮತ್ತೆ ತೋರಿಸಿ",
    tutorialReducedMotionChip = "ಶಾಂತ ಚಲನೆ",
    tutorialChapters = listOf(
        Phase2ChapterStrings(
            chapterCode = "A",
            title = "ಸಂದೇಶ ಕಳುಹಿಸಿ",
            subtitle = "ಸಂಪರ್ಕ ಆರಿಸಿ, ನಿಮ್ಮ ಭಾಷೆಯಲ್ಲಿ ಮಾತನಾಡಿ, ಅನುವಾದ ಕೇಳಿ ದೃಢೀಕರಿಸಿ.",
            spokenNarration = "ಅಧ್ಯಾಯ 1: ಸಂದೇಶ ಕಳುಹಿಸುವುದು. ಲಕ್ಷ್ಮಿ ಸಂಪರ್ಕ ಆರಿಸಿ, ನಿಮ್ಮ ಭಾಷೆಯಲ್ಲಿ ಮಾತನಾಡಿ, ಅನುವಾದ ಕೇಳಿ ಕಳುಹಿಸಿ.",
            interactivePrompt = "ಫೋನ್ ಒಳಗಿನ ಹೊಳೆಯುವ ಹಂತವನ್ನು ಒತ್ತಿ ಪ್ರಯತ್ನಿಸಿ."
        ),
        Phase2ChapterStrings(
            chapterCode = "B",
            title = "ಸಂದೇಶಗಳನ್ನು ಕೇಳಿ",
            subtitle = "ಬಂದ ಸಂದೇಶಗಳು ನಿಮ್ಮ ಭಾಷೆಯಲ್ಲಿ ಅನುವಾದವಾಗಿ ಸರಳವಾಗಿ ವಿವರಿಸಲ್ಪಡುತ್ತವೆ.",
            spokenNarration = "ಅಧ್ಯಾಯ 2: ಸಂದೇಶಗಳನ್ನು ಕೇಳುವುದು. ಬಂದ ಸಂದೇಶವನ್ನು ಒತ್ತಿ ನಿಮ್ಮ ಭಾಷೆಯಲ್ಲಿ ಅನುವಾದ ಮತ್ತು ಸರಳ ವಿವರಣೆ ಕೇಳಿ.",
            interactivePrompt = "ಸಂದೇಶ ಅಥವಾ ಸ್ಪೀಕರ್ ಬಟನ್ ಒತ್ತಿ ಕೇಳಿ."
        ),
        Phase2ChapterStrings(
            chapterCode = "C",
            title = "ಸೂಚನೆಗಳು",
            subtitle = "ಫೋನ್ ಸೂಚನೆಗಳು ಕಾರ್ಡ್‌ಗಳಾಗಿ ಬರುತ್ತವೆ. ಯಾವುದನ್ನಾದರೂ ಒತ್ತಿ ನಿಮ್ಮ ಭಾಷೆಯಲ್ಲಿ ಕೇಳಿ.",
            spokenNarration = "ಅಧ್ಯಾಯ 3: ಸೂಚನೆಗಳು. ಮಿಸ್ಡ್ ಕಾಲ್, ಸಂದೇಶ ಮತ್ತು ಬಿಲ್ ಸೂಚನೆಗಳನ್ನು ಒತ್ತಿ ಜೋರಾಗಿ ಕೇಳಿ.",
            interactivePrompt = "ಯಾವುದೇ ತೇಲುವ ಸೂಚನೆ ಕಾರ್ಡ್ ಒತ್ತಿ."
        ),
        Phase2ChapterStrings(
            chapterCode = "D",
            title = "ಒತ್ತಿ ಮಾತನಾಡಿ",
            subtitle = "ಯಾವಾಗ ಬೇಕಾದರೂ ದೊಡ್ಡ ನೀಲಿ ಮೈಕ್ರೋಫೋನ್ ಒತ್ತಿ ಮಾಟಲುಗೆ ಹೇಳಿ.",
            spokenNarration = "ಅಧ್ಯಾಯ 4: ಒತ್ತಿ ಮಾತನಾಡಿ. ಮೈಕ್ರೋಫೋನ್ ಒತ್ತಿ ಸಂದೇಶ ಕಳುಹಿಸು, ಸಂದೇಶಗಳನ್ನು ಓದು, ಹಿಂದೆ ಹೋಗು ಅಥವಾ ಮತ್ತೆ ಹೇಳು ಎಂದು ಹೇಳಿ.",
            interactivePrompt = "ಮೈಕ್ರೋಫೋನ್ ಅಥವಾ ಆದೇಶ ಬಟನ್ ಒತ್ತಿ ನೋಡಿ."
        )
    ),
    demoTapContact = "ಲಕ್ಷ್ಮಿ ಒತ್ತಿ",
    demoSpeakingNow = "ಕೇಳುತ್ತಿದ್ದೇನೆ...",
    demoTranslating = "ಅನುವಾದವಾಗುತ್ತಿದೆ...",
    demoPreviewAudio = "ಕೇಳಲು ಒತ್ತಿರಿ",
    demoSentSaved = "ಕಳುಹಿಸಲಾಗಿದೆ ಮತ್ತು ಉಳಿಸಲಾಗಿದೆ (ಡೆಮೋ)",
    demoTapMessage = "ಸಂದೇಶ ಒತ್ತಿ",
    demoTapNotification = "ಸೂಚನೆ ಕಾರ್ಡ್ ಒತ್ತಿ",
    demoTapMicToTry = "ಮೈಕ್ ಒತ್ತಿ ಪ್ರಯತ್ನಿಸಿ",
    demoNavigatingTo = "ತೆರೆಯುತ್ತಿದೆ",
    demoSampleSpokenPhrase = "ನಾನು ಕ್ಷೇಮವಾಗಿ ಮನೆಗೆ ತಲುಪಿದ್ದೇನೆ.",
    demoSampleTranslatedPhrase = "I reached home safely.",
    demoSampleIncomingText = "ಅಮ್ಮ, ಬಿಪಿ ಮಾತ್ರೆ ಸಂಜೆ 4 ಗಂಟೆಗೆ ಬರುತ್ತದೆ. ಹಣ ಕೊಟ್ಟಿದ್ದೇನೆ.",
    demoSampleIncomingSimple = "ಸರಳ ಅರ್ಥ: ಸಂಜೆ 4 ಗಂಟೆಗೆ ಪಾರ್ಸೆಲ್ ತೆಗೆದುಕೊಳ್ಳಿ. ಹಣ ಕೊಡಬೇಡಿ.",
    tutorialCompleteTitle = "ನೀವು ಸಿದ್ಧರಾಗಿದ್ದೀರಿ!",
    tutorialCompleteSubtitle = "ಮಾಟಲು ಜೊತೆ ಸುಲಭವಾಗಿ ಮಾತನಾಡಲು ಮತ್ತು ಕೇಳಲು ಈಗ ನಿಮಗೆ ತಿಳಿದಿದೆ. ಸೆಟ್ಟಿಂಗ್ಸ್‌ನಲ್ಲಿ ಯಾವಾಗ ಬೇಕಾದರೂ ಮತ್ತೆ ನೋಡಬಹುದು.",
    tutorialCompleteSpokenWelcome = "ಅದ್ಭುತ! ನೀವು ಮಾಟಲು ಬಳಸಲು ಸಿದ್ಧರಾಗಿದ್ದೀರಿ. ನಿಮ್ಮ ಫೋನ್, ನಿಮ್ಮ ಭಾಷೆಗೆ ಸ್ವಾಗತ.",
    tutorialReplayFromStart = "ಮತ್ತೆ ನೋಡಿ"
)

private val MalayalamPhase2 = Phase2LocalizedStrings(
    cmdGoBack = "പിന്നിലേക്ക് പോകൂ",
    cmdRepeatThat = "വീണ്ടും പറയുക",
    goingBackVoice = "പിന്നിലേക്ക് പോകുന്നു.",
    alreadyOnHomeVoice = "നിങ്ങൾ ഇപ്പോൾ തന്നെ ഹോം സ്ക്രീനിലാണ്.",
    repeatingLastVoice = "നിങ്ങൾക്കായി വീണ്ടും പറയുന്നു.",
    nothingToRepeatVoice = "ഇതുവരെ ഒന്നും പറഞ്ഞിട്ടില്ല. നീല മൈക്രോഫോണിൽ തൊട്ട് സഹായം എന്ന് പറയുക.",
    voiceErrorNoMatch = "ശബ്ദം വ്യക്തമായി കേട്ടില്ല. ദയവായി വീണ്ടും ശ്രമിക്കുക അല്ലെങ്കിൽ താഴെയുള്ള ബട്ടൺ തൊടുക.",
    voiceErrorUnavailable = "ശബ്ദ തിരിച്ചറിയൽ ഇപ്പോൾ ലഭ്യമല്ല. താഴെ ടൈപ്പ് ചെയ്യാം അല്ലെങ്കിൽ ബട്ടൺ തൊടാം.",
    voiceErrorPermission = "മൈക്രോഫോൺ അനുമതി ഓഫ് ആണ്. അനുമതി നൽകുക അല്ലെങ്കിൽ താഴെയുള്ള ബട്ടണുകൾ ഉപയോഗിക്കുക.",
    voiceCommandHintExtended = "പറയുക: \"സന്ദേശം അയയ്ക്കുക\", \"സന്ദേശങ്ങൾ വായിക്കുക\", \"അറിയിപ്പുകൾ വായിക്കുക\", \"സഹായം\", \"പിന്നിലേക്ക്\", \"വീണ്ടും പറയുക\".",

    speakToEditButton = "സംസാരിച്ച് തിരുത്തുക",
    clearDraftButton = "മായ്ക്കുക",
    listenDraftButton = "എഴുതിയത് കേൾക്കുക",
    dictatingNowHint = "നിങ്ങളുടെ സന്ദേശം കേൾക്കുന്നു... വ്യക്തമായി പറയുക",
    confirmSendDialogTitle = "ഡെമോ അയയ്ക്കൽ ഉറപ്പാക്കുക",
    confirmSendDialogBody = "ഈ വിവർത്തനം ചെയ്ത സന്ദേശം ചരിത്രത്തിൽ ഡെമോ ആയി സേവ് ചെയ്യും. യഥാർത്ഥ വാട്സാപ്പ് സന്ദേശം അയയ്ക്കില്ല.",
    confirmSendDialogYes = "അതെ, സേവ് ചെയ്ത് അയയ്ക്കുക (ഡെമോ)",
    confirmSendDialogCancel = "വീണ്ടും കാണുക",
    listenEverythingButton = "മുഴുവൻ സംഗ്രഹം കേൾക്കുക",
    replyToSenderButton = "മറുപടി അയയ്ക്കുക",

    clearHistoryDialogTitle = "എല്ലാ ചരിത്രവും മായ്ക്കണോ?",
    clearHistoryDialogBody = "ഈ ഫോണിൽ സേവ് ചെയ്ത എല്ലാ ഡെമോ സന്ദേശങ്ങളും നീക്കം ചെയ്യും.",
    confirmClearButton = "അതെ, എല്ലാം മായ്ക്കുക",
    cancelButton = "റദ്ദാക്കുക",

    accessibilityMotionSection = "സൗകര്യവും ചലനവും",
    reducedMotionLabel = "കുറഞ്ഞ ആനിമേഷൻ",
    reducedMotionDesc = "ട്യൂട്ടോറിയലിൽ ശാന്തവും ലളിതവുമായ മാറ്റങ്ങൾ ഉപയോഗിക്കുന്നു.",

    tutorialPrevious = "മുമ്പത്തേത്",
    tutorialReplayAnim = "വീണ്ടും കാണുക",
    tutorialReducedMotionChip = "ശാന്ത ചലനം",
    tutorialChapters = listOf(
        Phase2ChapterStrings(
            chapterCode = "A",
            title = "സന്ദേശം അയയ്ക്കുക",
            subtitle = "കോൺടാക്റ്റ് തിരഞ്ഞെടുക്കുക, സ്വന്തം ഭാഷയിൽ സംസാരിക്കുക, വിവർത്തനം കേട്ട് ഉറപ്പാക്കുക.",
            spokenNarration = "അധ്യായം 1: സന്ദേശം അയയ്ക്കൽ. ലക്ഷ്മിയെ തിരഞ്ഞെടുത്ത് നിങ്ങളുടെ ഭാഷയിൽ സംസാരിച്ച് വിവർത്തനം കേട്ട് അയയ്ക്കുക.",
            interactivePrompt = "ഫോണിനുള്ളിലെ തിളങ്ങുന്ന ഘട്ടത്തിൽ തൊട്ട് പരീക്ഷിക്കുക."
        ),
        Phase2ChapterStrings(
            chapterCode = "B",
            title = "സന്ദേശങ്ങൾ കേൾക്കുക",
            subtitle = "വരുന്ന സന്ദേശങ്ങൾ നിങ്ങളുടെ ഭാഷയിലേക്ക് മാറി ലളിതമായി വിശദീകരിക്കും.",
            spokenNarration = "അധ്യായം 2: സന്ദേശങ്ങൾ കേൾക്കൽ. വന്ന സന്ദേശത്തിൽ തൊട്ട് നിങ്ങളുടെ ഭാഷയിലെ വിവർത്തനവും ലളിത വിശദീകരണവും കേൾക്കുക.",
            interactivePrompt = "സന്ദേശത്തിലോ സ്പീക്കർ ബട്ടണിലോ തൊട്ട് കേൾക്കുക."
        ),
        Phase2ChapterStrings(
            chapterCode = "C",
            title = "അറിയിപ്പുകൾ",
            subtitle = "ഫോൺ അലേർട്ടുകൾ കാർഡുകളായി വരും. ഏതിലും തൊട്ട് നിങ്ങളുടെ ഭാഷയിൽ കേൾക്കാം.",
            spokenNarration = "അധ്യായം 3: അറിയിപ്പുകൾ. മിസ്ഡ് കോളുകളും സന്ദേശങ്ങളും ബിൽ വിവരങ്ങളും കാർഡായി കാണാം. ഏതിലും തൊട്ട് ഉച്ചത്തിൽ കേൾക്കുക.",
            interactivePrompt = "ഏതെങ്കിലും അറിയിപ്പ് കാർഡിൽ തൊടുക."
        ),
        Phase2ChapterStrings(
            chapterCode = "D",
            title = "തൊട്ട് സംസാരിക്കുക",
            subtitle = "എപ്പോഴും വലിയ നീല മൈക്രോഫോണിൽ തൊട്ട് എവിടെ പോകണമെന്ന് മാട്ടലുവിനോട് പറയുക.",
            spokenNarration = "അധ്യായം 4: തൊട്ട് സംസാരിക്കുക. മൈക്രോഫോണിൽ തൊട്ട് സന്ദേശം അയയ്ക്കുക, സന്ദേശങ്ങൾ വായിക്കുക, പിന്നിലേക്ക്, അല്ലെങ്കിൽ വീണ്ടും പറയുക എന്ന് പറയാം.",
            interactivePrompt = "മൈക്രോഫോണിലോ കമാൻഡ് ബട്ടണിലോ തൊട്ട് കാണുക."
        )
    ),
    demoTapContact = "ലക്ഷ്മിയെ തൊടുക",
    demoSpeakingNow = "കേൾക്കുന്നു...",
    demoTranslating = "വിവർത്തനം ചെയ്യുന്നു...",
    demoPreviewAudio = "കേൾക്കാൻ തൊടുക",
    demoSentSaved = "അയച്ചു & സേവ് ചെയ്തു (ഡെമോ)",
    demoTapMessage = "സന്ദേശത്തിൽ തൊടുക",
    demoTapNotification = "അറിയിപ്പ് കാർഡിൽ തൊടുക",
    demoTapMicToTry = "മൈക്കിൽ തൊട്ട് ശ്രമിക്കുക",
    demoNavigatingTo = "തുറക്കുന്നു",
    demoSampleSpokenPhrase = "ഞാൻ സുരക്ഷിതമായി വീട്ടിലെത്തി.",
    demoSampleTranslatedPhrase = "I reached home safely.",
    demoSampleIncomingText = "അമ്മേ, ബിപി ഗുളിക വൈകുന്നേരം 4 മണിക്ക് എത്തും. പണം അടച്ചു.",
    demoSampleIncomingSimple = "ലളിത അർത്ഥം: വൈകുന്നേരം 4 മണിക്ക് പാഴ്സൽ വാങ്ങുക. പണം കൊടുക്കരുത്.",
    tutorialCompleteTitle = "നിങ്ങൾ തയ്യാറായി!",
    tutorialCompleteSubtitle = "മാട്ടലുവുമായി സംസാരിച്ചും കേട്ടും ഫോൺ ഉപയോഗിക്കാൻ ഇപ്പോൾ നിങ്ങൾക്ക് അറിയാം. സെറ്റിംഗ്സിൽ നിന്ന് എപ്പോൾ വേണമെങ്കിലും വീണ്ടും കാണാം.",
    tutorialCompleteSpokenWelcome = "മികച്ചത്! മാട്ടലു ഉപയോഗിക്കാൻ നിങ്ങൾ തയ്യാറായി. നിങ്ങളുടെ ഫോൺ, നിങ്ങളുടെ ഭാഷയിലേക്ക് സ്വാഗതം.",
    tutorialReplayFromStart = "വീണ്ടും കാണുക"
)
