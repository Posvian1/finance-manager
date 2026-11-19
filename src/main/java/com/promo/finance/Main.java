package com.promo.finance;

import com.promo.finance.cli.ConsoleApp;
import com.promo.finance.core.repository.UserRepository;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.AuthService;
import com.promo.finance.core.service.BudgetService;
import com.promo.finance.core.service.StatisticsService;
import com.promo.finance.core.service.TransferService;
import com.promo.finance.core.service.WalletService;
import com.promo.finance.infra.storage.JsonStorage;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        UserRepository users = new UserRepository();
        WalletRepository wallets = new WalletRepository();
        JsonStorage storage = new JsonStorage("data/wallets");

        AuthService auth = new AuthService(users, wallets, storage);
        WalletService ws = new WalletService(wallets);
        BudgetService bs = new BudgetService(wallets);
        StatisticsService ss = new StatisticsService(wallets);
        TransferService ts = new TransferService(ws);

        // Передаем wallets в ConsoleApp шестым аргументом
        new ConsoleApp(auth, ws, bs, ss, ts, wallets).run(new Scanner(System.in));
    }
}