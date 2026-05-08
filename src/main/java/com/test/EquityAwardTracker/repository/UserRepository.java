package com.test.EquityAwardTracker.repository;

import com.test.EquityAwardTracker.entity.Organization;
import com.test.EquityAwardTracker.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {
    Users findByUsername(String username);
    boolean existsByUsername(String username);
    List<Users> findByOrganizationAndUserRole(Organization organization, String role);
    List<Users> findByReportingAdmin_id(Long adminId);
    List<Users> findByUserRole(String role);
    boolean existsByUserRole(String esm);
}

