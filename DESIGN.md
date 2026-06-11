# 禅道需求可视化管理系统 —— 设计方案

> 版本：v1.0  
> 技术栈：Vue 3 + Spring Boot  
> 数据对接：只读直连禅道 MySQL  
> 阶段：第一阶段（只读展示 + 扩展数据本地存储）

---

## 一、项目概述

### 1.1 背景与目标
禅道（ZenTao）作为研发项目管理工具，其需求、任务数据已比较完善，但在**可视化排期、甘特图展示、资源负载**等方面较弱。本项目作为禅道的**只读增强层**，直连禅道数据库读取核心数据，提供更专业的需求-任务可视化看板与甘特图。

### 1.2 核心功能
| 模块 | 功能说明 |
|------|---------|
| 需求看板 | 按产品/项目/迭代展示需求列表，支持筛选、搜索、状态统计 |
| 任务看板 | 展示任务列表，支持按需求聚合、按人聚合、看板视图 |
| 甘特图 | 以需求/任务为维度展示时间线，支持拖拽缩放、依赖关系展示 |
| 资源排期 | 按人员维度展示任务排期、工时负载、饱和度分析 |
| 统计报表 | 需求完成率、任务燃尽图、迭代进度、延期预警 |
| 扩展数据管理 | 本地存储甘特图配色、视图偏好、自定义标签等（不侵入禅道） |

---

## 二、系统架构

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────────────┐
│                          前端层 (Vue 3)                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌───────────┐  │
│  │  需求看板    │  │  任务看板    │  │   甘特图     │  │  统计报表  │  │
│  └─────────────┘  └─────────────┘  └─────────────┘  └───────────┘  │
│         │                │                │              │          │
│         └────────────────┴────────────────┴──────────────┘          │
│                              Axios / REST API                       │
└─────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────┐
│                       后端层 (Spring Boot)                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌───────────┐  │
│  │  Controller  │  │   Service   │  │  Repository │  │  Scheduler│  │
│  │   (API接口)  │  │  (业务逻辑)  │  │  (数据访问)  │  │ (定时同步) │  │
│  └─────────────┘  └─────────────┘  └─────────────┘  └───────────┘  │
│         │                │                │              │          │
│         └────────────────┴────────────────┴──────────────┘          │
└─────────────────────────────────────────────────────────────────────┘
                                    │
              ┌─────────────────────┴─────────────────────┐
              ▼                                           ▼
┌─────────────────────────────┐              ┌─────────────────────────┐
│    禅道数据库 (MySQL 只读)    │              │   本地数据库 (MySQL)     │
│  ┌─────────┐  ┌─────────┐   │              │  ┌─────────────────┐   │
│  │ zt_story│  │ zt_task │   │              │  │ t_gantt_config  │   │
│  │zt_project│  │ zt_user │   │              │  │ t_view_preference│   │
│  │zt_product│  │zt_taskestimate│            │  │ t_custom_tag    │   │
│  └─────────┘  └─────────┘   │              │  └─────────────────┘   │
└─────────────────────────────┘              └─────────────────────────┘
```

### 2.2 设计原则
1. **只读优先**：不修改禅道任何数据，避免影响生产环境
2. **轻量扩展**：本地数据库存储仅与可视化相关的扩展配置
3. **实时查询**：直接查询禅道数据库，数据与禅道保持同步
4. **模块化**：各功能模块独立，便于后续扩展

---

## 三、技术栈选型

### 3.1 后端
| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.x | 基础框架 |
| MyBatis-Plus | 3.5.x | ORM（同时支持多数据源） |
| Druid | 1.2.x | 数据库连接池 |
| Lombok | 1.18.x | 代码简化 |
| Hutool | 5.8.x | 工具类库 |
| Spring Scheduler | - | 定时任务（缓存预热、数据同步） |

### 3.2 前端
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| TypeScript | 5.x | 类型安全 |
| Vite | 5.x | 构建工具 |
| Element Plus | 2.7.x | UI 组件库 |
| Pinia | 2.1.x | 状态管理 |
| Vue Router | 4.x | 路由管理 |
| ECharts | 5.x | 图表（燃尽图、统计图） |
| @antt/gantt | 或自研 | 甘特图组件 |
| Axios | 1.6.x | HTTP 请求 |

### 3.3 数据库
- **禅道数据源**：MySQL（只读账号）
- **本地数据源**：MySQL / H2（开发环境可用H2）

---

## 四、数据库设计

### 4.1 禅道源表映射（只读，不建实体建表，只映射字段）

#### zt_story（需求表）
```sql
-- 禅道原始表，本项目只读
CREATE TABLE zt_story (
    id MEDIUMINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    product MEDIUMINT NOT NULL DEFAULT 0,
    branch MEDIUMINT NOT NULL DEFAULT 0,
    module MEDIUMINT NOT NULL DEFAULT 0,
    plan TEXT,
    source VARCHAR(20),
    sourceNote VARCHAR(255),
    fromBug MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    title VARCHAR(255) NOT NULL,
    keywords VARCHAR(255),
    type VARCHAR(30) DEFAULT 'story',      -- story:研发需求, requirement:用户需求
    category VARCHAR(20),
    pri TINYINT UNSIGNED NOT NULL DEFAULT 3,
    estimate DECIMAL(12,2) UNSIGNED,
    status VARCHAR(20) NOT NULL,            -- draft, active, closed, changed
    stage VARCHAR(20) NOT NULL,             -- wait, planned, projected, developing, developed, testing, tested, verified, released, closed
    mailto TEXT,
    openedBy VARCHAR(30) NOT NULL,
    openedDate DATETIME,
    assignedTo VARCHAR(30),
    assignedDate DATETIME,
    lastEditedBy VARCHAR(30),
    lastEditedDate DATETIME,
    reviewedBy VARCHAR(255),
    reviewedDate DATETIME,
    closedBy VARCHAR(30),
    closedDate DATETIME,
    closedReason VARCHAR(30),
    toBug MEDIUMINT NOT NULL DEFAULT 0,
    childStories VARCHAR(255),
    linkStories VARCHAR(255),
    linkRequirements VARCHAR(255),
    duplicateStory MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    version SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    deleted ENUM('0','1') NOT NULL DEFAULT '0',
    -- 项目关联通过 zt_projectstory 表
    INDEX idx_product (product),
    INDEX idx_status (status),
    INDEX idx_assignedTo (assignedTo),
    INDEX idx_openedDate (openedDate),
    INDEX idx_deleted (deleted)
);
```

#### zt_task（任务表）
```sql
CREATE TABLE zt_task (
    id MEDIUMINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    project MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    execution MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,  -- 迭代/执行ID
    module MEDIUMINT NOT NULL DEFAULT 0,
    story MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,      -- 关联需求ID
    storyVersion SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    design MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    fromBug MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    fromIssue MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(20) NOT NULL,             -- design, devel, test, study, discuss, ui, ai, affair, misc
    mode VARCHAR(10),                       -- linear(串行), multi(并行)
    pri TINYINT UNSIGNED NOT NULL DEFAULT 3,
    estimate DECIMAL(12,2) UNSIGNED,
    consumed DECIMAL(12,2) UNSIGNED,
    left DECIMAL(12,2) UNSIGNED,
    deadline DATE,
    status VARCHAR(20) NOT NULL,           -- wait, doing, done, pause, cancel, closed
    subStatus VARCHAR(30),
    color VARCHAR(7),
    mailto TEXT,
    desc MEDIUMTEXT,
    openedBy VARCHAR(30) NOT NULL,
    openedDate DATETIME,
    assignedTo VARCHAR(30),
    assignedDate DATETIME,
    estStarted DATE,                        -- 预计开始
    realStarted DATETIME,                   -- 实际开始
    finishedBy VARCHAR(30),
    finishedDate DATETIME,
    finishedList VARCHAR(1000),
    canceledBy VARCHAR(30),
    canceledDate DATETIME,
    closedBy VARCHAR(30),
    closedDate DATETIME,
    closedReason VARCHAR(30),
    lastEditedBy VARCHAR(30),
    lastEditedDate DATETIME,
    activatedDate DATETIME,
    order SMALLINT NOT NULL DEFAULT 0,
    vision VARCHAR(10) DEFAULT 'rnd',
    deleted ENUM('0','1') NOT NULL DEFAULT '0',
    INDEX idx_project (project),
    INDEX idx_execution (execution),
    INDEX idx_story (story),
    INDEX idx_status (status),
    INDEX idx_assignedTo (assignedTo),
    INDEX idx_estStarted (estStarted),
    INDEX idx_deadline (deadline),
    INDEX idx_deleted (deleted)
);
```

#### zt_project（项目/迭代表）
```sql
CREATE TABLE zt_project (
    id MEDIUMINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    project MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    model VARCHAR(30),                      -- scrum, waterfall, kanban
    type VARCHAR(20) NOT NULL,             -- program, project, execution
    parent MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    grade TINYINT UNSIGNED NOT NULL DEFAULT 1,
    name VARCHAR(90) NOT NULL,
    code VARCHAR(45),
    begin DATE,
    end DATE,
    realBegan DATE,
    realEnd DATE,
    days SMALLINT UNSIGNED,
    status VARCHAR(20) NOT NULL,           -- wait, doing, suspended, closed, delay
    subStatus VARCHAR(30),
    pri TINYINT UNSIGNED,
    desc MEDIUMTEXT,
    openedBy VARCHAR(30),
    openedDate DATETIME,
    closedBy VARCHAR(30),
    closedDate DATETIME,
    canceledBy VARCHAR(30),
    canceledDate DATETIME,
    po VARCHAR(30),                         -- 产品经理
    pm VARCHAR(30),                         -- 项目经理
    qd VARCHAR(30),                         -- 测试负责人
    rd VARCHAR(30),                         -- 发布负责人
    acl VARCHAR(10),                        -- open, private, custom
    whitelist VARCHAR(255),
    order MEDIUMINT NOT NULL DEFAULT 0,
    vision VARCHAR(10) DEFAULT 'rnd',
    deleted ENUM('0','1') NOT NULL DEFAULT '0',
    INDEX idx_type (type),
    INDEX idx_parent (parent),
    INDEX idx_status (status),
    INDEX idx_begin (begin),
    INDEX idx_end (end),
    INDEX idx_deleted (deleted)
);
```

#### zt_product（产品表）
```sql
CREATE TABLE zt_product (
    id MEDIUMINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(90) NOT NULL,
    code VARCHAR(45),
    status VARCHAR(30) NOT NULL DEFAULT '', -- normal, closed
    desc MEDIUMTEXT,
    PO VARCHAR(30),
    QD VARCHAR(30),
    RD VARCHAR(30),
    acl VARCHAR(10),
    whitelist VARCHAR(255),
    createdBy VARCHAR(30),
    createdDate DATETIME,
    deleted ENUM('0','1') NOT NULL DEFAULT '0',
    INDEX idx_status (status),
    INDEX idx_deleted (deleted)
);
```

#### zt_projectstory（项目-需求关联表）
```sql
CREATE TABLE zt_projectstory (
    project MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    product MEDIUMINT NOT NULL DEFAULT 0,
    story MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    version SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    order SMALLINT UNSIGNED,
    UNIQUE KEY uk_project_story (project, story),
    INDEX idx_project (project),
    INDEX idx_story (story)
);
```

#### zt_user（用户表）
```sql
CREATE TABLE zt_user (
    id MEDIUMINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    dept MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    account VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(32) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT '',
    realname VARCHAR(100),
    nickname VARCHAR(100),
    commiter TEXT,
    email VARCHAR(90),
    gender CHAR(1),
    dob DATE,
    deleted ENUM('0','1') NOT NULL DEFAULT '0',
    INDEX idx_dept (dept),
    INDEX idx_deleted (deleted)
);
```

#### zt_taskestimate（任务工时表）
```sql
CREATE TABLE zt_taskestimate (
    id MEDIUMINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    task MEDIUMINT UNSIGNED NOT NULL DEFAULT 0,
    date DATE NOT NULL,
    consumed DECIMAL(12,2) UNSIGNED,
    left DECIMAL(12,2) UNSIGNED,
    work MEDIUMTEXT,
    account VARCHAR(30),
    INDEX idx_task (task),
    INDEX idx_date (date),
    INDEX idx_account (account)
);
```

#### zt_module（模块表）
```sql
CREATE TABLE zt_module (
    id MEDIUMINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
    root MEDIUMINT NOT NULL DEFAULT 0,
    name VARCHAR(60) NOT NULL,
    parent MEDIUMINT NOT NULL DEFAULT 0,
    path MEDIUMTEXT,
    grade TINYINT UNSIGNED NOT NULL DEFAULT 0,
    order SMALLINT NOT NULL DEFAULT 0,
    short VARCHAR(30),
    type CHAR(30) NOT NULL,                -- product, story, task, bug, case, doc, feedback, ticket
    owner VARCHAR(30),
    deleted ENUM('0','1') NOT NULL DEFAULT '0',
    INDEX idx_root (root),
    INDEX idx_parent (parent),
    INDEX idx_type (type),
    INDEX idx_deleted (deleted)
);
```

### 4.2 本地扩展表（本项目新建）

本地数据库仅存储与可视化、用户偏好相关的数据，**不存储业务主数据**。

#### t_gantt_config（甘特图配置）
```sql
CREATE TABLE t_gantt_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(30) NOT NULL COMMENT '用户账号',
    project_id MEDIUMINT COMMENT '关联项目ID，NULL表示全局配置',
    config_name VARCHAR(50) NOT NULL COMMENT '配置名称',
    config_json JSON NOT NULL COMMENT '配置内容：时间轴粒度、显示字段、颜色方案、折叠状态等',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认配置',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_project_name (user_id, project_id, config_name),
    INDEX idx_user_project (user_id, project_id)
) COMMENT='甘特图视图配置';
```

#### t_view_preference（视图偏好）
```sql
CREATE TABLE t_view_preference (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(30) NOT NULL,
    view_type VARCHAR(30) NOT NULL COMMENT '视图类型：story_board, task_board, gantt, resource',
    preference_json JSON NOT NULL COMMENT '偏好设置：列宽、排序、筛选条件等',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_view (user_id, view_type)
) COMMENT='用户视图偏好';
```

#### t_custom_tag（自定义标签）
```sql
CREATE TABLE t_custom_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tag_name VARCHAR(50) NOT NULL,
    color VARCHAR(7) NOT NULL DEFAULT '#409EFF',
    scope VARCHAR(20) NOT NULL COMMENT '适用范围：story, task, project',
    scope_id BIGINT COMMENT '关联对象ID，NULL表示全局标签',
    created_by VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_name_scope (tag_name, scope, scope_id)
) COMMENT='自定义标签';
```

#### t_resource_allocation（资源排期扩展）
```sql
CREATE TABLE t_resource_allocation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id VARCHAR(30) NOT NULL COMMENT '用户账号',
    task_id MEDIUMINT NOT NULL COMMENT '禅道任务ID',
    allocation_date DATE NOT NULL COMMENT '排期日期',
    planned_hours DECIMAL(4,1) NOT NULL DEFAULT 8.0 COMMENT '计划工时',
    actual_hours DECIMAL(4,1) COMMENT '实际工时',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_task_date (user_id, task_id, allocation_date),
    INDEX idx_user_date (user_id, allocation_date)
) COMMENT='资源排期扩展表（记录每日任务分配，用于资源负载计算）';
```

---

## 五、核心业务模型

### 5.1 数据流

```
禅道数据库 ──[只读查询]──► 后端Service ──[聚合/计算]──► 前端组件
     │                                              │
     │                                              ▼
     │                                    ┌─────────────────┐
     │                                    │  甘特图数据组装  │
     │                                    │  资源负载计算    │
     │                                    │  燃尽图数据生成  │
     │                                    └─────────────────┘
     │                                              │
     ▼                                              ▼
本地数据库 ◄──[读写]── 扩展配置/用户偏好 ◄──[读写]── 前端交互
```

### 5.2 关键业务逻辑

#### 5.2.1 需求-任务聚合查询
```java
// 伪代码：按项目查询需求及关联任务
List<ProjectStoryDTO> getProjectStoriesWithTasks(Long projectId) {
    // 1. 从 zt_projectstory 查询项目关联的需求ID列表
    List<Long> storyIds = projectStoryMapper.selectStoryIdsByProject(projectId);
    
    // 2. 从 zt_story 批量查询需求详情
    List<Story> stories = storyMapper.selectBatchIds(storyIds);
    
    // 3. 从 zt_task 查询关联任务（按 story 分组）
    Map<Long, List<Task>> taskMap = taskMapper.selectByStoryIds(storyIds)
        .stream().collect(Collectors.groupingBy(Task::getStory));
    
    // 4. 组装DTO
    return stories.stream().map(s -> {
        ProjectStoryDTO dto = new ProjectStoryDTO();
        dto.setStory(s);
        dto.setTasks(taskMap.getOrDefault(s.getId(), Collections.emptyList()));
        dto.setTaskStats(calculateStats(dto.getTasks()));
        return dto;
    }).collect(Collectors.toList());
}
```

#### 5.2.2 甘特图数据组装
```java
// 甘特图节点类型：项目 -> 需求 -> 任务（三级树）
GanttData buildGanttData(Long projectId, GanttConfig config) {
    // 1. 查询项目信息
    Project project = projectMapper.selectById(projectId);
    
    // 2. 查询需求列表（作为甘特图一级节点）
    List<Story> stories = getStoriesByProject(projectId);
    
    // 3. 查询任务列表（作为甘特图二级节点）
    List<Task> tasks = getTasksByProject(projectId);
    Map<Long, List<Task>> taskByStory = tasks.stream()
        .collect(Collectors.groupingBy(Task::getStory));
    
    // 4. 构建树形结构
    List<GanttNode> nodes = new ArrayList<>();
    for (Story story : stories) {
        GanttNode storyNode = convertToNode(story);
        List<Task> storyTasks = taskByStory.getOrDefault(story.getId(), emptyList());
        storyNode.setChildren(storyTasks.stream()
            .map(this::convertToNode).collect(Collectors.toList()));
        nodes.add(storyNode);
    }
    
    // 5. 计算时间范围、进度、依赖
    return new GanttData(project, nodes, calculateTimeRange(nodes));
}
```

#### 5.2.3 资源负载计算
```java
// 按人员+日期计算工时负载
Map<String, List<ResourceLoad>> calculateResourceLoad(Long projectId, 
                                                       LocalDate start, 
                                                       LocalDate end) {
    // 1. 查询项目任务及工时
    List<Task> tasks = taskMapper.selectByProjectAndDateRange(projectId, start, end);
    
    // 2. 查询任务每日工时记录（zt_taskestimate）
    List<TaskEstimate> estimates = estimateMapper.selectByTasksAndDateRange(
        tasks.stream().map(Task::getId).collect(Collectors.toList()), start, end);
    
    // 3. 按人员和日期聚合
    Map<String, Map<LocalDate, BigDecimal>> loadMap = estimates.stream()
        .collect(Collectors.groupingBy(
            TaskEstimate::getAccount,
            Collectors.groupingBy(
                e -> e.getDate().toLocalDate(),
                Collectors.reducing(BigDecimal.ZERO, 
                    TaskEstimate::getConsumed, BigDecimal::add)
            )
        ));
    
    // 4. 填充空日期，计算饱和度
    return buildResourceLoadList(loadMap, start, end);
}
```

---

## 六、API 接口设计

### 6.1 接口规范
- 基础路径：`/api/v1`
- 响应格式统一：
```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1717315200000
}
```

### 6.2 接口列表

#### 产品模块（Product）
```
GET    /api/v1/products                          获取产品列表
GET    /api/v1/products/{id}                     获取产品详情
GET    /api/v1/products/{id}/modules             获取产品模块树
GET    /api/v1/products/{id}/statistics          获取产品统计（需求数、完成率等）
```

#### 项目模块（Project）
```
GET    /api/v1/projects                          获取项目列表（支持按类型筛选）
GET    /api/v1/projects/{id}                     获取项目详情
GET    /api/v1/projects/{id}/iterations          获取项目下的迭代/执行列表
GET    /api/v1/projects/{id}/members             获取项目成员
GET    /api/v1/projects/{id}/statistics          获取项目统计（进度、延期预警）
```

#### 需求模块（Story）
```
GET    /api/v1/stories                           获取需求列表（支持多维度筛选）
GET    /api/v1/stories/{id}                      获取需求详情
GET    /api/v1/stories/{id}/tasks                获取需求关联的任务列表
GET    /api/v1/stories/{id}/history              获取需求变更历史
GET    /api/v1/stories/statistics/overview       获取需求统计概览
```

#### 任务模块（Task）
```
GET    /api/v1/tasks                             获取任务列表（支持多维度筛选）
GET    /api/v1/tasks/{id}                        获取任务详情
GET    /api/v1/tasks/{id}/estimates              获取任务工时记录
GET    /api/v1/tasks/statistics/overview         获取任务统计概览
GET    /api/v1/tasks/board                       获取任务看板数据（按状态分组）
```

#### 甘特图模块（Gantt）
```
GET    /api/v1/gantt/projects/{projectId}        获取项目甘特图数据
GET    /api/v1/gantt/configs                     获取用户甘特图配置列表
POST   /api/v1/gantt/configs                     保存甘特图配置
PUT    /api/v1/gantt/configs/{id}                更新甘特图配置
DELETE /api/v1/gantt/configs/{id}               删除甘特图配置
GET    /api/v1/gantt/configs/default             获取默认甘特图配置
```

#### 资源排期模块（Resource）
```
GET    /api/v1/resources/projects/{projectId}    获取项目资源排期
GET    /api/v1/resources/users/{account}         获取用户任务排期
GET    /api/v1/resources/load                    获取资源负载数据
GET    /api/v1/resources/saturation              获取资源饱和度分析
```

#### 统计报表模块（Report）
```
GET    /api/v1/reports/burn-down/{projectId}     获取燃尽图数据
GET    /api/v1/reports/progress/{projectId}      获取项目进度报告
GET    /api/v1/reports/delay-warning             获取延期预警列表
GET    /api/v1/reports/velocity                  获取团队速率统计
GET    /api/v1/reports/workload                  获取工作量分布统计
```

#### 用户模块（User）
```
GET    /api/v1/users                             获取用户列表
GET    /api/v1/users/{account}                   获取用户详情
GET    /api/v1/users/{account}/tasks             获取用户负责的任务
GET    /api/v1/users/{account}/stories           获取用户负责的需求
```

#### 视图偏好模块（Preference）
```
GET    /api/v1/preferences/{viewType}            获取视图偏好
PUT    /api/v1/preferences/{viewType}            保存视图偏好
```

### 6.3 关键接口详细设计

#### 获取需求列表（含筛选）
```
GET /api/v1/stories?page=1&size=20&productId=1&projectId=2&status=active&assignedTo=zhangsan
```
响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1001,
        "title": "用户登录功能",
        "type": "story",
        "status": "active",
        "stage": "developing",
        "pri": 1,
        "estimate": 16.0,
        "openedBy": "lisi",
        "openedDate": "2024-01-15T09:00:00",
        "assignedTo": "zhangsan",
        "assignedDate": "2024-01-16T10:00:00",
        "product": { "id": 1, "name": "电商平台" },
        "project": { "id": 2, "name": "V2.0迭代" },
        "module": { "id": 10, "name": "用户中心" },
        "taskCount": 5,
        "taskCompletedCount": 2,
        "progress": 40
      }
    ],
    "total": 156,
    "size": 20,
    "current": 1,
    "pages": 8
  }
}
```

#### 获取甘特图数据
```
GET /api/v1/gantt/projects/2?startDate=2024-01-01&endDate=2024-03-31
```
响应：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "project": {
      "id": 2,
      "name": "V2.0迭代",
      "begin": "2024-01-01",
      "end": "2024-03-31"
    },
    "timeRange": {
      "start": "2024-01-01",
      "end": "2024-03-31"
    },
    "nodes": [
      {
        "id": "story_1001",
        "type": "story",
        "name": "用户登录功能",
        "start": "2024-01-15",
        "end": "2024-02-15",
        "progress": 40,
        "status": "active",
        "assignedTo": "zhangsan",
        "children": [
          {
            "id": "task_2001",
            "type": "task",
            "name": "登录页面UI设计",
            "start": "2024-01-15",
            "end": "2024-01-20",
            "progress": 100,
            "status": "done",
            "assignedTo": "wangwu",
            "estimate": 16,
            "consumed": 16,
            "left": 0,
            "dependencies": []
          },
          {
            "id": "task_2002",
            "type": "task",
            "name": "登录接口开发",
            "start": "2024-01-21",
            "end": "2024-02-05",
            "progress": 60,
            "status": "doing",
            "assignedTo": "zhangsan",
            "estimate": 24,
            "consumed": 14.5,
            "left": 10,
            "dependencies": ["task_2001"]
          }
        ]
      }
    ]
  }
}
```

---

## 七、前端页面设计

### 7.1 页面路由结构

```
/                           首页/仪表盘
├── /dashboard              数据看板（项目概览、延期预警、我的任务）
├── /products               产品列表
│   └── /products/:id       产品详情（需求列表、模块分布）
├── /projects               项目列表
│   └── /projects/:id       项目详情
│       ├── /projects/:id/stories     项目需求
│       ├── /projects/:id/tasks       项目任务
│       ├── /projects/:id/gantt       项目甘特图
│       └── /projects/:id/resources   资源排期
├── /stories                需求列表（全局）
├── /tasks                  任务列表（全局）
├── /resources              资源管理
│   ├── /resources/overview 资源概览
│   └── /resources/:account 个人排期
├── /reports                统计报表
│   ├── /reports/burn-down  燃尽图
│   ├── /reports/progress   进度报告
│   └── /reports/workload   工作量统计
└── /settings               系统设置
    ├── /settings/gantt     甘特图配置
    └── /settings/tags      标签管理
```

### 7.2 核心页面说明

#### 页面1：数据看板（Dashboard）
- 顶部统计卡片：活跃项目数、进行中需求数、待处理任务数、延期预警数
- 左侧：我的任务列表（按优先级排序）
- 中间：项目进度概览（进度条/环形图）
- 右侧：延期预警列表（红色高亮）

#### 页面2：需求列表（Story List）
- 筛选栏：产品、项目、模块、状态、优先级、负责人、时间范围
- 表格列：ID、标题、优先级、状态、阶段、预计工时、进度、负责人、计划时间
- 操作：查看详情、跳转禅道、查看关联任务
- 视图切换：表格视图 / 卡片视图（看板）

#### 页面3：任务看板（Task Board）
- 筛选栏：项目、迭代、负责人、类型
- 看板视图：按状态分栏（未开始 / 进行中 / 已完成 / 已关闭）
- 列表视图：详细表格
- 需求聚合视图：按需求分组展示任务

#### 页面4：甘特图（Gantt Chart）
- 工具栏：缩放控制（日/周/月）、今天定位、导出图片、配置切换
- 左侧树：可折叠的需求-任务树
- 右侧时间轴：任务条（颜色按状态区分）、依赖箭头、进度百分比
- 交互：点击任务条显示详情弹窗

#### 页面5：资源排期（Resource Schedule）
- 顶部：人员筛选、时间范围选择
- 主体：日历/时间轴网格，每人一行，每日一格
- 格子内容：当天分配的任务、计划工时、实际工时
- 颜色编码：饱和度 <70% 绿色，70-100% 黄色，>100% 红色

---

## 八、甘特图详细设计

### 8.1 甘特图数据结构

```typescript
interface GanttNode {
  id: string;              // 唯一标识：story_1001 / task_2001
  type: 'story' | 'task' | 'milestone';
  name: string;
  start: string;           // ISO日期
  end: string;
  progress: number;        // 0-100
  status: string;
  assignedTo: string;
  estimate?: number;
  consumed?: number;
  left?: number;
  children?: GanttNode[];  // 子节点
  dependencies?: string[]; // 依赖节点ID列表
  color?: string;          // 自定义颜色
  collapsed?: boolean;     // 是否折叠
}

interface GanttData {
  project: {
    id: number;
    name: string;
    begin: string;
    end: string;
  };
  timeRange: {
    start: string;
    end: string;
  };
  nodes: GanttNode[];
}
```

### 8.2 时间计算逻辑

```typescript
// 任务条时间计算
function calculateTaskDates(task: Task): { start: Date; end: Date } {
  let start: Date;
  let end: Date;
  
  if (task.estStarted) {
    start = new Date(task.estStarted);
  } else if (task.openedDate) {
    start = new Date(task.openedDate);
  } else {
    start = new Date();
  }
  
  if (task.deadline) {
    end = new Date(task.deadline);
  } else if (task.estimate) {
    // 按工时估算：1天=8小时
    const days = Math.ceil(task.estimate / 8);
    end = addBusinessDays(start, days);
  } else {
    end = addBusinessDays(start, 1);
  }
  
  return { start, end };
}

// 需求时间范围 = 子任务的最早开始 ~ 最晚结束
function calculateStoryDates(tasks: Task[]): { start: Date; end: Date } {
  const taskDates = tasks.map(calculateTaskDates);
  return {
    start: min(taskDates.map(d => d.start)),
    end: max(taskDates.map(d => d.end))
  };
}
```

### 8.3 甘特图组件选型建议

| 方案 | 优点 | 缺点 |
|------|------|------|
| **@antt/gantt** | Vue3原生、中文文档、功能完善 | 社区较小 |
| **dhtmlx-gantt** | 功能极其强大、成熟稳定 | 商业软件（有GPL开源版） |
| **自研Canvas/SVG** | 完全可控、无依赖 | 开发成本高 |
| **gantt-schedule-timeline-calendar** | 现代化、性能好 | 学习成本较高 |

**推荐**：先尝试 `@antt/gantt` 或 `dhtmlx-gantt` 的开源版本，不满足需求时再自研。

---

## 九、项目结构

### 9.1 后端项目结构（Spring Boot）

```
zen-gantt-server/
├── pom.xml
├── src/
│   └── main/
│       ├── java/
│       │   └── com/zengantt/server/
│       │       ├── ZenGanttApplication.java
│       │       ├── config/
│       │       │   ├── DruidConfig.java
│       │       │   ├── MybatisPlusConfig.java
│       │       │   ├── WebConfig.java
│       │       │   └── DataSourceConfig.java        # 多数据源配置
│       │       ├── controller/
│       │       │   ├── ProductController.java
│       │       │   ├── ProjectController.java
│       │       │   ├── StoryController.java
│       │       │   ├── TaskController.java
│       │       │   ├── GanttController.java
│       │       │   ├── ResourceController.java
│       │       │   ├── ReportController.java
│       │       │   └── UserController.java
│       │       ├── service/
│       │       │   ├── ProductService.java
│       │       │   ├── ProjectService.java
│       │       │   ├── StoryService.java
│       │       │   ├── TaskService.java
│       │       │   ├── GanttService.java
│       │       │   ├── ResourceService.java
│       │       │   ├── ReportService.java
│       │       │   └── impl/
│       │       ├── mapper/
│       │       │   ├── zen/                              # 禅道数据源Mapper
│       │       │   │   ├── StoryMapper.java
│       │       │   │   ├── TaskMapper.java
│       │       │   │   ├── ProjectMapper.java
│       │       │   │   ├── ProductMapper.java
│       │       │   │   ├── UserMapper.java
│       │       │   │   ├── TaskEstimateMapper.java
│       │       │   │   ├── ProjectStoryMapper.java
│       │       │   │   └── ModuleMapper.java
│       │       │   └── local/                            # 本地数据源Mapper
│       │       │       ├── GanttConfigMapper.java
│       │       │       ├── ViewPreferenceMapper.java
│       │       │       └── CustomTagMapper.java
│       │       ├── entity/
│       │       │   ├── zen/                              # 禅道实体
│       │       │   │   ├── Story.java
│       │       │   │   ├── Task.java
│       │       │   │   ├── Project.java
│       │       │   │   ├── Product.java
│       │       │   │   ├── User.java
│       │       │   │   ├── TaskEstimate.java
│       │       │   │   ├── ProjectStory.java
│       │       │   │   └── Module.java
│       │       │   └── local/                            # 本地实体
│       │       │       ├── GanttConfig.java
│       │       │       ├── ViewPreference.java
│       │       │       └── CustomTag.java
│       │       ├── dto/
│       │       │   ├── response/
│       │       │   │   ├── Result.java
│       │       │   │   ├── StoryDTO.java
│       │       │   │   ├── TaskDTO.java
│       │       │   │   ├── ProjectStoryDTO.java
│       │       │   │   ├── GanttDataDTO.java
│       │       │   │   ├── GanttNodeDTO.java
│       │       │   │   ├── ResourceLoadDTO.java
│       │       │   │   └── BurnDownDTO.java
│       │       │   └── request/
│       │       │       ├── StoryQueryRequest.java
│       │       │       ├── TaskQueryRequest.java
│       │       │       └── GanttConfigRequest.java
│       │       ├── vo/                                   # 视图对象（复杂组装）
│       │       │   ├── StoryDetailVO.java
│       │       │   ├── TaskDetailVO.java
│       │       │   └── ProjectOverviewVO.java
│       │       ├── enums/
│       │       │   ├── StoryStatusEnum.java
│       │       │   ├── StoryStageEnum.java
│       │       │   ├── TaskStatusEnum.java
│       │       │   ├── TaskTypeEnum.java
│       │       │   └── ProjectTypeEnum.java
│       │       └── util/
│       │           ├── DateUtil.java
│       │           └── BusinessDayCalculator.java
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           ├── application-prod.yml
│           └── mapper/
│               ├── zen/
│               │   ├── StoryMapper.xml
│               │   ├── TaskMapper.xml
│               │   └── ...
│               └── local/
│                   └── ...
```

### 9.2 前端项目结构（Vue 3）

```
zen-gantt-web/
├── package.json
├── vite.config.ts
├── tsconfig.json
├── index.html
├── src/
│   ├── main.ts
│   ├── App.vue
│   ├── router/
│   │   └── index.ts
│   ├── stores/
│   │   ├── user.ts
│   │   ├── project.ts
│   │   └── settings.ts
│   ├── api/
│   │   ├── request.ts             # Axios封装
│   │   ├── product.ts
│   │   ├── project.ts
│   │   ├── story.ts
│   │   ├── task.ts
│   │   ├── gantt.ts
│   │   ├── resource.ts
│   │   ├── report.ts
│   │   └── user.ts
│   ├── views/
│   │   ├── Dashboard.vue
│   │   ├── ProductList.vue
│   │   ├── ProductDetail.vue
│   │   ├── ProjectList.vue
│   │   ├── ProjectDetail.vue
│   │   ├── StoryList.vue
│   │   ├── StoryDetail.vue
│   │   ├── TaskList.vue
│   │   ├── TaskBoard.vue
│   │   ├── GanttView.vue
│   │   ├── ResourceOverview.vue
│   │   ├── ResourceDetail.vue
│   │   ├── ReportBurnDown.vue
│   │   ├── ReportProgress.vue
│   │   └── ReportWorkload.vue
│   ├── components/
│   │   ├── common/
│   │   │   ├── PageHeader.vue
│   │   │   ├── FilterBar.vue
│   │   │   ├── StatusTag.vue
│   │   │   ├── PriorityTag.vue
│   │   │   └── ProgressBar.vue
│   │   ├── gantt/
│   │   │   ├── GanttChart.vue
│   │   │   ├── GanttTree.vue
│   │   │   ├── GanttTimeline.vue
│   │   │   ├── GanttTaskBar.vue
│   │   │   └── GanttToolbar.vue
│   │   ├── dashboard/
│   │   │   ├── StatCard.vue
│   │   │   ├── MyTaskList.vue
│   │   │   ├── ProjectProgress.vue
│   │   │   └── DelayWarning.vue
│   │   ├── story/
│   │   │   ├── StoryTable.vue
│   │   │   ├── StoryCard.vue
│   │   │   └── StoryFilter.vue
│   │   ├── task/
│   │   │   ├── TaskTable.vue
│   │   │   ├── TaskKanban.vue
│   │   │   └── TaskFilter.vue
│   │   └── resource/
│   │       ├── ResourceCalendar.vue
│   │       ├── ResourceLoadChart.vue
│   │       └── UserSchedule.vue
│   ├── composables/
│   │   ├── useGantt.ts
│   │   ├── useFilter.ts
│   │   └── useDateRange.ts
│   ├── types/
│   │   ├── story.ts
│   │   ├── task.ts
│   │   ├── project.ts
│   │   ├── gantt.ts
│   │   └── api.ts
│   ├── utils/
│   │   ├── date.ts
│   │   ├── format.ts
│   │   └── constants.ts
│   └── styles/
│       ├── variables.scss
│       └── index.scss
└── public/
```

---

## 十、数据同步与缓存策略

### 10.1 策略说明

由于是**只读直连禅道数据库**，数据同步策略相对简单：

| 数据类型 | 同步方式 | 说明 |
|---------|---------|------|
| 需求、任务、项目 | 实时查询 | 每次请求直接查禅道DB，数据最新 |
| 统计聚合数据 | 定时缓存 | 燃尽图、统计报表等计算量大，定时刷新Redis缓存 |
| 用户视图偏好 | 本地读写 | 存本地数据库，与用户账号关联 |

### 10.2 缓存设计

```java
// Redis Key 设计
String BURN_DOWN_KEY = "zen:gantt:burn-down:{projectId}:{date}";
String PROJECT_STATS_KEY = "zen:gantt:project-stats:{projectId}";
String USER_PREFERENCE_KEY = "zen:gantt:preference:{userId}:{viewType}";

// 缓存过期时间
BURN_DOWN_KEY: Duration.ofHours(1)      // 燃尽图1小时刷新
PROJECT_STATS_KEY: Duration.ofMinutes(30) // 项目统计30分钟刷新
USER_PREFERENCE_KEY: Duration.ofDays(7)   // 用户偏好长期缓存
```

### 10.3 定时任务

```java
@Component
public class DataSyncJob {
    
    @Scheduled(cron = "0 0 */1 * * ?")  // 每小时执行
    public void refreshBurnDownCache() {
        // 刷新所有活跃项目的燃尽图缓存
        List<Long> activeProjects = projectService.getActiveProjectIds();
        activeProjects.forEach(projectId -> {
            BurnDownData data = reportService.calculateBurnDown(projectId);
            redisTemplate.opsForValue().set(
                "zen:gantt:burn-down:" + projectId + ":" + LocalDate.now(),
                data,
                Duration.ofHours(2)
            );
        });
    }
    
    @Scheduled(cron = "0 */30 * * * ?")  // 每30分钟执行
    public void refreshProjectStats() {
        // 刷新项目统计缓存
    }
}
```

---

## 十一、安全设计

### 11.1 数据库安全
- 禅道数据库账号配置为**只读权限**（SELECT only）
- 使用独立账号，与禅道应用账号分离
- 数据库连接使用 SSL 加密（生产环境）

### 11.2 接口安全
- 禅道用户体系接入（可选）：通过禅道 `zt_user` 表验证账号
- 或独立登录体系，与禅道账号映射
- API 增加请求频率限制（Rate Limiting）

### 11.3 数据隔离
- 按产品/项目做数据权限隔离
- 用户只能查看其有权限的项目数据（通过禅道 `zt_team` 表判断成员关系）

---

## 十二、部署方案

### 12.1 开发环境
```yaml
# docker-compose.yml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - ZENTAO_DB_URL=jdbc:mysql://zentao-host:3306/zentao
      - ZENTAO_DB_USER=zentao_readonly
      - ZENTAO_DB_PASSWORD=xxx
      - LOCAL_DB_URL=jdbc:h2:mem:localdb
  
  web:
    build: ./zen-gantt-web
    ports:
      - "3000:80"
```

### 12.2 生产环境
- 后端：Spring Boot Jar 部署（Docker / K8s）
- 前端：Nginx 静态资源部署
- 数据库：
  - 禅道数据库：复用现有禅道MySQL（只读账号）
  - 本地数据库：独立MySQL实例或复用现有DB

---

## 十三、里程碑规划

| 阶段 | 内容 | 预估工期 |
|------|------|---------|
| **M1：基础框架** | 项目搭建、多数据源配置、基础API、前端路由 | 3天 |
| **M2：需求&任务** | 需求列表/详情、任务列表/详情、筛选查询 | 5天 |
| **M3：甘特图** | 甘特图数据接口、甘特图组件集成、交互优化 | 7天 |
| **M4：资源排期** | 资源负载计算、资源日历视图、饱和度分析 | 5天 |
| **M5：统计报表** | 燃尽图、进度报告、工作量统计、延期预警 | 5天 |
| **M6：优化上线** | 性能优化、缓存调优、UI打磨、部署文档 | 5天 |

**总预估：约30人天**

---

## 十四、风险与应对

| 风险 | 影响 | 应对措施 |
|------|------|---------|
| 禅道表结构升级 | 中 | 使用MyBatis-Plus，字段映射灵活；升级后快速适配 |
| 禅道数据库性能压力 | 中 | 增加Redis缓存、优化SQL索引、限制单次查询数据量 |
| 甘特图组件不满足需求 | 高 | 预留自研方案，先评估开源组件再决定 |
| 数据量大导致查询慢 | 中 | 分页查询、按需加载、前端虚拟滚动 |
| 禅道账号体系差异 | 低 | 支持禅道账号直接登录或独立账号映射 |

---

## 附录：禅道关键查询SQL参考

```sql
-- 1. 查询项目下的需求列表（含关联项目信息）
SELECT s.*, p.name as project_name, pr.name as product_name
FROM zt_story s
JOIN zt_projectstory ps ON s.id = ps.story
LEFT JOIN zt_project p ON ps.project = p.id
LEFT JOIN zt_product pr ON s.product = pr.id
WHERE ps.project = ? AND s.deleted = '0'
ORDER BY s.pri, s.id;

-- 2. 查询需求关联的任务
SELECT t.*, u.realname as assigned_name
FROM zt_task t
LEFT JOIN zt_user u ON t.assignedTo = u.account
WHERE t.story = ? AND t.deleted = '0'
ORDER BY t.pri, t.id;

-- 3. 查询项目成员及任务数
SELECT u.account, u.realname, COUNT(t.id) as task_count,
       SUM(t.consumed) as total_consumed,
       SUM(t.left) as total_left
FROM zt_team tm
JOIN zt_user u ON tm.account = u.account
LEFT JOIN zt_task t ON t.assignedTo = u.account AND t.project = tm.root AND t.deleted = '0'
WHERE tm.root = ? AND tm.type = 'project'
GROUP BY u.account;

-- 4. 查询任务每日工时（用于资源负载）
SELECT account, date, SUM(consumed) as daily_consumed
FROM zt_taskestimate
WHERE task IN (SELECT id FROM zt_task WHERE project = ? AND deleted = '0')
  AND date BETWEEN ? AND ?
GROUP BY account, date
ORDER BY account, date;

-- 5. 查询项目延期任务
SELECT * FROM zt_task
WHERE project = ? AND deleted = '0' AND status IN ('wait', 'doing')
  AND deadline < CURDATE();
```
