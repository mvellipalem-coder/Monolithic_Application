package com.monolithic.app.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.monolithic.app.entity.Employee;
import com.monolithic.app.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    // GET ALL
    public List<Employee> getAllEmployees() {
        return repository.findAll();
    }

    // GET BY ID
    public Employee getEmployeeById(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Employee not found"));
    }

    // POST
    public Employee saveEmployee(Employee employee) {
        return repository.save(employee);
    }

    // PUT
    public Employee updateEmployee(Long id, Employee employee) {

        Employee existing = getEmployeeById(id);

        existing.setName(employee.getName());
        existing.setEmail(employee.getEmail());
        existing.setDepartment(employee.getDepartment());
        existing.setSalary(employee.getSalary());
        existing.setExperience(employee.getExperience());

        return repository.save(existing);
    }

    // DELETE
    public void deleteEmployee(Long id) {
        repository.deleteById(id);
    }
}
