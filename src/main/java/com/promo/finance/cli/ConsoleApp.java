package com.promo.finance.cli;

import com.promo.finance.core.exception.AuthException;
import com.promo.finance.core.exception.NotFoundException;
import com.promo.finance.core.exception.ValidationException;
import com.promo.finance.core.model.TransactionType;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.core.service.AuthService;
import com.promo.finance.core.service.BudgetService;
import com.promo.finance.core.service.StatisticsService;
import com.promo.finance.core.service.TransferService;
import com.promo.finance.core.service.WalletService;
import com.promo.finance.infra.storage.CsvExporter;
import com.promo.finance.infra.validation.InputValidator;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleApp {
    private final AuthService auth;
    private final WalletService walletService;
    private final BudgetService budgetService;
    private final StatisticsService stats;
    private final TransferService transfers;
    private final WalletRepository wallets; // Добавлено для экспорта

    private String currentUser;

    public ConsoleApp(AuthService auth, WalletService ws, BudgetService bs,
                      StatisticsService ss, TransferService ts, WalletRepository wallets) {
        this.auth = auth;
        this.walletService = ws;
        this.budgetService = bs;
        this.stats = ss;
        this.transfers = ts;
        this.wallets = wallets;
    }

    public void run(Scanner scanner) {
        printWelcome();
        while (true) {
            System.out.print(currentUser == null ? "> " : currentUser + "> ");

            // Защита от вылета при закрытии потока ввода
            if (!scanner.hasNextLine()) {
                System.out.println("\nЗавершение работы (поток ввода прерван).");
                break;
            }

            String line = scanner.nextLine();
            if (line.isBlank()) continue;
            CommandParser.Parsed cmd = CommandParser.parse(line);
            try {
                if (handle(cmd)) return;
            } catch (ValidationException | AuthException | NotFoundException e) {
                System.out.println("! " + e.getMessage());
            } catch (IndexOutOfBoundsException e) {
                System.out.println("! Недостаточно аргументов. Введите help.");
            } catch (Exception e) {
                System.out.println("X Ошибка: " + e.getMessage());
            }
        }
    }

    private boolean handle(CommandParser.Parsed cmd) {
        switch (cmd.name) {
            case "help" -> printHelp();
            case "register" -> {
                auth.register(cmd.args.get(0), cmd.args.get(1));
                System.out.println("OK Пользователь зарегистрирован: " + cmd.args.get(0));
            }
            case "login" -> {
                auth.login(cmd.args.get(0), cmd.args.get(1));
                currentUser = cmd.args.get(0);
                System.out.println("OK Добро пожаловать, " + currentUser);
            }
            case "logout" -> {
                if (currentUser != null) auth.logout(currentUser);
                currentUser = null;
                System.out.println("OK Вы вышли");
            }
            case "income" -> {
                requireAuth();
                walletService.addIncome(currentUser, cmd.args.get(0),
                        InputValidator.parseAmount(cmd.args.get(1)), desc(cmd, 2));
                System.out.println("OK Доход добавлен");
            }
            case "expense" -> {
                requireAuth();
                walletService.addExpense(currentUser, cmd.args.get(0),
                        InputValidator.parseAmount(cmd.args.get(1)), desc(cmd, 2));
                checkBudgetWarning(cmd.args.get(0));
                System.out.println("OK Расход добавлен");
            }
            case "budget" -> {
                requireAuth();
                budgetService.setBudget(currentUser, cmd.args.get(0),
                        InputValidator.parseAmount(cmd.args.get(1)));
                System.out.println("OK Бюджет установлен");
            }
            case "budget-remove" -> {
                requireAuth();
                budgetService.removeBudget(currentUser, cmd.args.get(0));
                System.out.println("OK Бюджет удалён");
            }
            case "report" -> {
                requireAuth();
                printReport();
            }
            case "categories" -> {
                requireAuth();
                printCategories();
            }
            case "transfer" -> {
                requireAuth();
                transfers.transfer(currentUser, cmd.args.get(0),
                        InputValidator.parseAmount(cmd.args.get(1)), desc(cmd, 2));
                System.out.println("OK Перевод выполнен");
            }
            case "sum" -> {
                requireAuth();
                TransactionType type = cmd.args.get(0).equalsIgnoreCase("INCOME")
                        ? TransactionType.INCOME : TransactionType.EXPENSE;
                List<String> cats = List.of(cmd.args.get(1).split(","));
                Map<String, Double> result = stats.sumByCategories(currentUser, type, cats);
                System.out.println("Суммы по выбранным категориям:");
                result.forEach((k, v) -> System.out.printf("  %s: %.2f%n", k, v));
            }
            case "export" -> {
                requireAuth();
                String filename = cmd.args.get(0);
                try {
                    Wallet w = wallets.findByOwner(currentUser)
                            .orElseThrow(() -> new NotFoundException("Кошелек не найден"));
                    new CsvExporter().export(filename, w.getTransactions());
                    System.out.println("OK Отчет сохранен в файл: " + filename);
                } catch (Exception e) {
                    System.out.println("! Ошибка экспорта: " + e.getMessage());
                }
            }
            case "exit", "quit" -> {
                if (currentUser != null) auth.logout(currentUser);
                System.out.println("До свидания!");
                return true;
            }
            default -> System.out.println("Неизвестная команда. Введите help.");
        }
        return false;
    }

    private void requireAuth() {
        if (currentUser == null) throw new AuthException("Сначала войдите в систему");
    }

    private String desc(CommandParser.Parsed cmd, int from) {
        return cmd.args.size() > from
                ? String.join(" ", cmd.args.subList(from, cmd.args.size()))
                : "";
    }

    private void checkBudgetWarning(String category) {
        Map<String, Double> status = stats.budgetStatus(currentUser);
        if (status.containsKey(category) && status.get(category) < 0) {
            System.out.printf("! Превышение бюджета по «%s» на %s%n",
                    category, ConsoleFormatter.money(-status.get(category)));
        } else if (status.containsKey(category)) {
            Map<String, Double> spent = stats.expenseByCategory(currentUser);
            double spentVal = spent.getOrDefault(category, 0.0);
            double remaining = status.get(category);
            double pct = spentVal / (spentVal + remaining) * 100;
            if (pct >= 80)
                System.out.printf("! Использовано %.1f%% бюджета «%s»%n", pct, category);
        }
        if (stats.totalExpense(currentUser) > stats.totalIncome(currentUser)) {
            System.out.println("! Расходы превысили доходы!");
        }
    }

    private void printReport() {
        double income = stats.totalIncome(currentUser);
        double expense = stats.totalExpense(currentUser);
        System.out.println(ConsoleFormatter.line('=', 40));
        System.out.println("Общий доход: " + ConsoleFormatter.money(income));
        System.out.println("Доходы по категориям:");
        stats.incomeByCategory(currentUser)
                .forEach((k, v) -> System.out.printf("  %s: %s%n", k, ConsoleFormatter.money(v)));
        System.out.println("Общие расходы: " + ConsoleFormatter.money(expense));
        System.out.println("Бюджет по категориям:");
        Map<String, Double> spent = stats.expenseByCategory(currentUser);
        stats.budgetStatus(currentUser).forEach((k, v) -> {
            double limit = spent.getOrDefault(k, 0.0) + v;
            System.out.printf("  %s: %s, Оставшийся бюджет: %s%s%n",
                    k, ConsoleFormatter.money(limit), ConsoleFormatter.money(v),
                    v < 0 ? "  ! ПЕРЕРАСХОД" : "");
        });
        System.out.println("Текущий баланс: " + ConsoleFormatter.money(walletService.getBalance(currentUser)));
        System.out.println(ConsoleFormatter.line('=', 40));
    }

    private void printCategories() {
        System.out.println("Категории доходов: "
                + String.join(", ", stats.incomeByCategory(currentUser).keySet()));
        System.out.println("Категории расходов: "
                + String.join(", ", stats.expenseByCategory(currentUser).keySet()));
    }

    private void printWelcome() {
        System.out.println("=== Менеджер личных финансов ===");
        System.out.println("Введите help для списка команд.");
    }

    private void printHelp() {
        System.out.println("""
                Команды:
                  register <login> <password>        регистрация
                  login <login> <password>           вход
                  logout                             выход
                  income <category> <amount> [desc]  добавление дохода
                  expense <category> <amount> [desc] добавление расхода
                  budget <category> <limit>          установить бюджет
                  budget-remove <category>           удалить бюджет
                  categories                         показать категории
                  report                             отчёт
                  transfer <toLogin> <amount> [desc] перевод
                  sum <INCOME|EXPENSE> <cat1,cat2>   подсчет по категориям (через запятую)
                  export <filename.csv>              экспорт операций в CSV файл
                  exit | quit                        выход из приложения
                """);
    }
}