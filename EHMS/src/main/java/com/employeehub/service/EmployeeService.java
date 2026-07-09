package com.employeehub.service;

import com.employeehub.dto.EmployeeRequestDTO;
import com.employeehub.dto.EmployeeResponseDTO;
import com.employeehub.dto.EmployeeStatsDTO;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeService {

    EmployeeResponseDTO createEmployee(EmployeeRequestDTO request);

    Page<EmployeeResponseDTO> getAllEmployees(
            int page,
            int size,
            String sortBy,
            String direction,
            String department,
            Double minSalary,
            Double maxSalary,
            LocalDate minDoj,
            LocalDate maxDoj);

    EmployeeResponseDTO getEmployeeById(Long id);

    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request);

    void deleteEmployee(Long id);

    List<EmployeeResponseDTO> searchEmployees(String department, String name, String email);

    EmployeeStatsDTO getEmployeeStats();
}
