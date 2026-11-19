package com.promo.finance.cli;

public final class ConsoleFormatter {
    private ConsoleFormatter() {}

    public static String money(double v) {
        return String.format("%.2f", v);
    }

    public static String line(char c, int n) {
        return String.valueOf(c).repeat(Math.max(0, n));
    }
}