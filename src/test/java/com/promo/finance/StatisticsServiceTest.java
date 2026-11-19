package com.promo.finance;

import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.StatisticsService;
import com.promo.finance.core.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsServiceTest {

    private StatisticsService stats;
    private WalletService walletService;

    @BeforeEach
    void setUp() {
        WalletRepository wallets = new WalletRepository();
        wallets.save(new Wallet("alice"));
        walletService = new WalletService(wallets);
        stats = new StatisticsService(wallets);

        walletService.addIncome("alice", "Salary", 1000.0, "");
        walletService.addIncome("alice", "Bonus", 500.0, "");
        walletService.addExpense("alice", "Food", 200.0, "");
        walletService.addExpense("alice", "Fun", 100.0, "");
    }

    @Test
    void totalIncome() {
        assertEquals(1500.0, stats.totalIncome("alice"));
    }

    @Test
    void totalExpense() {
        assertEquals(300.0, stats.totalExpense("alice"));
    }

    @Test
    void incomeByCategory() {
        Map<String, Double> map = stats.incomeByCategory("alice");
        assertEquals(1000.0, map.get("Salary"));
        assertEquals(500.0, map.get("Bonus"));
    }

    @Test
    void expenseByCategory() {
        Map<String, Double> map = stats.expenseByCategory("alice");
        assertEquals(200.0, map.get("Food"));
        assertEquals(100.0, map.get("Fun"));
    }
}