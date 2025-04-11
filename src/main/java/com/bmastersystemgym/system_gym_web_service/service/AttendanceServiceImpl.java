package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Attendance;
import com.bmastersystemgym.system_gym_web_service.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AttendanceServiceImpl implements AttendanceService {
    @Autowired
    private final AttendanceRepository attendanceRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    @Override
    public List<Attendance> getAllEmployees() {
        return attendanceRepository.findAll();
    }

    @Override
    public Optional<Attendance> getEmployeeById(Integer id) {
        return attendanceRepository.findById(id);
    }

    @Override
    public Attendance saveEmployee(Attendance employee) {
        return attendanceRepository.save(employee);
    }

    @Override
    public void deleteEmployee(Integer id) {
        attendanceRepository.deleteById(id);
    }
}
