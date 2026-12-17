
package com.example.demo.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EmployeeResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Long departmentId;
    private String department;
    private Double salary;
}
