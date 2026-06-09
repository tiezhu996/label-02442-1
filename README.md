# 日常开销记录系统 (Expense Tracker)

一个基于 Java 的日常开销记录管理系统，同时支持 **Web 界面** 和 **控制台命令行** 两种交互方式。

## 1. How to Run

### Web 模式（默认）

```bash
docker compose up --build -d
```

### 控制台模式

```bash
docker compose --profile console run --rm -it console
```

## 2. Services

| 服务 | 模式 | 地址/说明 |
|------|------|----------|
| 前端界面 | Web | http://localhost:8081 |
| 后端 API | Web | http://localhost:8080/api |
| 控制台 | Console | 交互式命令行菜单 |

## 3. 测试账号

本系统无需登录，直接访问即可使用。

## 4. 题目内容

> 帮我编写一个java的控制台程序，有如下一些要求：
> 1. 用于对日常开销进行记录，记录信息包括：时间，消费金额，消费用途，类型，备注
> 2. 能够对记录开销进行查询，修改，删除等操作
> 3. 记录的信息使用文件保存到磁盘，防止丢失
> 4. 项目采用分层模式，便于后续扩展及维护

---

## 项目介绍

本系统实现了日常开销的完整记录与管理功能，提供双模式支持：

### Web 模式
- 现代化 Web 界面（清新治愈风设计）
- RESTful API 接口
- 响应式布局，支持移动端

### 控制台模式
- 交互式命令行菜单
- 完整的 CRUD 操作
- 与 Web 版共享数据

### 功能特性
- **记录信息**：时间、消费金额、消费用途、类型（8种分类）、备注
- **操作功能**：新增、查询（支持筛选）、修改、删除
- **数据持久化**：JSON 文件存储 + Docker Volume 挂载
- **分层架构**：Controller → Service → Repository → Model

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2
- Maven
- Jackson (JSON 序列化)

### 前端
- HTML5 + JavaScript
- Tailwind CSS 3.4 (构建时编译)
- Nginx (静态托管)

### 控制台
- Spring Boot CommandLineRunner
- 交互式菜单系统

### 部署
- Docker + Docker Compose
- 多阶段构建
- 跨平台支持 (ARM64/AMD64)

## 项目结构

```
├── backend/                      # 后端服务
│   ├── src/main/java/com/expense/tracker/
│   │   ├── controller/           # REST 控制器
│   │   ├── service/              # 业务逻辑层
│   │   ├── repository/           # 数据访问层
│   │   ├── model/                # 实体模型
│   │   ├── dto/                  # 数据传输对象
│   │   ├── exception/            # 异常处理
│   │   ├── config/               # 配置类
│   │   └── console/              # 控制台交互模块
│   │       └── ConsoleRunner.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── application-console.yml
│   ├── Dockerfile
│   ├── entrypoint.sh
│   └── pom.xml
├── frontend-user/                # 前端服务
│   ├── index.html
│   ├── css/styles.css
│   ├── js/app.js
│   ├── nginx.conf
│   └── Dockerfile
├── docs/                         # 文档
│   ├── Requirements.md
│   ├── Roadmap.md
│   ├── DesignSpec.md
│   ├── AuditReport.md
│   └── SelfTestReport.md
├── docker-compose.yml
└── README.md
```

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/expenses | 查询开销列表（支持筛选） |
| GET | /api/expenses/{id} | 获取单条开销详情 |
| POST | /api/expenses | 新增开销 |
| PUT | /api/expenses/{id} | 修改开销 |
| DELETE | /api/expenses/{id} | 删除开销 |
| GET | /api/expenses/types | 获取消费类型列表 |

## 控制台模式详细使用说明

### 启动方式

```bash
docker compose --profile console run --rm -it console
```

**参数说明**：
- `--profile console`：启用控制台服务（默认不随 `docker compose up` 启动）
- `--rm`：退出后自动删除容器
- `-it`：交互式终端，必须保留以支持键盘输入

**前置条件**：无需先启动 Web 服务，控制台模式独立运行，数据通过 Docker Volume 与 Web 模式共享。

### 主菜单

```
┌────────────────────────────────────┐
│           主菜单                   │
├────────────────────────────────────┤
│  1. 新增开销                       │
│  2. 查看所有记录                   │
│  3. 修改记录                       │
│  4. 删除记录                       │
│  5. 搜索记录                       │
│  0. 退出系统                       │
└────────────────────────────────────┘
```

### 功能操作说明

#### 1. 新增开销

选择 `1` 后按提示依次输入：

| 输入项 | 格式 | 说明 |
|--------|------|------|
| 消费时间 | `yyyy-MM-dd HH:mm:ss` 或回车 | 回车则使用当前时间 |
| 消费金额 | 数字（支持小数） | 单位：元，如 `35.50` |
| 消费用途 | 文本 | 必填，如「午餐外卖」 |
| 消费类型 | 输入 1-8 选择 | 餐饮/交通/购物/娱乐/居住/医疗/教育/其他 |
| 备注 | 文本或回车 | 可选，回车跳过 |

#### 2. 查看所有记录

选择 `2` 即可查看全部开销，按时间倒序排列，底部显示记录总数和总金额。

#### 3. 修改记录

选择 `3` 后输入要修改的记录 ID，系统显示当前内容。按提示输入新值，**直接回车可保留原值**。修改类型时需输入 `y` 确认。

#### 4. 删除记录

选择 `4` 后输入要删除的记录 ID，系统显示该记录详情，输入 `y` 确认后执行删除，输入其他字符取消。

#### 5. 搜索记录

选择 `5` 后可输入关键词（用途或备注）和类型进行筛选。关键词直接回车表示不限制，类型筛选输入 `y` 后选择具体类型。

### 输入格式示例

```
消费时间: 2026-02-11 12:30:00    # 或直接回车用当前时间
消费金额: 28.50
消费用途: 午餐
消费类型: 1                      # 1=餐饮
备注: 麻辣香锅                   # 或回车跳过
```

### 退出方式

选择 `0` 退出系统，数据已自动保存。

## 消费类型

| 类型 | 图标 | 颜色 |
|------|------|------|
| 餐饮 | 🍜 | #FECACA |
| 交通 | 🚗 | #BFDBFE |
| 购物 | 🛍️ | #DDD6FE |
| 娱乐 | 🎮 | #FDE68A |
| 居住 | 🏠 | #BBF7D0 |
| 医疗 | 💊 | #FBCFE8 |
| 教育 | 📚 | #A5F3FC |
| 其他 | 📌 | #E5E5E5 |

## 冲突解决日志

| 冲突点 | AI 分析 | 用户决策 |
|--------|---------|----------|
| 原始需求为"控制台程序"，但 Docker Delivery Standard 要求通过 localhost 访问 | 提出方案A（交互式Docker容器运行控制台）和方案B（改为REST API + Web UI） | **选择方案B**：改为 Web 应用 |
| 审核打回：控制台程序争议 | 需求方可能对"控制台"概念理解不同 | **追加控制台模式**：保留Web功能，新增命令行交互支持 |

---

*Built with Alkaid-SOP*
