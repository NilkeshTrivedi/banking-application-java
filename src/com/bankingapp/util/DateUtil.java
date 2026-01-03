package com.bankingapp.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class DateUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateUtil(){}

    public static String format(LocalDateTime dateTime){
        return dateTime.format(FORMATTER);
    }

    public static LocalDateTime now(){
        return LocalDateTime.now();
    }
}
