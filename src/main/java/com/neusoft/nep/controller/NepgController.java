package com.neusoft.nep.controller;

import com.neusoft.nep.common.PageResult;
import com.neusoft.nep.common.Result;
import com.neusoft.nep.entity.AqiMeasurement;
import com.neusoft.nep.entity.NepgUser;
import com.neusoft.nep.service.NepgService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api/nepg")
public class NepgController {

    @Resource
    private NepgService nepgService;

    @PostMapping("/login")
    public Result<NepgUser> login(@RequestBody NepgUser loginForm, HttpSession session) {
        NepgUser user = nepgService.login(loginForm.getEmployeeCode(), loginForm.getPassword());
        session.setAttribute("nepgUser", user);
        return Result.ok(user);
    }

    @GetMapping("/tasks")
    public Result<PageResult<Map<String, Object>>> tasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer userId,
            HttpSession session) {
        NepgUser user = (NepgUser) session.getAttribute("nepgUser");
        Integer uid = user != null ? user.getId() : userId;
        if (uid == null) return Result.fail(401, "请先登录");
        return Result.ok(nepgService.getMyTasks(uid, page, size));
    }

    @GetMapping("/tasks/{id}")
    public Result<Map<String, Object>> taskDetail(@PathVariable Integer id) {
        return Result.ok(nepgService.getTaskDetail(id));
    }

    @PostMapping("/measurements")
    public Result<Void> submitMeasurement(@RequestBody AqiMeasurement measurement, HttpSession session) {
        NepgUser user = (NepgUser) session.getAttribute("nepgUser");
        if (user != null) measurement.setGridUserId(user.getId());
        if (measurement.getGridUserId() == null) return Result.fail(401, "请先登录");
        nepgService.submitMeasurement(measurement);
        return Result.ok("实测数据提交成功");
    }
}
