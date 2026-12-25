package com.monolithic.app.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.monolithic.app.entity.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

List<Attendance> findAllByOrderByAttendanceDateDesc();

List<Attendance> findByEmployeeIdOrderByAttendanceDateDesc(Long employeeId);

Optional<Attendance> findByEmployeeIdAndAttendanceDate(Long employeeId,LocalDate date);

}
