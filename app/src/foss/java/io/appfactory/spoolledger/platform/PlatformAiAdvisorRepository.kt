package io.appfactory.spoolledger.platform

import android.content.Context
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.AiAdvisorResponse
import io.appfactory.spoolledger.domain.EnglishAdvisorStrings
import io.appfactory.spoolledger.domain.OfflineFilamentAdvisorEngine

/**
 * 100% offline FOSS implementation of the AI Print-Pricing & Filament Advisor.
 * Uses zero network permissions, zero Firebase, and zero proprietary SDKs.
 */
class PlatformAiAdvisorRepository(
    private val context: Context? = null,
) : AiAdvisorRepository {
    override val engineDescription: String
        get() =
            context?.let { AppLocaleManager.wrapContext(it).getString(R.string.advisor_engine_on_device) }
                ?: "On-Device Smart Filament Advisor"

    override suspend fun analyzeQuoteAndSpools(request: AiAdvisorRequest): Result<AiAdvisorResponse> {
        val localizedContext = context?.let { AppLocaleManager.wrapContext(it) }
        val strings = localizedContext?.let { ContextAdvisorStrings(it) } ?: EnglishAdvisorStrings
        val engineLabel =
            localizedContext?.getString(R.string.advisor_label_on_device) ?: "On-Device Smart Advisor"
        return Result.success(
            OfflineFilamentAdvisorEngine.analyze(
                request = request,
                engineLabel = engineLabel,
                strings = strings,
            ),
        )
    }
}
