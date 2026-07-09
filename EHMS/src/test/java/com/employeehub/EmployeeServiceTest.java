package com.employeehub;

import com.employeehub.dto.EmployeeRequestDTO;
import com.employeehub.dto.EmployeeResponseDTO;
import com.employeehub.dto.EmployeeStatsDTO;
import com.employeehub.entity.Employee;
import com.employeehub.exception.EmployeeNotFoundException;
import com.employeehub.mapper.EmployeeMapper;
import com.employeehub.repository.EmployeeRepository;
import com.employeehub.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the EmployeeServiceImpl class.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Spy
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .name("Deepanshu Singh")
                .email("deepanshu@example.com")
                .department("Engineering")
                .salary(95000.0)
                .dateOfJoining(LocalDate.of(2024, 6, 1))
                .build();

        requestDTO = EmployeeRequestDTO.builder()
                .name("Deepanshu Singh")
                .email("deepanshu@example.com")
                .department("Engineering")
                .salary(95000.0)
                .dateOfJoining(LocalDate.of(2024, 6, 1))
                .build();
    }

    @Test
    void createEmployee_Success() {
        when(employeeRepository.exists(any(Specification.class))).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponseDTO response = employeeService.createEmployee(requestDTO);

        assertNotNull(response);
        assertEquals(employee.getId(), response.getId());
        assertEquals(employee.getEmail(), response.getEmail());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_DuplicateEmail_ThrowsException() {
        when(employeeRepository.exists(any(Specification.class))).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> {
            employeeService.createEmployee(requestDTO);
        });
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeById_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeResponseDTO response = employeeService.getEmployeeById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Deepanshu Singh", response.getName());
    }

    @Test
    void getEmployeeById_NotFound_ThrowsException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.getEmployeeById(1L);
        });
    }

    @Test
    void updateEmployee_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponseDTO response = employeeService.updateEmployee(1L, requestDTO);

        assertNotNull(response);
        assertEquals("Deepanshu Singh", response.getName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void deleteEmployee_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        doNothing().when(employeeRepository).delete(any(Employee.class));

        assertDoesNotThrow(() -> {
            employeeService.deleteEmployee(1L);
        });
        verify(employeeRepository, times(1)).delete(any(Employee.class));
    }

    @Test
    void deleteEmployee_NotFound_ThrowsException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.deleteEmployee(1L);
        });
        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    @Test
    void getEmployeeStats_Success() {
        when(employeeRepository.count()).thenReturn(2L);
        when(employeeRepository.findAvgSalary()).thenReturn(87500.0);
        when(employeeRepository.findMaxSalary()).thenReturn(95000.0);
        when(employeeRepository.findMinSalary()).thenReturn(80000.0);

        List<Object[]> rawStats = new ArrayList<>();
        rawStats.add(new Object[]{"Engineering", 1L});
        rawStats.add(new Object[]{"HR", 1L});
        when(employeeRepository.findEmployeeCountPerDepartment()).thenReturn(rawStats);

        EmployeeStatsDTO stats = employeeService.getEmployeeStats();

        assertNotNull(stats);
        assertEquals(2L, stats.getTotalEmployees());
        assertEquals(87500.0, stats.getAverageSalary());
        assertEquals(95000.0, stats.getHighestSalary());
        assertEquals(80000.0, stats.getLowestSalary());
        assertEquals(2, stats.getEmployeesPerDepartment().size());
        assertEquals(1L, stats.getEmployeesPerDepartment().get("Engineering"));
    }
}
