package com.promo.finance.core.service;

import com.promo.finance.core.exception.NotFoundException;
import com.promo.finance.core.model.Transaction;
import com.promo.finance.core.model.TransactionType;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatisticsService {
    private final WalletRepository wallets;

    public StatisticsService(WalletRepository wallets) { this.wallets = wallets; }

    public double totalIncome(String login) { return sum(login, TransactionType.INCOME, null); }
    public double totalExpense(String login) { return sum(login, TransactionType.EXPENSE, null); }

    public Map<String, Double> incomeByCategory(String login) {
        return byCategory(login, TransactionType.INCOME);
    }

    public Map<String, Double> expenseByCategory(String login) {
        return byCategory(login, TransactionType.EXPENSE);
    }

    public Map<String, Double> sumByCategories(String login, TransactionType type,
                                               List<String> categories) {
        Wallet w = wallet(login);
        Set<String> available = type == TransactionType.INCOME
                ? w.getIncomeCategories() : w.getExpenseCategories();
        List<String> missing = new ArrayList<>();
        for (String c : categories) if (!available.contains(c)) missing.add(c);
        if (!missing.isEmpty())
            throw new NotFoundException("Категории не найдены: " + missing);
        Map<String, Double> res = new LinkedHashMap<>();
        for (Transaction t : w.getTransactions())
            if (t.getType() == type && categories.contains(t.getCategory()))
                res.merge(t.getCategory(), t.getAmount(), Double::sum);
        return res;
    }

    public Map<String, Double> budgetStatus(String login) {
        Wallet w = wallet(login);
        Map<String, Double> spent = expenseByCategory(login);
        Map<String, Double> result = new LinkedHashMap<>();
        w.getBudgets().forEach((cat, b) ->
                result.put(cat, b.getLimit() - spent.getOrDefault(cat, 0.0)));
        return result;
    }

    private double sum(String login, TransactionType type, List<String> categories) {
        double s = 0;
        for (Transaction t : wallet(login).getTransactions())
            if (t.getType() == type && (categories == null || categories.contains(t.getCategory())))
                s += t.getAmount();
        return s;
    }

    private Map<String, Double> byCategory(String login, TransactionType type) {
        Map<String, Double> res = new LinkedHashMap<>();
        for (Transaction t : wallet(login).getTransactions())
            if (t.getType() == type)
                res.merge(t.getCategory(), t.getAmount(), Double::sum);
        return res;
    }

    private Wallet wallet(String login) {
        return wallets.findByOwner(login)
                .orElseThrow(() -> new NotFoundException("Кошелёк не найден"));
    }
}