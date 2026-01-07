package com.bankingapp.repository;

import com.bankingapp.model.Account;
import java.util.List;

public interface AccountRepository {

    void save(Account account);

    Account findByAccountNumber(String accountNumber);

    List<Account> findAll();
}
