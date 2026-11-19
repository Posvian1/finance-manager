package com.promo.finance;

import com.promo.finance.core.exception.AuthException;
import com.promo.finance.core.repository.UserRepository;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.AuthService;
import com.promo.finance.infra.storage.JsonStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        UserRepository users = new UserRepository();
        WalletRepository wallets = new WalletRepository();
        JsonStorage storage = new JsonStorage(tempDir.toString());
        authService = new AuthService(users, wallets, storage);
    }

    @Test
    void registerSuccess() {
        assertNotNull(authService.register("alice", "1234"));
    }

    @Test
    void registerDuplicateLoginThrows() {
        authService.register("alice", "1234");
        assertThrows(AuthException.class, () -> authService.register("alice", "5678"));
    }

    @Test
    void loginSuccess() {
        authService.register("alice", "1234");
        assertNotNull(authService.login("alice", "1234"));
    }

    @Test
    void loginWrongPasswordThrows() {
        authService.register("alice", "1234");
        assertThrows(AuthException.class, () -> authService.login("alice", "wrong"));
    }

    @Test
    void loginUnknownUserThrows() {
        assertThrows(AuthException.class, () -> authService.login("unknown", "1234"));
    }
}