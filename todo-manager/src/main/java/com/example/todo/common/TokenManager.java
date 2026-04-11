package com.example.todo.common;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenManager {

    private final Map<String, Long> tokenUserMap = new ConcurrentHashMap<>();

    public String generateToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenUserMap.put(token, userId);
        return token;
    }

    public Long getUserIdByToken(String token) {
        return tokenUserMap.get(token);
    }

    public boolean validateToken(String token) {
        return tokenUserMap.containsKey(token);
    }

    public void removeToken(String token) {
        tokenUserMap.remove(token);
    }

}
