package com.example.todo.service.impl;

import com.example.todo.common.BusinessException;
import com.example.todo.common.TokenManager;
import com.example.todo.dto.LoginResponse;
import com.example.todo.dto.UserLoginRequest;
import com.example.todo.dto.UserRegisterRequest;
import com.example.todo.dto.UserResponse;
import com.example.todo.entity.User;
import com.example.todo.mapper.UserMapper;
import com.example.todo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TokenManager tokenManager;

    @Override
    public UserResponse register(UserRegisterRequest request) {
        if (userMapper.existsByUsername(request.getUsername())) {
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
        String token = tokenManager.createToken(user.getId());
        UserResponse userResponse = UserResponse.fromEntity(user);
        return new LoginResponse(token, userResponse);
    }

    @Override
    public UserResponse getByUsername(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null;
        }
        return UserResponse.fromEntity(user);
    }

    @Override
    public Long getUserIdByToken(String token) {
        return tokenManager.getUserIdByToken(token);
    }

}
