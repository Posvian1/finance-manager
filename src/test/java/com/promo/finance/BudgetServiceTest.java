package com.promo.finance;

import com.promo.finance.core.exception.NotFoundException;
import com.promo.finance.core.exception.ValidationException;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.BudgetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BudgetServiceTest {

    private WalletRepository wallets;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        wallets = new WalletRepository();
        wallets.save(new Wallet("alice"));
        budgetService = new BudgetService(wallets);
    }

    @Test
    void setBudgetSuccess() {
        budgetService.setBudget("alice", "Food", 5000.0);
        Wallet w = wallets.findByOwner("alice").orElseThrow();
        assertEquals(5000.0, w.getBudgets().get("Food").getLimit());
    }

    @Test
    void negativeLimitThrows() {
        assertThrows(ValidationException.class,
                () -> budgetService.setBudget("alice", "Food", -100.0));
    }

    @Test
    void removeBudgetSuccess() {
        budgetService.setBudget("alice", "Food", 5000.0);
        budgetService.removeBudget("alice", "Food");
        Wallet w = wallets.findByOwner("alice").orElseThrow();
        assertFalse(w.getBudgets().containsKey("Food"));
    }

    @Test
    void removeNonExistentBudgetThrows() {
        assertThrows(NotFoundException.class,
                () -> budgetService.removeBudget("alice", "Entertainment"));
    }
}