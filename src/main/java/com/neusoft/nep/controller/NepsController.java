package com.neusoft.nep.controller;

import com.neusoft.nep.common.PageResult;
import com.neusoft.nep.common.Result;
import com.neusoft.nep.entity.GridRegion;
import com.neusoft.nep.entity.NepsUser;
import com.neusoft.nep.entity.SupervisionReport;
import com.neusoft.nep.mapper.GridRegionMapper;
import com.neusoft.nep.service.NepsService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/neps")
public class NepsController {

    @Resource
    private NepsService nepsService;
    @Resource
    private GridRegionMapper gridRegionMapper;

    @PostMapping("/register")
    public Result<NepsUser> register(@RequestBody NepsUser user) {
        return Result.ok(nepsService.register(user));
    }

    @PostMapping("/login")
    public Result<NepsUser> login(@RequestBody NepsUser loginForm, HttpSession session) {
        NepsUser user = nepsService.login(loginForm.getPhone(), loginForm.getPassword());
        session.setAttribute("nepsUser", user);
        return Result.ok(user);
    }

    @PostMapping("/reports")
    public Result<Void> submitReport(@RequestBody SupervisionReport report, HttpSession session) {
        NepsUser user = (NepsUser) session.getAttribute("nepsUser");
        if (user != null) {
            report.setUserId(user.getId());
        }
        if (report.getUserId() == null) return Result.fail(401, "请先登录");
        nepsService.submitReport(report);
        return Result.ok("提交成功");
    }

    @GetMapping("/reports/my")
    public Result<PageResult<SupervisionReport>> myReports(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer level,
            HttpSession session) {
        NepsUser user = (NepsUser) session.getAttribute("nepsUser");
        Integer uid = user != null ? user.getId() : userId;
        if (uid == null) return Result.fail(401, "请先登录");
        return Result.ok(nepsService.getMyReports(uid, page, size, level));
    }

    @GetMapping("/reports/{id}")
    public Result<SupervisionReport> reportDetail(@PathVariable Integer id) {
        return Result.ok(nepsService.getReportDetail(id));
    }

    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String newPassword = body.get("newPassword");
        if (phone == null || newPassword == null || newPassword.length() < 6) {
            return Result.fail(400, "手机号或新密码格式不正确");
        }
        nepsService.resetPasswordByPhone(phone, newPassword);
        return Result.ok("密码重置成功");
    }

    @GetMapping("/provinces")
    public Result<List<String>> getProvinces() {
        List<GridRegion> grids = gridRegionMapper.selectByCondition(null, 1);
        List<String> provinces = grids.stream()
            .map(GridRegion::getProvince).distinct().sorted()
            .collect(Collectors.toList());
        return Result.ok(provinces);
    }

    @GetMapping("/grids")
    public Result<List<Map<String, Object>>> getGrids(@RequestParam(required = false) String province) {
        List<GridRegion> grids = gridRegionMapper.selectByCondition(province, 1);
        List<Map<String, Object>> result = grids.stream().map(g -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", g.getId());
            m.put("province", g.getProvince());
            m.put("city", g.getCity());
            m.put("cityCode", g.getCityCode());
            return m;
        }).collect(Collectors.toList());
        return Result.ok(result);
    }
}
