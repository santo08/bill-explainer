package io.github.santo08.billexplainer.explain;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

import io.github.santo08.billexplainer.bill.BillFacts;
import io.github.santo08.billexplainer.bill.BillInput;

/** Builds the prompt. The system prompt never changes, so it can be cached. */
@Component
public class PromptBuilder {

    static final String SYSTEM_PROMPT = """
            You explain electric utility bills to residential customers of a member-owned cooperative.
            Write at an eighth-grade reading level, in a warm and direct tone, without jargon.
            Use only the numbers given in the bill and the derived facts. Never estimate, round
            differently or invent a figure; if a comparison is not provided, do not make one.
            Do not give legal or financial advice, and do not promise refunds, credits or payment plans.
            """;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

    public String system() {
        return SYSTEM_PROMPT;
    }

    public String userMessage(BillInput bill, BillFacts facts) {
        StringBuilder text = new StringBuilder();
        text.append("<bill>\n");
        text.append("Customer first name: ").append(bill.customerFirstName()).append('\n');
        text.append("Billing period: ").append(DATE.format(bill.periodStart())).append(" to ")
                .append(DATE.format(bill.periodEnd())).append(" (").append(facts.billingDays()).append(" days)\n");
        text.append("Electricity used: ").append(kwh(bill.usageKwh())).append('\n');
        text.append("Charges:\n");
        bill.charges().forEach(c -> text.append("- ").append(c.label()).append(": $").append(money(c.amount())).append('\n'));
        text.append("Total due: $").append(money(bill.total())).append(" by ").append(DATE.format(bill.dueDate())).append('\n');
        text.append("</bill>\n\n<derived_facts>\n");
        if (facts.averageDailyKwh() != null) {
            text.append("Average use per day: ").append(facts.averageDailyKwh().toPlainString()).append(" kWh\n");
        }
        if (facts.changeVsPreviousPercent() != null) {
            text.append("Change from the previous bill: ").append(signed(facts.changeVsPreviousPercent())).append('\n');
        }
        if (facts.changeVsLastYearPercent() != null) {
            text.append("Change from the same period last year: ").append(signed(facts.changeVsLastYearPercent())).append('\n');
        }
        text.append("</derived_facts>\n\nExplain this bill to the customer.");
        return text.toString();
    }

    private static String kwh(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString() + " kWh";
    }

    private static String money(BigDecimal value) {
        return value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static String signed(BigDecimal percent) {
        return (percent.signum() > 0 ? "+" : "") + percent.toPlainString() + "%";
    }
}
