package com.employeehub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeStatsDTO {

    private Long totalEmployees;
    
    private Double averageSalary;
    
    private Double highestSalary;
    
    private Double lowestSalary;
    
    private Map<String, Long> employeesPerDepartment;
}
