package io.github.santo08.billexplainer.bill;

import java.math.BigDecimal;

/** Business checks that bean validation cannot express. */
public final class BillChecks {

    private BillChecks() {
    }

    public static void verify(BillInput bill) {
        if (!bill.periodEnd().isAfter(bill.periodStart())) {
            throw new InvalidBillException("periodEnd must be after periodStart");
        }
        BigDecimal sum = bill.charges().stream().map(BillInput.Charge::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.compareTo(bill.total()) != 0) {
            throw new InvalidBillException("charges add up to " + sum.toPlainString()
                    + " but total is " + bill.total().toPlainString());
        }
    }
}
