# IMS-3.0 发布文档功能 —— 技术方案（修订版 v2）

> 基于 zen-gantt 项目（Vue 3 + Spring Boot）扩展  
> 修订日期：2026-06-06  
> 修订内容：支持自定义流程、SQL语法校验、去掉导出、纯手动维护

---

## 一、修订说明

| 调整项 | 原方案 | 修订后 |
|--------|--------|--------|
| 章节结构 | 固定标准章节 | 标准章节 + 自定义章节，可动态增删 |
| SQL脚本 | 文件上传 + 文本 | 仅文本输入，**集成SQL语法校验** |
| 导出功能 | PDF / Markdown / 钉钉文档 | **一期不做** |
| 代码合并 | 预留GitLab接口 | **纯手动维护**，不接入外部系统 |

---

## 二、文档结构（动态章节）

### 2.1 标准章节（默认加载，不可删除）

```
IMS-3.0发布文档 V{版本号}
├── 1. 升级内容
│   ├── 1.1 需求列表
│   ├── 1.2 发布工厂列表
│   └── 1.3 测试报告
├── 2. 代码合并
│   ├── 2.1 后端合并
│   └── 2.2 前端合并
├── 3. 升级操作步骤
│   ├── 3.1 数据库相关升级
│   │   ├── 3.1.1 数据库DDL
│   │   ├── 3.1.2 数据库DML
│   │   ├── 3.1.3 定时任务
│   │   └── 3.1.4 打印模版同步
│   ├── 3.2 中间件相关升级
│   │   ├── 3.2.1 NACOS配置中心
│   │   └── 3.2.2 RabbitMQ消息队列
│   ├── 3.3 应用发布
│   ├── 3.4 系统基础数据维护
│   └── 3.5 产品&实施验收
└── 4. 回滚操作步骤
```

### 2.2 自定义章节（用户动态添加）

用户可在任意位置插入自定义章节，例如：

```
├── 3.6 线外报工重新分配          ← 自定义章节
│   ├── 执行脚本: [shell命令]
│   ├── 备注: [操作说明]
│   └── 状态: [待执行/已执行/跳过]
├── 3.7 同步物料清单数据到WMS     ← 自定义章节
│   ├── 执行脚本: [curl命令]
│   └── 备注: [数据范围说明]
```

自定义章节字段：
- `section_name`：章节名称（用户自定义）
- `script_content`：执行脚本/命令（代码编辑器）
- `remark`：备注说明（富文本）
- `exec_status`：执行状态（待执行/已执行/执行失败/跳过）
- `exec_result`：执行结果记录
- `exec_time`：执行时间

---

## 三、数据库设计（修订）

### 3.1 发布文档主表（不变）

```sql
CREATE TABLE t_release_doc (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_no VARCHAR(50) NOT NULL COMMENT '文档编号',
    title VARCHAR(200) NOT NULL COMMENT '文档标题',
    version VARCHAR(50) NOT NULL COMMENT '版本号',
    zentao_project_id MEDIUMINT COMMENT '关联禅道项目ID',
    zentao_execution_id MEDIUMINT COMMENT '关联禅道迭代ID',
    zentao_product_id MEDIUMINT COMMENT '关联禅道产品ID',
    publish_type VARCHAR(20) NOT NULL DEFAULT 'standard' COMMENT 'standard/hotfix',
    plan_publish_date DATE COMMENT '计划发布日期',
    actual_publish_date DATE COMMENT '实际发布日期',
    publish_status VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT 'draft/ready/publishing/published/rolled_back/aborted',
    creator VARCHAR(30) NOT NULL,
    publisher VARCHAR(30) COMMENT '发布负责人',
    content_json JSON NOT NULL COMMENT '文档内容JSON',
    story_ids JSON COMMENT '关联需求ID列表',
    task_ids JSON COMMENT '关联任务ID列表',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_version (version),
    INDEX idx_status (publish_status),
    INDEX idx_project (zentao_project_id),
    INDEX idx_execution (zentao_execution_id)
) COMMENT='发布文档主表';
```

### 3.2 发布文档章节表（修订：支持自定义章节）

```sql
CREATE TABLE t_release_doc_section (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_id BIGINT NOT NULL COMMENT '关联发布文档ID',
    
    -- 章节结构
    section_no VARCHAR(20) NOT NULL COMMENT '章节编号，如 1.1、3.6',
    section_title VARCHAR(100) NOT NULL COMMENT '章节标题',
    parent_section_no VARCHAR(20) COMMENT '父章节编号',
    
    -- 章节类型
    is_standard TINYINT NOT NULL DEFAULT 1 COMMENT '1=标准章节(来自模板) 0=自定义章节',
    is_custom TINYINT NOT NULL DEFAULT 0 COMMENT '1=自定义章节 0=标准章节',
    
    -- 负责人
    owner VARCHAR(30) COMMENT '章节负责人',
    
    -- 内容类型
    content_type VARCHAR(20) NOT NULL DEFAULT 'richtext' COMMENT 'richtext/table/checklist/code/sql/script',
    content_json JSON NOT NULL COMMENT '章节内容JSON',
    
    -- 自定义章节特有字段
    script_content TEXT COMMENT '执行脚本/命令（自定义章节专用）',
    script_type VARCHAR(20) COMMENT '脚本类型：shell/sql/curl/other',
    remark TEXT COMMENT '备注说明',
    exec_status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/executed/failed/skipped（自定义章节专用）',
    exec_result TEXT COMMENT '执行结果',
    exec_time DATETIME COMMENT '执行时间',
    
    -- 排序
    sort_order INT NOT NULL DEFAULT 0,
    
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_doc_id (doc_id),
    INDEX idx_section_no (doc_id, section_no),
    INDEX idx_parent (doc_id, parent_section_no),
    INDEX idx_custom (doc_id, is_custom)
) COMMENT='发布文档章节表（支持自定义章节）';
```

### 3.3 发布工厂列表表（不变）

```sql
CREATE TABLE t_release_factory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_id BIGINT NOT NULL,
    factory_name VARCHAR(100) NOT NULL COMMENT '工厂名称',
    current_version VARCHAR(50) COMMENT '工厂当前版本',
    publish_status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/publishing/success/failed/skipped',
    plan_publish_time DATETIME COMMENT '计划发布时间',
    actual_publish_time DATETIME COMMENT '实际发布时间',
    remark TEXT COMMENT '备注',
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_doc_id (doc_id)
) COMMENT='发布工厂列表';
```

### 3.4 代码合并进度表（简化：纯手动）

```sql
CREATE TABLE t_release_code_merge (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_id BIGINT NOT NULL,
    merge_type VARCHAR(20) NOT NULL COMMENT 'backend/frontend',
    app_name VARCHAR(100) NOT NULL COMMENT '应用/微服务名称',
    merge_owner VARCHAR(30) COMMENT '合并负责人',
    merge_status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/merging/merged/conflict',
    api_pack_status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/packing/packed',
    git_branch VARCHAR(100) COMMENT 'Git分支（手动填写）',
    git_commit VARCHAR(100) COMMENT 'Git Commit（手动填写）',
    remark TEXT,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_doc_id (doc_id),
    INDEX idx_type (doc_id, merge_type)
) COMMENT='代码合并进度（纯手动维护）';
```

### 3.5 数据库升级脚本表（修订：增加SQL校验状态）

```sql
CREATE TABLE t_release_db_script (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_id BIGINT NOT NULL,
    script_type VARCHAR(10) NOT NULL COMMENT 'DDL/DML',
    db_name VARCHAR(50) NOT NULL COMMENT '数据库名称',
    db_env VARCHAR(50) COMMENT '环境变量占位符',
    
    script_content TEXT COMMENT 'SQL脚本内容（直接输入）',
    
    -- SQL校验状态
    validate_status VARCHAR(20) NOT NULL DEFAULT 'unvalidated' COMMENT 'unvalidated/valid/invalid',
    validate_message TEXT COMMENT '校验结果信息',
    validated_at DATETIME COMMENT '校验时间',
    
    -- 执行状态
    exec_status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/executing/success/failed/skipped',
    exec_result TEXT COMMENT '执行结果',
    exec_time DATETIME COMMENT '执行时间',
    
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_doc_id (doc_id),
    INDEX idx_type_db (doc_id, script_type, db_name)
) COMMENT='数据库升级脚本（支持SQL语法校验）';
```

### 3.6 中间件配置表（不变）

```sql
CREATE TABLE t_release_middleware_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doc_id BIGINT NOT NULL,
    config_type VARCHAR(30) NOT NULL COMMENT 'nacos/rabbitmq/redis/minio',
    config_subtype VARCHAR(50) COMMENT '子类型',
    config_name VARCHAR(200) NOT NULL,
    config_value TEXT,
    target_factory VARCHAR(100) COMMENT '目标工厂',
    exec_status VARCHAR(20) NOT NULL DEFAULT 'pending',
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_doc_id (doc_id),
    INDEX idx_type (doc_id, config_type)
) COMMENT='中间件配置项';
```

### 3.7 发布文档模板表（修订：标准章节定义）

```sql
CREATE TABLE t_release_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_name VARCHAR(50) NOT NULL,
    template_version VARCHAR(20) NOT NULL,
    sections_json JSON NOT NULL COMMENT '标准章节结构模板（不含自定义章节）',
    is_default TINYINT NOT NULL DEFAULT 0,
    is_system TINYINT NOT NULL DEFAULT 0,
    created_by VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_default (is_default)
) COMMENT='发布文档模板（仅定义标准章节）';
```

---

## 四、SQL语法校验设计

### 4.1 技术选型

使用 **JSqlParser**（Java SQL 解析器）：
- 支持 MySQL 语法
- 可解析 DDL（CREATE/ALTER/DROP）和 DML（INSERT/UPDATE/DELETE/SELECT）
- 轻量，无需数据库连接

```xml
<dependency>
    <groupId>com.github.jsqlparser</groupId>
    <artifactId>jsqlparser</artifactId>
    <version>4.9</version>
</dependency>
```

### 4.2 校验逻辑

```java
@Service
public class SqlValidateService {
    
    public SqlValidateResult validate(String sql) {
        if (StringUtils.isBlank(sql)) {
            return SqlValidateResult.fail("SQL内容为空");
        }
        
        try {
            // 解析SQL
            Statements statements = CCJSqlParserUtil.parseStatements(sql);
            
            // 检查每条语句
            for (Statement stmt : statements.getStatements()) {
                if (stmt instanceof Select) {
                    return SqlValidateResult.fail("不允许包含SELECT查询语句");
                }
                // 可扩展：检查表名规范、字段规范等
            }
            
            return SqlValidateResult.success("SQL语法正确");
        } catch (JSQLParserException e) {
            return SqlValidateResult.fail("SQL语法错误: " + e.getMessage());
        }
    }
}
```

### 4.3 校验规则

| 规则 | 说明 |
|------|------|
| 基础语法 | SQL语句是否能被正确解析 |
| 禁止SELECT | 发布文档中的SQL应为DDL/DML，不应包含查询 |
| 分号分隔 | 多条SQL需用分号分隔 |
| 占位符检查 | 检查 `${xxx}` 占位符格式是否正确（可选） |

### 4.4 API

```
POST /api/v1/releases/:id/db-scripts/:scriptId/validate
请求体：{}
响应：{
  "code": 200,
  "data": {
    "valid": true/false,
    "message": "SQL语法正确" / "SQL语法错误: ...",
    "statements": 3  // 解析出的语句数量
  }
}
```

### 4.5 前端交互

- SQL编辑器旁显示 **"校验" 按钮**
- 校验通过：绿色勾选 + "SQL语法正确"
- 校验失败：红色提示 + 具体错误信息
- 保存时自动触发校验，校验失败不允许保存

---

## 五、自定义章节设计

### 5.1 数据结构

自定义章节在 `content_json` 中的表示：

```json
{
  "no": "3.6",
  "title": "线外报工重新分配",
  "is_custom": true,
  "owner": "徐海祥",
  "contentType": "script",
  "content": {
    "script_content": "#!/bin/bash\ncurl -X POST http://api.example.com/reassign...",
    "script_type": "shell",
    "remark": "执行前请确认报工数据已备份",
    "exec_status": "pending",
    "exec_result": "",
    "exec_time": null
  }
}
```

### 5.2 前端交互

```
章节编辑区右上角：[+ 添加自定义章节]

点击后弹出：
┌─────────────────────────────┐
│ 添加自定义章节                │
│                             │
│ 章节名称： [____________]   │
│ 父章节：   [下拉选择]        │
│ 负责人：   [下拉选择]        │
│ 内容类型： [脚本 / 富文本 /   │
│            Checklist / 表格] │
│                             │
│ [取消]  [确认添加]           │
└─────────────────────────────┘
```

添加后：
- 自动分配章节编号（如 3.6、3.7）
- 显示在左侧大纲中，带 "自定义" 标签
- 支持删除（标准章节不可删除）

### 5.3 自定义章节编辑器

根据内容类型渲染：

| 内容类型 | 编辑器 | 字段 |
|----------|--------|------|
| `script` | CodeEditor（Shell/SQL高亮） | script_content, script_type, remark, exec_status |
| `richtext` | RichTextEditor | content |
| `checklist` | ChecklistEditor | items |
| `table` | DataTableEditor | columns, rows |

---

## 六、后端 API 设计（修订：去掉导出）

### 6.1 发布文档模块

```
GET    /api/v1/releases                          列表（分页+筛选）
GET    /api/v1/releases/:id                       详情
POST   /api/v1/releases                           创建
PUT    /api/v1/releases/:id                       更新
DELETE /api/v1/releases/:id                      删除
POST   /api/v1/releases/:id/generate              从禅道数据自动生成
POST   /api/v1/releases/:id/clone                 复制创建新版本
POST   /api/v1/releases/:id/publish                标记已发布
POST   /api/v1/releases/:id/rollback             标记已回滚
```

### 6.2 章节模块（新增自定义章节API）

```
GET    /api/v1/releases/:id/sections              获取章节列表
PUT    /api/v1/releases/:id/sections/:sectionNo   更新章节内容
POST   /api/v1/releases/:id/sections              添加自定义章节
DELETE /api/v1/releases/:id/sections/:sectionNo   删除自定义章节（标准章节不可删）
PUT    /api/v1/releases/:id/sections/:sectionNo/exec 标记自定义章节执行状态
```

### 6.3 关联数据模块

```
GET    /api/v1/releases/:id/stories              获取关联需求（实时禅道）
GET    /api/v1/releases/:id/tasks                获取关联任务（实时禅道）
PUT    /api/v1/releases/:id/stories/sync         同步禅道数据
```

### 6.4 工厂列表模块

```
GET    /api/v1/releases/:id/factories             列表
POST   /api/v1/releases/:id/factories             添加
PUT    /api/v1/releases/:id/factories/:factoryId 更新
DELETE /api/v1/releases/:id/factories/:factoryId 删除
```

### 6.5 代码合并模块（纯手动）

```
GET    /api/v1/releases/:id/merges                列表
POST   /api/v1/releases/:id/merges                 添加
PUT    /api/v1/releases/:id/merges/:mergeId      更新进度
DELETE /api/v1/releases/:id/merges/:mergeId      删除
```

### 6.6 数据库脚本模块（含SQL校验）

```
GET    /api/v1/releases/:id/db-scripts            列表
POST   /api/v1/releases/:id/db-scripts             添加
PUT    /api/v1/releases/:id/db-scripts/:scriptId   更新
DELETE /api/v1/releases/:id/db-scripts/:scriptId   删除
POST   /api/v1/releases/:id/db-scripts/:scriptId/validate  SQL语法校验
```

### 6.7 模板模块

```
GET    /api/v1/release-templates                  列表
GET    /api/v1/release-templates/:id              详情
POST   /api/v1/release-templates                  创建
PUT    /api/v1/release-templates/:id             更新
DELETE /api/v1/release-templates/:id             删除
POST   /api/v1/release-templates/:id/apply        应用模板创建发布文档
```

---

## 七、前端页面设计

### 7.1 页面路由

```
/releases                    发布文档列表
/releases/create            创建发布文档
/releases/:id               发布文档编辑页（核心）
/release-templates          模板管理
```

### 7.2 核心页面：发布文档编辑页

```
┌─────────────────────────────────────────────────────────────┐
│  IMS-3.0发布文档 V3.2.26              [保存] [预览] [发布]  │
├──────────────┬──────────────────────────────────────────────┤
│              │                                              │
│  📋 大纲      │  ┌────────────────────────────────────────┐  │
│              │  │ 1. 升级内容                             │  │
│  1. 升级内容  │  │                                        │  │
│    1.1 需求   │  │ 1.1 需求列表 @夏禹 ✅已填写              │  │
│    1.2 工厂   │  │ ┌────────────────────────────────────┐ │  │
│    1.3 测试   │  │ │ 迭代链接：[________] [从禅道拉取]    │ │  │
│  2. 代码合并  │  │ │ 编号 │ 需求名称 │ 优先级 │ 状态   │ │  │
│    2.1 后端   │  │ │ 3324 │ xxx      │ 2      │ 已验收 │ │  │
│    2.2 前端   │  │ └────────────────────────────────────┘ │  │
│  3. 升级操作  │  │                                        │  │
│    3.1 数据库 │  │ 1.2 发布工厂列表 @夏禹 ⏳待填写          │  │
│    3.2 中间件 │  │ ┌────────────────────────────────────┐ │  │
│    3.3 应用   │  │ │ 工厂 │ 当前版本 │ 状态 │ 计划时间 │ │  │
│    3.4 数据   │  │ │ ...  │ ...      │ ...  │ ...      │ │  │
│    3.5 验收   │  │ └────────────────────────────────────┘ │  │
│  ───────────  │  │                                        │  │
│  📌 自定义章节 │  │ 3.6 线外报工重新分配 [自定义] @徐海祥    │  │
│    3.6 线外.. │  │ ┌────────────────────────────────────┐ │  │
│    3.7 同步.. │  │ │ 脚本类型: [Shell ▼]                 │ │  │
│  ───────────  │  │ │                                    │ │  │
│  4. 回滚步骤  │  │ │ [CodeEditor]                       │ │  │
│              │  │ │ #!/bin/bash                        │ │  │
│              │  │ │ curl -X POST ...                   │ │  │
│              │  │ │                                    │ │  │
│              │  │ └────────────────────────────────────┘ │  │
│              │  │                                        │  │
│              │  │ 备注: [富文本编辑器]                   │  │
│              │  │                                        │  │
│              │  │ 执行状态: [待执行 ▼] [标记已执行]      │  │
│              │  │                                        │  │
│              │  │ [删除此自定义章节]                     │  │
│              │  │                                        │  │
│              │  │ ── 3.1 数据库DDL ──                    │  │
│              │  │                                        │  │
│              │  │ mysql.db.config                        │  │
│              │  │ ┌────────────────────────────────────┐ │  │
│              │  │ │ CREATE TABLE xxx (...);            │ │  │
│              │  │ │ ALTER TABLE xxx ...;               │ │  │
│              │  │ │                                    │  │  │
│              │  │ │ [🔍 校验SQL]                       │ │  │
│              │  │ │ ✅ SQL语法正确 (2条语句)           │ │  │
│              │  │ └────────────────────────────────────┘ │  │
│              │  │                                        │  │
│              │  │ mysql.db.ims                           │  │
│              │  │ ┌────────────────────────────────────┐ │  │
│              │  │ │ INSERT INTO ...;                   │ │  │
│              │  │ │ UPDATE ...;                        │ │  │
│              │  │ │                                    │  │  │
│              │  │ │ [🔍 校验SQL]                       │ │  │
│              │  │ │ ❌ SQL语法错误: Unexpected token   │ │  │
│              │  │ │     at line 3, column 15           │ │  │
│              │  │ └────────────────────────────────────┘ │  │
│              │  └────────────────────────────────────────┘  │
│              │                                              │
└──────────────┴──────────────────────────────────────────────┘
```

### 7.3 章节编辑器组件

| contentType | 组件 | 字段 |
|-------------|------|------|
| `richtext` | WangEditor | content |
| `table` | ElTable + 行内编辑 | columns, rows |
| `code` | CodeMirror (SQL模式) | content |
| `code_group` | 多标签页 CodeMirror | 按数据库分Tab |
| `checklist` | 自定义Checklist | items |
| `script` | CodeMirror (Shell/SQL模式) | script_content, script_type, remark, exec_status |

---

## 八、数据流设计

### 8.1 创建发布文档

```
用户操作：
  1. 点击"新建发布文档"
  2. 选择模板（默认 IMS-3.0）
  3. 选择禅道项目/迭代
  4. 填写版本号、计划发布日期
  5. 点击"创建"

系统处理：
  ① 从 t_release_template 加载标准章节结构
  ② 从禅道查询需求列表 → 填充 1.1 章节
  ③ 初始化空章节（工厂列表、代码合并、数据库脚本等）
  ④ 插入 t_release_doc + t_release_doc_section（标准章节）
  ⑤ 返回编辑页
```

### 8.2 添加自定义章节

```
用户操作：
  1. 在编辑页点击"+ 添加自定义章节"
  2. 填写章节名称、选择父章节、负责人、内容类型
  3. 点击"确认"

系统处理：
  ① 自动分配章节编号（如父为3，则分配3.6）
  ② 插入 t_release_doc_section（is_custom=1）
  ③ 刷新左侧大纲和右侧内容区
```

### 8.3 SQL校验流程

```
用户操作：
  1. 在SQL编辑器中输入SQL
  2. 点击"校验SQL"按钮
  或：点击"保存"时自动校验

系统处理：
  ① 调用 SqlValidateService.validate(sql)
  ② JSqlParser 解析SQL语法
  ③ 返回校验结果
  ④ 更新 t_release_db_script.validate_status
  ⑤ 前端显示校验结果
  ⑥ 校验失败时阻止保存
```

---

## 九、实现计划（修订）

### 阶段1：数据库 + 后端基础（3天）

| 任务 | 说明 |
|------|------|
| 创建7张表 | 含修订后的字段（is_custom, script_content, validate_status等） |
| 实体类 + Mapper | 本地数据源 |
| SqlValidateService | 集成 JSqlParser，实现SQL语法校验 |
| ReleaseDocService | CRUD + 从禅道拉取数据 + 生成content_json |
| ReleaseSectionService | 章节管理（含自定义章节增删） |
| ReleaseTemplateService | 模板管理 + 默认模板初始化（标准章节定义） |
| 全部Controller | 上述所有API |

### 阶段2：前端页面（4天）

| 任务 | 说明 |
|------|------|
| 发布文档列表页 | 表格 + 筛选 + 状态标签 |
| 创建向导 | 选择模板 → 选择禅道迭代 → 填写信息 |
| 文档编辑页（核心） | 左侧大纲 + 右侧章节编辑器 |
| 标准章节编辑器 | 富文本、表格、代码、checklist |
| 自定义章节编辑器 | 脚本编辑器（CodeMirror）+ 执行状态 |
| SQL编辑器 + 校验 | CodeMirror SQL模式 + 校验按钮 + 结果显示 |
| 模板管理页 | 模板CRUD |

### 阶段3：联调 & 优化（2天）

| 任务 | 说明 |
|------|------|
| 前后端联调 | 完整流程测试 |
| SQL校验测试 | 各种SQL语法测试 |
| 自定义章节测试 | 添加/编辑/删除/排序 |
| UI打磨 | 响应式、加载状态、错误提示 |

---

## 十、新增依赖

### 后端

```xml
<!-- SQL解析器 -->
<dependency>
    <groupId>com.github.jsqlparser</groupId>
    <artifactId>jsqlparser</artifactId>
    <version>4.9</version>
</dependency>
```

### 前端

```json
{
  "@wangeditor/editor": "^5.1.23",
  "@wangeditor/editor-for-vue": "^5.1.12",
  "codemirror": "^6.0.1",
  "@codemirror/lang-sql": "^6.5.4",
  "@codemirror/lang-shell": "^6.0.1",
  "vue-codemirror": "^6.1.1"
}
```

---

## 十一、与现有项目的集成

### 复用已有能力

| 已有模块 | 复用方式 |
|----------|----------|
| 禅道数据源 | 直接复用 `zentao` 数据源 |
| Story/Task 实体 | 复用 `zen/` 包下实体 |
| StoryService/TaskService | 复用已有查询，新增按迭代查询 |
| 统一响应 Result | 复用已有 Result 类 |
| 前端 Axios 封装 | 复用已有 request.ts |
| Element Plus | 复用已有组件库 |

---

## 十二、确认清单

- [x] 支持自定义章节（动态增删，含脚本/备注/执行状态）
- [x] SQL直接输入 + 语法校验（JSqlParser）
- [x] 去掉导出功能（PDF/Markdown/钉钉文档）
- [x] 代码合并纯手动维护
- [x] 标准章节来自模板，自定义章节用户动态添加
- [x] 校验失败阻止保存

---

**下一步：确认方案后开始实现。**
