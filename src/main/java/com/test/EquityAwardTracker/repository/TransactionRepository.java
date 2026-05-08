package com.test.EquityAwardTracker.repository;

import com.test.EquityAwardTracker.entity.Transactions;
import com.test.EquityAwardTracker.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transactions, Long> {
     List<Transactions> findByEmployee(Users emp);
}
