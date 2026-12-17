package com.promo.finance;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public class HttpApiServer {

    private static final Map<String, Double> INCOME = new ConcurrentHashMap<>();
    private static final Map<String, Double> EXPENSE = new ConcurrentHashMap<>();
    private static HttpServer server;

    public static void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.setExecutor(Executors.newFixedThreadPool(4));

        server.createContext("/health", ex -> respond(ex, 200, "OK", "text/plain"));
        server.createContext("/income", HttpApiServer::handleIncome);
        server.createContext("/expense", HttpApiServer::handleExpense);
        server.createContext("/report", HttpApiServer::handleReport);
        server.createContext("/reset", ex -> {
            INCOME.clear();
            EXPENSE.clear();
            respond(ex, 200, "{\"status\":\"reset\"}", "application/json");
        });

        server.start();
        System.out.println("HTTP API started on port " + port);
    }

    public static void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static void handleIncome(HttpExchange ex) throws IOException {
        Map<String, String> p = queryParams(ex);
        String category = p.getOrDefault("category", "other");
        double amount = parseAmount(p.get("amount"));
        if (amount < 0) {
            respond(ex, 400, "{\"error\":\"invalid amount\"}", "application/json");
            return;
        }
        INCOME.merge(category, amount, Double::sum);
        respond(ex, 200, "{\"status\":\"ok\",\"category\":\"" + category + "\",\"amount\":" + amount + "}", "application/json");
    }

    private static void handleExpense(HttpExchange ex) throws IOException {
        Map<String, String> p = queryParams(ex);
        String category = p.getOrDefault("category", "other");
        double amount = parseAmount(p.get("amount"));
        if (amount < 0) {
            respond(ex, 400, "{\"error\":\"invalid amount\"}", "application/json");
            return;
        }
        EXPENSE.merge(category, amount, Double::sum);
        respond(ex, 200, "{\"status\":\"ok\",\"category\":\"" + category + "\",\"amount\":" + amount + "}", "application/json");
    }

    private static void handleReport(HttpExchange ex) throws IOException {
        double totalIncome = INCOME.values().stream().mapToDouble(Double::doubleValue).sum();
        double totalExpense = EXPENSE.values().stream().mapToDouble(Double::doubleValue).sum();
        double balance = totalIncome - totalExpense;

        String json = "{\n" +
                "  \"totalIncome\": " + totalIncome + ",\n" +
                "  \"totalExpense\": " + totalExpense + ",\n" +
                "  \"balance\": " + balance + ",\n" +
                "  \"incomeByCategory\": " + mapToJson(INCOME) + ",\n" +
                "  \"expenseByCategory\": " + mapToJson(EXPENSE) + "\n" +
                "}";
        respond(ex, 200, json, "application/json");
    }

    private static double parseAmount(String raw) {
        try {
            return Double.parseDouble(raw == null ? "0" : raw);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String mapToJson(Map<String, Double> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Double> e : map.entrySet()) {
            if (!first) sb.append(",");
            sb.append("\"").append(e.getKey()).append("\":").append(e.getValue());
            first = false;
        }
        return sb.append("}").toString();
    }

    private static Map<String, String> queryParams(HttpExchange ex) {
        Map<String, String> res = new HashMap<>();
        String query = ex.getRequestURI().getQuery();
        if (query == null || query.isEmpty()) return res;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                res.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return res;
    }

    private static void respond(HttpExchange ex, int code, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", contentType + "; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}