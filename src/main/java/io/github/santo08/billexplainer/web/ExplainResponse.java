package io.github.santo08.billexplainer.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import io.github.santo08.billexplainer.bill.BillFacts;
import io.github.santo08.billexplainer.explain.BillExplanation;

/**
 * What the API returns. Amounts and dates are copied from the request, not from the model,
 * so the customer always sees the billing system's numbers next to Claude's wording.
 */
public record ExplainResponse(String accountNumber, BigDecimal total, LocalDate dueDate, BillFacts facts,
                              String summary, List<ExplainedCharge> charges, String usageInsight,
                              List<String> savingTips) {

    public record ExplainedCharge(String label, BigDecimal amount, String explanation) {
    }
}
