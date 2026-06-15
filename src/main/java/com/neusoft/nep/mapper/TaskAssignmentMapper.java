package com.neusoft.nep.mapper;

import com.neusoft.nep.entity.TaskAssignment;
import java.util.List;

public interface TaskAssignmentMapper {
    int insert(TaskAssignment taskAssignment);
    TaskAssignment selectById(Integer id);
    List<TaskAssignment> selectAll();
    long countAll();
    List<TaskAssignment> selectByGridUserId(Integer gridUserId);
    TaskAssignment selectByReportId(Integer reportId);
    long countByReportId(Integer reportId);
    int updateById(TaskAssignment taskAssignment);
    int deleteById(Integer id);
}
