package io.github.santo08.billexplainer.explain;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.anthropic.client.AnthropicClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.anthropic.models.beta.messages.StructuredMessage;
import com.anthropic.models.beta.messages.StructuredMessageCreateParams;

import io.github.santo08.billexplainer.bill.BillFacts;
import io.github.santo08.billexplainer.bill.BillInput;

/**
 * Calls Claude with structured output, so the reply is parsed straight into {@link BillExplanation}.
 * Server-side fallbacks are on: if a request is declined, the API retries it on a fallback model.
 */
@Component
public class ClaudeBillExplainer implements BillExplainer {

    private final AnthropicClient client;
    private final PromptBuilder prompts;
    private final String model;
    private final BetaOutputConfig.Effort effort;
    private final long maxTokens;

    public ClaudeBillExplainer(AnthropicClient client, PromptBuilder prompts,
                               @Value("${explainer.model}") String model,
                               @Value("${explainer.effort}") String effort,
                               @Value("${explainer.max-tokens}") long maxTokens) {
        this.client = client;
        this.prompts = prompts;
        this.model = model;
        this.effort = BetaOutputConfig.Effort.of(effort.toLowerCase());
        this.maxTokens = maxTokens;
    }

    @Override
    public BillExplanation explain(BillInput bill, BillFacts facts) {
        StructuredMessageCreateParams<BillExplanation> params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(maxTokens)
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .fallbacksDefault()
                .system(prompts.system())
                .outputConfig(BillExplanation.class, effort)
                .addUserMessage(prompts.userMessage(bill, facts))
                .build();

        StructuredMessage<BillExplanation> response;
        try {
            response = client.beta().messages().create(params);
        } catch (AnthropicException e) {
            throw new ExplanationUnavailableException("The explanation service is unavailable", e);
        }

        BetaStopReason stop = response.stopReason().orElse(null);
        if (BetaStopReason.REFUSAL.equals(stop)) {
            throw new ExplanationUnavailableException("The model declined to explain this bill", null);
        }
        if (BetaStopReason.MAX_TOKENS.equals(stop)) {
            throw new ExplanationUnavailableException("The explanation was cut off; raise explainer.max-tokens", null);
        }
        return response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(text -> text.text())
                .findFirst()
                .orElseThrow(() -> new ExplanationUnavailableException("The model returned no explanation", null));
    }
}
