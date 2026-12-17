package io.github.santo08.billexplainer.explain;

import io.github.santo08.billexplainer.bill.BillFacts;
import io.github.santo08.billexplainer.bill.BillInput;

/** Writes the plain-language parts of a bill explanation. */
public interface BillExplainer {
    BillExplanation explain(BillInput bill, BillFacts facts);
}
