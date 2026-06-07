package com.ems.serviceImpl;

import com.ems.dto.DepartmentDto;
import com.ems.dto.EmployeeDto;
import com.ems.dto.PagedResponse;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.enums.EmploymentStatus;
import com.ems.exception.DuplicateResourceException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import com.ems.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    public EmployeeDto.Response createEmployee(EmployeeDto.Request request) {
        log.debug("Creating employee with email: {}", request.getEmail());
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee already exists with email: " + request.getEmail());
        }
        Employee employee = buildEmployee(request);
        Employee saved = employeeRepository.save(employee);
        log.info("Employee created with ID: {}", saved.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDto.Response getEmployeeById(Long id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDto.Response getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "email", email));
        return toResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeDto.Response> getAllEmployees(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Employee> employees = employeeRepository.findAll(pageable);
        return PagedResponse.from(employees.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeDto.Response> getEmployeesByDepartment(Long departmentId, int page, int size) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department", "id", departmentId);
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Employee> employees = employeeRepository.findByDepartmentId(departmentId, pageable);
        return PagedResponse.from(employees.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeDto.Response> searchEmployees(String keyword, Long departmentId,
                                                                EmploymentStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Employee> employees = employeeRepository.searchEmployees(keyword, departmentId, status, pageable);
        return PagedResponse.from(employees.map(this::toResponse));
    }

    @Override
    public EmployeeDto.Response updateEmployee(Long id, EmployeeDto.Request request) {
        Employee employee = findById(id);
        if (!employee.getEmail().equalsIgnoreCase(request.getEmail()) &&
                employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee already exists with email: " + request.getEmail());
        }
        updateEmployeeFields(employee, request);
        Employee updated = employeeRepository.save(employee);
        log.info("Employee updated: {}", updated.getId());
        return toResponse(updated);
    }

    @Override
    public EmployeeDto.Response updateEmployeeStatus(Long id, EmploymentStatus status) {
        Employee employee = findById(id);
        employee.setStatus(status);
        return toResponse(employeeRepository.save(employee));
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = findById(id);
        employeeRepository.delete(employee);
        log.info("Employee deleted: {}", id);
    }

    private Employee buildEmployee(EmployeeDto.Request request) {
        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
        }
        return Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .hireDate(request.getHireDate())
                .jobTitle(request.getJobTitle())
                .salary(request.getSalary())
                .status(request.getStatus())
                .department(department)
                .build();
    }

    private void updateEmployeeFields(Employee employee, EmployeeDto.Request request) {
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setAddress(request.getAddress());
        employee.setHireDate(request.getHireDate());
        employee.setJobTitle(request.getJobTitle());
        employee.setSalary(request.getSalary());
        employee.setStatus(request.getStatus());
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
            employee.setDepartment(department);
        } else {
            employee.setDepartment(null);
        }
    }

    private Employee findById(Long id) {
        return employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
    }

    private EmployeeDto.Response toResponse(Employee employee) {
        DepartmentDto.Summary departmentSummary = null;
        if (employee.getDepartment() != null) {
            departmentSummary = DepartmentDto.Summary.builder()
                    .id(employee.getDepartment().getId())
                    .name(employee.getDepartment().getName())
                    .location(employee.getDepartment().getLocation())
                    .build();
        }
        return EmployeeDto.Response.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .address(employee.getAddress())
                .hireDate(employee.getHireDate())
                .jobTitle(employee.getJobTitle())
                .salary(employee.getSalary())
                .status(employee.getStatus())
                .department(departmentSummary)
                .createdAt(employee.getCreatedAt())
                .updatedAt(employee.getUpdatedAt())
                .build();
    }
}
