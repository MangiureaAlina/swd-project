package com.swd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountServiceTest {
    private AccountService account;

    @BeforeEach
    void setUp() {
        account = new AccountService("customer@example.com", 100);
    }

    @Test
    void createsAccountWithValidEmailAndBalance() {
        AccountService fresh = new AccountService("customer@example.com", 250);

        assertEquals("customer@example.com", fresh.getOwnerEmail());
        assertEquals(250, fresh.getBalance());
        assertTrue(fresh.getTransactionHistory().isEmpty());
        assertEquals(0.0, fresh.getAverageTransactionAmount());
    }

    @Test
    void rejectsNullInvalidAndBlankEmail() {
        assertThrows(IllegalArgumentException.class, () -> new AccountService(null, 0));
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
        account.deposit(50);
        account.withdraw(30);

        assertEquals(120, account.getBalance());
        assertEquals(List.of(50, -30), account.getTransactionHistory());
    }

    @Test
    void allowsWithdrawingExactBalanceToZero() {
        account.withdraw(100);

        assertEquals(0, account.getBalance());
        assertEquals(List.of(-100), account.getTransactionHistory());
    }

    @Test
    void throwsArithmeticExceptionOnDepositOverflow() {
        AccountService maxAccount = new AccountService("customer@example.com", Integer.MAX_VALUE);

        assertThrows(ArithmeticException.class, () -> maxAccount.deposit(1));
        assertEquals(Integer.MAX_VALUE, maxAccount.getBalance());
    }

    @Test
    void returnsUnmodifiableTransactionHistory() {
        account.deposit(25);
        List<Integer> history = account.getTransactionHistory();

        assertThrows(UnsupportedOperationException.class, () -> history.add(999));
    }

    @Test
    void averagesAbsoluteTransactionAmounts() {
        account.deposit(40);
        account.withdraw(10);
        account.withdraw(30);

        assertEquals(80.0 / 3, account.getAverageTransactionAmount(), 0.000001);
    }

    @Test
    void rejectsNonPositiveTransactionsAndWithdrawalsWithInsufficientFunds() {
        AccountService lowBalance = new AccountService("customer@example.com", 20);

        assertThrows(IllegalArgumentException.class, () -> lowBalance.deposit(0));
        assertThrows(IllegalArgumentException.class, () -> lowBalance.deposit(-1));
        assertThrows(IllegalArgumentException.class, () -> lowBalance.withdraw(0));
        assertThrows(IllegalArgumentException.class, () -> lowBalance.withdraw(-1));
        assertThrows(IllegalArgumentException.class, () -> lowBalance.withdraw(21));
        assertEquals(20, lowBalance.getBalance());
        assertTrue(lowBalance.getTransactionHistory().isEmpty());
    }

    @Test
    void mocksAccountServiceInteractionsWithMockito() {
        AccountService mockAccount = mock(AccountService.class);
        when(mockAccount.getBalance()).thenReturn(500);
        when(mockAccount.getOwnerEmail()).thenReturn("mocked@example.com");

        assertEquals(500, mockAccount.getBalance());
        assertEquals("mocked@example.com", mockAccount.getOwnerEmail());
        verify(mockAccount).getBalance();
        verify(mockAccount).getOwnerEmail();
    }

    @Test
    void constructorAllowsZeroInitialBalance() {
        AccountService zeroBalanceAccount = new AccountService("customer@example.com", 0);
        assertEquals(0, zeroBalanceAccount.getBalance());
        assertEquals("customer@example.com", zeroBalanceAccount.getOwnerEmail());
    }
}
