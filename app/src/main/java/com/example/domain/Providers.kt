package com.example.domain

/**
 * Clean Phase-2 extensible interfaces.
 * Phase 1 uses reliable local/simulated implementations with zero API keys.
 * Later phases can swap these bindings for real AI translation, Android ContactsContract,
 * WhatsApp/SMS transport, and Android NotificationListenerService without rewriting UI screens.
 */

interface TranslationEngine {
    suspend fun translate(
        text: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage
    ): TranslationResult
}

interface ContactProvider {
    fun getContacts(): List<DemoContact>
}

interface IncomingMessageProvider {
    fun getIncomingMessages(): List<IncomingMessage>
}

interface NotificationProvider {
    fun getNotifications(): List<DemoNotification>
}

interface MessagingTransport {
    val isPrototypeSimulation: Boolean
    suspend fun sendMessage(
        contact: DemoContact,
        originalText: String,
        translatedText: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage
    ): SendMessageOutcome
}
