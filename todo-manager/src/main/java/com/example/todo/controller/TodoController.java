package com.example.todo.controller;

import com.example.todo.common.PageResult;
import com.example.todo.common.Result;
import com.example.todo.dto.TodoCreateRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.dto.TodoUpdateRequest;
import com.example.todo.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    @Autowired
    private TodoService todoService;

    @PostMapping
    public Result<TodoResponse> create(@Validated @RequestBody TodoCreateRequest request) {
        TodoResponse response = todoService.create(request);
        return Result.success("创建成功", response);
    }

    @PutMapping("/{id}")
    public Result<TodoResponse> update(@PathVariable Long id, @Validated @RequestBody TodoUpdateRequest request) {
        request.setId(id);
        TodoResponse response = todoService.update(request);
        return Result.success("修改成功", response);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        todoService.delete(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/{id}")
    public Result<TodoResponse> getById(@PathVariable Long id) {
        TodoResponse response = todoService.getById(id);
        return Result.success(response);
    }

    @GetMapping
    public Result<PageResult<TodoResponse>> getByPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<TodoResponse> result = todoService.getByPage(pageNum, pageSize);
        return Result.success(result);
    }

    @PatchMapping("/{id}/status")
    public Result<TodoResponse> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        TodoResponse response = todoService.updateStatus(id, status);
        return Result.success("状态更新成功", response);
    }

}
