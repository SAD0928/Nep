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
import java.util.stream.Collectors;

@Service
public class NepmService {

    @Resource
    private NepmUserMapper nepmUserMapper;
    @Resource
    private SupervisionReportMapper reportMapper;
    @Resource
    private TaskAssignmentMapper assignmentMapper;
    @Resource
    private AqiMeasurementMapper measurementMapper;
    @Resource
    private NepgUserMapper nepgUserMapper;
    @Resource
    private GridRegionMapper gridRegionMapper;
    @Resource
    private PasswordEncoder passwordEncoder;

    public NepmUser login(String employeeCode, String password) {
        if (nepmUserMapper.countAll() == 0) {
            NepmUser admin = new NepmUser();
            admin.setEmployeeCode("ADMIN001");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRealName("张管理");
            admin.setStatus(1);
            admin.setCreateTime(LocalDateTime.now());
            nepmUserMapper.insert(admin);
            System.out.println("[NEP] NepmService 兜底创建管理员: ADMIN001 / admin123");
        }
        NepmUser user = nepmUserMapper.selectByEmployeeCode(employeeCode);
        if (user == null) {
            throw new RuntimeException("工号不存在");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        return user;
    }

    public PageResult<SupervisionReport> getReports(Integer page, Integer size, Integer status,
                                                     Integer provinceGridId, Integer level) {
        PageHelper.startPage(page, size);
        List<SupervisionReport> list = reportMapper.selectByCondition(null, status, level, provinceGridId);
        return PageResult.of(list);
    }

    public SupervisionReport getReportDetail(Integer reportId) {
        return reportMapper.selectById(reportId);
    }

    @Transactional
    public void assignGridUser(Integer reportId, Integer gridUserId, Integer adminId) {
        SupervisionReport report = reportMapper.selectById(reportId);
        if (report == null) throw new RuntimeException("报告不存在");
        if (report.getStatus() != 0) throw new RuntimeException("该报告已指派");

        NepgUser gridUser = nepgUserMapper.selectById(gridUserId);
        if (gridUser == null || gridUser.getIsWorking() == 0) {
            throw new RuntimeException("网格员不存在或不在岗");
        }

        int assignType = gridUser.getGridId().equals(report.getGridId()) ? 1 : 2;

        TaskAssignment assignment = new TaskAssignment();
        assignment.setReportId(reportId);
        assignment.setGridUserId(gridUserId);
        assignment.setAssignType(assignType);
        assignment.setAssignBy(adminId);
        assignment.setAssignTime(LocalDateTime.now());
        assignmentMapper.insert(assignment);

        report.setStatus(1);
        reportMapper.updateById(report);
    }

    public Map<String, Object> suggestGridUser(Integer reportId) {
        SupervisionReport report = reportMapper.selectById(reportId);
        if (report == null) throw new RuntimeException("报告不存在");

        GridRegion reportGrid = gridRegionMapper.selectById(report.getGridId());
        if (reportGrid == null) throw new RuntimeException("网格区域不存在");

        Map<String, Object> result = new HashMap<>();

        // 1. 本地指派
        List<NepgUser> localUsers = nepgUserMapper.selectByGridIdAndIsWorking(report.getGridId(), 1);
        if (!localUsers.isEmpty()) {
            NepgUser user = localUsers.get(0);
            result.put("gridUserId", user.getId());
            result.put("realName", user.getRealName());
            result.put("employeeCode", user.getEmployeeCode());
            result.put("assignType", 1);
            result.put("hint", "本地指派：" + user.getRealName() + "（同网格区域 — " + reportGrid.getProvince() + " " + reportGrid.getCity() + "）");
            return result;
        }

        // 2. 同省指派
        List<GridRegion> sameProvinceGrids = gridRegionMapper.selectByCondition(reportGrid.getProvince(), 1);
        List<Integer> sameProvinceGridIds = sameProvinceGrids.stream()
            .map(GridRegion::getId).collect(Collectors.toList());

        if (!sameProvinceGridIds.isEmpty()) {
            List<NepgUser> sameProvinceUsers = nepgUserMapper.selectByGridIdInAndIsWorking(sameProvinceGridIds, 1);
            if (!sameProvinceUsers.isEmpty()) {
                NepgUser user = sameProvinceUsers.get(0);
                GridRegion userGrid = gridRegionMapper.selectById(user.getGridId());
                String userCity = userGrid != null ? userGrid.getCity() : "—";
                result.put("gridUserId", user.getId());
                result.put("realName", user.getRealName());
                result.put("employeeCode", user.getEmployeeCode());
                result.put("assignType", 2);
                result.put("hint", "异地指派（就近）：" + user.getRealName()
                    + "（" + reportGrid.getProvince() + " " + userCity + "）— 本地无在岗网格员");
                return result;
            }
        }

        // 3. 兜底：任何在岗网格员
        List<NepgUser> anyUsers = nepgUserMapper.selectByGridIdInAndIsWorking(
            gridRegionMapper.selectAll().stream().map(GridRegion::getId).collect(Collectors.toList()), 1);
        if (!anyUsers.isEmpty()) {
            NepgUser user = anyUsers.get(0);
            GridRegion userGrid = gridRegionMapper.selectById(user.getGridId());
            String userProvince = userGrid != null ? userGrid.getProvince() : "—";
            result.put("gridUserId", user.getId());
            result.put("realName", user.getRealName());
            result.put("employeeCode", user.getEmployeeCode());
            result.put("assignType", 2);
            result.put("hint", "异地指派（跨省）：" + user.getRealName()
                + "（" + userProvince + "）— 本地和同省均无在岗网格员");
            return result;
        }

        result.put("gridUserId", null);
        result.put("hint", "暂无在岗网格员可用，请稍后再试");
        return result;
    }

    public PageResult<AqiMeasurement> getMeasurements(int page, int size) {
        PageHelper.startPage(page, size);
        List<AqiMeasurement> list = measurementMapper.selectAll();
        return PageResult.of(list);
    }

    public AqiMeasurement getMeasurementById(Integer id) {
        return measurementMapper.selectById(id);
    }

    // ===== 统计模块 =====

    public List<Map<String, Object>> getProvinceStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        List<GridRegion> gridList = gridRegionMapper.selectAll();
        Map<String, List<Integer>> provinceGridMap = new HashMap<>();
        for (GridRegion g : gridList) {
            provinceGridMap.computeIfAbsent(g.getProvince(), k -> new ArrayList<>()).add(g.getId());
        }
        for (Map.Entry<String, List<Integer>> entry : provinceGridMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("province", entry.getKey());
            int so2Count = 0, coCount = 0, pm25Count = 0, aqiCount = 0;
            for (Integer gridId : entry.getValue()) {
                List<SupervisionReport> reports = reportMapper.selectByCondition(null, null, null, gridId);
                for (SupervisionReport r : reports) {
                    TaskAssignment ta = assignmentMapper.selectByReportId(r.getId());
                    if (ta != null) {
                        AqiMeasurement m = measurementMapper.selectByAssignmentId(ta.getId());
                        if (m != null) {
                            if (m.getSo2Level() >= 3) so2Count++;
                            if (m.getCoLevel() >= 3) coCount++;
                            if (m.getPm25Level() >= 3) pm25Count++;
                            if (m.getAqiLevel() >= 3) aqiCount++;
                        }
                    }
                }
            }
            item.put("so2Count", so2Count);
            item.put("coCount", coCount);
            item.put("pm25Count", pm25Count);
            item.put("aqiCount", aqiCount);
            result.add(item);
        }
        return result;
    }

    public List<Map<String, Object>> getAqiDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int level = 1; level <= 5; level++) {
            Map<String, Object> item = new HashMap<>();
            item.put("level", level);
            item.put("count", measurementMapper.countByAqiLevel(level));
            result.add(item);
        }
        return result;
    }

    public List<Map<String, Object>> getAqiTrend() {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 5; i >= 0; i--) {
            LocalDateTime start = now.minusMonths(i + 1);
            LocalDateTime end = now.minusMonths(i);
            Long count = measurementMapper.countByMeasureTimeBetweenAndAqiLevelGe(start, end, 3);
            if (count == 0) {
                count = measurementMapper.countByCreateTimeBetweenAndAqiLevelGe(start, end, 3);
            }
            Map<String, Object> item = new HashMap<>();
            item.put("month", end.getYear() + "-" + String.format("%02d", end.getMonthValue()));
            item.put("count", count);
            result.add(item);
        }
        return result;
    }

    public Map<String, Object> getDetectionCount() {
        Map<String, Object> result = new HashMap<>();
        Long total = measurementMapper.countAll();
        Long good = measurementMapper.countByAqiLevelLe(2);
        Long over = measurementMapper.countByAqiLevelGe(3);
        result.put("total", total);
        result.put("good", good);
        result.put("over", over);
        return result;
    }

    public Map<String, Object> getCoverage() {
        Map<String, Object> result = new HashMap<>();
        List<SupervisionReport> allReports = reportMapper.selectAll();
        Set<Integer> usedGridIds = new HashSet<>();
        for (SupervisionReport r : allReports) {
            usedGridIds.add(r.getGridId());
        }
        List<GridRegion> allGrids = gridRegionMapper.selectAll();
        Set<String> allProvinceNames = new HashSet<>();
        Set<String> usedProvinceIds = new HashSet<>();
        for (GridRegion g : allGrids) {
            allProvinceNames.add(g.getProvince());
            if (usedGridIds.contains(g.getId())) {
                usedProvinceIds.add(g.getProvince());
            }
        }
        long usedProvinces = usedProvinceIds.size();
        long usedCities = usedGridIds.size();
        long totalProvinces = allProvinceNames.size();
        long totalCities = allGrids.size();

        result.put("provinceCount", usedProvinces);
        result.put("provinceTotal", totalProvinces);
        result.put("provinceCoverage", String.format("%.1f%%", totalProvinces > 0 ? usedProvinces * 100.0 / totalProvinces : 0));
        result.put("cityCount", usedCities);
        result.put("cityTotal", totalCities);
        result.put("cityCoverage", String.format("%.1f%%", totalCities > 0 ? usedCities * 100.0 / totalCities : 0));
        return result;
    }
}
