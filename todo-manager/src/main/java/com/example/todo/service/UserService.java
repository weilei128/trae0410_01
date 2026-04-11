package com.example.todo.service;

import com.example.todo.dto.LoginResponse;
import com.example.todo.dto.UserLoginRequest;
import com.example.todo.dto.UserRegisterRequest;
import com.example.todo.dto.UserResponse;

public interface UserService {

    UserResponse register(UserRegisterRequest request);

    LoginResponse login(UserLoginRequest request);

    UserResponse getByUsername(String username);

    Long getUserIdByToken(String token);

}
