package com.test.EquityAwardTracker.repository;

import com.test.EquityAwardTracker.entity.Organization;
import com.test.EquityAwardTracker.entity.Stock;
import com.test.EquityAwardTracker.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    boolean existsByStockName(String stockName);
    boolean existsByStockSymbol(String stockSymbol);
    Optional<Stock> findByStockSymbol(String stockSymbol);
    List<Stock> findByOrganization(Organization org);
    List<Stock> findByCreatedByAdmin(Users admin);
}
