package com.taskmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskmanage.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.*, m.username as userName " +
            "FROM comment c " +
            "LEFT JOIN member m ON c.user_id = m.id " +
            "WHERE c.task_id = #{taskId} AND c.deleted = 0 " +
            "ORDER BY c.create_time ASC")
    List<Comment> selectByTaskIdWithUser(Long taskId);
}