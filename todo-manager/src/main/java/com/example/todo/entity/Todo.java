package com.example.todo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Todo {

    private Long id;

    private String title;

    private String content;

    private Integer status;

    private LocalDateTime createTime;

    private Long userId;

    public static final int STATUS_INCOMPLETE = 0;
    public static final int STATUS_COMPLETED = 1;

    public boolean isCompleted() {
        return STATUS_COMPLETED == this.status;
    }

}
