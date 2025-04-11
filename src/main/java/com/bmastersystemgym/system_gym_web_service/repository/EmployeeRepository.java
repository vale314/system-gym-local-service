package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Employee Repository
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
}
