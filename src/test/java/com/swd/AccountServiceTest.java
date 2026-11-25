package com.swd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AccountServiceTest {
    @Test
    void createsAccountWithValidEmailAndBalance() {
        AccountService account = new AccountService("customer@example.com", 250);

        assertEquals("customer@example.com", account.getOwnerEmail());
        assertEquals(250, account.getBalance());
        assertTrue(account.getTransactionHistory().isEmpty());
        assertEquals(0.0, account.getAverageTransactionAmount());
    }

    @Test
    void rejectsInvalidAndBlankEmail() {
        assertThrows(IllegalArgumentException.class, () -> new AccountService("not-an-email", 0));
        assertThrows(IllegalArgumentException.class, () -> new AccountService("  ", 0));
    }

    @Test
    void rejectsNegativeInitialBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> new AccountService("customer@example.com", -1));
    }

    @Test
    void depositsAndWithdrawalsUpdateBalanceAndHistory() {
        AccountService account = new AccountService("customer@example.com", 100);

        account.deposit(50);
        account.withdraw(30);

        assertEquals(120, account.getBalance());
        assertEquals(java.util.List.of(50, -30), account.getTransactionHistory());
    }

    @Test
    void averagesAbsoluteTransactionAmounts() {
        AccountService account = new AccountService("customer@example.com", 100);
        account.deposit(40);
        account.withdraw(10);
        account.withdraw(30);

        assertEquals(80.0 / 3, account.getAverageTransactionAmount(), 0.000001);
    }

    @Test
    void rejectsNonPositiveTransactionsAndWithdrawalsWithInsufficientFunds() {
        AccountService account = new AccountService("customer@example.com", 20);

        assertThrows(IllegalArgumentException.class, () -> account.deposit(0));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(-1));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(0));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(-1));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(21));
        assertEquals(20, account.getBalance());
        assertTrue(account.getTransactionHistory().isEmpty());
    }
}
