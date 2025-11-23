package com.microloan_platform.microloan_platform.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.microloan_platform.microloan_platform.entity.Loan;
import com.microloan_platform.microloan_platform.entity.User;
import com.microloan_platform.microloan_platform.repository.LoanRepository;

@Service
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

 @Transactional
    public Loan applyLoan(User user, BigDecimal loanAmount, BigDecimal interestRate, Integer tenureMonths, String purpose) {
        List<Loan.LoanStatus> blocked = Arrays.asList(Loan.LoanStatus.PENDING, Loan.LoanStatus.ACTIVE);
        boolean hasBlocked = !loanRepository.findByUserAndStatusIn(user, blocked).isEmpty();
        if (hasBlocked) {
            throw new IllegalStateException("User has an active or pending loan");
        }

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setLoanAmount(loanAmount);
        loan.setInterestRate(interestRate != null ? interestRate : BigDecimal.valueOf(12));
        loan.setTenure(tenureMonths);
        loan.setPurpose(purpose);
        loan.setStatus(Loan.LoanStatus.PENDING);
        // Recalculate monetary fields (EMI, total repayment, remaining)
        loan.recalcAmounts();
        return loanRepository.save(loan);

    }
    public List<Loan> getUserLoans(User user) {
        return loanRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Optional<Loan> getLoanDetails(String loanId, User user) {
        return loanRepository.findByIdAndUser(loanId, user);
    }

    @Transactional
    public Loan save(Loan loan) {
        // Recalculate amounts before persisting (Mongo documents)
        loan.recalcAmounts();
        return loanRepository.save(loan);
    }

}