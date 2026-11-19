package com.promo.finance.infra.storage;

import com.promo.finance.core.model.Wallet;

import java.util.Optional;

public interface Storage {
    void saveWallet(Wallet wallet);
    Optional<Wallet> loadWallet(String login);
}