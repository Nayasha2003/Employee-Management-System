package com.ems.serviceImpl;

import com.ems.dto.EmployeeDto;
import com.ems.dto.PagedResponse;
import com.ems.dto.UserAccountDto;
import com.ems.entity.Employee;
import com.ems.entity.UserAccount;
import com.ems.enums.EmploymentStatus;
import com.ems.exception.DuplicateResourceException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.UserAccountRepository;
import com.ems.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserAccountServiceImpl implements UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserAccountDto.Response createUserAccount(UserAccountDto.Request request) {
        if (userAccountRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already taken: " + request.getUsername());
        }
        if (userAccountRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new DuplicateResourceException("Employee already has a user account");
        }
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", request.getEmployeeId()));

        UserAccount userAccount = UserAccount.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .employee(employee)
                .build();
        UserAccount saved = userAccountRepository.save(userAccount);
        log.info("UserAccount created: {} for employee: {}", saved.getUsername(), employee.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserAccountDto.Response getUserAccountById(Long id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserAccountDto.Response getUserAccountByUsername(String username) {
        UserAccount ua = userAccountRepository.findByUsernameWithEmployee(username)
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", "username", username));
        return toResponse(ua);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserAccountDto.Response> getAllUserAccounts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserAccount> accounts = userAccountRepository.findAll(pageable);
        return PagedResponse.from(accounts.map(this::toResponse));
    }

    @Override
    public UserAccountDto.Response updateUserAccount(Long id, UserAccountDto.UpdateRequest request) {
        UserAccount userAccount = findById(id);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            userAccount.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRole() != null) {
            userAccount.setRole(request.getRole());
        }
        if (request.getActive() != null) {
            userAccount.setActive(request.getActive());
        }
        return toResponse(userAccountRepository.save(userAccount));
    }

    @Override
    public void deleteUserAccount(Long id) {
        UserAccount ua = findById(id);
        userAccountRepository.delete(ua);
        log.info("UserAccount deleted: {}", id);
    }

    @Override
    public void toggleUserAccountStatus(Long id) {
        UserAccount ua = findById(id);
        ua.setActive(!ua.isActive());
        userAccountRepository.save(ua);
        log.info("UserAccount {} status toggled to: {}", id, ua.isActive());
    }

    private UserAccount findById(Long id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("UserAccount", "id", id));
    }

    private UserAccountDto.Response toResponse(UserAccount ua) {
        EmployeeDto.Summary empSummary = null;
        if (ua.getEmployee() != null) {
            Employee e = ua.getEmployee();
            empSummary = EmployeeDto.Summary.builder()
                    .id(e.getId())
                    .fullName(e.getFullName())
                    .email(e.getEmail())
                    .jobTitle(e.getJobTitle())
                    .status(e.getStatus())
                    .build();
        }
        return UserAccountDto.Response.builder()
                .id(ua.getId())
                .username(ua.getUsername())
                .role(ua.getRole())
                .active(ua.isActive())
                .employee(empSummary)
                .createdAt(ua.getCreatedAt())
                .updatedAt(ua.getUpdatedAt())
                .build();
    }
}
