package com.monolithic.app.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.monolithic.app.entity.Employee;
import com.monolithic.app.service.EmployeeService;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    // GET ALL EMPLOYEES
    
    @GetMapping
    public String getAllEmployees(
            Model model,
            Authentication authentication) {

        model.addAttribute("employees", service.getAllEmployees());

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("isAdmin", isAdmin);

        return "employees";
    }


    // SHOW ADD FORM
    @GetMapping("/new")
    public String showAddForm(Model model) {

        model.addAttribute("employee", new Employee());

        return "employee-form";
    }

    // POST - SAVE EMPLOYEE
    @PostMapping("/save")
    public String saveEmployee(
            @ModelAttribute Employee employee) {

        service.saveEmployee(employee);

        return "redirect:/employees";
    }

    // SHOW EDIT FORM
    @GetMapping("/edit/{id}")
    public String editEmployee(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("employee",
                service.getEmployeeById(id));

        return "employee-form";
    }
    
 // PUT - UPDATE EMPLOYEE
    @PutMapping("/update/{id}")
    public String updateEmployee(
            @PathVariable Long id,
            @ModelAttribute Employee employee) {

        service.updateEmployee(id, employee);

        return "redirect:/employees";
    }

    // DELETE - DELETE EMPLOYEE
    @DeleteMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {

        service.deleteEmployee(id);

        return "redirect:/employees";
    }
    
    
    
    
    
    
    
    
    
    
    
//  @GetMapping
//  public String getAllEmployees(Model model) {
//
//      model.addAttribute("employees",
//              service.getAllEmployees());
//
//      return "employees";
//  }  
//    // PUT - UPDATE EMPLOYEE
//    @PostMapping("/update/{id}")
//    public String updateEmployee(
//            @PathVariable Long id,
//            @ModelAttribute Employee employee) {
//
//        service.updateEmployee(id, employee);
//
//        return "redirect:/employees";
//    }
//
//    // DELETE EMPLOYEE
//    @PostMapping("/delete/{id}")
//    public String deleteEmployee(@PathVariable Long id) {
//
//        service.deleteEmployee(id);
//
//        return "redirect:/employees";
//    }
}