package com.test.EquityAwardTracker.service;

import com.test.EquityAwardTracker.dto.*;
import com.test.EquityAwardTracker.entity.Stock;
import com.test.EquityAwardTracker.entity.Users;
import com.test.EquityAwardTracker.repository.StockRepository;
import com.test.EquityAwardTracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final StockRepository stockRepository;

    @Autowired
    public AdminService(UserRepository userRepository, StockRepository stockRepository) {
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
    }

    public void createStock(CreateStockRequest dto) {

        Users admin = getLoggedInAdmin();

        String stockSymbol = dto.getStockSymbol().trim().toUpperCase();
        String stockName = dto.getStockName().trim().toUpperCase();

        if (stockRepository.existsByStockSymbol(stockSymbol)) {
            throw new RuntimeException("Stock code already exists");
        }

        if (stockRepository.existsByStockName(stockName)) {
            throw new RuntimeException("Stock name already exists");
        }

        Stock stock = new Stock();
        stock.setStockSymbol(stockSymbol);
        stock.setStockName(stockName);
        stock.setCurrentPrice(dto.getCurrentProoce());
        stock.setOrganization(admin.getOrganization());
        stock.setCreatedByAdmin(admin);

        stockRepository.save(stock);
    }


    public void updateStockPrice(UpdateStockRequest dto) {
        Users admin = getLoggedInAdmin();

        String stockCode = dto.getStockSymbol().trim().toUpperCase();

        BigDecimal newPrice = dto.getPrice();

        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid stock price");
        }

        Stock stock = stockRepository.findByStockSymbol(stockCode).orElseThrow(() ->
                        new RuntimeException("Stock not found"));

        Long adminOrgId = admin.getOrganization().getId();
        Long stockOrgId = stock.getOrganization().getId();

        if (!adminOrgId.equals(stockOrgId)) {
            throw new RuntimeException("Stock does not belong to your organization");
        }

        if (!stock.getCreatedByAdmin().getId().equals(admin.getId())) {
            throw new RuntimeException("You are not allowed to update this stock");
        }

        stock.setCurrentPrice(newPrice);
        stockRepository.save(stock);
    }

    public void updateBuy(Long employeeId) {

        Users admin = getLoggedInAdmin();

        Users employee = getEmployeeUnderAdmin(employeeId, admin);

        boolean current = employee.isCanBuy();
        employee.setCanBuy(!current);

        userRepository.save(employee);
    }

    public void updateSell(Long employeeId) {

        Users admin = getLoggedInAdmin();
        Users employee = getEmployeeUnderAdmin(employeeId, admin);

        boolean current = employee.isCanSell();
        employee.setCanSell(!current);

        userRepository.save(employee);
    }

    public void updateBothBuyAndSell(Long employeeId) {

        Users admin = getLoggedInAdmin();
        Users employee = getEmployeeUnderAdmin(employeeId, admin);

        boolean canTrade = employee.isCanTrade();

        if (canTrade) {
            employee.setCanBuy(false);
            employee.setCanSell(false);
        }else{
            employee.setCanBuy(true);
            employee.setCanSell(true);
        }

        employee.setCanTrade(!canTrade);
        userRepository.save(employee);
    }

    public void updateActiveStatus(Long employeeId){
        Users admin = getLoggedInAdmin();

        Users employee = getEmployeeUnderAdmin(employeeId,admin);

        employee.setActive(!employee.isActive());

        userRepository.save(employee);
    }

    public List<UserDto> getEmployeesUnderAdmin() {
        Users admin = getLoggedInAdmin();

        List<Users> employees = userRepository.findByReportingAdmin_id(admin.getId());

        return employees.stream()
                .map(emp -> {

                    String fullName = emp.getLastName() == null || emp.getLastName().isBlank()
                            ? emp.getFirstName()
                            : emp.getFirstName() + " " + emp.getLastName();

                    return new UserDto(
                            emp.getId(),
                            emp.getFirstName(),
                            emp.getLastName(),
                            fullName,
                            emp.isActive(),
                            emp.isCanBuy(),
                            emp.isCanSell()
                    );
                }).collect(Collectors.toList());
    }

    public List<StockResponse> getAllStocksOfOrganization(){
        Users admin = getLoggedInAdmin();

        List<Stock> stocks = stockRepository.findByOrganization(admin.getOrganization());

        return stocks.stream()
                .map(stock -> new StockResponse(
                        stock.getId(),
                        stock.getStockName(),
                        stock.getStockSymbol(),
                        stock.getCurrentPrice()
                )).toList();
    }

    public List<StockResponse> getAllStocksUnderAdmin(){
        Users admin = getLoggedInAdmin();

        List<Stock> stocks = stockRepository.findByCreatedByAdmin(admin);

        return stocks.stream()
                .map(stock -> new StockResponse(
                        stock.getId(),
                        stock.getStockName(),
                        stock.getStockSymbol(),
                        stock.getCurrentPrice()
                )).toList();
    }

    //checkin whether employee is under that admin
    private Users getEmployeeUnderAdmin(Long employeeId, Users admin) {

        Users employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (employee.getReportingAdmin() == null ||
                !employee.getReportingAdmin().getId().equals(admin.getId())) {

            throw new RuntimeException("You are not allowed to modify this employee");
        }

        return employee;
    }

    private Users getLoggedInAdmin() {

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

        if (!"ADMIN".equals(userDetails.getRole())) {
            throw new RuntimeException("Access denied: Not an admin");
        }

        return userRepository.findById(userDetails.getUserId())
                .orElseThrow(() -> new RuntimeException("Admin user not found"));
    }
}
