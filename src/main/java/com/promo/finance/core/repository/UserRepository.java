package com.promo.finance.core.repository;

import com.promo.finance.core.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserRepository {
    private final Map<String, User> users = new HashMap<>();

    public void save(User u) { users.put(u.getLogin(), u); }

    public Optional<User> findByLogin(String login) {
        return Optional.ofNullable(users.get(login));
    }
}