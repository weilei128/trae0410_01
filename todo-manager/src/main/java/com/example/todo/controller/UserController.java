package com.example.todo.controller;

import com.example.todo.common.Result;
import com.example.todo.dto.UserLoginRequest;
import com.example.todo.dto.UserLoginResponse;
import com.example.todo.dto.UserRegisterRequest;
import com.example.todo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody UserRegisterRequest request) {
        userService.register(request);
        return Result.success("注册成功", null);
    }

    @PostMapping("/login")
    public Result<UserLoginResponse> login(@Validated @RequestBody UserLoginRequest request) {
        UserLoginResponse response = userService.login(request);
        return Result.success("登录成功", response);
    }

}
