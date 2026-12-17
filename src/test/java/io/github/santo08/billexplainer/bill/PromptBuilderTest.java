package io.github.santo08.billexplainer.bill;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.github.santo08.billexplainer.explain.PromptBuilder;

class PromptBuilderTest {

    private final PromptBuilder prompts = new PromptBuilder();

    @Test
    void putsEveryFigureFromTheBillIntoThePrompt() {
        BillInput bill = BillFactsTest.sampleBill();
        String text = prompts.userMessage(bill, BillFacts.from(bill));

        assertThat(text)
                .contains("Maria", "625 kWh", "(30 days)", "Energy charge: $71.25", "Total due: $102.03",
                        "December 21, 2026", "+25.0%", "-10.7%", "20.8 kWh");
    }

    @Test
    void doesNotMentionAComparisonThatIsMissing() {
        BillInput full = BillFactsTest.sampleBill();
        BillInput noHistory = new BillInput(full.accountNumber(), full.customerFirstName(), full.periodStart(),
                full.periodEnd(), full.usageKwh(), null, null, full.charges(), full.total(), full.dueDate());

        assertThat(prompts.userMessage(noHistory, BillFacts.from(noHistory)))
                .doesNotContain("previous bill", "last year");
    }

    @Test
    void systemPromptIsStableAndForbidsInventedNumbers() {
        assertThat(prompts.system()).isSameAs(prompts.system()).contains("Never estimate");
    }
}
