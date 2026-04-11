package com.example.todo.service;

import com.example.todo.dto.UserLoginRequest;
import com.example.todo.dto.UserLoginResponse;
import com.example.todo.dto.UserRegisterRequest;

public interface UserService {

    void register(UserRegisterRequest request);

    UserLoginResponse login(UserLoginRequest request);

}
