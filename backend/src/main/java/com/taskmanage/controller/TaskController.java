package com.taskmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskmanage.dto.Result;
import com.taskmanage.entity.Task;
import com.taskmanage.mapper.TaskMapper;
import com.taskmanage.vo.TaskRequest;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/task")
@CrossOrigin
public class TaskController {

    private final TaskMapper taskMapper;

    public TaskController(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    @GetMapping("/list")
    public Result<Page<Task>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String keyword) {

        Page<Task> page = new Page<>(current, size);
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Task::getStatus, status);
        }
        if (priority != null && !priority.isEmpty()) {
            wrapper.eq(Task::getPriority, priority);
        }
        if (assigneeId != null) {
            wrapper.eq(Task::getAssigneeId, assigneeId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Task::getTitle, keyword);
        }

        wrapper.orderByDesc(Task::getCreateTime);

        // 分页查询，带用户名
        List<Task> records = taskMapper.selectPageWithNames(
                (int) ((page.getCurrent() - 1) * page.getSize()),
                (int) page.getSize(),
                status,
                priority,
                assigneeId,
                keyword
        );

        // 获取总数（应用相同过滤条件）
        Page<Task> filteredPage = new Page<>(1, Integer.MAX_VALUE);
        wrapper.last("LIMIT " + Integer.MAX_VALUE);
        List<Task> filteredRecords = taskMapper.selectList(wrapper);
        page.setRecords(records);
        page.setTotal(filteredRecords.size());

        return Result.success(page);
    }

    @GetMapping("/kanban")
    public Result<java.util.Map<String, java.util.List<Task>>> kanban(
            @RequestParam(required = false) String date,
            HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");

        java.util.List<Task> tasks = taskMapper.selectListWithNames();

        if (date != null && !date.isEmpty()) {
            LocalDate targetDate = LocalDate.parse(date);
            tasks.removeIf(task -> {
                LocalDate taskDate = task.getDueDate();
                return taskDate == null || !taskDate.equals(targetDate);
            });
        }

        java.util.Map<String, java.util.List<Task>> kanbanData = new java.util.LinkedHashMap<>();
        kanbanData.put("TODO", new java.util.ArrayList<>());
        kanbanData.put("IN_PROGRESS", new java.util.ArrayList<>());
        kanbanData.put("DONE", new java.util.ArrayList<>());

        for (Task task : tasks) {
            String status = task.getStatus();
            kanbanData.getOrDefault(status, new java.util.ArrayList<>()).add(task);
        }

        return Result.success(kanbanData);
    }

    @GetMapping("/{id}")
    public Result<Task> getById(@PathVariable Long id) {
        return Result.success(taskMapper.selectById(id));
    }

    @PostMapping("/create")
    public Result<Task> create(@RequestBody TaskRequest request, HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority() != null ? request.getPriority() : "MEDIUM");
        task.setAssigneeId(request.getAssigneeId());
        task.setCreatorId(currentUserId);

        if (request.getStartDate() != null && !request.getStartDate().isEmpty()) {
            task.setStartDate(LocalDate.parse(request.getStartDate()));
        }
        if (request.getDueDate() != null && !request.getDueDate().isEmpty()) {
            task.setDueDate(LocalDate.parse(request.getDueDate()));
        }

        taskMapper.insert(task);
        return Result.success("创建成功", task);
    }

    @PutMapping("/update")
    public Result<Task> update(@RequestBody TaskRequest request) {
        Task task = taskMapper.selectById(request.getId());
        if (task == null) {
            return Result.error("任务不存在");
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setAssigneeId(request.getAssigneeId());

        if (request.getStartDate() != null && !request.getStartDate().isEmpty()) {
            task.setStartDate(LocalDate.parse(request.getStartDate()));
        }
        if (request.getDueDate() != null && !request.getDueDate().isEmpty()) {
            task.setDueDate(LocalDate.parse(request.getDueDate()));
        }

        taskMapper.updateById(task);
        return Result.success("更新成功", task);
    }

    @PutMapping("/status/{id}")
    public Result<Task> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }

        task.setStatus(status);
        taskMapper.updateById(task);
        return Result.success("状态更新成功", task);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        int result = taskMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}