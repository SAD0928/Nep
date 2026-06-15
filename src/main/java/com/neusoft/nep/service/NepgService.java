package com.neusoft.nep.service;

import com.github.pagehelper.PageHelper;
import com.neusoft.nep.common.PageResult;
import com.neusoft.nep.entity.*;
import com.neusoft.nep.mapper.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class NepgService {

    @Resource
    private NepgUserMapper nepgUserMapper;
    @Resource
    private TaskAssignmentMapper assignmentMapper;
    @Resource
    private SupervisionReportMapper reportMapper;
    @Resource
    private AqiMeasurementMapper measurementMapper;
    @Resource
    private GridRegionMapper gridRegionMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

    public NepgUser login(String employeeCode, String password) {
        if (nepgUserMapper.countAll() == 0) {
            for (String[] info : com.neusoft.nep.config.DataInitializer.GRID_USER_INFO) {
                GridRegion gr = gridRegionMapper.selectByProvinceAndCity(info[3], info[4]);
                insertGridUser(info[0], info[1], info[2], gr != null ? gr.getId() : 1);
            }
            System.out.println("[NEP] NepgService 兜底创建网格员: 35 名 / grid123");
        }
        NepgUser user = nepgUserMapper.selectByEmployeeCode(employeeCode);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("工号或密码错误");
        }
        return user;
    }

    private void insertGridUser(String code, String name, String phone, int gridId) {
        NepgUser u = new NepgUser();
        u.setEmployeeCode(code);
        u.setPassword(passwordEncoder.encode("grid123"));
        u.setRealName(name);
        u.setPhone(phone);
        u.setGridId(gridId);
        u.setIsWorking(1);
        u.setStatus(1);
        u.setCreateTime(LocalDateTime.now());
        nepgUserMapper.insert(u);
    }

    public PageResult<Map<String, Object>> getMyTasks(Integer gridUserId, int page, int size) {
        PageHelper.startPage(page, size);
        List<TaskAssignment> tasks = assignmentMapper.selectByGridUserId(gridUserId);
        // PageHelper wraps the list; we need to iterate and convert
        List<Map<String, Object>> records = new ArrayList<>();
        for (TaskAssignment task : tasks) {
            Map<String, Object> map = new HashMap<>();
            map.put("assignment", task);
            SupervisionReport report = reportMapper.selectById(task.getReportId());
            map.put("report", report);
            AqiMeasurement measurement = measurementMapper.selectByAssignmentId(task.getId());
            map.put("measurement", measurement);
            records.add(map);
        }
        // Wrap the original list to preserve PageHelper pagination info
        com.github.pagehelper.Page<TaskAssignment> originalPage = (com.github.pagehelper.Page<TaskAssignment>) tasks;
        PageResult<Map<String, Object>> result = new PageResult<>();
        result.setTotal(originalPage.getTotal());
        result.setPage(originalPage.getPageNum());
        result.setSize(originalPage.getPageSize());
        result.setRecords(records);
        return result;
    }

    public Map<String, Object> getTaskDetail(Integer taskId) {
        TaskAssignment task = assignmentMapper.selectById(taskId);
        if (task == null) return null;
        Map<String, Object> map = new HashMap<>();
        map.put("assignment", task);
        SupervisionReport report = reportMapper.selectById(task.getReportId());
        map.put("report", report);
        AqiMeasurement measurement = measurementMapper.selectByAssignmentId(taskId);
        map.put("measurement", measurement);
        return map;
    }

    @Transactional
    public void submitMeasurement(AqiMeasurement measurement) {
        TaskAssignment task = assignmentMapper.selectById(measurement.getAssignmentId());
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        AqiMeasurement exist = measurementMapper.selectByAssignmentId(measurement.getAssignmentId());
        if (exist != null) {
            throw new RuntimeException("该任务已提交实测数据");
        }
        int aqiLevel = Math.max(
            Math.max(measurement.getPm25Level(), measurement.getSo2Level()),
            measurement.getCoLevel()
        );
        measurement.setAqiLevel(aqiLevel);
        measurement.setMeasureTime(LocalDateTime.now());
        measurement.setCreateTime(LocalDateTime.now());
        measurementMapper.insert(measurement);

        SupervisionReport report = reportMapper.selectById(task.getReportId());
        report.setStatus(2);
        reportMapper.updateById(report);
    }
}
