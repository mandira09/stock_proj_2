package com.test.EquityAwardTracker.controller;

import com.test.EquityAwardTracker.dto.*;
import com.test.EquityAwardTracker.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/eat/employee")
@CrossOrigin("*")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/listStocks")
    public List<StockResponse> getAllStocksOfOrganization(){
        return employeeService.getAllStcoksOfOrganization();
    }

    // buy
    @PostMapping("/buyStock")
    public ResponseEntity<ApiResponse> buyStock(@RequestBody BuyStockRequest buyStockRequest){
        try{
            employeeService.buyStocks(buyStockRequest);
            return ResponseEntity.ok(ApiResponse.success("Stock Bought successfully"));
        }
        catch (Exception e){
            System.out.println(e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    // sell
    @PostMapping("/sellStock")
    public ResponseEntity<ApiResponse> sellStock(@RequestBody BuyStockRequest buyStockRequest){
        try{
            employeeService.sellStock(buyStockRequest);
            return ResponseEntity.ok(ApiResponse.success("Stock Sold successfully"));
        }
        catch (Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    // transcation history
    @GetMapping("/getTransactionHistory")
    public List<TransactionResponse> getTransactionHistory(){
        return employeeService.getTransactionHistory();
    }

    // portfolio
    @GetMapping("/portfolioDashboard")
    public EmployeeDashboardResponse portfolio(){
        return employeeService.getDashboard();
    }
}
