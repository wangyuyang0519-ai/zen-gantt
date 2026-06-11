# 禅道需求可视化管理系统 —— 开发计划

> 创建日期：2026-06-02  
> 当前状态：M0 基础框架搭建中  
> 工作区：`/Users/wangyuyang/metasimpleWorkspace/zen-gantt/`

---

## 一、项目结构

```
zen-gantt/
├── DESIGN.md                    # 设计方案
├── PLAN.md                      # 本文件：开发计划与进度跟踪
├── PROGRESS.md                  # 实时进度更新（每日/每次更新）
├── zen-gantt-server/            # Spring Boot 后端
│   ├── pom.xml
│   └── src/...
└── zen-gantt-web/               # Vue 3 前端
    ├── package.json
    └── src/...
```

---

## 二、里程碑与详细任务

### 里程碑 M0：基础框架搭建（预计 2 天）

| 序号 | 任务 | 状态 | 负责人 | 备注 |
|------|------|------|--------|------|
| M0-1 | 创建后端 Spring Boot 项目结构 | ✅ 已完成 | Kimi | pom.xml + 目录结构 |
| M0-2 | 配置多数据源（禅道只读 + 本地H2） | ✅ 已完成 | Kimi | Druid + MyBatis-Plus dynamic-datasource |
| M0-3 | 后端公共模块：统一响应 Result、全局异常处理 | ✅ 已完成 | Kimi | |
| M0-4 | 后端公共模块：分页封装、常量定义 | ✅ 已完成 | Kimi | PageRequest |
| M0-5 | 创建前端 Vue 3 项目（Vite + TS） | ✅ 已完成 | Kimi | |
| M0-6 | 前端集成 Element Plus + Pinia + Vue Router | ✅ 已完成 | Kimi | |
| M0-7 | 前端公共模块：Axios 封装、请求拦截 | ✅ 已完成 | Kimi | |
| M0-8 | 前端公共模块：路由配置、布局组件 | ✅ 已完成 | Kimi | Layout.vue + 侧边栏导航 |
| M0-9 | 前后端联调测试（Hello World 接口） | ✅ 已完成 | Kimi | 后端 http://localhost:8080，前端 http://localhost:3000 |

### 里程碑 M1：需求 & 任务模块（预计 5 天）

| 序号 | 任务 | 状态 | 负责人 | 备注 |
|------|------|------|--------|------|
| M1-1 | 禅道实体类：Story、Task、Project、Product、User | ✅ 已完成 | Kimi | 只读映射 |
| M1-2 | 本地实体类：GanttConfig、ViewPreference | ✅ 已完成 | Kimi | |
| M1-3 | Mapper 接口 + XML（Story、Task、Project） | ✅ 已完成 | Kimi | 禅道数据源 |
| M1-4 | Service 层：StoryService、TaskService | ✅ 已完成 | Kimi | 含 @DS("zentao") |
| M1-5 | Controller：Story、Task、Project、Product API | ✅ 已完成 | Kimi | 基础 CRUD + 看板数据 + DTO |
| M1-6 | 前端页面：需求列表 + 筛选 | ✅ 已完成 | Kimi | StoryList.vue（关键词/状态/优先级/负责人筛选 + 统计卡片 + 详情弹窗）|
| M1-7 | 前端页面：任务列表 + 看板视图 | ✅ 已完成 | Kimi | TaskList.vue（关键词/状态/类型/优先级/负责人筛选 + 工时统计 + 进度条 + 延期标记）|
| M1-8 | 前端页面：任务看板 | ✅ 已完成 | Kimi | TaskBoard.vue（按状态分栏 + 项目筛选）|
| M1-9 | 前端页面：产品/项目列表 | ✅ 已完成 | Kimi | ProductList.vue / ProjectList.vue |
| M1-2 | 本地实体类：GanttConfig、ViewPreference | ✅ 已完成 | Kimi | |
| M1-3 | Mapper 接口 + XML（Story、Task、Project） | ✅ 已完成 | Kimi | 禅道数据源 |
| M1-4 | Service 层：StoryService、TaskService | ✅ 已完成 | Kimi | 含 @DS("zentao") |
| M1-5 | Controller：Story、Task、Project、Product API | ✅ 已完成 | Kimi | 基础 CRUD |
| M1-6 | 前端页面：需求列表 + 筛选 | ✅ 已完成 | Kimi | StoryList.vue |
| M1-7 | 前端页面：任务列表 + 看板视图 | ✅ 已完成 | Kimi | TaskList.vue / TaskBoard.vue |


### 里程碑 M2：甘特图模块（预计 7 天）

| 序号 | 任务 | 状态 | 负责人 | 备注 |
|------|------|------|--------|------|
| M2-1 | 甘特图数据接口：组装项目-需求-任务树 | ⬜ 待开始 | - | |
| M2-2 | 时间计算逻辑：任务起止、进度推算 | ⬜ 待开始 | - | |
| M2-3 | 本地扩展表：甘特图配置存储 | ⬜ 待开始 | - | |
| M2-4 | 前端甘特图组件选型 & 集成 | ⬜ 待开始 | - | @antt/gantt 或 dhtmlx |
| M2-5 | 前端甘特图页面：树形 + 时间轴 | ⬜ 待开始 | - | |
| M2-6 | 甘特图交互：缩放、折叠、详情弹窗 | ⬜ 待开始 | - | |
| M2-7 | 甘特图配置：保存/加载用户偏好 | ⬜ 待开始 | - | |

### 里程碑 M3：资源排期模块（预计 5 天）

| 序号 | 任务 | 状态 | 负责人 | 备注 |
|------|------|------|--------|------|
| M3-1 | 资源负载计算接口 | ⬜ 待开始 | - | 按人员+日期聚合工时 |
| M3-2 | 资源饱和度分析接口 | ⬜ 待开始 | - | |
| M3-3 | 本地扩展表：资源排期扩展 | ⬜ 待开始 | - | |
| M3-4 | 前端资源日历视图 | ⬜ 待开始 | - | |
| M3-5 | 前端资源负载图表（ECharts） | ⬜ 待开始 | - | |

### 里程碑 M4：统计报表模块（预计 5 天）

| 序号 | 任务 | 状态 | 负责人 | 备注 |
|------|------|------|--------|------|
| M4-1 | 燃尽图数据计算 + 缓存 | ⬜ 待开始 | - | Redis 定时刷新 |
| M4-2 | 项目进度报告接口 | ⬜ 待开始 | - | |
| M4-3 | 延期预警接口 | ⬜ 待开始 | - | |
| M4-4 | 前端燃尽图页面（ECharts） | ⬜ 待开始 | - | |
| M4-5 | 前端 Dashboard 看板 | ⬜ 待开始 | - | |

### 里程碑 M5：优化 & 上线（预计 3 天）

| 序号 | 任务 | 状态 | 负责人 | 备注 |
|------|------|------|--------|------|
| M5-1 | SQL 性能优化 + 索引检查 | ⬜ 待开始 | - | |
| M5-2 | 分页 + 虚拟滚动（大数据量） | ⬜ 待开始 | - | |
| M5-3 | 前端 UI 打磨 | ⬜ 待开始 | - | |
| M5-4 | Docker 部署配置 | ⬜ 待开始 | - | |
| M5-5 | 编写 README 部署文档 | ⬜ 待开始 | - | |

---

## 三、实时进度

### 当前执行：M0 基础框架搭建

| 日期 | 完成任务 | 进度 |
|------|---------|------|
| 2026-06-02 | 创建项目工作区、输出 DESIGN.md、制定 PLAN.md | 5% |
| 2026-06-02 | **M0 基础框架搭建**：后端 Spring Boot 项目结构、多数据源配置、统一响应、全局异常、实体类、Mapper、Service、Controller；前端 Vue 3 + Vite + Element Plus + Pinia + Vue Router、Axios 封装、布局组件、路由页面 | **进行中** |

### 总进度

```
[████████░░░░░░░░░░] 45%  M0 + M1 完成，开始 M2 甘特图模块
```

---

## 四、技术要点备忘

1. **多数据源配置**：禅道数据源用 `@DS("zentao")`，本地数据源默认
2. **只读原则**：禅道账号仅授予 SELECT 权限，代码中禁止 INSERT/UPDATE/DELETE
3. **缓存策略**：燃尽图/统计报表走 Redis，列表/详情实时查询
4. **甘特图组件**：优先试用 `@antt/gantt`，不满足再换 `dhtmlx-gantt` 或自研
5. **前端代理**：开发环境 Vite 代理 `/api` 到后端 `localhost:8080`
