package com.example.todo.service.impl;

import com.example.todo.common.BusinessException;
import com.example.todo.common.TokenManager;
import com.example.todo.dto.UserLoginRequest;
import com.example.todo.dto.UserLoginResponse;
import com.example.todo.dto.UserRegisterRequest;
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
    public void register(UserRegisterRequest request) {
        User existingUser = userMapper.findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        userMapper.save(user);
    }

    @Override
    public UserLoginResponse login(UserLoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!user.getPassword().equals(request.getPassword())) {
            throw new BusinessException("密码错误");
        }

        String token = tokenManager.generateToken(user.getId());
        return new UserLoginResponse(user.getId(), user.getUsername(), token);
    }

}
