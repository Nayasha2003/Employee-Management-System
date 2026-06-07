package com.ems.config;

import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.entity.UserAccount;
import com.ems.enums.EmploymentStatus;
import com.ems.enums.Role;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userAccountRepository.existsByUsername("admin")) {
            log.info("Seed data already exists — skipping.");
            return;
        }
        log.info("Seeding initial data...");

        // Departments
        Department itDept = departmentRepository.save(Department.builder()
                .name("Information Technology")
                .description("Software development and IT infrastructure")
                .location("Block A, Floor 2")
                .build());

        Department hrDept = departmentRepository.save(Department.builder()
                .name("Human Resources")
                .description("Recruitment, payroll and employee relations")
                .location("Block B, Floor 1")
                .build());

        // Admin employee
        Employee adminEmployee = employeeRepository.save(Employee.builder()
                .firstName("System")
                .lastName("Admin")
                .email("admin@ems.com")
                .phone("+911234567890")
                .hireDate(LocalDate.now())
                .jobTitle("System Administrator")
                .salary(new BigDecimal("100000.00"))
                .status(EmploymentStatus.ACTIVE)
                .department(itDept)
                .build());

        // Admin user account
        userAccountRepository.save(UserAccount.builder()
                .username("admin")
                .password(passwordEncoder.encode("Admin@1234"))
                .role(Role.ROLE_ADMIN)
                .active(true)
                .employee(adminEmployee)
                .build());

        // Manager employee
        Employee managerEmployee = employeeRepository.save(Employee.builder()
                .firstName("Jane")
                .lastName("Manager")
                .email("manager@ems.com")
                .phone("+910987654321")
                .hireDate(LocalDate.now().minusYears(2))
                .jobTitle("IT Manager")
                .salary(new BigDecimal("80000.00"))
                .status(EmploymentStatus.ACTIVE)
                .department(itDept)
                .build());

        userAccountRepository.save(UserAccount.builder()
                .username("manager")
                .password(passwordEncoder.encode("Manager@1234"))
                .role(Role.ROLE_MANAGER)
                .active(true)
                .employee(managerEmployee)
                .build());

        // Regular employee
        Employee regularEmployee = employeeRepository.save(Employee.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@ems.com")
                .phone("+911122334455")
                .hireDate(LocalDate.now().minusMonths(6))
                .jobTitle("Software Engineer")
                .salary(new BigDecimal("60000.00"))
                .status(EmploymentStatus.ACTIVE)
                .department(itDept)
                .build());

        userAccountRepository.save(UserAccount.builder()
                .username("employee")
                .password(passwordEncoder.encode("Employee@1234"))
                .role(Role.ROLE_EMPLOYEE)
                .active(true)
                .employee(regularEmployee)
                .build());

        log.info("Seed data created successfully!");
        log.info("Login credentials — Admin: admin/Admin@1234 | Manager: manager/Manager@1234 | Employee: employee/Employee@1234");
    }
}
