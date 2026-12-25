
package com.monolithic.app.service;

import com.monolithic.app.entity.*;
import com.monolithic.app.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Attendance> getAll() {
        return attendanceRepository.findAllByOrderByAttendanceDateDesc();
    }

    public List<Attendance> getForEmployee(Long employeeId) {
        return attendanceRepository
                .findByEmployeeIdOrderByAttendanceDateDesc(employeeId);
    }

    public Employee getEmployeeByEmail(String email) {

        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No employee is linked to login username/email: "
                        + email
                        + ". Ask ADMIN to make the employee email match your login username."));
    }

    // USER: Check In
    @Transactional
    public Attendance checkIn(String username) {

        Employee employee = getEmployeeByEmail(username);
        LocalDate today = LocalDate.now();

        Attendance record = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employee.getId(), today)
                .orElseGet(() -> {
                    Attendance a = new Attendance();
                    a.setEmployee(employee);
                    a.setAttendanceDate(today);
                    a.setStatus(AttendanceStatus.PRESENT);
                    return a;
                });

        if (record.getCheckIn() != null) {
            throw new IllegalStateException(
                    "You have already checked in today.");
        }

        record.setCheckIn(LocalTime.now());

        return attendanceRepository.save(record);
    }

    // USER: Check Out
    @Transactional
    public Attendance checkOut(String username) {

        Employee employee = getEmployeeByEmail(username);

        Attendance record = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(
                        employee.getId(), LocalDate.now())
                .orElseThrow(() -> new IllegalStateException(
                        "Please check in before checking out."));

        if (record.getCheckOut() != null) {
            throw new IllegalStateException(
                    "You have already checked out today.");
        }

        record.setCheckOut(LocalTime.now());

        return attendanceRepository.save(record);
    }

    // ADMIN: Mark or Update Attendance
    @Transactional
    public Attendance mark(
            Long employeeId,
            LocalDate date,
            LocalTime checkIn,
            LocalTime checkOut,
            AttendanceStatus status,
            String remarks) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found."));

        Attendance record = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, date)
                .orElseGet(Attendance::new);

        record.setEmployee(employee);
        record.setAttendanceDate(date);

        // Save Check In and Check Out
        record.setCheckIn(checkIn);
        record.setCheckOut(checkOut);

        // Save Status and Remarks
        record.setStatus(status);
        record.setRemarks(remarks);

        return attendanceRepository.save(record);
    }

    // ADMIN: Delete Attendance
    public void delete(Long id) {
        attendanceRepository.deleteById(id);
    }
}
