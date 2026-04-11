package com.example.todo.common;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenManager {

    private final Map<String, Long> tokenToUserIdMap = new ConcurrentHashMap<>();
    private final Map<Long, String> userIdToTokenMap = new ConcurrentHashMap<>();

    public String createToken(Long userId) {
        String existingToken = userIdToTokenMap.get(userId);
        if (existingToken != null) {
            return existingToken;
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenToUserIdMap.put(token, userId);
        userIdToTokenMap.put(userId, token);
        return token;
    }

    public Long getUserIdByToken(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return tokenToUserIdMap.get(token);
    }

    public boolean validateToken(String token) {
        return token != null && !token.isEmpty() && tokenToUserIdMap.containsKey(token);
    }

    public void invalidateToken(String token) {
        Long userId = tokenToUserIdMap.remove(token);
        if (userId != null) {
            userIdToTokenMap.remove(userId);
        }
    }

    public void invalidateTokenByUserId(Long userId) {
        String token = userIdToTokenMap.remove(userId);
        if (token != null) {
            tokenToUserIdMap.remove(token);
        }
    }

}
