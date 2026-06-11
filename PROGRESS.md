# 项目实时进度

> 更新日期：2026-06-03 12:50  
> 当前阶段：M2 甘特图模块 ✅ 完成

---

## 已完成里程碑

### M0 基础框架 ✅
- Spring Boot 2.7 + Vue 3 项目搭建
- 多数据源配置（禅道 MySQL + 本地 H2）

### M1 需求&任务模块 ✅
- 需求列表、任务列表、任务看板、产品/项目列表
- 全部对接真实禅道数据库

### M2 甘特图模块 ✅

#### 后端
- [x] 新增实体：ProjectStory（zt_projectstory 关联表）
- [x] 甘特图数据接口：`GET /api/v1/gantt/projects/{projectId}`
- [x] 三级树组装：项目 → 需求 → 任务
- [x] 时间计算逻辑：
  - 任务起止：优先 estStarted → realStarted → openedDate → 今天
  - 任务结束：优先 deadline → 按工时推算（1天=8小时）
  - 需求时间范围 = 子任务的最早开始 ~ 最晚结束
- [x] 进度计算：消耗 / (消耗 + 剩余) × 100%
- [x] 依赖关系：同一需求下的任务按顺序串联

#### 前端
- [x] 集成 dhtmlx-gantt 组件
- [x] 项目选择器（下拉筛选）
- [x] 时间轴缩放：日 / 周 / 月 切换
- [x] 左侧树形表格：名称/开始/结束/进度/负责人
- [x] 任务条颜色按状态区分：
  - 进行中（蓝色）| 已完成（绿色）| 未开始（灰色）
  - 已暂停（黄色）| 已取消（红色）| 已关闭（灰色）

### 已验证的 API

```bash
# 甘特图数据 ✅
GET /api/v1/gantt/projects/233
# 返回：鹰美数字孪生项目，含 1 个需求、60+ 任务，时间范围 2025-05-23 ~ 2026-05-09
```

---

## 服务状态

| 服务 | 地址 | 状态 |
|------|------|------|
| 后端 API | http://localhost:8080 | ✅ 连接真实禅道 DB |
| 前端 DevServer | http://localhost:3000 | ✅ 运行中 |
| H2 Console | http://localhost:8080/h2-console | ✅ 可用 |

---

## 全部可用 API

```
GET /api/v1/health
GET /api/v1/products
GET /api/v1/projects
GET /api/v1/stories          ?page&size&keyword&status&pri&assignedTo
GET /api/v1/stories/:id
GET /api/v1/tasks            ?page&size&keyword&status&type&pri&assignedTo
GET /api/v1/tasks/:id
GET /api/v1/tasks/board      ?projectId
GET /api/v1/gantt/projects/:projectId
```

---

## 下一步

### M3 资源排期模块（可选）
- [ ] 资源负载计算接口
- [ ] 前端资源日历视图

### M4 统计报表模块（可选）
- [ ] 燃尽图数据计算
- [ ] Dashboard 数据对接真实数据库

### M5 优化 & 上线（可选）
- [ ] SQL 性能优化
- [ ] Docker 部署配置
