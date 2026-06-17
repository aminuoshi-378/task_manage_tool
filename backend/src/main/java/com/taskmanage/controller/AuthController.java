package com.taskmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskmanage.config.JwtConfig;
import com.taskmanage.dto.Result;
import com.taskmanage.entity.Member;
import com.taskmanage.mapper.MemberMapper;
import com.taskmanage.utils.PasswordUtil;
import com.taskmanage.vo.LoginRequest;
import com.taskmanage.vo.LoginResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin
public class AuthController {

    private final MemberMapper memberMapper;
    private final JwtConfig jwtConfig;

    public AuthController(MemberMapper memberMapper, JwtConfig jwtConfig) {
        this.memberMapper = memberMapper;
        this.jwtConfig = jwtConfig;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getUsername, request.getUsername());

        Member member = memberMapper.selectOne(wrapper);

        if (member == null) {
            return Result.error("用户不存在");
        }

        if (member.getStatus() == 0) {
            return Result.error("用户已被禁用");
        }

        if (!PasswordUtil.matches(request.getPassword(), member.getPassword())) {
            return Result.error("密码错误");
        }

        String token = jwtConfig.generateToken(member.getId(), member.getUsername());

        LoginResponse response = new LoginResponse(
                token,
                member.getId(),
                member.getUsername(),
                member.getEmail(),
                member.getAvatar()
        );

        return Result.success("登录成功", response);
    }
}