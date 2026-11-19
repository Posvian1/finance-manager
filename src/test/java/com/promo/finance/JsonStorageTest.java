package com.promo.finance;

import com.promo.finance.core.model.Transaction;
import com.promo.finance.core.model.TransactionType;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.infra.storage.JsonStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndLoadWallet() {
        JsonStorage storage = new JsonStorage(tempDir.toString());
        Wallet wallet = new Wallet("charlie");
        wallet.addTransaction(new Transaction("1", TransactionType.INCOME, "Salary",
                500.0, LocalDateTime.now(), "Зарплата"));
        wallet.setBudget("Food", 1000.0);

        storage.saveWallet(wallet);

        Optional<Wallet> loaded = storage.loadWallet("charlie");
        assertTrue(loaded.isPresent());
        assertEquals("charlie", loaded.get().getOwnerLogin());
        assertEquals(1, loaded.get().getTransactions().size());
        assertEquals(1000.0, loaded.get().getBudgets().get("Food").getLimit());
    }

    @Test
    void loadNonExistentReturnsEmpty() {
        JsonStorage storage = new JsonStorage(tempDir.toString());
        assertTrue(storage.loadWallet("unknown").isEmpty());
    }
}