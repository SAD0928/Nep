# API接口设计文档

## 一、通用约定

- 基础路径：`/api`
- 认证方式：Spring Security + Session（NEPS/NEPG/NEPM各自独立登录）
- 响应格式：统一JSON

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

**分页响应格式**（使用 PageHelper PageResult）：
```json
{
  "code": 200,
  "data": {
    "total": 400,
    "page": 1,
    "size": 10,
    "records": [...]
  }
}
```

## 二、NEPS端 — 公众监督员 (无需认证)

### POST /api/neps/register
注册公众监督员
```
Body: { phone, password, realName, age, gender, gridId, addressDetail }
```

### POST /api/neps/login
公众监督员登录
```
Body: { phone, password }
```

## 三、NEPS端 — 公众监督员 (需认证)

### GET /api/neps/provinces
获取省份列表（用于省市级联选择首屏）
```
Response: ["北京市","上海市",...,"澳门特别行政区"]
```

### GET /api/neps/grids
获取可选网格区域（省→市，支持按省筛选）
```
Query: ?province=辽宁省   // 可选，不传返回全部
Response: [{ id, province, city, cityCode }]
```

### POST /api/neps/reports
提交空气质量监督信息
```
Body: { gridId, addressDetail, visualStatus, smellStatus, bodyStatus, surrounding, estimatedLevel, description }
```

### GET /api/neps/reports/my
浏览自己的历史反馈列表（支持分页、按AQI等级筛选）
```
Query: ?page=1&size=10&level=3   // level可选
```

### GET /api/neps/reports/{id}
浏览反馈详情

### POST /api/neps/reset-password
重置密码（通过手机号）
```
Body: { phone, newPassword }
```

## 四、NEPG端 — 网格员

### POST /api/nepg/login
网格员登录
```
Body: { employeeCode, password }
```

### GET /api/nepg/tasks
浏览指派给我的任务列表（支持分页、按状态筛选）

### GET /api/nepg/tasks/{id}
查看任务详情（含原始监督报告）

### POST /api/nepg/measurements
提交实测AQI数据
```
Body: { assignmentId, pm25Level, so2Level, coLevel }
// aqiLevel服务端自动计算 = MAX(pm25Level, so2Level, coLevel)
```

## 五、NEPM端 — 系统管理员

### POST /api/nepm/login
管理员登录
```
Body: { employeeCode, password }
```

### GET /api/nepm/reports
浏览监督报告列表（支持分页、条件查询：省/市/等级/状态/时间范围）

### GET /api/nepm/reports/{id}
查看报告详情

### GET /api/nepm/reports/{id}/suggest-assign
智能推荐网格员（优先本地、就近异地）
```
Response: { gridUserId, realName, employeeCode, assignType, hint }
// assignType: 1=本地指派(同grid), 2=异地指派
// 推荐优先级: 同网格 → 同省 → 跨省兜底
```

### POST /api/nepm/reports/{id}/assign
指派网格员
```
Body: { gridUserId }
// 后端自动判断assignType：本地(同grid) / 异地(不同grid)
```

### GET /api/nepm/grid-users
获取全部网格员列表
```
Response: [{ id, employeeCode, realName, phone, gridId, isWorking }]
```

### GET /api/nepm/supervisors
获取全部监督员列表

### GET /api/nepm/admins
获取全部管理员列表

### PUT /api/nepm/users/{id}/reset-password
重置用户密码（管理端）
```
Body: { password }
```

### GET /api/nepm/measurements
浏览实测AQI列表（支持分页、条件查询）

### GET /api/nepm/measurements/{id}
查看实测AQI详情

### GET /api/nepm/stats/province
省分组超标统计
```
Response: [{ province, so2Count, coCount, pm25Count, aqiCount }]
```

### GET /api/nepm/stats/aqi-distribution
AQI指数分布统计
```
Response: [{ level: 1-5, count }]
```

### GET /api/nepm/stats/aqi-trend
AQI指数趋势统计（近12个月）
```
Response: [{ month, count }]
```

### GET /api/nepm/stats/detection-count
空气质量检测数量实时统计
```
Response: { total, good, over }
```

### GET /api/nepm/stats/coverage
全国网格覆盖率统计
```
Response: { provinceCoverage: 0.85, cityCoverage: 0.42 }
```

## 六、NEPV端 — 决策者

### GET /api/nepv/stats/all
获取全部统计数据（聚合NEPM所有统计接口，用于大屏一次性加载）
```
Response: {
  provinceStats: [{ province, so2Count, coCount, pm25Count, aqiCount }],
  aqiDistribution: [{ level: 1-5, count }],
  aqiTrend: [{ month, count }],
  detectionCount: { total, good, over },
  coverage: { provinceCount, provinceTotal, provinceCoverage, cityCount, cityTotal, cityCoverage }
}
```
> 注：该接口被 NEPV 大屏（dashboard.html + decision.html）和 NEPM 统计模块共同调用，60秒定时刷新。

## 七、页面路由

**双轨制**：`PageController.@GetMapping`（无后缀）+ `WebMvcConfig.addViewControllers`（.html 后缀）

| 路由 | 返回模板 | 来源 | 说明 |
|------|---------|------|------|
| `GET /` | index | 两者 | 四端入口 |
| `GET /neps/login(.html)` | neps/login | 两者 | 监督员登录 |
| `GET /neps/register(.html)` | neps/register | 两者 | 监督员注册 |
| `GET /neps/index(.html)` | neps/index | 两者 | 提交+历史 |
| `GET /neps/history(.html)` | neps/history | 两者 | 历史记录 |
| `GET /neps/grid(.html)` | neps/grid | 两者 | 网格选择 |
| `GET /nepg/login(.html)` | nepg/login | 两者 | 网格员登录 |
| `GET /nepg/index(.html)` | nepg/index | 两者 | 任务列表 |
| `GET /nepm/login(.html)` | nepm/login | 两者 | 管理员登录 |
| `GET /nepm/index(.html)` | nepm/index | 两者 | 管理中心 |
| `GET /nepm/decision.html` | nepm/decision | WebMvcConfig | 决策支持 |
| `GET /nepm/roles.html` | nepm/roles | WebMvcConfig | 角色管理 |
| `GET /nepm/users.html` | nepm/users | WebMvcConfig | 用户管理 |
| `GET /nepv/index(.html)` | nepv/index | 两者 | 可视化大屏入口 |
| `GET /nepv/dashboard(.html)` | nepv/dashboard | 两者 | **热力图大屏** |
| `GET /nepv/decision(.html)` | nepv/decision | 两者 | 数据概览 |
