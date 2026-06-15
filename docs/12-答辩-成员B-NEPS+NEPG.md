# 答辩文档 — 成员B：NEPS 公众监督员端 + NEPG 网格员端（全栈）

> 姓名：______ | 学号：______ | 答辩日期：______

---

## 一、我的角色与职责

我是本项目的**全栈工程师**，负责两个完整端的前后端开发：
- **NEPS 公众监督员端**：注册、登录、省市级联网格选择、提交监督信息、历史反馈
- **NEPG 网格员端**：登录、任务列表、Modal 弹窗录入 AQI、提交实测数据

---

## 二、我负责的文件清单

```
Java 后端（4个文件）:
├── service/NepsService.java      # 监督员：注册/登录/提交报告/查询/重置密码
├── service/NepgService.java      # 网格员：登录+空表兜底/任务列表/实测提交
├── controller/NepsController.java # /api/neps/* (8 个端点)
└── controller/NepgController.java # /api/nepg/* (4 个端点)

前端页面（6个功能页）:
├── neps/login.html               # 登录（蓝→紫渐变左右分栏）
├── neps/register.html            # 注册（省市级联+表单验证）
├── neps/index.html               # 提交监督+历史记录(侧边栏合并)
├── neps/history.html             # 历史反馈(分页/筛选/详情弹窗)
├── nepg/login.html               # 登录（翠绿→青渐变左右分栏）
└── nepg/index.html               # 任务列表+侧边栏+Modal弹窗录入
```

---

## 三、答辩要点

### 要点 1：注册/登录完整流程 ★

**我要讲清楚**：
- 监督员用手机号注册（唯一标识），密码 BCrypt 加密存储
- 三省市级联：页面加载 → 请求 34 条省份 → 选省 → 按需请求城市 → gridCache 缓存
- 网格员用员工编码登录（HR 系统下发，不能自行注册）
- 登录成功后写 sessionStorage，刷新不丢失
- **双层兜底验证**：后端 API 优先 → 失败则走 localStorage 内置账号

**预设 Q&A**：
> Q: 省市级联怎么优化的？
> A: 原来一次性加载 450+ 条数据。优化后首屏只请求 34 条省份，选省后按需请求该省城市，且用 gridCache 对象缓存，同一省份不重复请求。

---

### 要点 2：提交监督信息 — AQI 预估

**我要讲清楚**：
- 监督员无专业设备，通过三列观测卡片人工预估 AQI：
  - **视觉**：通透湛蓝(1) → 轻微朦胧(2) → 灰蒙蒙雾霾(3) → 重度灰霾(4)
  - **嗅觉**：无异味(1) → 轻微尘土(2) → 硫磺呛味(3) → 强烈刺激味(4)
  - **体感**：无不适(1) → 嗓子干痒(2) → 胸闷咳嗽(3) → 头晕发闷(4)
- 三项取最高值作为预估 AQI 等级
- 5 级 AQI 彩色网格选择器（绿→黄→橙→红→紫）
- 地址从注册网格获取，也可点击右上角修改（localStorage 持久化）

**预设 Q&A**：
> Q: 为什么选这个观测方式？
> A: 对应需求文档中的三项污染物判别标准。PM2.5 靠视觉（远景清浊）、SO₂ 靠嗅觉（硫呛异味）、CO 靠体感（密闭区域头晕）。这是环保行业惯例。

---

### 要点 3：NEPG 任务列表 → Modal 弹窗录入 ★★

**我要讲清楚**：
- 原来设计是 4 个独立页面（列表→录入→确认→完成），页面跳转体验差
- **重构为 SPA 单页**：侧边栏筛选 + Modal 弹窗链路
- 弹窗链路：任务列表 → 点击「录入数据」→ 录入弹窗（PM2.5/SO₂/CO）→ 确认弹窗（预览）→ 成功弹窗
- 综合 AQI 由**服务端自动计算**：`MAX(PM2.5等级, SO₂等级, CO等级)`
- 侧边栏红点徽章（待处理数 > 0 时红色脉冲动画）

**预设 Q&A**：
> Q: 为什么把独立页面改成 Modal？
> A: 减少页面跳转，数据可以在弹窗间传递而不丢失。4 页变 1 页，用户体验更好。

---

### 要点 4：数据持久化 — localStorage 双写策略

**我要讲清楚**：
```
用户操作 → localStorage 写入（主路径）→ API fetch() → MySQL 写入（异步双写）
```

- 前端所有数据先写 localStorage，刷新页面不丢失
- 同时发起 API 请求写入 MySQL（fire-and-forget，失败不影响用户）
- 即使 MySQL 不可用，系统仍能正常运行
- 关闭浏览器后重新打开，localStorage 数据仍在

**预设 Q&A**：
> Q: 为什么不全依赖 MySQL？
> A: 作为一个演示/原型系统，需要保证任何时候（包括数据库故障）都能运行。localStorage 优先保证了这一点。生产环境可切换为 MySQL 优先。

---

### 要点 5：NepgService 空表兜底 — 35 名网格员自动创建

**我要讲清楚**：
- `NepgService.login()` 首行检测 `nepg_user` 表是否为空
- 为空 → 遍历 `DataInitializer.GRID_USER_INFO` 创建全部 35 名网格员
- 数据源与 DataInitializer 是同一个 `public static final` 常量，保证一致性
- 密码统一 `grid123`，BCrypt 加密，`isWorking=1` 在岗状态

**预设 Q&A**：
> Q: 这个兜底和 DataInitializer 有什么区别？
> A: DataInitializer 在应用启动时执行。但如果应用运行期间数据库被清空（比如重新执行了 init.sql），DataInitializer 不会重新执行。此时第一个登录的网格员触发 NepgService 兜底，自动重建所有账号。

---

## 四、关键代码速查

### 省市级联（register.html）

```javascript
// 首屏只加载省份（34条）
async function loadProvinces() {
    let res = await fetch('/api/neps/provinces');
    let data = await res.json();
    // 渲染省份下拉框...
}
// 选省后按需加载城市（带缓存）
var gridCache = {};
async function loadCities(province) {
    if (gridCache[province]) return gridCache[province];
    let res = await fetch('/api/neps/grids?province=' + province);
    gridCache[province] = await res.json();
    return gridCache[province];
}
```

### 综合 AQI 计算（NepgService.java）

```java
int aqiLevel = Math.max(
    Math.max(measurement.getPm25Level(), measurement.getSo2Level()),
    measurement.getCoLevel()
);
measurement.setAqiLevel(aqiLevel);
```

### 登录兜底（NepgService.java）

```java
if (nepgUserMapper.countAll() == 0) {
    for (String[] info : DataInitializer.GRID_USER_INFO) {
        insertGridUser(info[0], info[1], info[2], gridId);  // status=1, createTime=now
    }
}
// 分页查询使用 PageHelper
PageHelper.startPage(page, size);
List<TaskAssignment> tasks = assignmentMapper.selectByGridUserId(gridUserId);
return PageResult.of(tasks);
```

---

## 五、我可能被问到的 10 个问题

| # | 问题 | 我的回答方向 |
|---|------|-------------|
| 1 | 注册时为什么不直接选城市？ | 450+ 城市下拉框太长。省→市两级联动，首屏只加载 34 条 |
| 2 | AQI 等级怎么定？ | 视觉/嗅觉/体感三项取 MAX，服务端同样用 MAX 算实测 AQI |
| 3 | localStorage 容量有限怎么办？ | 监督报告为文本数据，5MB 足够。生产环境可改用 IndexedDB |
| 4 | 网格员为什么不能注册？ | 需求规定：网格员由东软 HR 系统管理，属于公司员工 |
| 5 | Modal 弹窗数据怎么在页面间传递？ | 同一页面内，用 JS 变量传递，无需 URL 参数 |
| 6 | 密码怎么加密的？ | BCrypt 不可逆加密，前端传明文，后端 encode 存储 |
| 7 | 如果 API 调用失败怎么办？ | localStorage 已写入，数据不丢失。下次操作时重试 |
| 8 | 侧边栏红点徽章怎么实现的？ | CSS animation pulse，待处理数 > 0 时添加 .hot 类 |
| 9 | 实测数据提交后任务状态怎么变？ | 后端 `submitMeasurement` 将 report.status 更新为 2(已完成) |
| 10 | 为什么用 fetch 而不用 axios？ | 零依赖。原生 fetch 已满足需求，不需要引入额外库 |
