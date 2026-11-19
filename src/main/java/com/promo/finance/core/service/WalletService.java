package com.promo.finance.core.service;

import com.promo.finance.core.exception.NotFoundException;
import com.promo.finance.core.exception.ValidationException;
import com.promo.finance.core.model.Transaction;
import com.promo.finance.core.model.TransactionType;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;

import java.time.LocalDateTime;
import java.util.UUID;

public class WalletService {
    private final WalletRepository wallets;

    public WalletService(WalletRepository wallets) { this.wallets = wallets; }

    public void addIncome(String login, String category, double amount, String desc) {
        add(login, TransactionType.INCOME, category, amount, desc);
    }

    public void addExpense(String login, String category, double amount, String desc) {
        add(login, TransactionType.EXPENSE, category, amount, desc);
    }

    private void add(String login, TransactionType type, String category,
                     double amount, String desc) {
        if (category == null || category.isBlank())
            throw new ValidationException("Категория не может быть пустой");
        if (amount <= 0)
            throw new ValidationException("Сумма должна быть положительной");
        Wallet w = wallets.findByOwner(login)
                .orElseThrow(() -> new NotFoundException("Кошелёк не найден"));
        w.addTransaction(new Transaction(UUID.randomUUID().toString(), type, category,
                amount, LocalDateTime.now(), desc));
    }

    public double getBalance(String login) {
        Wallet w = wallets.findByOwner(login)
                .orElseThrow(() -> new NotFoundException("Кошелёк не найден"));
        double sum = 0;
        for (Transaction t : w.getTransactions())
            sum += t.getType() == TransactionType.INCOME ? t.getAmount() : -t.getAmount();
        return sum;
    }
}