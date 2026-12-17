package io.github.santo08.billexplainer.bill;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;

/**
 * Figures derived in Java, not by the model. The model only puts them into words,
 * so a wrong percentage or a made-up number cannot reach the customer.
 */
public record BillFacts(long billingDays, BigDecimal averageDailyKwh, BigDecimal changeVsPreviousPercent,
                        BigDecimal changeVsLastYearPercent) {

    public static BillFacts from(BillInput bill) {
        long days = ChronoUnit.DAYS.between(bill.periodStart(), bill.periodEnd());
        BigDecimal daily = days > 0
                ? bill.usageKwh().divide(BigDecimal.valueOf(days), 1, RoundingMode.HALF_UP)
                : null;
        return new BillFacts(days, daily, percentChange(bill.previousUsageKwh(), bill.usageKwh()),
                percentChange(bill.sameMonthLastYearKwh(), bill.usageKwh()));
    }

    static BigDecimal percentChange(BigDecimal before, BigDecimal now) {
        if (before == null || before.signum() == 0) {
            return null;
        }
        return now.subtract(before).multiply(BigDecimal.valueOf(100)).divide(before, 1, RoundingMode.HALF_UP);
    }
}
