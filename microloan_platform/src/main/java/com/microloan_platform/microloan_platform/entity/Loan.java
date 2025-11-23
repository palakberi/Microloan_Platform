package com.microloan_platform.microloan_platform.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.*;

@Document(collection = "loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    @Id
    private String id;

    @NotNull
    @DBRef(lazy = true)
    private User user;

    @NotNull
    @DecimalMin("5000")
    @DecimalMax("500000")
    private BigDecimal loanAmount;

    @NotNull
    private BigDecimal interestRate = BigDecimal.valueOf(12); // percent per annum

    @NotNull
    @Min(3)
    @Max(36)
    private Integer tenure; // months

    @NotBlank
    private String purpose;

    private LoanStatus status = LoanStatus.PENDING;

    // monetary fields
    private BigDecimal monthlyEMI;

    private BigDecimal totalRepayment;

    private BigDecimal amountPaid = BigDecimal.ZERO;

    private BigDecimal amountRemaining;

    private LocalDate disbursementDate;
    private LocalDate completionDate;

    private String paypalOrderId;
    private String paypalPayerId;
    private String approvedBy;
    private String rejectionReason;

    private Instant createdAt = Instant.now();

    public void recalcAmounts() {
        if (loanAmount == null || tenure == null) return;

        BigDecimal P = loanAmount != null ? loanAmount : BigDecimal.ZERO;
        BigDecimal annualRate = interestRate != null ? interestRate : BigDecimal.ZERO;
        BigDecimal r = annualRate.divide(BigDecimal.valueOf(12 * 100.0), 10, RoundingMode.HALF_UP); // monthly rate
        int n = tenure != null && tenure > 0 ? tenure : 1;

        BigDecimal emi;
        if (r.compareTo(BigDecimal.ZERO) == 0) {
            emi = P.divide(BigDecimal.valueOf(n), 0, RoundingMode.HALF_UP);
        } else {
            double rD = r.doubleValue();
            double factor = Math.pow(1 + rD, n);
            double emiD = P.doubleValue() * rD * factor / (factor - 1);
            emi = BigDecimal.valueOf(emiD).setScale(0, RoundingMode.HALF_UP);
        }

        this.monthlyEMI = emi;
        this.totalRepayment = this.monthlyEMI.multiply(BigDecimal.valueOf(n));
        BigDecimal paid = this.amountPaid != null ? this.amountPaid : BigDecimal.ZERO;
        BigDecimal remaining = this.totalRepayment.subtract(paid);
        this.amountRemaining = remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    public enum LoanStatus {
        PENDING,
        APPROVED,
        REJECTED,
        ACTIVE,
        COMPLETED,
        DEFAULTED
    }
}
