package com.promo.finance.core.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Wallet {
    private String ownerLogin;
    private List<Transaction> transactions = new ArrayList<>();
    private Map<String, Budget> budgets = new LinkedHashMap<>();

    public Wallet() {}

    public Wallet(String ownerLogin) { this.ownerLogin = ownerLogin; }

    public String getOwnerLogin() { return ownerLogin; }
    public void setOwnerLogin(String ownerLogin) { this.ownerLogin = ownerLogin; }
    public List<Transaction> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }
    public Map<String, Budget> getBudgets() { return budgets; }
    public void setBudgets(Map<String, Budget> budgets) { this.budgets = budgets; }

    public void addTransaction(Transaction t) { transactions.add(t); }

    public void setBudget(String category, double limit) {
        Budget b = budgets.get(category);
        if (b == null) budgets.put(category, new Budget(category, limit));
        else b.setLimit(limit);
    }

    public void removeBudget(String category) { budgets.remove(category); }

    public Set<String> getExpenseCategories() {
        Set<String> s = new LinkedHashSet<>();
        for (Transaction t : transactions)
            if (t.getType() == TransactionType.EXPENSE) s.add(t.getCategory());
        return s;
    }

    public Set<String> getIncomeCategories() {
        Set<String> s = new LinkedHashSet<>();
        for (Transaction t : transactions)
            if (t.getType() == TransactionType.INCOME) s.add(t.getCategory());
        return s;
    }
}