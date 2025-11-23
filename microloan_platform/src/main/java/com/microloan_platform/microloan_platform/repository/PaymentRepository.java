package com.microloan_platform.microloan_platform.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.microloan_platform.microloan_platform.entity.Loan;
import com.microloan_platform.microloan_platform.entity.Payment;
import com.microloan_platform.microloan_platform.entity.User;

public interface PaymentRepository extends MongoRepository<Payment, String> {
    List<Payment> findByUserAndLoanOrderByPaymentDateDesc(User user, Loan loan);

    List<Payment> findByLoanOrderByPaymentDateDesc(Loan loan);

    List<Payment> findByUserOrderByPaymentDateDesc(User user);
}

