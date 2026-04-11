package com.example.todo.service;

import com.example.todo.common.PageResult;
import com.example.todo.dto.TodoCreateRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.dto.TodoUpdateRequest;

public interface TodoService {

    TodoResponse create(TodoCreateRequest request);

    TodoResponse update(TodoUpdateRequest request);

    void delete(Long id);

    TodoResponse getById(Long id);

    PageResult<TodoResponse> getByPage(Integer pageNum, Integer pageSize);

    TodoResponse updateStatus(Long id, Integer status);

}
