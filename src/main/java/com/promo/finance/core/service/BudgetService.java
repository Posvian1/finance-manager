package com.promo.finance.core.service;

import com.promo.finance.core.exception.NotFoundException;
import com.promo.finance.core.exception.ValidationException;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;

public class BudgetService {
    private final WalletRepository wallets;

    public BudgetService(WalletRepository wallets) { this.wallets = wallets; }

    public void setBudget(String login, String category, double limit) {
        if (limit < 0) throw new ValidationException("Лимит не может быть отрицательным");
        if (category == null || category.isBlank())
            throw new ValidationException("Категория обязательна");
        Wallet w = wallets.findByOwner(login)
                .orElseThrow(() -> new NotFoundException("Кошелёк не найден"));
        w.setBudget(category, limit);
    }

    public void removeBudget(String login, String category) {
        Wallet w = wallets.findByOwner(login)
                .orElseThrow(() -> new NotFoundException("Кошелёк не найден"));
        if (!w.getBudgets().containsKey(category))
            throw new NotFoundException("Бюджет для категории «" + category + "» не найден");
        w.removeBudget(category);
    }
}