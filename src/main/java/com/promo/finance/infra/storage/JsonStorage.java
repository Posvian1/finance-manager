package com.promo.finance.infra.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.promo.finance.core.model.Wallet;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

public class JsonStorage implements Storage {
    private final File dir;
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public JsonStorage(String directory) {
        this.dir = new File(directory);
        if (!dir.exists()) dir.mkdirs();
    }

    @Override
    public void saveWallet(Wallet wallet) {
        try {
            File f = new File(dir, wallet.getOwnerLogin() + ".json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(f, wallet);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    @Override
    public Optional<Wallet> loadWallet(String login) {
        File f = new File(dir, login + ".json");
        if (!f.exists()) return Optional.empty();
        try {
            return Optional.of(mapper.readValue(f, Wallet.class));
        } catch (IOException e) {
            System.err.println("Ошибка загрузки: " + e.getMessage());
            return Optional.empty();
        }
    }
}