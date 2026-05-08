package com.test.EquityAwardTracker.service;

import com.test.EquityAwardTracker.dto.*;
import com.test.EquityAwardTracker.entity.EmployeeHoldings;
import com.test.EquityAwardTracker.entity.Stock;
import com.test.EquityAwardTracker.entity.Transactions;
import com.test.EquityAwardTracker.entity.Users;
import com.test.EquityAwardTracker.repository.HoldingRepository;
import com.test.EquityAwardTracker.repository.StockRepository;
import com.test.EquityAwardTracker.repository.TransactionRepository;
import com.test.EquityAwardTracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final HoldingRepository holdingRepository;
    private final TransactionRepository transactionRepository;

    @Autowired
    public EmployeeService(UserRepository userRepository, StockRepository stockRepository, HoldingRepository holdingRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.holdingRepository = holdingRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<StockResponse> getAllStcoksOfOrganization(){
        Users employee = getLoggedInEmployee();

        List<Stock> stock = stockRepository.findByOrganization(employee.getOrganization());

        return stock.stream()
                .map(s -> new StockResponse(
                        s.getId(),
                        s.getStockName(),
                        s.getStockSymbol(),
                        s.getCurrentPrice()
                ))
                .toList();
    }

    // Buy stocks
    public void buyStocks(BuyStockRequest dto){
        Users employee = getLoggedInEmployee();

        if(!employee.isCanBuy()){
            throw new RuntimeException("Buy operation not allowed");
        }

        Stock stock = stockRepository.findByStockSymbol(dto.getStockSymbol().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        if(!stock.getOrganization().getId().equals(employee.getOrganization().getId())){
            throw new RuntimeException("Stock not available for your organization");
        }

        int qty = dto.getQuantity();
        BigDecimal price = stock.getCurrentPrice();

        Optional<EmployeeHoldings> opt = holdingRepository.findByEmployeeAndStock(employee, stock);

        if(opt.isPresent()){
            EmployeeHoldings h = opt.get();

            int newQty = h.getQuantity() + qty;

            System.out.println("cal");

            BigDecimal newAverage = (h.getAvgBuyPrice()
                    .multiply(BigDecimal.valueOf(h.getQuantity()))
                    .add(price.multiply(BigDecimal.valueOf(qty))))
                    .divide(BigDecimal.valueOf(newQty), 2,
                            RoundingMode.HALF_UP);

            System.out.println(newAverage);


            h.setQuantity(newQty);
            h.setAvgBuyPrice(newAverage);
            h.setCurrentInvestedPrice(newAverage.multiply(BigDecimal.valueOf(newQty)));

            holdingRepository.save(h);

        } else{
            EmployeeHoldings h = new EmployeeHoldings();
            h.setEmployee(employee);
            h.setStock(stock);
            h.setQuantity(qty);
            h.setAvgBuyPrice(price);
            h.setCurrentInvestedPrice(price.multiply(BigDecimal.valueOf(qty)));
            System.out.println("Niteesh X");
            holdingRepository.save(h);
        }
        Transactions transactions = new Transactions();
        transactions.setEmployee(employee);
        transactions.setStock(stock);
        transactions.setQuantity(qty);
        transactions.setPrice(price);
        transactions.setTransactionType("BUY");
        transactionRepository.save(transactions);
    }


    // Sell stocks
    public void sellStock(BuyStockRequest dto) {

        Users employee = getLoggedInEmployee();

        if (!employee.isCanSell()) {
            throw new RuntimeException("Sell operation not allowed");
        }

        Stock stock = stockRepository.findByStockSymbol(
                dto.getStockSymbol().toUpperCase()
        ).orElseThrow(() -> new RuntimeException("Stock not found"));

        EmployeeHoldings holding =
                holdingRepository.findByEmployeeAndStock(employee, stock)
                        .orElseThrow(() ->
                                new RuntimeException("No holdings found")
                        );

        if (dto.getQuantity() > holding.getQuantity()) {
            throw new RuntimeException("Insufficient quantity");
        }

        int remainingQty = holding.getQuantity() - dto.getQuantity();

        if (remainingQty == 0) {
            holdingRepository.delete(holding);
        }
        else
        {
            holding.setQuantity(remainingQty);
            holding.setCurrentInvestedPrice(
                    holding.getAvgBuyPrice()
                            .multiply(BigDecimal.valueOf(remainingQty))
            );
            holdingRepository.save(holding);
        }

        // transaction log
        Transactions transactions = new Transactions();
        transactions.setEmployee(employee);
        transactions.setStock(stock);
        transactions.setQuantity(dto.getQuantity());
        transactions.setPrice(stock.getCurrentPrice());
        transactions.setTransactionType("SELL");
        transactionRepository.save(transactions);
    }

    // portfolio
    public EmployeeDashboardResponse getDashboard() {

        Users employee = getLoggedInEmployee();
        List<EmployeeHoldings> holdings = holdingRepository.findByEmployee(employee);

        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal totalCurrent = BigDecimal.ZERO;

        List<HoldingResponse> list = new ArrayList<>();

        for (EmployeeHoldings h : holdings) {
            BigDecimal invested = h.getCurrentInvestedPrice();
            BigDecimal current = h.getStock().getCurrentPrice()
                            .multiply(BigDecimal.valueOf(h.getQuantity()));

            totalInvested = totalInvested.add(invested);
            totalCurrent = totalCurrent.add(current);

            list.add(new HoldingResponse(
                    h.getStock().getStockName(),
                    h.getStock().getStockSymbol(),
                    h.getQuantity(),
                    invested,
                    current
            ));
        }

        return new EmployeeDashboardResponse(list, totalInvested, totalCurrent);
    }

    // view transaction history
    public List<TransactionResponse> getTransactionHistory(){
        Users emp = getLoggedInEmployee();
        List<Transactions> transactions = transactionRepository.findByEmployee(emp);

        return transactions.stream()
                .map(s -> new TransactionResponse(
                        s.getStock().getStockName(),
                        s.getTransactionType(),
                        s.getPrice(),
                        s.getQuantity(),
                        s.getTransactionDate()
                ))
                .toList();
    }

    private Users getLoggedInEmployee() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User is not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails)) {
            throw new RuntimeException("Invalid authentication principal");
        }

        CustomUserDetails userDetails = (CustomUserDetails) principal;

        if (!"EMPLOYEE".equals(userDetails.getRole())) {
            throw new RuntimeException("Access denied: Not an employee");
        }

        return userRepository.findById(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Employee user not found"));
    }
}
