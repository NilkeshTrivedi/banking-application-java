package com.bankingapp.util;

import java.util.UUID;

public class IdGeneratorUtil {

    private IdGeneratorUtil() {}

    public static String generateUserId() {
        return "USR-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }

    public static String generateAccountNumber() {
        return "ACC-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }

    public static String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }
}