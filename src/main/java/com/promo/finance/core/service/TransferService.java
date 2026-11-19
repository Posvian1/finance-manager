package com.promo.finance.core.service;

import com.promo.finance.core.exception.ValidationException;

public class TransferService {
    private final WalletService walletService;

    public TransferService(WalletService walletService) {
        this.walletService = walletService;
    }

    public void transfer(String fromLogin, String toLogin, double amount, String desc) {
        if (amount <= 0) throw new ValidationException("Сумма перевода должна быть > 0");
        if (fromLogin.equals(toLogin))
            throw new ValidationException("Нельзя перевести самому себе");
        walletService.addExpense(fromLogin, "Перевод", amount,
                "Перевод пользователю " + toLogin + ": " + desc);
        walletService.addIncome(toLogin, "Перевод", amount,
                "Перевод от " + fromLogin + ": " + desc);
    }
}