package io.github.santo08.billexplainer.explain;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/** The structured answer Claude must return; the SDK derives the JSON schema from this record. */
public record BillExplanation(
        @JsonPropertyDescription("Two or three sentences a customer reads first: what they owe, by when, and the main reason it is higher or lower than usual.")
        String summary,

        @JsonPropertyDescription("One entry per charge on the bill, in the same order, using the exact label given.")
        List<ChargeExplanation> charges,

        @JsonPropertyDescription("One or two sentences about how this period's usage compares with earlier periods, using only the figures provided.")
        String usageInsight,

        @JsonPropertyDescription("Two or three practical, specific ways this customer could lower their next bill.")
        List<String> savingTips) {

    public record ChargeExplanation(
            @JsonPropertyDescription("The charge label exactly as given in the bill.")
            String label,
            @JsonPropertyDescription("One plain-language sentence on what this charge is for. Do not restate the amount.")
            String explanation) {
    }
}
