package com.ems.service;

import com.ems.dto.EmployeeDto;
import com.ems.dto.PagedResponse;
import com.ems.enums.EmploymentStatus;

public interface EmployeeService {

    EmployeeDto.Response createEmployee(EmployeeDto.Request request);

    EmployeeDto.Response getEmployeeById(Long id);

    EmployeeDto.Response getEmployeeByEmail(String email);

    PagedResponse<EmployeeDto.Response> getAllEmployees(int page, int size, String sortBy, String sortDir);

    PagedResponse<EmployeeDto.Response> getEmployeesByDepartment(Long departmentId, int page, int size);

    PagedResponse<EmployeeDto.Response> searchEmployees(String keyword, Long departmentId,
                                                         EmploymentStatus status, int page, int size);

    EmployeeDto.Response updateEmployee(Long id, EmployeeDto.Request request);

    EmployeeDto.Response updateEmployeeStatus(Long id, EmploymentStatus status);

    void deleteEmployee(Long id);
}
