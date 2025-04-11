package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Attendance Repository
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
}
