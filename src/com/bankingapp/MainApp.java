package com.bankingapp;
import com.bankingapp.util.DateUtil;
import com.bankingapp.util.HashUtil;
import com.bankingapp.util.IdGeneratorUtil;

public class MainApp {
    public static void main(String[] args){
        System.out.println(DateUtil.format(DateUtil.now()));
        System.out.println(IdGeneratorUtil.generateUserId());
        System.out.println(IdGeneratorUtil.generateAccountNumber());
        System.out.println(IdGeneratorUtil.generateTransactionId());
    }
}
