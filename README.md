# 学生信息管理系统

类大学教务的学生信息管理系统，支持管理员 / 教师 / 学生三角色，Docker Compose 一键启动。

## 技术栈

- 后端：Spring Boot 3 + MyBatis-Plus + Spring Security + JWT
- 前端：Vue 3 + Vite + Element Plus + Pinia
- 数据库：MySQL 8
- 部署：Docker Compose（mysql + backend + frontend）

## 一键启动

前提：已安装 [Docker Desktop](https://www.docker.com/products/docker-desktop/)。

在项目根目录执行（建议加 `-p sims`，避免中文目录名导致 project name 为空）：

```bash
docker compose -p sims up -d --build
```

若中文演示数据乱码，可清空数据卷后重建：

```bash
docker compose -p sims down -v
docker compose -p sims up -d --build
```

启动完成后访问：

- 前端管理端：http://localhost
- 后端 API：http://localhost:8080/api
- 健康检查：http://localhost:8080/api/auth/health

> MySQL 仅在 Docker 内网访问（不占用本机 3306），后端通过服务名 `mysql` 连接。

停止服务：

```bash
docker compose -p sims down
```

清空数据并重建（会删除 MySQL 卷）：

```bash
docker compose -p sims down -v
docker compose -p sims up -d --build
```

## 演示账号

密码均为 `admin123`：

| 角色 | 用户名 | 说明 |
|------|--------|------|
| 管理员 | admin | 全量管理 |
| 教师 | teacher1 | 任课成绩录入、通知 |
| 学生 | student1 | 查本人成绩、通知、信息 |

## 主要功能

- 院校 / 学院 / 专业 / 班级组织架构管理
- 学生、教师档案管理与多条件筛选
- 课程与期末成绩录入、查询
- 单科成绩排序、总分/平均分排序
- 数据统计大盘（人数、男女比、成绩分布、学院人数）
- 教务活动通知（全校 / 按学院可见）

## 本地开发（可选）

### 仅启动数据库

```bash
docker compose up -d mysql
```

### 后端

```bash
cd backend
# 需本机 JDK 17+ 与 Maven
mvn spring-boot:run
```

### 前端

```bash
cd frontend
npm install
npm run dev
```

前端开发地址：http://localhost:5173（已配置 `/api` 代理到 `8080`）。

## 目录结构

```
学生信息管理系统/
├── docker-compose.yml
├── README.md
├── backend/                 # Spring Boot MVC
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/resources/db/schema.sql
└── frontend/                # Vue3 管理端
    ├── Dockerfile
    └── nginx.conf
```

## API 约定

- 统一响应：`{ "code": 0, "message": "success", "data": ... }`
- 鉴权：请求头 `Authorization: Bearer <token>`
- Context Path：`/api`
