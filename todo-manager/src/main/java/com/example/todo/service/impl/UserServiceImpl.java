package com.example.todo.service.impl;

import com.example.todo.common.BusinessException;
import com.example.todo.dto.LoginResponse;
import com.example.todo.dto.UserRegisterRequest;
import com.example.todo.dto.UserLoginRequest;
import com.example.todo.dto.UserResponse;
import com.example.todo.entity.User;
import com.example.todo.mapper.UserMapper;
import com.example.todo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    // 内存存储token与用户的映射关系
    private final Map<String, Long> tokenUserMap = new ConcurrentHashMap<>();
    private final Map<Long, String> userTokenMap = new ConcurrentHashMap<>();

    @Override
    public UserResponse register(UserRegisterRequest request) {
        // 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        User savedUser = userMapper.save(user);
        return UserResponse.fromEntity(savedUser);
    }

    @Override
    public LoginResponse login(UserLoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!user.getPassword().equals(request.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 如果用户已有token，先移除旧的
        String oldToken = userTokenMap.get(user.getId());
        if (oldToken != null) {
            tokenUserMap.remove(oldToken);
        }

        // 生成新token
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenUserMap.put(token, user.getId());
        userTokenMap.put(user.getId(), token);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUser(UserResponse.fromEntity(user));
        return response;
    }

    @Override
    public UserResponse getCurrentUser(String token) {
        Long userId = tokenUserMap.get(token);
        if (userId == null) {
            return null;
        }
        User user = userMapper.findById(userId);
        return UserResponse.fromEntity(user);
    }

    public Long getUserIdByToken(String token) {
        return tokenUserMap.get(token);
    }

    public boolean validateToken(String token) {
        return token != null && tokenUserMap.containsKey(token);
    }

}
