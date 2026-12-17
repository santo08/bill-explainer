package io.github.santo08.billexplainer.bill;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** A bill as the billing system produced it. Every number the customer sees comes from here. */
public record BillInput(
        @NotBlank String accountNumber,
        @NotBlank @Size(max = 80) String customerFirstName,
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd,
        @NotNull @PositiveOrZero BigDecimal usageKwh,
        @PositiveOrZero BigDecimal previousUsageKwh,
        @PositiveOrZero BigDecimal sameMonthLastYearKwh,
        @NotEmpty @Size(max = 20) List<@Valid Charge> charges,
        @NotNull BigDecimal total,
        @NotNull LocalDate dueDate) {

    public record Charge(@NotBlank @Size(max = 60) String label, @NotNull BigDecimal amount) {
    }
}
