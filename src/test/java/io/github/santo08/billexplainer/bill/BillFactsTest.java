package io.github.santo08.billexplainer.bill;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class BillFactsTest {

    static BillInput sampleBill() {
        return new BillInput("ACC-1001", "Maria", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 1),
                new BigDecimal("625"), new BigDecimal("500"), new BigDecimal("700"),
                List.of(new BillInput.Charge("Customer charge", new BigDecimal("25.00")),
                        new BillInput.Charge("Energy charge", new BigDecimal("71.25")),
                        new BillInput.Charge("Sales tax", new BigDecimal("5.78"))),
                new BigDecimal("102.03"), LocalDate.of(2026, 12, 21));
    }

    @Test
    void derivesDaysAverageAndPercentChanges() {
        BillFacts facts = BillFacts.from(sampleBill());

        assertThat(facts.billingDays()).isEqualTo(30);
        assertThat(facts.averageDailyKwh()).isEqualByComparingTo("20.8");
        assertThat(facts.changeVsPreviousPercent()).isEqualByComparingTo("25.0");
        assertThat(facts.changeVsLastYearPercent()).isEqualByComparingTo("-10.7");
    }

    @Test
    void leavesComparisonOutWhenThereIsNoHistory() {
        assertThat(BillFacts.percentChange(null, BigDecimal.TEN)).isNull();
        assertThat(BillFacts.percentChange(BigDecimal.ZERO, BigDecimal.TEN)).isNull();
    }

    @Test
    void acceptsAConsistentBill() {
        BillChecks.verify(sampleBill());
    }

    @Test
    void rejectsChargesThatDoNotAddUpToTheTotal() {
        BillInput bill = sampleBill();
        BillInput wrong = new BillInput(bill.accountNumber(), bill.customerFirstName(), bill.periodStart(),
                bill.periodEnd(), bill.usageKwh(), null, null, bill.charges(), new BigDecimal("110.00"), bill.dueDate());

        assertThatThrownBy(() -> BillChecks.verify(wrong))
                .isInstanceOf(InvalidBillException.class)
                .hasMessageContaining("102.03");
    }
}
