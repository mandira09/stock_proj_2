package com.test.EquityAwardTracker.controller;

import com.test.EquityAwardTracker.dto.*;
import com.test.EquityAwardTracker.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/eat/admin")
@CrossOrigin("*")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/createStock")
    public ResponseEntity<ApiResponse> createStock(@RequestBody CreateStockRequest dto){
        try{
            adminService.createStock(dto);
            return ResponseEntity.ok(ApiResponse.success("Stock created successfully"));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @PutMapping("/updateStockPrice")
    public ResponseEntity<ApiResponse> updateStockPrice(@RequestBody UpdateStockRequest dto){
        try{
            adminService.updateStockPrice(dto);
            return ResponseEntity.ok(ApiResponse.success("Price updated successfully"));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @GetMapping("/getAllStocksOfOrganization")
    public List<StockResponse> getAllStocksOfOrganization(){
        return adminService.getAllStocksOfOrganization();
    }

    @GetMapping("/getAllStocksUnderAdmin")
    public List<StockResponse> getAllStocksUnderAdmin(){
        return adminService.getAllStocksUnderAdmin();
    }

    @PutMapping("/employee/{id}/updateSell")
    public ResponseEntity<ApiResponse> updateSell(@PathVariable Long id){
        try{
            adminService.updateSell(id);
            return ResponseEntity.ok(ApiResponse.success("Sell Permission updated successfully"));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @PutMapping("/employee/{id}/updateBuy")
    public ResponseEntity<ApiResponse> updateBuy(@PathVariable Long id){
        try{
            adminService.updateBuy(id);
            return ResponseEntity.ok(ApiResponse.success("Buy Permission updated successfully"));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @PutMapping("/employee/{id}/updateBoth")
    public ResponseEntity<ApiResponse> updateBothBuyAndSell(@PathVariable Long id){
        try{
            adminService.updateBothBuyAndSell(id);
            return ResponseEntity.ok(ApiResponse.success("Buy and Sell Permission updated successfully"));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @PutMapping("/employee/{id}/updateStatus")
    public ResponseEntity<ApiResponse> updateEmployeeStatus(@PathVariable Long id){
        try{
            adminService.updateActiveStatus(id);
            return ResponseEntity.ok(ApiResponse.success("Updated employee activity status"));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @GetMapping("/listEmployees")
    public List<UserDto> getEmployeesUnderAdmin(){
        return adminService.getEmployeesUnderAdmin();
    }
}
