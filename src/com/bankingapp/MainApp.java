package com.bankingapp;

import com.bankingapp.ui.ConsoleUI;

public class MainApp {
    public static void main(String[] args) {
        AppContext ctx = new AppContext();
        new ConsoleUI(ctx).start();
    }
}