package com.promo.finance.core.service;

import com.promo.finance.core.exception.AuthException;
import com.promo.finance.core.model.User;
import com.promo.finance.core.model.Wallet;
import com.promo.finance.core.repository.UserRepository;
import com.promo.finance.core.repository.WalletRepository;
import com.promo.finance.infra.storage.Storage;

import java.util.Optional;

public class AuthService {
    private final UserRepository users;
    private final WalletRepository wallets;
    private final Storage storage;

    public AuthService(UserRepository users, WalletRepository wallets, Storage storage) {
        this.users = users;
        this.wallets = wallets;
        this.storage = storage;
    }

    public User register(String login, String password) {
        if (login == null || login.isBlank())
            throw new AuthException("Логин не может быть пустым");
        if (password == null || password.length() < 4)
            throw new AuthException("Пароль должен содержать минимум 4 символа");
        if (users.findByLogin(login).isPresent())
            throw new AuthException("Пользователь с таким логином уже существует");

        User u = new User(login, hash(password));
        users.save(u);
        Wallet w = new Wallet(login);
        wallets.save(w);
        // Сохраняем кошелек сразу при регистрации, чтобы файл создался
        storage.saveWallet(w);
        return u;
    }

    public User login(String login, String password) {
        // Если пользователя нет в памяти (после перезапуска), но есть файл на диске
        if (users.findByLogin(login).isEmpty()) {
            Optional<Wallet> savedWallet = storage.loadWallet(login);
            if (savedWallet.isPresent()) {
                User restored = new User(login, hash(password));
                users.save(restored);
                wallets.save(savedWallet.get());
                return restored;
            }
            throw new AuthException("Пользователь не найден");
        }

        // Если пользователь в памяти, проверяем пароль
        User u = users.findByLogin(login).get();
        if (!u.getPasswordHash().equals(hash(password)))
            throw new AuthException("Неверный пароль");

        storage.loadWallet(u.getLogin()).ifPresent(wallets::save);
        return u;
    }

    public void logout(String login) {
        wallets.findByOwner(login).ifPresent(storage::saveWallet);
    }

    private String hash(String pwd) {
        return Integer.toHexString(pwd.hashCode());
    }
}