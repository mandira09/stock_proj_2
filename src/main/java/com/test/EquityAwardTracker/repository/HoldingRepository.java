package com.test.EquityAwardTracker.repository;

import com.test.EquityAwardTracker.entity.EmployeeHoldings;
import com.test.EquityAwardTracker.entity.Stock;
import com.test.EquityAwardTracker.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HoldingRepository extends JpaRepository<EmployeeHoldings, Long> {
    Optional<EmployeeHoldings> findByEmployeeAndStock(Users user, Stock stock);
    List<EmployeeHoldings> findByEmployee(Users emp);
}
