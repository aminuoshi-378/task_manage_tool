package com.taskmanage.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class TaskRequest {
    private Long id;

    @NotBlank(message = "任务标题不能为空")
    private String title;

    private String description;

    @NotBlank(message = "任务状态不能为空")
    private String status;

    private String priority;

    private Long assigneeId;

    private String startDate;

    private String dueDate;
}