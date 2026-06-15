package com.neusoft.nep.controller;

import com.neusoft.nep.common.Result;
import com.neusoft.nep.service.NepmService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/nepv")
public class NepvController {

    @Resource
    private NepmService nepmService;

    @GetMapping("/stats/all")
    public Result<Map<String, Object>> allStats() {
        Map<String, Object> data = new HashMap<>();
        data.put("provinceStats", nepmService.getProvinceStats());
        data.put("aqiDistribution", nepmService.getAqiDistribution());
        data.put("aqiTrend", nepmService.getAqiTrend());
        data.put("detectionCount", nepmService.getDetectionCount());
        data.put("coverage", nepmService.getCoverage());
        return Result.ok(data);
    }
}
