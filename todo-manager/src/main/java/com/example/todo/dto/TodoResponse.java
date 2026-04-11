package com.example.todo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoResponse {

    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer status;
    private String statusText;
    private LocalDateTime createTime;

    public static TodoResponse fromEntity(com.example.todo.entity.Todo todo) {
        TodoResponse response = new TodoResponse();
        response.setId(todo.getId());
        response.setUserId(todo.getUserId());
        response.setTitle(todo.getTitle());
        response.setContent(todo.getContent());
        response.setStatus(todo.getStatus());
        response.setStatusText(todo.isCompleted() ? "已完成" : "未完成");
        response.setCreateTime(todo.getCreateTime());
        return response;
    }

}
