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

import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // HTTP-режим: java -jar app.jar --http 8080
        if (args != null && args.length > 0 && args[0].equals("--http")) {
            int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
            try {
                HttpApiServer.start(port);
                return;
            } catch (IOException e) {
                e.printStackTrace();
                System.exit(1);
            }
        }

        // Обычный консольный режим (CLI)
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