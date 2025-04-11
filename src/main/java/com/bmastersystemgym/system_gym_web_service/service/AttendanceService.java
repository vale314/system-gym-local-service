package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Attendance;

import java.util.List;
import java.util.Optional;

public interface AttendanceService {
    List<Attendance> getAllEmployees();

    Optional<Attendance> getEmployeeById(Integer id);

    Attendance saveEmployee(Attendance employee);

    void deleteEmployee(Integer id);
}
