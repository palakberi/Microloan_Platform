package com.microloan_platform.microloan_platform.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    private String id;

    @NotNull
    @DBRef(lazy = true)
    private Loan loan;

    @NotNull
    @DBRef(lazy = true)
    private User user;

    @NotNull
    private BigDecimal amount;

    @Builder.Default
    private LocalDateTime paymentDate = LocalDateTime.now();

    @NotNull
    private LocalDate dueDate;

    public enum PaymentStatus { PENDING, COMPLETED, FAILED, LATE }

    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Builder.Default
    private String paymentMethod = "PayPal";

    private String transactionId;

    private String paypalOrderId;

    @Builder.Default
    private BigDecimal lateFee = BigDecimal.ZERO;

    private String notes;
}