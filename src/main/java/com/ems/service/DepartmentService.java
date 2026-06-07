package com.ems.service;

import com.ems.dto.DepartmentDto;
import com.ems.dto.PagedResponse;

public interface DepartmentService {

    DepartmentDto.Response createDepartment(DepartmentDto.Request request);

    DepartmentDto.Response getDepartmentById(Long id);

    PagedResponse<DepartmentDto.Response> getAllDepartments(int page, int size, String sortBy, String sortDir);

    PagedResponse<DepartmentDto.Response> searchDepartments(String keyword, int page, int size);

    DepartmentDto.Response updateDepartment(Long id, DepartmentDto.Request request);

    void deleteDepartment(Long id);
}
