package com.ems.serviceImpl;

import com.ems.dto.DepartmentDto;
import com.ems.dto.PagedResponse;
import com.ems.entity.Department;
import com.ems.exception.DuplicateResourceException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.DepartmentRepository;
import com.ems.service.DepartmentService;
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
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    public DepartmentDto.Response createDepartment(DepartmentDto.Request request) {
        log.debug("Creating department: {}", request.getName());
        if (departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department already exists with name: " + request.getName());
        }
        Department department = Department.builder()
                .name(request.getName())
                .description(request.getDescription())
                .location(request.getLocation())
                .build();
        Department saved = departmentRepository.save(department);
        log.info("Department created with ID: {}", saved.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDto.Response getDepartmentById(Long id) {
        Department department = findById(id);
        return toResponse(department);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DepartmentDto.Response> getAllDepartments(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Department> departments = departmentRepository.findAll(pageable);
        return PagedResponse.from(departments.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DepartmentDto.Response> searchDepartments(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Department> departments = departmentRepository.searchDepartments(keyword, pageable);
        return PagedResponse.from(departments.map(this::toResponse));
    }

    @Override
    public DepartmentDto.Response updateDepartment(Long id, DepartmentDto.Request request) {
        Department department = findById(id);
        if (!department.getName().equalsIgnoreCase(request.getName()) &&
                departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Department already exists with name: " + request.getName());
        }
        department.setName(request.getName());
        department.setDescription(request.getDescription());
        department.setLocation(request.getLocation());
        Department updated = departmentRepository.save(department);
        log.info("Department updated: {}", updated.getId());
        return toResponse(updated);
    }

    @Override
    public void deleteDepartment(Long id) {
        Department department = findById(id);
        if (!department.getEmployees().isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete department with active employees. Reassign employees first.");
        }
        departmentRepository.delete(department);
        log.info("Department deleted: {}", id);
    }

    private Department findById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }

    private DepartmentDto.Response toResponse(Department department) {
        return DepartmentDto.Response.builder()
                .id(department.getId())
                .name(department.getName())
                .description(department.getDescription())
                .location(department.getLocation())
                .employeeCount(department.getEmployees().size())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }
}
