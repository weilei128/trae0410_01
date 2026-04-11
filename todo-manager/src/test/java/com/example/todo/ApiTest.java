package com.example.todo;

import com.example.todo.entity.User;
import com.example.todo.mapper.UserMapper;
import com.example.todo.common.TokenManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ApiTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TokenManager tokenManager;

    @Test
    public void testUserRegistration() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("123456");
        User saved = userMapper.save(user);
        System.out.println("用户注册成功: ID=" + saved.getId() + ", username=" + saved.getUsername());
        assert saved.getId() != null;
    }

    @Test
    public void testTokenGeneration() {
        String token = tokenManager.generateToken(1L);
        System.out.println("生成Token: " + token);
        assert token != null && !token.isEmpty();
        
        Long userId = tokenManager.getUserIdByToken(token);
        System.out.println("Token对应用户ID: " + userId);
        assert userId.equals(1L);
        
        boolean isValid = tokenManager.validateToken(token);
        System.out.println("Token验证结果: " + isValid);
        assert isValid;
    }

    @Test
    public void testFindUserByUsername() {
        User user = userMapper.findByUsername("testuser");
        if (user != null) {
            System.out.println("查询到用户: " + user.getUsername());
        } else {
            System.out.println("用户不存在，这是首次运行测试");
        }
    }
}
