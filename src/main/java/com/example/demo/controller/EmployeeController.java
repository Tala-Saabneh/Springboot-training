
package com.example.demo.controller;

import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.service.EmployeeService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
//import org.hibernate.query.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        EmployeeResponse response =
                employeeService.createEmployee(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {

        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {

        return ResponseEntity.ok(
                employeeService.updateEmployee(id, request)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable Long id) {

        employeeService.deleteEmployee(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/page")
    public ResponseEntity<Page<EmployeeResponse>> getEmployeesWithPagination(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "asc") String direction) {

    return ResponseEntity.ok(
            employeeService.getEmployeesWithPagination(
                    page, size, sortBy, direction
            )
    );
}
// Employees with salary greater than a value
@GetMapping("/salary/greater-than")
public ResponseEntity<List<EmployeeResponse>> getEmployeesWithSalaryGreaterThan(
        @RequestParam Double salary) {

    return ResponseEntity.ok(
            employeeService.getEmployeesWithSalaryGreaterThan(salary)
    );
}

// Employees by department and minimum salary
@GetMapping("/search/department")
public ResponseEntity<List<EmployeeResponse>> getEmployeesByDepartmentAndSalary(
        @RequestParam String department,
        @RequestParam Double salary) {

    return ResponseEntity.ok(
            employeeService.getEmployeesByDepartmentAndSalary(
                    department, salary
            )
    );
}

// Search by first name
@GetMapping("/search")
public ResponseEntity<List<EmployeeResponse>> searchEmployees(
        @RequestParam String keyword) {

    return ResponseEntity.ok(
            employeeService.searchEmployeesByFirstName(keyword)
    );
}

// Average salary by department
@GetMapping("/salary/average")
public ResponseEntity<Double> getAverageSalary(
        @RequestParam String department) {

    return ResponseEntity.ok(
            employeeService.getAverageSalaryByDepartment(department)
    );
}
@PutMapping("/{id}/transfer/{departmentId}")
public ResponseEntity<EmployeeResponse> transferEmployee(
        @PathVariable Long id,
        @PathVariable Long departmentId) {

    return ResponseEntity.ok(
            employeeService.transferEmployee(id, departmentId)
    );
}

}
