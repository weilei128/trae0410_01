package com.example.todo.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class TodoUpdateRequest {

    private Long id;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

}
