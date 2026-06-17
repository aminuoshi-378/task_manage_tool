package com.taskmanage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskmanage.dto.Result;
import com.taskmanage.entity.Member;
import com.taskmanage.mapper.MemberMapper;
import com.taskmanage.utils.PasswordUtil;
import com.taskmanage.vo.MemberRequest;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/member")
@CrossOrigin
public class MemberController {

    private final MemberMapper memberMapper;

    public MemberController(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }

    @GetMapping("/list")
    public Result<Page<Member>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role) {

        Page<Member> page = new Page<>(current, size);
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Member::getUsername, keyword)
                    .or()
                    .like(Member::getEmail, keyword)
                    .or()
                    .like(Member::getPhone, keyword));
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq(Member::getRole, role);
        }

        wrapper.orderByDesc(Member::getCreateTime);
        Page<Member> result = memberMapper.selectPage(page, wrapper);

        result.getRecords().forEach(m -> m.setPassword(null));
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        Member member = memberMapper.selectById(id);
        if (member != null) {
            member.setPassword(null);
        }
        return Result.success(member);
    }

    @PostMapping("/create")
    public Result<Member> create(@RequestBody MemberRequest request) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getUsername, request.getUsername());
        if (memberMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已存在");
        }

        Member member = new Member();
        member.setUsername(request.getUsername());
        member.setPassword(PasswordUtil.encode(request.getPassword()));
        member.setEmail(request.getEmail());
        member.setPhone(request.getPhone());
        member.setAvatar(request.getAvatar());
        member.setStatus(request.getStatus() != null ? request.getStatus() : 1);

        memberMapper.insert(member);
        member.setPassword(null);
        return Result.success("创建成功", member);
    }

    @PutMapping("/update")
    public Result<Member> update(@RequestBody MemberRequest request, HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");

        Member member = memberMapper.selectById(request.getId());
        if (member == null) {
            return Result.error("成员不存在");
        }

        if (!member.getUsername().equals(request.getUsername())) {
            LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Member::getUsername, request.getUsername());
            wrapper.ne(Member::getId, request.getId());
            if (memberMapper.selectCount(wrapper) > 0) {
                return Result.error("用户名已存在");
            }
        }

        member.setUsername(request.getUsername());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            member.setPassword(PasswordUtil.encode(request.getPassword()));
        }
        member.setEmail(request.getEmail());
        member.setPhone(request.getPhone());
        member.setAvatar(request.getAvatar());
        member.setRole(request.getRole());
        member.setStatus(request.getStatus());

        memberMapper.updateById(member);
        member.setPassword(null);
        return Result.success("更新成功", member);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        int result = memberMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}