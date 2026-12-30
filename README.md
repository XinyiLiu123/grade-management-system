# 大学成绩管理系统（University Grade Management System）

> Java Web 应用课程设计 · 江西理工大学工业软件学院
> 技术栈：Spring Boot 4 + Vue 3 + MySQL 8 + Docker

## 一、项目简介

本系统面向高校教务场景，覆盖「基础数据维护 → 学期开课 → 名单生成 → 成绩录入 → 教务审核 → 成绩发布 → 统计分析与成绩单导出」的完整业务闭环，支持**管理员、教师、学生**三类角色，按角色提供差异化的功能与数据可见范围。

### 核心功能

| 角色 | 功能 |
| --- | --- |
| 教务管理员 | 数据看板、学院/专业/班级/学生/教师/课程/学期管理、开课管理（自动生成成绩名单）、成绩审核（发布/撤回/退回）、统计分析（学院均分、学期趋势、成绩分布、班级排名）、成绩表与成绩单导出 |
| 任课教师 | 教学首页（教学班与录入进度）、成绩录入（平时 30% + 期末 70% 自动计算总评与绩点）、提交审核、教学班成绩统计、导出成绩表 |
| 学生 | 我的成绩（按学期筛选、绩点趋势、分数段分布）、成绩单（可打印 / 导出 Excel）、个人中心（修改密码） |

### 业务规则

- 总评成绩 = 平时成绩 × 30% + 期末成绩 × 70%，保留 1 位小数；
- 绩点 =（总评 − 50）/ 10，总评低于 60 分记 0，上限 5.0；
- 成绩状态机：`0 待录入 → 1 已提交 → 2 已发布`，管理员可将已提交成绩「退回」（状态 3），教师修改后重新提交；
- 学生只能查询「已发布」成绩；教师只能操作本人任教的教学班；
- 教学班创建时按行政班在读学生自动生成成绩名单（`insertRosterByClass`）。

## 二、技术栈

**后端**：Spring Boot 4.2.1、Java 25、MyBatis 4.1.0、MySQL 8.0、JJWT 0.12.6（JWT 认证）、Spring Security Crypto（BCrypt 加密）、Apache POI 5.2.5（Excel 导出）、Maven

**前端**：Vue 3.5、Vite 6、Vue Router 4、Pinia 3、Element Plus 2.9、Axios、ECharts 5

**部署**：Docker / Docker Compose、Nginx（前端静态资源 + /api 反向代理）、MySQL 8.0 容器

## 三、目录结构

```
grade-management-system/
├── backend/                        # Spring Boot 后端
│   ├── src/main/java/com/jxust/grade/
│   │   ├── annotation/             # @RequireRole 权限注解
│   │   ├── common/                 # 统一响应 Result、分页 PageResult、全局异常处理
│   │   ├── config/                 # WebConfig：CORS + JWT 拦截器
│   │   ├── controller/             # 13 个 REST 控制器
│   │   ├── dto/                    # 请求/响应对象
│   │   ├── entity/                 # 10 个实体
│   │   ├── mapper/                 # MyBatis Mapper 接口
│   │   ├── security/               # JwtUtil、LoginUser、UserContext、AuthInterceptor
│   │   └── service/                # 业务层
│   ├── src/main/resources/
│   │   ├── mapper/                 # 11 个 Mapper XML
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                       # Vue 3 前端
│   ├── src/
│   │   ├── api/                    # axios 封装与接口定义
│   │   ├── components/             # CrudPage 通用增删改查页、BaseChart 图表封装
│   │   ├── layout/                 # 主框架布局（侧边栏/顶栏/移动端抽屉）
│   │   ├── router/                 # 路由与角色守卫
│   │   ├── store/                  # Pinia 用户状态
│   │   ├── utils/                  # 文件下载工具
│   │   └── views/                  # 登录页、管理端 11 页、教师端 3 页、学生端 2 页、个人中心
│   ├── Dockerfile
│   ├── nginx.conf
│   └── vite.config.js
├── sql/
│   ├── 01_schema.sql               # 建表脚本（11 张表 + 1 个视图）
│   └── 02_data.sql                 # 测试数据脚本
├── docker/
│   └── docker-compose.yml          # 一键编排 mysql + backend + frontend
└── README.md
```

## 四、数据库设计

共 11 张业务表 + 1 个明细视图：

| 表名 | 说明 |
| --- | --- |
| `sys_user` | 统一登录账号（role：ADMIN / TEACHER / STUDENT） |
| `college` | 学院 |
| `major` | 专业（隶属学院） |
| `clazz` | 行政班（隶属专业，含年级、辅导员） |
| `student` | 学生（关联账号、行政班） |
| `teacher` | 教师（关联账号、学院、职称） |
| `course` | 课程（课程号、学分、学时、课程性质） |
| `semester` | 学期（起止日期、当前学期标记） |
| `teaching_class` | 教学班（学期 + 课程 + 教师 + 行政班，含成绩状态） |
| `score` | 成绩（平时、期末、总评、绩点、状态、备注） |
| `sys_operation_log` | 操作日志 |
| `v_score_detail` | 成绩明细视图（学生 + 课程 + 学期 + 教师） |

表间采用**逻辑外键**（索引 + 业务层校验），不建物理外键，便于批量导入与删除控制。

### 测试数据规模

| 数据 | 数量 |
| --- | --- |
| 学院 | 4（信息工程、机电工程、经济管理、通识教育） |
| 专业 | 6（软件工程、计算机科学与技术、网络工程、机械设计制造及其自动化、电气工程及其自动化、会计学） |
| 行政班 | 12（2023 级、2024 级各 6 个） |
| 学生 | 144 |
| 教师 | 16 |
| 课程 | 39 |
| 学期 | 4（2025-2026-1、2025-2026-2、2026-2027-1 当前学期、2026-2027-2） |
| 教学班 | 180 |
| 成绩记录 | 2160（历史学期全部已发布，当前学期按待录入/已提交/已发布/已退回分布） |

## 五、快速开始

### 方式一：Docker 一键部署（推荐）

```bash
cd grade-management-system/docker
docker compose up -d --build
```

启动完成后：

- 前端访问：<http://localhost:8081>
- 后端接口：<http://localhost:8080/api/health>
- MySQL：`localhost:3306`，库名 `grade_manage`，账号 `root / 123456`

MySQL 容器首次启动会自动执行 `sql/` 目录下的建表与测试数据脚本。如需重置数据：

```bash
docker compose down -v   # 删除数据卷
docker compose up -d
```

### 方式二：本地开发运行

**环境要求**：JDK 25、Maven 3.9+、Node.js 20+、MySQL 8.0

1）初始化数据库

```bash
mysql -uroot -p < sql/01_schema.sql
mysql -uroot -p < sql/02_data.sql
```

2）启动后端（默认连接 localhost:3306/grade_manage，root/123456）

```bash
cd backend
mvn spring-boot:run
```

数据库地址、账号可通过环境变量覆盖：`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_DATABASE`、`MYSQL_USERNAME`、`MYSQL_PASSWORD`、`JWT_SECRET`。

3）启动前端（Vite 已配置 `/api` 代理到 `localhost:8080`）

```bash
cd frontend
npm install
npm run dev
```

访问 <http://localhost:5173>。

## 六、演示账号

所有账号初始密码均为 `123456`。

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 教务管理员 | `admin` | 全部管理功能 |
| 教师 | `T2016001` | 李海峰，信息工程学院，多个教学班 |
| 学生 | `202401201` | 软件2402班，已有多个学期成绩 |

登录页提供三个演示账号的一键填充按钮。

## 七、主要接口

| 模块 | 接口 |
| --- | --- |
| 认证 | `POST /api/auth/login`、`GET /api/auth/me`、`PUT /api/auth/password`、`POST /api/auth/logout` |
| 基础数据 | `/api/colleges`、`/api/majors`、`/api/classes`、`/api/students`、`/api/teachers`、`/api/courses`、`/api/semesters` |
| 教学运行 | `/api/teaching-classes`（分页/我的/详情/增删改/状态）、`/api/scores`（按教学班查询/我的成绩/批量保存/提交/发布/撤回/退回） |
| 统计分析 | `/api/stats/dashboard`、`/api/stats/teaching-class/{id}`、`/api/stats/student/{id}`、`/api/stats/my`、`/api/stats/teacher`、`/api/stats/class-ranking` |
| 导出 | `GET /api/export/teaching-class/{id}`、`GET /api/export/transcript/{studentId}` |

统一响应格式：

```json
{ "code": 200, "message": "操作成功", "data": {} }
```

鉴权方式：登录后返回 JWT，前端在 `Authorization: Bearer <token>` 中携带；拦截器解析令牌并注入 `UserContext`，`@RequireRole` 注解控制接口角色权限。

## 八、常见问题

1. **JDK 版本**：项目使用 Java 25 编译（`pom.xml` 中 `java.version=25`），JDK 23+ 已默认关闭隐式注解处理，因此 `maven-compiler-plugin` 显式声明了 Lombok 的 `annotationProcessorPaths`，否则会出现大量 `cannot find symbol`。
2. **JSON 序列化**：Spring Boot 4 默认使用 Jackson 3（`tools.jackson.*`），自定义代码中不要再引用 `com.fasterxml.jackson.databind.ObjectMapper`。
3. **端口占用**：Docker 部署时前端映射 8081，若被占用可修改 `docker/docker-compose.yml` 中的端口映射。
4. **中文乱码**：数据库与连接串均使用 utf8mb4，导入脚本前请确认客户端字符集。

## 九、上传到 GitHub

项目已包含 `.gitignore`（排除 `target`、`node_modules`、`dist`），可直接初始化仓库并推送：

```bash
cd grade-management-system
git init
git add .
git commit -m "feat: 大学成绩管理系统（Spring Boot 4 + Vue 3）"
git branch -M main
git remote add origin https://github.com/<你的用户名>/grade-management-system.git
git push -u origin main
```

## 十、说明

本项目为课程设计作业，代码结构、数据库设计与测试数据均为独立完成，仅用于教学演示。
