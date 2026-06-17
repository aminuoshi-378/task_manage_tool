package com.taskmanage.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CommentRequest {
    private Long id;

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotBlank(message = "评论内容不能为空")
    private String content;
}