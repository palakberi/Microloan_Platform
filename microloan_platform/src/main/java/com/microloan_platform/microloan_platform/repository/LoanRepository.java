package com.microloan_platform.microloan_platform.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.microloan_platform.microloan_platform.entity.Loan;
import com.microloan_platform.microloan_platform.entity.Loan.LoanStatus;
import com.microloan_platform.microloan_platform.entity.User;

public interface LoanRepository extends MongoRepository<Loan, String> {

    Optional<Loan> findByIdAndUser(String id, User user);

    List<Loan> findByUserOrderByCreatedAtDesc(User user);

    List<Loan> findByUserAndStatusIn(User user, List<LoanStatus> statuses);
}
