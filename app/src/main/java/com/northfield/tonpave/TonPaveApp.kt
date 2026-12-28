package com.northfield.tonpave

import android.app.Application
import com.northfield.tonpave.data.ai.ScaleTicketAiParser
import com.northfield.tonpave.data.billing.BillingManager
import com.northfield.tonpave.data.local.TonPaveDatabase
import com.northfield.tonpave.data.local.TonPavePreferences
import com.northfield.tonpave.data.pdf.PdfProposalGenerator
import com.northfield.tonpave.data.repository.QuoteRepository
import com.northfield.tonpave.data.sync.CloudSyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TonPaveApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: TonPaveDatabase by lazy { TonPaveDatabase.getInstance(this) }
    val preferences: TonPavePreferences by lazy { TonPavePreferences(this) }
    val quoteRepository: QuoteRepository by lazy {
        QuoteRepository(
            quoteDao = database.pavingQuoteDao(),
            mixDao = database.quarryMixDao(),
        )
    }
    val pdfGenerator: PdfProposalGenerator by lazy { PdfProposalGenerator(this) }
    val aiParser: ScaleTicketAiParser by lazy { ScaleTicketAiParser(this) }
    val cloudSyncRepository: CloudSyncRepository by lazy { CloudSyncRepository(this) }
    val billingManager: BillingManager by lazy {
        BillingManager(this) { unlocked ->
            appScope.launch {
                preferences.setBillingProUnlocked(unlocked)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            quoteRepository.ensureDefaultMixesSeeded()
        }
        cloudSyncRepository.refreshAuthState()
    }
}
