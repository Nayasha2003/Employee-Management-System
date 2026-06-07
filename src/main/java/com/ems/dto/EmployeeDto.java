package com.ems.dto;

import com.ems.enums.EmploymentStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class EmployeeDto {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        private String firstName;

        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        private String email;

        @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "Phone number must be valid")
        private String phone;

        @Size(max = 300, message = "Address cannot exceed 300 characters")
        private String address;

        @NotNull(message = "Hire date is required")
        @PastOrPresent(message = "Hire date cannot be in the future")
        private LocalDate hireDate;

        @Size(max = 100, message = "Job title cannot exceed 100 characters")
        private String jobTitle;

        @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be positive")
        @Digits(integer = 13, fraction = 2, message = "Invalid salary format")
        private BigDecimal salary;

        @NotNull(message = "Employment status is required")
        private EmploymentStatus status;

        private Long departmentId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String firstName;
        private String lastName;
        private String fullName;
        private String email;
        private String phone;
        private String address;
        private LocalDate hireDate;
        private String jobTitle;
        private BigDecimal salary;
        private EmploymentStatus status;
        private DepartmentDto.Summary department;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Summary {
        private Long id;
        private String fullName;
        private String email;
        private String jobTitle;
        private EmploymentStatus status;
    }
}
