
package com.example.demo.service;

import com.example.demo.aspect.LogExecutionTime;
import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.entity.Department;
import com.example.demo.entity.Employee;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.example.demo.repository.DepartmentRepository;
@Service
@Transactional
public class EmployeeService {
private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeService(
        EmployeeRepository employeeRepository,
        EmployeeMapper employeeMapper,
        DepartmentRepository departmentRepository) {

    this.employeeRepository = employeeRepository;
    this.employeeMapper = employeeMapper;
    this.departmentRepository = departmentRepository;
}

public EmployeeResponse createEmployee(EmployeeRequest request) {

    Employee employee = employeeMapper.toEntity(request);

    Department department = departmentRepository
            .findById(request.getDepartmentId())
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Department not found with id: "
                                    + request.getDepartmentId()
                    )
            );

    employee.setDepartment(department);

    Employee savedEmployee = employeeRepository.save(employee);

    return employeeMapper.toResponse(savedEmployee);
}

    @LogExecutionTime
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository.findAll()
            .stream()
            .map(employeeMapper::toResponse)
            .toList();
    }

    @LogExecutionTime
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found with id: " + id));

        return employeeMapper.toResponse(employee);
    }

    public EmployeeResponse updateEmployee(
            Long id, EmployeeRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->new ResourceNotFoundException( "Employee not found with id: " + id));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + request.getDepartmentId())));
        employee.setSalary(request.getSalary());

        Employee updatedEmployee = employeeRepository.save(employee);

        return employeeMapper.toResponse(updatedEmployee);
    }

    public void deleteEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Employee not found with id: " + id
));

        employeeRepository.delete(employee);
    }


    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getEmployeesWithPagination(
        int page,
        int size,
        String sortBy,
        String direction) {

    Sort sort = direction.equalsIgnoreCase("desc")
            ? Sort.by(sortBy).descending()
            : Sort.by(sortBy).ascending();

    Pageable pageable = PageRequest.of(page, size, sort);

    return employeeRepository.findAll(pageable)
            .map(employeeMapper::toResponse);
}
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesWithSalaryGreaterThan(
        Double salary) {

    return employeeRepository
            .findEmployeesWithSalaryGreaterThan(salary)
            .stream()
            .map(employeeMapper::toResponse)
            .toList();
}

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByDepartmentAndSalary(
        String department,
        Double salary) {

    return employeeRepository
            .findByDepartmentAndMinimumSalary(department, salary)
            .stream()
            .map(employeeMapper::toResponse)
            .toList();
}

    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchEmployeesByFirstName(
        String keyword) {

    return employeeRepository.searchByFirstName(keyword)
            .stream()
            .map(employeeMapper::toResponse)
            .toList();
}

    @Transactional(readOnly = true)
    public Double getAverageSalaryByDepartment(String department) {

    return employeeRepository.calculateAverageSalary(department);
}
@Transactional
public EmployeeResponse transferEmployee(
        Long employeeId,
        Long newDepartmentId) {

    Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Employee not found: " + employeeId
                    )
            );

    Department department = departmentRepository
            .findById(newDepartmentId)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Department not found: " + newDepartmentId
                    )
            );

    employee.setDepartment(department);

    Employee updatedEmployee =
            employeeRepository.save(employee);

    return employeeMapper.toResponse(updatedEmployee);
}

}
