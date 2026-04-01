# 人事管理系统 (HR Management System)

## How to Run

```bash
# 克隆项目后，在项目根目录执行
docker compose up --build -d

# 查看服务状态
docker compose ps

# 查看日志
docker compose logs -f

# 停止服务
docker compose down

# 停止并删除数据
docker compose down -v
```

## 本地运行（开发模式）

1. **准备数据库**

   可以使用本机 MySQL，或者通过 Docker 运行 MySQL：

   ```bash
   docker run --name hrms-mysql -e MYSQL_ROOT_PASSWORD=root123 -e MYSQL_DATABASE=hrms -e MYSQL_USER=hrms -e MYSQL_PASSWORD=hrms123 -p 3987:3306 -d mysql:8.0 --default-authentication-plugin=mysql_native_password --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
   ```

2. **后端启动**

   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

   或使用 IDE 启动主类。

3. **前端启动**

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

4. **访问地址**

   - 前端: http://localhost:5173 （或 Vite CLI 输出的端口）
   - 后端: http://localhost:8080




## Services

| 服务 | 端口 | 说明 | 访问地址 |
|------|------|------|----------|
| Frontend | 8081 | Vue 3 前端应用 | http://localhost:8081 |
| Backend | 8080 | Spring Boot 后端 API | http://localhost:8080 |
| MySQL | 3306 | 数据库服务 | localhost:3306 |

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user | user123 |

## 运行验证

启动成功后，可通过以下方式验证系统运行状态：

### 1. 服务健康检查

```bash
# 检查后端服务
curl http://localhost:8080/api/dashboard/stats
# 预期返回: {"code":200,"message":"success","data":{...}}

# 检查前端服务
curl -I http://localhost:8081
# 预期返回: HTTP/1.1 200 OK
```

### 2. 功能验证流程

1. 访问 http://localhost:8081 进入登录页面
2. 使用 `admin / admin123` 登录系统
3. 进入仪表盘，查看统计数据和图表
4. 进入员工管理，验证员工列表分页、搜索、增删改查功能
5. 进入部门管理，验证部门列表、增删改查功能

### 3. 预期运行结果

| 功能 | 预期结果 |
|------|----------|
| 登录 | 输入正确账号密码后跳转到仪表盘 |
| 仪表盘 | 显示员工总数12人、部门4个、状态分布图表 |
| 员工管理 | 列表显示12条员工数据，支持分页和搜索 |
| 部门管理 | 列表显示4个部门（技术部、人力资源部、财务部、销售部）|

---

## 数据库初始化

系统启动时会自动初始化以下默认数据：

### 默认用户

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | 管理员 | 系统管理员账号 |
| user | user123 | 普通用户 | 普通用户账号 |

### 默认部门

| 部门名称 | 部门编码 | 负责人 | 说明 |
|----------|----------|--------|------|
| 技术部 | TECH | 张三 | 负责公司技术研发工作 |
| 人力资源部 | HR | 李四 | 负责公司人力资源管理工作 |
| 财务部 | FIN | 王五 | 负责公司财务管理工作 |
| 销售部 | SALES | 赵六 | 负责公司销售业务工作 |

### 默认员工

系统会初始化12名员工数据：
- **部门经理（4人）**：张三、李四、王五、赵六，分别担任各部门经理
- **普通员工（8人）**：张伟、王芳、李明、刘洋、陈静、杨帆、赵婷、周杰

> **注意**：默认数据仅在数据库为空时自动创建。如需重置数据，请执行 `docker compose down -v` 删除数据卷后重新启动。

---

## 题目内容

我需要在这个文件夹中制作一个SpringBoot加Vue以及数据库的人事管理系统帮我制作

1. **用户登录认证** - 支持管理员和普通用户登录
2. **仪表盘** - 展示员工统计数据、状态分布图表
3. **员工管理** - 员工信息的增删改查、分页搜索
4. **部门管理** - 部门信息的增删改查

---

## 技术栈

### 后端
- **框架**: Spring Boot 3.2
- **持久层**: Spring Data JPA
- **数据库**: MySQL 8.0
- **语言**: Java 17

### 前端
- **框架**: Vue 3.4 (Composition API)
- **UI 组件库**: Element Plus 2.4
- **图表**: ECharts 5.4
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP 客户端**: Axios
- **构建工具**: Vite 5

### 部署
- **容器化**: Docker & Docker Compose
- **Web 服务器**: Nginx (前端)
- **跨平台支持**: 支持 ARM64 和 AMD64 架构

---

## 项目结构

```
├── backend/                    # 后端项目
│   ├── src/main/java/com/hrms/
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── dto/               # 数据传输对象
│   │   ├── entity/            # 实体类
│   │   ├── repository/        # 数据访问层
│   │   └── service/           # 业务逻辑层
│   ├── src/main/resources/
│   │   └── application.yml    # 应用配置
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/               # API 接口
│   │   ├── layouts/           # 布局组件
│   │   ├── router/            # 路由配置
│   │   ├── styles/            # 全局样式
│   │   └── views/             # 页面组件
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── vite.config.js
│
├── docker-compose.yml          # Docker Compose 配置
├── .gitignore
└── README.md
```

---

## 功能特性

### 🏠 仪表盘
- 员工总数、部门数量、在职人数等核心指标展示
- 员工状态分布饼图
- 近期入职趋势折线图
- 快捷操作入口

### 👥 员工管理
- 员工信息列表展示（分页）
- 多条件搜索（姓名、工号、部门、状态）
- 添加/编辑员工信息
- 员工详情查看
- 删除员工

### 🏢 部门管理
- 部门列表展示
- 添加/编辑部门信息
- 删除部门（含员工数量校验）

### 🔐 用户认证
- 用户登录/登出
- 登录状态保持
- 路由权限控制

---

## 开发说明

### 本地开发

```bash
# 后端开发
cd backend
./mvnw spring-boot:run

# 前端开发
cd frontend
npm install
npm run dev
```

### 构建镜像

```bash
# 构建多架构镜像
docker buildx build --platform linux/amd64,linux/arm64 -t hrms-backend ./backend
docker buildx build --platform linux/amd64,linux/arm64 -t hrms-frontend ./frontend
```

---

## 截图预览

系统启动后访问 http://localhost:8081 即可看到登录页面，使用测试账号登录后可体验完整功能。

---

## License

MIT License
