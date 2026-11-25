package com.swd;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.commons.validator.routines.EmailValidator;

public class AccountService {
    private final String ownerEmail;
    private final List<Integer> transactionHistory = new ArrayList<>();
    private int balance;

    public AccountService(String ownerEmail, int initialBalance) {
        if (StringUtils.isBlank(ownerEmail) || !EmailValidator.getInstance().isValid(ownerEmail)) {
            throw new IllegalArgumentException("A valid owner email is required");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.ownerEmail = ownerEmail;
        this.balance = initialBalance;
    }

    public synchronized void deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance = Math.addExact(balance, amount);
        transactionHistory.add(amount);
    }

    public synchronized void withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        balance -= amount;
        transactionHistory.add(-amount);
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public synchronized int getBalance() {
        return balance;
    }

    public synchronized List<Integer> getTransactionHistory() {
        return List.copyOf(transactionHistory);
    }

    public synchronized double getAverageTransactionAmount() {
        if (transactionHistory.isEmpty()) {
            return 0.0;
        }
        DescriptiveStatistics statistics = new DescriptiveStatistics();
        for (int transaction : transactionHistory) {
            statistics.addValue(Math.abs((double) transaction));
        }
        return statistics.getMean();
    }
}
