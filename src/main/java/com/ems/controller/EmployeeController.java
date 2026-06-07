package com.ems.controller;

import com.ems.dto.ApiResponse;
import com.ems.dto.EmployeeDto;
import com.ems.dto.PagedResponse;
import com.ems.enums.EmploymentStatus;
import com.ems.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management")
@SecurityRequirement(name = "Bearer Authentication")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @Operation(summary = "Create a new employee")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> create(
            @Valid @RequestBody EmployeeDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee created successfully",
                        employeeService.createEmployee(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeById(id)));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get employee by email")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeByEmail(email)));
    }

    @GetMapping
    @Operation(summary = "Get all employees (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeDto.Response>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "lastName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.getAllEmployees(page, size, sortBy, sortDir)));
    }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Get employees by department")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeDto.Response>>> getByDepartment(
            @PathVariable Long departmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.getEmployeesByDepartment(departmentId, page, size)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search employees with filters")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeDto.Response>>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) EmploymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                employeeService.searchEmployees(keyword, departmentId, status, page, size)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update employee")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDto.Request request) {
        return ResponseEntity.ok(ApiResponse.success("Employee updated successfully",
                employeeService.updateEmployee(id, request)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update employee status")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> updateStatus(
            @PathVariable Long id,
            @RequestParam EmploymentStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Employee status updated",
                employeeService.updateEmployeeStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete employee")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Employee deleted successfully", null));
    }
}
