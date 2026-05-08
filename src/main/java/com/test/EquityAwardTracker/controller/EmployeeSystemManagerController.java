package com.test.EquityAwardTracker.controller;

import com.test.EquityAwardTracker.dto.*;
import com.test.EquityAwardTracker.entity.Organization;
import com.test.EquityAwardTracker.service.EmployeeSystemManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/eat/esm")
@CrossOrigin("*")
public class EmployeeSystemManagerController {

    private final EmployeeSystemManagerService service;

    @Autowired
    public EmployeeSystemManagerController(EmployeeSystemManagerService service) {
        this.service = service;
    }

    @GetMapping("/hello")
    public String hello(){
        return "Hello guys";
    }

    @PostMapping("/createUser")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest userRequest){
        try {
            service.createUser(userRequest);
            return ResponseEntity.ok(ApiResponse.success("User Created Successfully"));
        }catch(Exception e){
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @PostMapping("/create-organization")
    public ResponseEntity<ApiResponse> createOrganization(@RequestBody CreateOrganizationRequest dto) {
        try {
            service.createOrganization(dto);

            return ResponseEntity.ok(ApiResponse.success("Organization created successfully")
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.failure(e.getMessage()));
        }
    }

    @GetMapping("/listOrganization")
    public List<Organization> getAllOrganization(){
        return service.getAllOrganizations();
    }

    @GetMapping("/listAdminsUnderOrganization/{id}")
    public List<AdminResponse> listAllAdminUnderOrganization(@PathVariable Long id){
            return service.getAllAdminsUnderOrganization(id);
    }

    @GetMapping("/listAllAdmins")
    public List<AdminResponse> getAllAdmins(){
        return service.getAllAdmins();
    }

    @GetMapping("/listEmployeesUnderOrganization/{id}")
    public List<EmployeeResponse> getAllEmployeesUnderOrganization(@PathVariable Long id){
        return service.getAllEmployeesUnderOrganization(id);
    }

    @GetMapping("/listAllEmployees")
    public List<EmployeeResponse> getAllEmployees(){
        return service.getAllEmployees();
    }
}
