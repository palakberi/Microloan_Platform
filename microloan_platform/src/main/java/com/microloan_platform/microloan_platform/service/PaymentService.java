package com.microloan_platform.microloan_platform.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.microloan_platform.microloan_platform.entity.Loan;
import com.microloan_platform.microloan_platform.entity.Payment;
import com.microloan_platform.microloan_platform.entity.User;
import com.microloan_platform.microloan_platform.repository.LoanRepository;
import com.microloan_platform.microloan_platform.repository.PaymentRepository;

@Service
public class PaymentService {
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private LoanRepository loanRepository;

    /**
     * Record a completed payment: update loan aggregates and persist a Payment document/record.
     * Amount should be passed in the same currency/scale as the Loan totals (BigDecimal).
     */
    @Transactional
    public Payment recordCompletedPayment(String loanId, User user, BigDecimal amount, String transactionId, String paypalOrderId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        // Defensive ownership check (String ids)
        String loanUserId = loan.getUser() != null ? loan.getUser().getId() : null;
        String requestUserId = user != null ? user.getId() : null;
        if (!Objects.equals(loanUserId, requestUserId)) {
            throw new IllegalArgumentException("User does not own this loan");
        }

        BigDecimal paid = loan.getAmountPaid() != null ? loan.getAmountPaid() : BigDecimal.ZERO;
        paid = paid.add(amount);
        loan.setAmountPaid(paid);

        BigDecimal total = loan.getTotalRepayment() != null ? loan.getTotalRepayment() : BigDecimal.ZERO;
        BigDecimal remaining = total.subtract(paid);
        loan.setAmountRemaining(remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining);

        if (loan.getAmountRemaining().compareTo(BigDecimal.ZERO) <= 0) {
            loan.setStatus(Loan.LoanStatus.COMPLETED);
            loan.setCompletionDate(LocalDate.now());
        }

        loanRepository.save(loan);

        Payment p = Payment.builder()
                .loan(loan)
                .user(user)
                .amount(amount)
                .paymentDate(LocalDateTime.now())
                .dueDate(LocalDate.now())
                .status(Payment.PaymentStatus.COMPLETED)
                .paymentMethod("PayPal")
                .transactionId(transactionId)
                                .paypalOrderId(paypalOrderId)
                .build();

        return paymentRepository.save(p);
    }

    public List<Payment> getPaymentHistory(User user, String loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        String loanUserId2 = loan.getUser() != null ? loan.getUser().getId() : null;
        String requestUserId2 = user != null ? user.getId() : null;
        if (!Objects.equals(loanUserId2, requestUserId2)) {
            throw new IllegalArgumentException("User does not own this loan");
        }

        return paymentRepository.findByUserAndLoanOrderByPaymentDateDesc(user, loan);
    }
}
