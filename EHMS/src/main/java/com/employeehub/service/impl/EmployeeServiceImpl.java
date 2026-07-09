package com.employeehub.service.impl;

import com.employeehub.dto.EmployeeRequestDTO;
import com.employeehub.dto.EmployeeResponseDTO;
import com.employeehub.dto.EmployeeStatsDTO;
import com.employeehub.entity.Employee;
import com.employeehub.exception.EmployeeNotFoundException;
import com.employeehub.mapper.EmployeeMapper;
import com.employeehub.repository.EmployeeRepository;
import com.employeehub.service.EmployeeService;
import com.employeehub.specification.EmployeeSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO request) {
        log.info("Attempting to create a new employee with email: {}", request.getEmail());
        
        // Double-check email uniqueness
        Specification<Employee> emailSpec = EmployeeSpecification.searchEmployees(null, null, request.getEmail());
        if (employeeRepository.exists(emailSpec)) {
            log.error("Failed to create employee: Email {} already exists", request.getEmail());
            throw new IllegalArgumentException("Employee with email " + request.getEmail() + " already exists.");
        }

        Employee employee = employeeMapper.toEntity(request);
        Employee savedEmployee = employeeRepository.save(employee);
        
        log.info("Employee created successfully with ID: {}", savedEmployee.getId());
        return employeeMapper.toResponseDTO(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> getAllEmployees(
            int page,
            int size,
            String sortBy,
            String direction,
            String department,
            Double minSalary,
            Double maxSalary,
            LocalDate minDoj,
            LocalDate maxDoj) {

        log.info("Fetching employees page: {}, size: {}, sortBy: {} (direction: {}) with filters - dept: {}, salary range: [{} - {}], joining range: [{} - {}]",
                page, size, sortBy, direction, department, minSalary, maxSalary, minDoj, maxDoj);

        Sort.Direction sortDirection = Sort.Direction.fromString(direction.toUpperCase());
        Sort sort = Sort.by(sortDirection, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Employee> spec = EmployeeSpecification.filterEmployees(department, minSalary, maxSalary, minDoj, maxDoj);
        Page<Employee> employeePage = employeeRepository.findAll(spec, pageable);

        log.info("Fetched {} employee records. Total items: {}, Total pages: {}", 
                employeePage.getNumberOfElements(), employeePage.getTotalElements(), employeePage.getTotalPages());
        return employeePage.map(employeeMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDTO getEmployeeById(Long id) {
        log.info("Fetching employee with ID: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee fetch failed: No record found for ID: {}", id);
                    return new EmployeeNotFoundException("Employee not found with ID: " + id);
                });

        log.info("Employee record fetched successfully for ID: {}", id);
        return employeeMapper.toResponseDTO(employee);
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request) {
        log.info("Attempting to update employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee update failed: No record found for ID: {}", id);
                    return new EmployeeNotFoundException("Employee not found with ID: " + id);
                });

        // Ensure email isn't modified to a duplicate one belonging to another employee
        if (!employee.getEmail().equalsIgnoreCase(request.getEmail())) {
            Specification<Employee> emailSpec = EmployeeSpecification.searchEmployees(null, null, request.getEmail());
            Specification<Employee> dupSpec = emailSpec.and((root, query, cb) -> cb.notEqual(root.get("id"), id));
            if (employeeRepository.exists(dupSpec)) {
                log.error("Update failed: Email {} is already registered by another employee", request.getEmail());
                throw new IllegalArgumentException("Email " + request.getEmail() + " is already registered.");
            }
        }

        employeeMapper.updateEntityFromDTO(request, employee);
        Employee updatedEmployee = employeeRepository.save(employee);

        log.info("Employee updated successfully for ID: {}", id);
        return employeeMapper.toResponseDTO(updatedEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        log.info("Attempting to delete employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee deletion failed: No record found for ID: {}", id);
                    return new EmployeeNotFoundException("Employee not found with ID: " + id);
                });

        employeeRepository.delete(employee);
        log.info("Employee with ID: {} deleted successfully", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> searchEmployees(String department, String name, String email) {
        log.info("Searching employees - department: {}, name: {}, email: {}", department, name, email);

        Specification<Employee> spec = EmployeeSpecification.searchEmployees(department, name, email);
        List<Employee> employees = employeeRepository.findAll(spec);

        log.info("Search query returned {} results", employees.size());
        return employees.stream()
                .map(employeeMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeStatsDTO getEmployeeStats() {
        log.info("Aggregating employee statistics");

        Long totalEmployees = employeeRepository.count();
        if (totalEmployees == 0) {
            log.info("No employee records found. Returning zeroed statistics.");
            return EmployeeStatsDTO.builder()
                    .totalEmployees(0L)
                    .averageSalary(0.0)
                    .highestSalary(0.0)
                    .lowestSalary(0.0)
                    .employeesPerDepartment(new HashMap<>())
                    .build();
        }

        Double averageSalary = employeeRepository.findAvgSalary();
        Double highestSalary = employeeRepository.findMaxSalary();
        Double lowestSalary = employeeRepository.findMinSalary();

        List<Object[]> rawDepartmentStats = employeeRepository.findEmployeeCountPerDepartment();
        Map<String, Long> employeesPerDepartment = new HashMap<>();
        for (Object[] row : rawDepartmentStats) {
            String dept = (String) row[0];
            Long count = (Long) row[1];
            employeesPerDepartment.put(dept, count);
        }

        log.info("Aggregated statistics: Total: {}, Avg Salary: {}", totalEmployees, averageSalary);
        return EmployeeStatsDTO.builder()
                .totalEmployees(totalEmployees)
                .averageSalary(averageSalary != null ? averageSalary : 0.0)
                .highestSalary(highestSalary != null ? highestSalary : 0.0)
                .lowestSalary(lowestSalary != null ? lowestSalary : 0.0)
                .employeesPerDepartment(employeesPerDepartment)
                .build();
    }
}
