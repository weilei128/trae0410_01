package com.example.todo.service;

import com.example.todo.common.PageResult;
import com.example.todo.dto.TodoCreateRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.dto.TodoUpdateRequest;

public interface TodoService {

    TodoResponse create(Long userId, TodoCreateRequest request);

    TodoResponse update(Long userId, TodoUpdateRequest request);

    void delete(Long userId, Long id);

    TodoResponse getById(Long userId, Long id);

    PageResult<TodoResponse> getByPage(Long userId, Integer pageNum, Integer pageSize);

    TodoResponse updateStatus(Long userId, Long id, Integer status);

}
