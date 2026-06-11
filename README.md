# Zen Gantt - 禅道甘特图 & 发布文档系统

基于禅道（Zentao）数据构建的甘特图可视化与发布文档管理平台。

---

## 项目简介

Zen Gantt 是一个连接禅道项目管理系统的可视化工具，提供：

- **甘特图视图** — 基于禅道项目/迭代/任务数据生成甘特图
- **需求管理** — 查看、筛选、跟踪禅道需求（Story）
- **任务管理** — 任务看板、任务列表、资源概览
- **发布文档系统** — 标准化的发布文档模板，支持自定义章节、SQL 校验、工厂/合并/数据库/中间件管理

---

## 技术栈

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4+ | 框架 |
| Vite | 5.0+ | 构建工具 |
| TypeScript | 5.3+ | 类型系统 |
| Element Plus | 2.5+ | UI 组件库 |
| Vue Router | 4.2+ | 路由 |
| Pinia | 2.1+ | 状态管理 |
| SCSS | — | 样式预处理 |

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.18 | 框架 |
| MyBatis-Plus | 3.5.3.1 | ORM |
| Dynamic Datasource | 3.6.1 | 多数据源 |
| H2 Database | 2.1+ | 本地数据存储 |
| MySQL Connector | 8.0+ | 禅道数据源 |
| Druid | 1.2+ | 连接池 |
| Lombok | 1.18+ | 代码简化 |

---

## 功能特性

### 甘特图模块
- 项目/迭代层级甘特图展示
- 任务依赖关系可视化
- 进度追踪与延期预警
- 支持按产品、项目、迭代筛选

### 需求管理
- 禅道需求列表同步
- 按状态、优先级、模块筛选
- 需求详情与关联任务查看

### 任务管理
- 任务看板（Kanban）视图
- 任务列表与高级筛选
- 资源工作量概览
- 燃尽图（Burn-down Chart）

### 发布文档系统
- **标准模板** — 预置 IMS-3.0 标准发布文档模板（22 个章节）
- **自定义章节** — 支持添加、删除、调整自定义章节
- **SQL 校验** — 内置 SQL 语法校验，禁止 SELECT 语句
- **工厂管理** — 发布工厂列表与状态跟踪
- **代码合并** — 后端/前端合并状态、API 打包状态
- **数据库脚本** — DDL/DML 分类管理、执行状态跟踪
- **中间件配置** — Nacos、RabbitMQ 等配置项管理
- **富文本编辑** — 支持 Markdown 与富文本混排

---

## 目录结构

```
zen-gantt/
├── zen-gantt-web/              # 前端项目
│   ├── src/
│   │   ├── api/                # API 接口封装
│   │   ├── components/         # 公共组件
│   │   ├── router/             # 路由配置
│   │   ├── stores/             # Pinia 状态管理
│   │   ├── styles/             # 全局样式
│   │   ├── types/              # TypeScript 类型定义
│   │   ├── views/              # 页面视图
│   │   │   ├── release-edit/   # 发布文档编辑子组件
│   │   │   └── ...             # 其他页面
│   │   └── main.ts             # 入口文件
│   ├── index.html
│   ├── package.json
│   ├── tsconfig.json
│   └── vite.config.ts
│
├── zen-gantt-server/           # 后端项目
│   ├── src/main/java/
│   │   └── com/zengantt/server/
│   │       ├── config/         # 配置类
│   │       ├── controller/     # REST API 控制器
│   │       ├── dto/            # 数据传输对象
│   │       ├── entity/         # 实体类
│   │       │   ├── local/      # 本地 H2 实体
│   │       │   └── zen/        # 禅道 MySQL 实体
│   │       ├── mapper/         # MyBatis-Plus Mapper
│   │       ├── service/        # 业务逻辑层
│   │       └── ZenGanttApplication.java
│   ├── src/main/resources/
│   │   ├── application.yml     # 主配置
│   │   ├── application-dev.yml # 开发环境配置
│   │   ├── application-prod.yml# 生产环境配置
│   │   └── schema.sql          # H2 初始化脚本
│   └── pom.xml
│
├── DESIGN.md                   # 系统设计文档
├── PLAN.md                     # 开发计划
├── PROGRESS.md                 # 进度记录
├── RELEASE_DOC_TECH_SPEC.md    # 发布文档技术方案
└── README.md                   # 本文件
```

---

## 本地启动

### 环境要求

| 工具 | 版本 | 检查命令 |
|------|------|---------|
| Java | 17+ | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| Node.js | 18+ | `node -v` |
| npm | 9+ | `npm -v` |

### 1. 克隆仓库

```bash
git clone https://github.com/wangyuyang0519-ai/zen-gantt.git
cd zen-gantt
```

### 2. 启动后端（端口 8080）

```bash
cd zen-gantt-server

# 设置禅道数据库密码（必须）
export ZENTAO_PASSWORD="你的禅道密码"

# 开发模式启动
mvn spring-boot:run

# 或打包后启动
mvn package -DskipTests
java -jar target/zen-gantt-server-1.0.0-SNAPSHOT.jar
```

**验证后端**：访问 http://localhost:8080/api/v1/projects 应返回项目列表 JSON。

### 3. 启动前端（端口 3000）

```bash
cd zen-gantt-web

# 安装依赖（首次）
npm install

# 启动开发服务器
npm run dev
```

**验证前端**：访问 http://localhost:3000 应看到系统界面。

---

## 配置说明

### 禅道数据源

禅道数据库连接信息在 `zen-gantt-server/src/main/resources/application.yml` 中配置：

```yaml
spring:
  datasource:
    dynamic:
      datasource:
        zentao:
          url: jdbc:mysql://zentao.dtsimple.pro:3306/zentao?...
          username: ims
          password: ${ZENTAO_PASSWORD:}  # 通过环境变量传入
```

**注意**：密码通过 `ZENTAO_PASSWORD` 环境变量传入，不要硬编码到配置文件中。

### 本地 H2 数据库

本地数据（发布文档、模板、配置等）存储在 H2 内存数据库中，启动时自动执行 `schema.sql` 初始化表结构。

H2 Console 地址：http://localhost:8080/h2-console
- JDBC URL：`jdbc:h2:mem:localdb`
- 用户名：`sa`
- 密码：（留空）

---

## API 文档

### 禅道数据 API（只读）

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/v1/projects` | GET | 项目/迭代列表 |
| `/api/v1/products` | GET | 产品列表 |
| `/api/v1/stories` | GET | 需求列表（支持分页、筛选） |
| `/api/v1/tasks` | GET | 任务列表（支持分页、筛选） |
| `/api/v1/tasks/board` | GET | 任务看板数据 |
| `/api/v1/users` | GET | 用户列表 |
| `/api/v1/gantt/{projectId}` | GET | 甘特图数据 |

### 发布文档 API（读写）

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/v1/releases` | GET | 发布文档列表 |
| `/api/v1/releases` | POST | 创建发布文档 |
| `/api/v1/releases/{id}` | GET | 发布文档详情 |
| `/api/v1/releases/{id}` | PUT | 更新发布文档 |
| `/api/v1/releases/{id}` | DELETE | 删除发布文档 |
| `/api/v1/releases/{id}/sections` | POST | 添加章节 |
| `/api/v1/releases/{id}/sections/{sectionId}` | PUT | 更新章节 |
| `/api/v1/releases/{id}/sections/{sectionId}` | DELETE | 删除章节 |
| `/api/v1/releases/{id}/factories` | POST | 添加工厂 |
| `/api/v1/releases/{id}/merges` | POST | 添加合并记录 |
| `/api/v1/releases/{id}/db-scripts` | POST | 添加数据库脚本 |
| `/api/v1/releases/{id}/middleware-configs` | POST | 添加中间件配置 |
| `/api/v1/templates` | GET | 模板列表 |
| `/api/v1/sql/validate` | POST | SQL 语法校验 |

---

## 开发规范

### 数据库字段映射

禅道数据库使用驼峰命名字段（如 `realBegan`、`openedBy`），因此 MyBatis-Plus 配置中关闭了 `map-underscore-to-camel-case`：

```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: false
```

对于 MySQL 保留关键字（如 `desc`、`order`），在实体类中使用 `@TableField("\`字段名\`")` 进行转义。

### 多数据源切换

- **禅道数据源**（`@DS("zentao")`）：只读，用于查询项目、需求、任务等
- **本地数据源**（`@DS("local")`）：读写，用于发布文档、模板、配置等

默认数据源为 `zentao`，本地实体操作需显式标注 `@DS("local")`。

---

## 常见问题

### Q: 后端启动报错 `ZENTAO_PASSWORD` 相关？
确保已执行 `export ZENTAO_PASSWORD="你的密码"`，或在 IDE 的 Environment Variables 中配置。

### Q: 禅道 API 返回 500？
检查网络是否能访问 `zentao.dtsimple.pro:3306`，或确认密码正确。查看后端日志获取详细错误信息。

### Q: 前后端端口冲突？
检查是否有其他程序占用 8080 或 3000 端口，或修改 `application.yml` 中的 `server.port`。

### Q: H2 数据库数据丢失？
H2 使用内存模式（`jdbc:h2:mem:localdb`），应用重启后数据会清空。如需持久化，可改为文件模式：`jdbc:h2:file:./localdb`。

---

## 更新日志

### v1.0.0 (2025-06)
- 甘特图可视化
- 需求/任务管理
- 发布文档系统（标准模板 + 自定义章节）
- SQL 校验服务
- 多数据源支持（禅道 MySQL + 本地 H2）

---

## License

MIT
