package com.example.todo.service.impl;

import com.example.todo.common.BusinessException;
import com.example.todo.common.PageResult;
import com.example.todo.dto.TodoCreateRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.dto.TodoUpdateRequest;
import com.example.todo.entity.Todo;
import com.example.todo.mapper.TodoMapper;
import com.example.todo.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TodoServiceImpl implements TodoService {

    @Autowired
    private TodoMapper todoMapper;

    @Override
    public TodoResponse create(Long userId, TodoCreateRequest request) {
        Todo todo = new Todo();
        todo.setUserId(userId);
        todo.setTitle(request.getTitle());
        todo.setContent(request.getContent());
        todo.setStatus(Todo.STATUS_INCOMPLETE);
        Todo savedTodo = todoMapper.save(todo);
        return TodoResponse.fromEntity(savedTodo);
    }

    @Override
    public TodoResponse update(Long userId, TodoUpdateRequest request) {
        Todo existingTodo = todoMapper.findByIdAndUserId(request.getId(), userId);
        if (existingTodo == null) {
            throw new BusinessException("待办事项不存在或无权限访问");
        }
        existingTodo.setTitle(request.getTitle());
        existingTodo.setContent(request.getContent());
        Todo updatedTodo = todoMapper.save(existingTodo);
        return TodoResponse.fromEntity(updatedTodo);
    }

    @Override
    public void delete(Long userId, Long id) {
        Todo existingTodo = todoMapper.findByIdAndUserId(id, userId);
        if (existingTodo == null) {
            throw new BusinessException("待办事项不存在或无权限访问");
        }
        todoMapper.deleteById(id);
    }

    @Override
    public TodoResponse getById(Long userId, Long id) {
        Todo todo = todoMapper.findByIdAndUserId(id, userId);
        if (todo == null) {
            throw new BusinessException("待办事项不存在或无权限访问");
        }
        return TodoResponse.fromEntity(todo);
    }

    @Override
    public PageResult<TodoResponse> getByPage(Long userId, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        List<Todo> todos = todoMapper.findByUserIdAndPage(userId, pageNum, pageSize);
        long total = todoMapper.countByUserId(userId);
        List<TodoResponse> responses = todos.stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
        return PageResult.of(responses, total, pageNum, pageSize);
    }

    @Override
    public TodoResponse updateStatus(Long userId, Long id, Integer status) {
        Todo existingTodo = todoMapper.findByIdAndUserId(id, userId);
        if (existingTodo == null) {
            throw new BusinessException("待办事项不存在或无权限访问");
        }
        if (status != Todo.STATUS_INCOMPLETE && status != Todo.STATUS_COMPLETED) {
            throw new BusinessException("无效的状态值");
        }
        existingTodo.setStatus(status);
        Todo updatedTodo = todoMapper.save(existingTodo);
        return TodoResponse.fromEntity(updatedTodo);
    }

}
