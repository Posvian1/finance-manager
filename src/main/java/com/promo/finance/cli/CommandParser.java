package com.promo.finance.cli;

import java.util.ArrayList;
import java.util.List;

public class CommandParser {

    public static class Parsed {
        public final String name;
        public final List<String> args;

        public Parsed(String name, List<String> args) {
            this.name = name;
            this.args = args;
        }
    }

    public static Parsed parse(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') inQuotes = !inQuotes;
            else if (Character.isWhitespace(c) && !inQuotes) {
                if (cur.length() > 0) {
                    tokens.add(cur.toString());
                    cur.setLength(0);
                }
            } else cur.append(c);
        }
        if (cur.length() > 0) tokens.add(cur.toString());
        if (tokens.isEmpty()) return new Parsed("", List.of());
        return new Parsed(tokens.get(0).toLowerCase(), tokens.subList(1, tokens.size()));
    }
}