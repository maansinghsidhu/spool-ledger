package io.appfactory.spoolledger.platform

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.AiAdvisorResponse
import io.appfactory.spoolledger.domain.OfflineFilamentAdvisorEngine
import kotlinx.coroutines.CancellationException
import java.util.Locale

/**
 * Play-flavor AI Print-Pricing & Filament Advisor backed by Firebase AI Logic (Gemini).
 * Automatically falls back to the deterministic local preview heuristic when
 * `src/play/google-services.json` is not yet provisioned or the device is offline.
 */
class PlatformAiAdvisorRepository(
    private val context: Context,
) : AiAdvisorRepository {
    private val isProvisioned: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    override val engineDescription: String
        get() =
            if (isProvisioned) {
                context.getString(R.string.advisor_engine_gemini)
            } else {
                context.getString(R.string.advisor_engine_on_device)
            }

    override suspend fun analyzeQuoteAndSpools(request: AiAdvisorRequest): Result<AiAdvisorResponse> {
        val localizedContext = AppLocaleManager.wrapContext(context)
        val baseline =
            OfflineFilamentAdvisorEngine.analyze(
                request = request,
                engineLabel = localizedContext.getString(R.string.advisor_label_on_device),
                strings = ContextAdvisorStrings(localizedContext),
            )
        if (!isProvisioned) {
            return Result.success(baseline)
        }
        return runCatching {
            val model =
                Firebase
                    .ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(modelName = "gemini-2.5-flash")
            val prompt = buildPrompt(request)
            val generatedText = model.generateContent(prompt).text?.trim().orEmpty()
            if (generatedText.isBlank()) {
                baseline
            } else {
                val bullets =
                    generatedText
                        .lines()
                        .map { it.trim().removePrefix("-").removePrefix("*").trim() }
                        .filter { it.length > 8 }
                        .take(4)
                baseline.copy(
                    recommendations = bullets.ifEmpty { baseline.recommendations },
                    engineLabel = "Gemini 2.5 Flash (Firebase AI Logic)",
                )
            }
        }.recover { err ->
            if (err is CancellationException) throw err
            baseline
        }
    }

    private fun buildPrompt(request: AiAdvisorRequest): String {
        val b = request.breakdown
        return buildString {
            appendLine("You are an expert 3D printing production engineer and pricing advisor.")
            appendLine("Job: ${request.jobName}, Material: ${request.selectedMaterial.displayName}")
            appendLine(
                String.format(
                    Locale.US,
                    "Grams: %.0f g, Base Cost: $%.2f, Quoted Price: $%.2f, Margin: %.1f%%",
                    b.totalGrams,
                    b.baseProductionCost,
                    b.suggestedUnitPrice,
                    b.effectiveMarginPercent,
                ),
            )
            if (request.userPrompt.isNotBlank()) {
                appendLine("Maker question: ${request.userPrompt}")
            }
            appendLine(
                "Return 3 concise actionable bullet points covering pricing health, drying, and material choice.",
            )
        }
    }
}
