package com.employeehub.controller;

import com.employeehub.dto.ApiResponse;
import com.employeehub.dto.EmployeeRequestDTO;
import com.employeehub.dto.EmployeeResponseDTO;
import com.employeehub.dto.EmployeeStatsDTO;
import com.employeehub.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO request) {
        EmployeeResponseDTO data = employeeService.createEmployee(request);
        ApiResponse<EmployeeResponseDTO> body = ApiResponse.success("Employee Created Successfully", data);
        return new ResponseEntity<>(body, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<EmployeeResponseDTO>>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate minDoj,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate maxDoj) {

        Page<EmployeeResponseDTO> data = employeeService.getAllEmployees(
                page, size, sortBy, direction, department, minSalary, maxSalary, minDoj, maxDoj);
        ApiResponse<Page<EmployeeResponseDTO>> body = ApiResponse.success("Employees Fetched Successfully", data);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> getEmployeeById(
            @PathVariable Long id) {
        EmployeeResponseDTO data = employeeService.getEmployeeById(id);
        ApiResponse<EmployeeResponseDTO> body = ApiResponse.success("Employee Fetched Successfully", data);
        return ResponseEntity.ok(body);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponseDTO>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO request) {
        EmployeeResponseDTO data = employeeService.updateEmployee(id, request);
        ApiResponse<EmployeeResponseDTO> body = ApiResponse.success("Employee Updated Successfully", data);
        return ResponseEntity.ok(body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(
            @PathVariable Long id) {
        employeeService.deleteEmployee(id);
        ApiResponse<Void> body = ApiResponse.success("Employee Deleted Successfully");
        return ResponseEntity.ok(body);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<EmployeeResponseDTO>>> searchEmployees(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email) {
        List<EmployeeResponseDTO> data = employeeService.searchEmployees(department, name, email);
        ApiResponse<List<EmployeeResponseDTO>> body = ApiResponse.success("Employee Search Completed Successfully", data);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<EmployeeStatsDTO>> getEmployeeStats() {
        EmployeeStatsDTO data = employeeService.getEmployeeStats();
        ApiResponse<EmployeeStatsDTO> body = ApiResponse.success("Employee Statistics Aggregated Successfully", data);
        return ResponseEntity.ok(body);
    }
}
