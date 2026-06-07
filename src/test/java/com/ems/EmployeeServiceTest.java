package com.ems;

import com.ems.dto.EmployeeDto;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.enums.EmploymentStatus;
import com.ems.exception.DuplicateResourceException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import com.ems.serviceImpl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private EmployeeDto.Request request;
    private Employee employee;
    private Department department;

    @BeforeEach
    void setUp() {
        department = Department.builder()
                .id(1L)
                .name("IT")
                .location("Block A")
                .build();

        request = EmployeeDto.Request.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@test.com")
                .hireDate(LocalDate.now())
                .status(EmploymentStatus.ACTIVE)
                .salary(new BigDecimal("60000"))
                .jobTitle("Developer")
                .departmentId(1L)
                .build();

        employee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@test.com")
                .hireDate(LocalDate.now())
                .status(EmploymentStatus.ACTIVE)
                .salary(new BigDecimal("60000"))
                .jobTitle("Developer")
                .department(department)
                .build();
    }

    @Test
    void createEmployee_Success() {
        when(employeeRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeDto.Response response = employeeService.createEmployee(request);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo(request.getEmail());
        assertThat(response.getFullName()).isEqualTo("John Doe");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_DuplicateEmail_ThrowsException() {
        when(employeeRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("john.doe@test.com");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void getEmployeeById_NotFound_ThrowsException() {
        when(employeeRepository.findByIdWithDepartment(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Employee");
    }

    @Test
    void updateEmployeeStatus_Success() {
        when(employeeRepository.findByIdWithDepartment(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeDto.Response response = employeeService.updateEmployeeStatus(1L, EmploymentStatus.ON_LEAVE);

        verify(employeeRepository, times(1)).save(any(Employee.class));
    }
}
