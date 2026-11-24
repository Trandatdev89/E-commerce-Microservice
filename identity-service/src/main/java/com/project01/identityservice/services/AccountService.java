package com.project01.identityservice.services;

import com.project01.contract.identity.dto.AccountResponse;

import java.util.List;

public interface AccountService {
    List<AccountResponse> getAllAccount();

    AccountResponse getAccountById(String id);

    List<AccountResponse> searchAccountByUsername(String username);
}
