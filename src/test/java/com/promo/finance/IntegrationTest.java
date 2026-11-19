package com.promo.finance;

import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.UserRepository;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.AuthService;
import com.promo.finance.core.service.BudgetService;
import com.promo.finance.core.service.StatisticsService;
import com.promo.finance.core.service.WalletService;
import com.promo.finance.infra.storage.JsonStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void fullUserFlow() {
        // Инициализация компонентов
        UserRepository users = new UserRepository();
        WalletRepository wallets = new WalletRepository();
        JsonStorage storage = new JsonStorage(tempDir.toString());

        AuthService auth = new AuthService(users, wallets, storage);
        WalletService ws = new WalletService(wallets);
        BudgetService bs = new BudgetService(wallets);
        StatisticsService ss = new StatisticsService(wallets);

        // 1. Регистрация и вход
        auth.register("user1", "1234");
        auth.login("user1", "1234");

        // 2. Операции
        ws.addIncome("user1", "Salary", 60000, "");
        ws.addExpense("user1", "Food", 300, "");
        ws.addExpense("user1", "Food", 500, "");
        ws.addExpense("user1", "Utils", 3000, "");

        // 3. Бюджеты
        bs.setBudget("user1", "Food", 4000);
        bs.setBudget("user1", "Utils", 2500);

        // 4. Проверка расчетов
        assertEquals(60000, ss.totalIncome("user1"));
        assertEquals(3800, ss.totalExpense("user1"));

        // Остаток по бюджету Еда: 4000 - 800 = 3200
        assertEquals(3200, ss.budgetStatus("user1").get("Food"));

        // Остаток по ЖКХ: 2500 - 3000 = -500
        assertEquals(-500, ss.budgetStatus("user1").get("Utils"));

        // 5. Сохранение (выход)
        auth.logout("user1");

        // 6. Новая сессия (эмуляция перезапуска приложения)
        WalletRepository newWallets = new WalletRepository();
        AuthService newAuth = new AuthService(users, newWallets, storage);
        newAuth.login("user1", "1234");

        Wallet loaded = newWallets.findByOwner("user1").orElseThrow();

        // Проверяем, что данные сохранились (используем assertTrue)
        assertTrue(loaded.getTransactions().size() >= 3);
        assertEquals(2, loaded.getBudgets().size());
    }
}