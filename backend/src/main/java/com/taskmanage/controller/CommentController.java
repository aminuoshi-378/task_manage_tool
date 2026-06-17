package com.taskmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskmanage.dto.Result;
import com.taskmanage.entity.Comment;
import com.taskmanage.mapper.CommentMapper;
import com.taskmanage.vo.CommentRequest;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/comment")
@CrossOrigin
public class CommentController {

    private final CommentMapper commentMapper;

    public CommentController(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    @GetMapping("/task/{taskId}")
    public Result<java.util.List<Comment>> getByTaskId(@PathVariable Long taskId) {
        java.util.List<Comment> comments = commentMapper.selectByTaskIdWithUser(taskId);
        return Result.success(comments);
    }

    @GetMapping("/{id}")
    public Result<Comment> getById(@PathVariable Long id) {
        return Result.success(commentMapper.selectById(id));
    }

    @PostMapping("/create")
    public Result<Comment> create(@RequestBody CommentRequest request, HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        String username = (String) httpRequest.getAttribute("username");

        Comment comment = new Comment();
        comment.setTaskId(request.getTaskId());
        comment.setUserId(currentUserId);
        comment.setContent(request.getContent());

        commentMapper.insert(comment);

        comment.setUserName(username);
        return Result.success("评论成功", comment);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");

        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            return Result.error("评论不存在");
        }

        if (!comment.getUserId().equals(currentUserId)) {
            return Result.error("无权删除该评论");
        }

        int result = commentMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}