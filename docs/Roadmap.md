# 日常开销记录系统 - 开发路线图

## 项目概览

| 项目名称 | 日常开销记录系统 (Expense Tracker) |
|----------|-----------------------------------|
| 技术栈 | Java 17 + Spring Boot 3.x + Tailwind CSS |
| 交付方式 | Docker Compose |
| 访问地址 | http://localhost:8081 |

---

## Phase 1: 项目基础架构 🏗️

### 1.1 后端项目初始化
- [x] 创建 Maven 项目结构
- [x] 配置 Spring Boot 依赖
- [x] 创建分层目录结构 (controller/service/repository/model)
- [x] 配置 application.yml

### 1.2 数据模型层
- [x] 定义 Expense 实体类
- [x] 定义 ExpenseType 枚举
- [x] 实现 JSON 序列化/反序列化

---

## Phase 2: 数据持久化层 💾

### 2.1 Repository 实现
- [x] 创建 ExpenseRepository 接口
- [x] 实现 JsonFileExpenseRepository
- [x] 实现文件读写操作
- [x] 实现启动时自动加载数据

---

## Phase 3: 业务逻辑层 ⚙️

### 3.1 Service 实现
- [x] 创建 ExpenseService 接口
- [x] 实现 ExpenseServiceImpl
- [x] 实现 CRUD 业务逻辑
- [x] 实现查询过滤功能

---

## Phase 4: REST API 层 🌐

### 4.1 Controller 实现
- [x] 创建 ExpenseController
- [x] 实现 POST /api/expenses (新增)
- [x] 实现 GET /api/expenses (查询)
- [x] 实现 PUT /api/expenses/{id} (修改)
- [x] 实现 DELETE /api/expenses/{id} (删除)
- [x] 统一异常处理
- [x] 统一响应格式

---

## Phase 5: 前端界面 🎨

### 5.1 页面结构
- [x] 创建 index.html 主页面
- [x] 集成 Tailwind CSS
- [x] 实现响应式布局

### 5.2 功能实现
- [x] 开销列表展示
- [x] 新增开销表单
- [x] 编辑开销功能
- [x] 删除确认交互
- [x] 筛选查询功能
- [x] 统计汇总展示

---

## Phase 6: 容器化交付 🐳

### 6.1 Docker 配置
- [x] 创建后端 Dockerfile (多阶段构建)
- [x] 配置 docker-compose.yml
- [x] 配置数据卷挂载
- [x] 验证跨平台兼容性 (ARM64/AMD64)

### 6.2 文档完善
- [x] 更新 README.md
- [x] 生成自测报告

---

## Phase 7: 控制台模式 💻

### 7.1 控制台交互模块
- [x] 创建 ConsoleRunner 类
- [x] 实现交互式菜单系统
- [x] 实现控制台 CRUD 操作
- [x] 复用 Service/Repository 层

### 7.2 双模式支持
- [x] 配置 application-console.yml
- [x] 创建 entrypoint.sh 启动脚本
- [x] 更新 Dockerfile 支持模式切换
- [x] 更新 docker-compose.yml 添加 console 服务

### 7.3 文档更新
- [x] 更新 Requirements.md
- [x] 更新 README.md
- [x] 更新 AuditReport.md
- [x] 更新 SelfTestReport.md

---

## 进度追踪

| Phase | 状态 | 完成日期 |
|-------|------|----------|
| Phase 1 | ✅ 已完成 | 2026-02-10 |
| Phase 2 | ✅ 已完成 | 2026-02-10 |
| Phase 3 | ✅ 已完成 | 2026-02-10 |
| Phase 4 | ✅ 已完成 | 2026-02-10 |
| Phase 5 | ✅ 已完成 | 2026-02-10 |
| Phase 6 | ✅ 已完成 | 2026-02-10 |
| Phase 7 | ✅ 已完成 | 2026-02-11 |
