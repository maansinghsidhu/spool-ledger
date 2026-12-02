package io.appfactory.spoolledger.platform

import android.content.Context
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.AiAdvisorResponse
import io.appfactory.spoolledger.domain.OfflineFilamentAdvisorEngine

/**
 * 100% offline FOSS implementation of the AI Print-Pricing & Filament Advisor.
 * Uses zero network permissions, zero Firebase, and zero proprietary SDKs.
 */
class PlatformAiAdvisorRepository(
    @Suppress("UNUSED_PARAMETER") context: Context? = null,
) : AiAdvisorRepository {
    override val engineDescription: String = "On-Device Smart Filament Advisor"

    override suspend fun analyzeQuoteAndSpools(request: AiAdvisorRequest): Result<AiAdvisorResponse> =
        Result.success(
            OfflineFilamentAdvisorEngine.analyze(
                request = request,
                engineLabel = "On-Device Smart Advisor",
            ),
        )
}
