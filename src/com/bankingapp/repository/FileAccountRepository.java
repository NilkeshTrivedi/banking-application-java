package com.bankingapp.repository;

import com.bankingapp.model.Account;

import java.util.List;

public class FileAccountRepository implements AccountRepository{
    private final FileRepository<Account> fileRepository;
    private List<Account> accounts;

    public FileAccountRepository(String filePath){
        this.fileRepository = new FileRepository<>(filePath);
        this.accounts = fileRepository.findAll();
    }

    @Override
    public void save(Account account){
        accounts.add(account);
        fileRepository.saveAll(accounts);
    }

    @Override
    public Account findByAccountNumber(String accountNumber){
        for(Account acc : accounts){
            if(acc.getAccountNumber().equals(accountNumber)){
                return acc;
            }
        }
        return null;
    }

    @Override
    public List<Account> findAll(){
        return accounts;
    }
}
