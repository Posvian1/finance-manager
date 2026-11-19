package com.promo.finance;

import com.promo.finance.cli.ConsoleApp;
import com.promo.finance.core.repository.UserRepository;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.*;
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

        new ConsoleApp(auth, ws, bs, ss, ts).run(new Scanner(System.in));
    }
}