package com.promo.finance.core.repository;

import com.promo.finance.core.model.Wallet;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class WalletRepository {
    private final Map<String, Wallet> wallets = new HashMap<>();

    public void save(Wallet w) { wallets.put(w.getOwnerLogin(), w); }

    public Optional<Wallet> findByOwner(String login) {
        return Optional.ofNullable(wallets.get(login));
    }
}