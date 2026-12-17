package com.example.demo.repository;

import com.example.demo.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Find employees by email
    Optional<Employee> findByEmail(String email);

    // Find employees by department
    List<Employee> findByDepartment(String department);

    // Find employees by last name
    List<Employee> findByLastNameContaining(String keyword);

    boolean existsByEmail(String email);

    // 1. Find employees with salary greater than a value
    @Query("SELECT e FROM Employee e WHERE e.salary > :salary")
    List<Employee> findEmployeesWithSalaryGreaterThan(
            @Param("salary") Double salary
    );

    // 2. Find employees by department and minimum salary
    @Query("""
            SELECT e FROM Employee e
            WHERE e.department = :department
            AND e.salary >= :salary
            """)
    List<Employee> findByDepartmentAndMinimumSalary(
            @Param("department") String department,
            @Param("salary") Double salary
    );

    // 3. Search employees by first name
    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Employee> searchByFirstName(
            @Param("keyword") String keyword
    );

    // 4. Calculate average salary in a department
    @Query("""
            SELECT AVG(e.salary) FROM Employee e
            WHERE e.department = :department
            """)
    Double calculateAverageSalary(
            @Param("department") String department
    );
}