package com.test.EquityAwardTracker.service;

import com.test.EquityAwardTracker.dto.AdminResponse;
import com.test.EquityAwardTracker.dto.CreateOrganizationRequest;
import com.test.EquityAwardTracker.dto.CreateUserRequest;
import com.test.EquityAwardTracker.dto.EmployeeResponse;
import com.test.EquityAwardTracker.entity.Organization;
import com.test.EquityAwardTracker.entity.Users;
import com.test.EquityAwardTracker.repository.OrganizationRepository;
import com.test.EquityAwardTracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeSystemManagerService {

    private UserRepository userRepository;
    private OrganizationRepository organizationRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    public EmployeeSystemManagerService(UserRepository userRepository, OrganizationRepository organizationRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void createUser(CreateUserRequest dto) {

        String username = generateUniqueUsername(dto.getFirstName(), dto.getLastName());

        Organization org = organizationRepository.findByName(dto.getOrganizationName().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

        String encodedPassword = passwordEncoder.encode(dto.getPassword());

        if ("ADMIN".equalsIgnoreCase(dto.getRole())) {
            createAdmin(dto, org, encodedPassword, username);
        }
        else if ("EMPLOYEE".equalsIgnoreCase(dto.getRole())) {
            createEmployee(dto, org, encodedPassword, username);
        }
        else {
            throw new IllegalArgumentException("Invalid role");
        }
    }

    private void createAdmin(CreateUserRequest dto,
                             Organization org,
                             String encodedPassword,
                             String username) {

        Users admin = new Users();
        admin.setFirstName(dto.getFirstName().toUpperCase());
        String lastName = dto.getLastName();
        if (lastName == null || lastName.trim().isEmpty()){
            admin.setLastName("");
        }else{
            admin.setLastName(dto.getLastName().toUpperCase());
        }
        admin.setUsername(username);
        admin.setPassword(encodedPassword);
        admin.setUserRole("ADMIN");
        admin.setOrganization(org);
        admin.setReportingAdmin(null);
        admin.setActive(true);
        admin.setCanSell(true);
        admin.setCanBuy(true);
        admin.setCanTrade(true);
        userRepository.save(admin);
    }

    private void createEmployee(CreateUserRequest dto,
                                Organization org,
                                String encodedPassword,
                                String username) {

        Users admin = userRepository.findById(dto.getId()).orElseThrow(() -> new RuntimeException("Employee not found"));
        if (admin == null || !"ADMIN".equals(admin.getUserRole())) {
            throw new IllegalArgumentException("Invalid admin");
        }

        if (!admin.getOrganization().getId().equals(org.getId())) {
            throw new IllegalArgumentException("Admin not part of organization");
        }

        Users employee = new Users();
        employee.setFirstName(dto.getFirstName().toUpperCase());
        String lastName = dto.getLastName();
        if (lastName == null || lastName.trim().isEmpty()){
            employee.setLastName("");
        }else{
            employee.setLastName(dto.getLastName().toUpperCase());
        }
        employee.setUsername(username);
        employee.setPassword(encodedPassword);
        employee.setUserRole("EMPLOYEE");
        employee.setOrganization(org);
        employee.setReportingAdmin(admin);
        employee.setActive(true);
        admin.setCanSell(true);
        admin.setCanBuy(true);
        admin.setCanTrade(true);
        userRepository.save(employee);
    }

    public void createOrganization(CreateOrganizationRequest dto) {

        if (organizationRepository.existsByName(dto.getName().toUpperCase())) {
            throw new RuntimeException("Organization name already exists");
        }

        Organization org = new Organization();
        org.setName(dto.getName().toUpperCase());
        org.setSector(dto.getCode().toUpperCase());

        organizationRepository.save(org);
    }

    public List<Organization> getAllOrganizations(){
        return organizationRepository.findAll();
    }

    public List<AdminResponse> getAllAdminsUnderOrganization(Long id){
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization Not found"));

        List<Users> admins = userRepository.findByOrganizationAndUserRole(org, "ADMIN");

        return admins.stream()
                .map(a -> {
                    String fullName = a.getLastName() == null || a.getLastName().isBlank()
                            ? a.getFirstName()
                            : a.getFirstName() + " " + a.getLastName();

                    return new AdminResponse(
                            a.getId(),
                            a.getFirstName(),
                            a.getLastName(),
                            fullName,
                            a.getOrganization().getName());
                })
                .toList();
    }

    public List<AdminResponse> getAllAdmins(){
        List<Users> admin = userRepository.findByUserRole("ADMIN");

        return admin.stream()
                .map(a -> {
                    String fullName = a.getLastName() == null || a.getLastName().isBlank()
                        ? a.getFirstName()
                        : a.getFirstName() + " " + a.getLastName();

                    return new AdminResponse(
                            a.getId(),
                        a.getFirstName(),
                        a.getLastName(),
                        fullName,
                        a.getOrganization().getName()
                );
                }).toList();
    }

    public List<EmployeeResponse> getAllEmployeesUnderOrganization(Long id){
        Organization org = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization Not found"));

        List<Users> employee = userRepository.findByOrganizationAndUserRole(org, "EMPLOYEE");

        return employee.stream()
                .map(e -> {
                    String fullName = e.getLastName() == null || e.getLastName().isBlank()
                            ? e.getFirstName()
                            : e.getFirstName() + " " + e.getLastName();

                    return new EmployeeResponse(
                            e.getFirstName(),
                            e.getLastName(),
                            fullName,
                            e.getOrganization().getName(),
                            e.getReportingAdmin().getUsername(),
                            e.isActive(),
                            e.isCanBuy(),
                            e.isCanSell());
                })
                .toList();
    }

    public List<EmployeeResponse> getAllEmployees(){
        List<Users> emp = userRepository.findByUserRole("EMPLOYEE");

        return emp.stream()
                .map(e -> {
                    String fullName = e.getLastName() == null || e.getLastName().isBlank()
                            ? e.getFirstName()
                            : e.getFirstName() + " " + e.getLastName();

                          Users admin =  e.getReportingAdmin();

                    String adminfullName = admin.getLastName() == null || admin.getLastName().isBlank()
                            ? admin.getFirstName()
                            : admin.getFirstName() + " " + admin.getLastName();
                    return new EmployeeResponse(
                            e.getFirstName(),
                            e.getLastName(),
                            fullName,
                            e.getOrganization().getName(),
                            adminfullName,
                            e.isActive(),
                            e.isCanBuy(),
                            e.isCanSell());
                })
                .toList();
    }

    private String generateUniqueUsername(String firstName, String lastName) {
        String fName = firstName.trim().toUpperCase();
        String baseUsername;

        if (lastName == null || lastName.trim().isEmpty()) {
            baseUsername = fName + ".X";
        } else {
            String lName = lastName.trim().toUpperCase();
            baseUsername = fName + "." + lName;
        }

        String username = baseUsername;
        int counter = 1;

        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter;
            counter++;
        }

        return username;
    }
}
