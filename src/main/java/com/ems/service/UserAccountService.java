package com.ems.service;

import com.ems.dto.PagedResponse;
import com.ems.dto.UserAccountDto;

public interface UserAccountService {

    UserAccountDto.Response createUserAccount(UserAccountDto.Request request);

    UserAccountDto.Response getUserAccountById(Long id);

    UserAccountDto.Response getUserAccountByUsername(String username);

    PagedResponse<UserAccountDto.Response> getAllUserAccounts(int page, int size);

    UserAccountDto.Response updateUserAccount(Long id, UserAccountDto.UpdateRequest request);

    void deleteUserAccount(Long id);

    void toggleUserAccountStatus(Long id);
}
