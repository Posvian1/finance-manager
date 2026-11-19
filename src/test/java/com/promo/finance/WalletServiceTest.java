package com.promo.finance;

import com.promo.finance.core.exception.NotFoundException;
import com.promo.finance.core.exception.ValidationException;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WalletServiceTest {

    private WalletRepository wallets;
    private WalletService walletService;

    @BeforeEach
    void setUp() {
        wallets = new WalletRepository();
        wallets.save(new Wallet("alice"));
        walletService = new WalletService(wallets);
    }

    @Test
    void addIncomeAndExpenseUpdatesBalance() {
        walletService.addIncome("alice", "Salary", 1000.0, "Зарплата");
        walletService.addExpense("alice", "Food", 200.0, "Обед");
        assertEquals(800.0, walletService.getBalance("alice"));
    }

    @Test
    void negativeExpenseThrows() {
        assertThrows(ValidationException.class,
                () -> walletService.addExpense("alice", "Food", -50.0, ""));
    }

    @Test
    void emptyCategoryThrows() {
        assertThrows(ValidationException.class,
                () -> walletService.addIncome("alice", "", 100.0, ""));
    }

    @Test
    void unknownUserThrows() {
        assertThrows(NotFoundException.class,
                () -> walletService.addIncome("bob", "Salary", 100.0, ""));
    }
}