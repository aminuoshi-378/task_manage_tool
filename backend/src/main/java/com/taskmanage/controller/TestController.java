package com.taskmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskmanage.dto.Result;
import com.taskmanage.entity.Member;
import com.taskmanage.mapper.MemberMapper;
import com.taskmanage.utils.PasswordUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
@CrossOrigin
public class TestController {

    private final MemberMapper memberMapper;

    public TestController(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }

    @PostMapping("/generate-password")
    public Result<Map<String, String>> generatePassword(@RequestBody Map<String, String> request) {
        String rawPassword = request.get("password");
        String encodedPassword = PasswordUtil.encode(rawPassword);

        Map<String, String> result = new HashMap<>();
        result.put("rawPassword", rawPassword);
        result.put("encodedPassword", encodedPassword);

        return Result.success("密码加密成功", result);
    }

    @PostMapping("/register-admin")
    public Result<Member> registerAdmin(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String email = request.get("email");

        if (username == null || username.isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }

        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getUsername, username);
        if (memberMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已存在");
        }

        Member member = new Member();
        member.setUsername(username);
        member.setPassword(PasswordUtil.encode(password));
        member.setEmail(email);
        member.setStatus(1);

        memberMapper.insert(member);
        member.setPassword(null);

        return Result.success("管理员创建成功", member);
    }

    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String newPassword = request.get("newPassword");

        if (username == null || username.isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            return Result.error("新密码不能为空");
        }

        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getUsername, username);
        Member member = memberMapper.selectOne(wrapper);

        if (member == null) {
            return Result.error("用户不存在");
        }

        member.setPassword(PasswordUtil.encode(newPassword));
        memberMapper.updateById(member);

        return Result.success("密码重置成功", null);
    }
}