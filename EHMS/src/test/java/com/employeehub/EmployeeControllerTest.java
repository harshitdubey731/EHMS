package com.employeehub;

import com.employeehub.controller.EmployeeController;
import com.employeehub.controller.HealthController;
import com.employeehub.dto.EmployeeRequestDTO;
import com.employeehub.dto.EmployeeResponseDTO;
import com.employeehub.dto.EmployeeStatsDTO;
import com.employeehub.exception.EmployeeNotFoundException;
import com.employeehub.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web MVC tests to verify HTTP request mappings, validations, and controller operations.
 */
@WebMvcTest({EmployeeController.class, HealthController.class})
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private EmployeeRequestDTO requestDTO;
    private EmployeeResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestDTO = EmployeeRequestDTO.builder()
                .name("Deepanshu Singh")
                .email("deepanshu@example.com")
                .department("Engineering")
                .salary(95000.0)
                .dateOfJoining(LocalDate.of(2024, 6, 1))
                .build();

        responseDTO = EmployeeResponseDTO.builder()
                .id(1L)
                .name("Deepanshu Singh")
                .email("deepanshu@example.com")
                .department("Engineering")
                .salary(95000.0)
                .dateOfJoining(LocalDate.of(2024, 6, 1))
                .build();
    }

    @Test
    void createEmployee_Success() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Employee Created Successfully"))
                .andExpect(jsonPath("$.data.name").value("Deepanshu Singh"))
                .andExpect(jsonPath("$.data.email").value("deepanshu@example.com"));
    }

    @Test
    void createEmployee_ValidationFailure() throws Exception {
        EmployeeRequestDTO invalidRequest = EmployeeRequestDTO.builder()
                .name("") // blank name
                .email("not-an-email") // invalid email pattern
                .department("") // blank department
                .salary(-1000.0) // negative salary
                .dateOfJoining(null) // null date of joining
                .build();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.department").exists())
                .andExpect(jsonPath("$.validationErrors.salary").exists())
                .andExpect(jsonPath("$.validationErrors.dateOfJoining").exists());
    }

    @Test
    void getAllEmployees_Success() throws Exception {
        Page<EmployeeResponseDTO> page = new PageImpl<>(Collections.singletonList(responseDTO));
        when(employeeService.getAllEmployees(anyInt(), anyInt(), anyString(), anyString(), any(), any(), any(), any(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/api/employees")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "name")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("Deepanshu Singh"));
    }

    @Test
    void getEmployeeById_Success() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Deepanshu Singh"));
    }

    @Test
    void getEmployeeById_NotFound() throws Exception {
        when(employeeService.getEmployeeById(1L))
                .thenThrow(new EmployeeNotFoundException("Employee not found with ID: 1"));

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee not found with ID: 1"));
    }

    @Test
    void updateEmployee_Success() throws Exception {
        when(employeeService.updateEmployee(eq(1L), any(EmployeeRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Deepanshu Singh"));
    }

    @Test
    void deleteEmployee_Success() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Employee Deleted Successfully"));
    }

    @Test
    void getEmployeeStats_Success() throws Exception {
        EmployeeStatsDTO stats = EmployeeStatsDTO.builder()
                .totalEmployees(1L)
                .averageSalary(95000.0)
                .highestSalary(95000.0)
                .lowestSalary(95000.0)
                .employeesPerDepartment(new HashMap<>())
                .build();

        when(employeeService.getEmployeeStats()).thenReturn(stats);

        mockMvc.perform(get("/api/employees/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalEmployees").value(1))
                .andExpect(jsonPath("$.data.averageSalary").value(95000.0));
    }

    @Test
    void checkHealth_Success() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Application Running"))
                .andExpect(jsonPath("$.data").value("UP"));
    }
}
