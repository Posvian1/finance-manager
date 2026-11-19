package com.promo.finance;

import com.promo.finance.core.exception.ValidationException;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.TransferService;
import com.promo.finance.core.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    private WalletService walletService;
    private TransferService transferService;

    @BeforeEach
    void setUp() {
        WalletRepository wallets = new WalletRepository();
        wallets.save(new Wallet("alice"));
        wallets.save(new Wallet("bob"));
        walletService = new WalletService(wallets);
        transferService = new TransferService(walletService);

        walletService.addIncome("alice", "Salary", 1000.0, "");
    }

    @Test
    void transferSuccess() {
        transferService.transfer("alice", "bob", 300.0, "Долг");
        assertEquals(700.0, walletService.getBalance("alice"));
        assertEquals(300.0, walletService.getBalance("bob"));
    }

    @Test
    void transferToSelfThrows() {
        assertThrows(ValidationException.class,
                () -> transferService.transfer("alice", "alice", 100.0, ""));
    }

    @Test
    void transferNegativeAmountThrows() {
        assertThrows(ValidationException.class,
                () -> transferService.transfer("alice", "bob", -50.0, ""));
    }
}