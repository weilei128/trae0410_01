package com.example.todo.controller;

import com.example.todo.common.AuthInterceptor;
import com.example.todo.common.PageResult;
import com.example.todo.common.Result;
import com.example.todo.dto.TodoCreateRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.dto.TodoUpdateRequest;
import com.example.todo.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    @Autowired
    private TodoService todoService;

    @PostMapping
    public Result<TodoResponse> create(HttpServletRequest request, @Validated @RequestBody TodoCreateRequest todoRequest) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
        TodoResponse response = todoService.create(userId, todoRequest);
        return Result.success("创建成功", response);
    }

    @PutMapping("/{id}")
    public Result<TodoResponse> update(HttpServletRequest request, @PathVariable Long id, @Validated @RequestBody TodoUpdateRequest todoRequest) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
        todoRequest.setId(id);
        TodoResponse response = todoService.update(userId, todoRequest);
        return Result.success("修改成功", response);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
        todoService.delete(userId, id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/{id}")
    public Result<TodoResponse> getById(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
        TodoResponse response = todoService.getById(userId, id);
        return Result.success(response);
    }

    @GetMapping
    public Result<PageResult<TodoResponse>> getByPage(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
        PageResult<TodoResponse> result = todoService.getByPage(userId, pageNum, pageSize);
        return Result.success(result);
    }

    @PatchMapping("/{id}/status")
    public Result<TodoResponse> updateStatus(HttpServletRequest request, @PathVariable Long id, @RequestParam Integer status) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.USER_ID_ATTRIBUTE);
        TodoResponse response = todoService.updateStatus(userId, id, status);
        return Result.success("状态更新成功", response);
    }

}
