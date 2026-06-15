package com.neusoft.nep.controller;

import com.neusoft.nep.common.PageResult;
import com.neusoft.nep.common.Result;
import com.neusoft.nep.entity.*;
import com.neusoft.nep.mapper.NepgUserMapper;
import com.neusoft.nep.mapper.NepmUserMapper;
import com.neusoft.nep.mapper.NepsUserMapper;
import com.neusoft.nep.service.NepmService;
import com.neusoft.nep.service.NepsService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nepm")
public class NepmController {

    @Resource
    private NepmService nepmService;
    @Resource
    private NepsService nepsService;
    @Resource
    private NepmUserMapper nepmUserMapper;
    @Resource
    private NepgUserMapper nepgUserMapper;
    @Resource
    private NepsUserMapper nepsUserMapper;

    @PostMapping("/login")
    public Result<NepmUser> login(@RequestBody NepmUser loginForm, HttpSession session) {
        NepmUser user = nepmService.login(loginForm.getEmployeeCode(), loginForm.getPassword());
        session.setAttribute("nepmUser", user);
        return Result.ok(user);
    }

    @GetMapping("/reports")
    public Result<PageResult<SupervisionReport>> reports(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer level) {
        return Result.ok(nepmService.getReports(page, size, status, null, level));
    }

    @GetMapping("/reports/{id}")
    public Result<SupervisionReport> reportDetail(@PathVariable Integer id) {
        return Result.ok(nepmService.getReportDetail(id));
    }

    @GetMapping("/reports/{id}/suggest-assign")
    public Result<Map<String, Object>> suggestAssign(@PathVariable Integer id) {
        return Result.ok(nepmService.suggestGridUser(id));
    }

    @PostMapping("/reports/{id}/assign")
    public Result<Void> assignReport(
            @PathVariable Integer id,
            @RequestBody Map<String, Integer> body,
            HttpSession session) {
        NepmUser admin = (NepmUser) session.getAttribute("nepmUser");
        Integer adminId = admin != null ? admin.getId() : 1;
        nepmService.assignGridUser(id, body.get("gridUserId"), adminId);
        return Result.ok("指派成功");
    }

    @GetMapping("/measurements")
    public Result<PageResult<AqiMeasurement>> measurements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(nepmService.getMeasurements(page, size));
    }

    @GetMapping("/measurements/{id}")
    public Result<AqiMeasurement> measurementDetail(@PathVariable Integer id) {
        return Result.ok(nepmService.getMeasurementById(id));
    }

    // ===== 统计接口 =====

    @GetMapping("/stats/province")
    public Result<List<Map<String, Object>>> provinceStats() {
        return Result.ok(nepmService.getProvinceStats());
    }

    @GetMapping("/stats/aqi-distribution")
    public Result<List<Map<String, Object>>> aqiDistribution() {
        return Result.ok(nepmService.getAqiDistribution());
    }

    @GetMapping("/stats/aqi-trend")
    public Result<List<Map<String, Object>>> aqiTrend() {
        return Result.ok(nepmService.getAqiTrend());
    }

    @GetMapping("/stats/detection-count")
    public Result<Map<String, Object>> detectionCount() {
        return Result.ok(nepmService.getDetectionCount());
    }

    @GetMapping("/stats/coverage")
    public Result<Map<String, Object>> coverage() {
        return Result.ok(nepmService.getCoverage());
    }

    @GetMapping("/grid-users")
    public Result<List<NepgUser>> gridUsers() {
        return Result.ok(nepgUserMapper.selectAll());
    }

    @GetMapping("/supervisors")
    public Result<List<NepsUser>> supervisors() {
        return Result.ok(nepsUserMapper.selectAll());
    }

    @GetMapping("/admins")
    public Result<List<NepmUser>> admins() {
        return Result.ok(nepmUserMapper.selectAll());
    }

    @PutMapping("/users/{id}/reset-password")
    public Result<Void> resetUserPassword(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String newPwd = body.getOrDefault("password", "123456");
        nepsService.resetPassword(id, newPwd);
        return Result.ok("密码已重置为：" + newPwd);
    }
}
