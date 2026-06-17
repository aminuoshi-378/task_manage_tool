package com.taskmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskmanage.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    List<Task> selectListWithNames();

    List<Task> selectPageWithNames(
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("assigneeId") Long assigneeId,
            @Param("keyword") String keyword);
}