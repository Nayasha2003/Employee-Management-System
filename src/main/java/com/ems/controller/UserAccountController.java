package com.ems.controller;

import com.ems.dto.ApiResponse;
import com.ems.dto.PagedResponse;
import com.ems.dto.UserAccountDto;
import com.ems.service.UserAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Accounts", description = "User account management (Admin only)")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class UserAccountController {

    private final UserAccountService userAccountService;

    @PostMapping
    @Operation(summary = "Create user account for an employee")
    public ResponseEntity<ApiResponse<UserAccountDto.Response>> create(
            @Valid @RequestBody UserAccountDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User account created successfully",
                        userAccountService.createUserAccount(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user account by ID")
    public ResponseEntity<ApiResponse<UserAccountDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userAccountService.getUserAccountById(id)));
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get user account by username")
    public ResponseEntity<ApiResponse<UserAccountDto.Response>> getByUsername(@PathVariable String username) {
        return ResponseEntity.ok(ApiResponse.success(userAccountService.getUserAccountByUsername(username)));
    }

    @GetMapping
    @Operation(summary = "Get all user accounts (paginated)")
    public ResponseEntity<ApiResponse<PagedResponse<UserAccountDto.Response>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(userAccountService.getAllUserAccounts(page, size)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user account")
    public ResponseEntity<ApiResponse<UserAccountDto.Response>> update(
            @PathVariable Long id,
            @Valid @RequestBody UserAccountDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("User account updated successfully",
                userAccountService.updateUserAccount(id, request)));
    }

    @PatchMapping("/{id}/toggle-status")
    @Operation(summary = "Toggle user account active/inactive")
    public ResponseEntity<ApiResponse<Void>> toggleStatus(@PathVariable Long id) {
        userAccountService.toggleUserAccountStatus(id);
        return ResponseEntity.ok(ApiResponse.success("User account status toggled", null));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user account")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        userAccountService.deleteUserAccount(id);
        return ResponseEntity.ok(ApiResponse.success("User account deleted successfully", null));
    }
}
