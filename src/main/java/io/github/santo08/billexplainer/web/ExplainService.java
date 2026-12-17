package io.github.santo08.billexplainer.web;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import io.github.santo08.billexplainer.bill.BillChecks;
import io.github.santo08.billexplainer.bill.BillFacts;
import io.github.santo08.billexplainer.bill.BillInput;
import io.github.santo08.billexplainer.explain.BillExplainer;
import io.github.santo08.billexplainer.explain.BillExplanation;

@Service
public class ExplainService {

    private final BillExplainer explainer;

    public ExplainService(BillExplainer explainer) {
        this.explainer = explainer;
    }

    public ExplainResponse explain(BillInput bill) {
        BillChecks.verify(bill);
        BillFacts facts = BillFacts.from(bill);
        BillExplanation explanation = explainer.explain(bill, facts);

        Map<String, String> byLabel = explanation.charges() == null ? Map.of()
                : explanation.charges().stream().collect(Collectors.toMap(
                        BillExplanation.ChargeExplanation::label, BillExplanation.ChargeExplanation::explanation,
                        (first, second) -> first));

        // Walk the bill's own charges, so a label the model dropped or invented cannot change the list.
        List<ExplainResponse.ExplainedCharge> charges = bill.charges().stream()
                .map(c -> new ExplainResponse.ExplainedCharge(c.label(), c.amount(),
                        byLabel.getOrDefault(c.label(), "See your rate schedule for details on this charge.")))
                .toList();

        return new ExplainResponse(bill.accountNumber(), bill.total(), bill.dueDate(), facts,
                explanation.summary(), charges, explanation.usageInsight(),
                explanation.savingTips() == null ? List.of() : explanation.savingTips());
    }
}
