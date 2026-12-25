
package com.monolithic.app.controller;

import com.monolithic.app.entity.AttendanceStatus;
import com.monolithic.app.repository.EmployeeRepository;
import com.monolithic.app.service.AttendanceService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService service;
    private final EmployeeRepository employeeRepository;

    public AttendanceController(
            AttendanceService service,
            EmployeeRepository employeeRepository) {
        this.service = service;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String attendance(Model model, Authentication auth) {

        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("isAdmin", admin);

        // Both ADMIN and USER can view all attendance records
        model.addAttribute("records", service.getAll());

        if (admin) {
            model.addAttribute("employees", employeeRepository.findAll());
            model.addAttribute("statuses", AttendanceStatus.values());
        }

        model.addAttribute("today", LocalDate.now());

        return "attendance";
    }

    // ADMIN: Mark or update attendance
    @PostMapping("/mark")
    public String mark(
            @RequestParam Long employeeId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate attendanceDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime checkIn,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime checkOut,

            @RequestParam AttendanceStatus status,

            @RequestParam(required = false) String remarks,

            RedirectAttributes flash) {

        try {
            service.mark(
                    employeeId,
                    attendanceDate,
                    checkIn,
                    checkOut,
                    status,
                    remarks
            );

            flash.addFlashAttribute("success", "Attendance saved.");

        } catch (RuntimeException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/attendance";
    }

    // ADMIN: Delete attendance
    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes flash) {

        service.delete(id);

        flash.addFlashAttribute(
                "success", "Attendance record deleted.");

        return "redirect:/attendance";
    }
}
