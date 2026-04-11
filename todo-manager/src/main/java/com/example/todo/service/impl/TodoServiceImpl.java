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
    public TodoResponse create(TodoCreateRequest request) {
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setContent(request.getContent());
        todo.setStatus(Todo.STATUS_INCOMPLETE);
        Todo savedTodo = todoMapper.save(todo);
        return TodoResponse.fromEntity(savedTodo);
    }

    @Override
    public TodoResponse update(TodoUpdateRequest request) {
        Todo existingTodo = todoMapper.findById(request.getId());
        if (existingTodo == null) {
            throw new BusinessException("待办事项不存在");
        }
        existingTodo.setTitle(request.getTitle());
        existingTodo.setContent(request.getContent());
        Todo updatedTodo = todoMapper.save(existingTodo);
        return TodoResponse.fromEntity(updatedTodo);
    }

    @Override
    public void delete(Long id) {
        Todo existingTodo = todoMapper.findById(id);
        if (existingTodo == null) {
            throw new BusinessException("待办事项不存在");
        }
        todoMapper.deleteById(id);
    }

    @Override
    public TodoResponse getById(Long id) {
        Todo todo = todoMapper.findById(id);
        if (todo == null) {
            throw new BusinessException("待办事项不存在");
        }
        return TodoResponse.fromEntity(todo);
    }

    @Override
    public PageResult<TodoResponse> getByPage(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        List<Todo> todos = todoMapper.findByPage(pageNum, pageSize);
        long total = todoMapper.count();
        List<TodoResponse> responses = todos.stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
        return PageResult.of(responses, total, pageNum, pageSize);
    }

    @Override
    public TodoResponse updateStatus(Long id, Integer status) {
        Todo existingTodo = todoMapper.findById(id);
        if (existingTodo == null) {
            throw new BusinessException("待办事项不存在");
        }
        if (status != Todo.STATUS_INCOMPLETE && status != Todo.STATUS_COMPLETED) {
            throw new BusinessException("无效的状态值");
        }
        existingTodo.setStatus(status);
        Todo updatedTodo = todoMapper.save(existingTodo);
        return TodoResponse.fromEntity(updatedTodo);
    }

}
