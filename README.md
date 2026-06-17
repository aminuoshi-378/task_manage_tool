# 团队任务管理系统

基于 Spring Boot 2.7 + Vue 3 + Element Plus 的团队任务管理工具。

## 技术栈

### 后端
- Java 1.8
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.5
- MySQL 8.x
- JWT (jjwt 0.11.5)
- Spring Security

### 前端
- Vue 3
- Element Plus
- Axios
- Pinia
- Vue Router
- Vite

## 功能模块

### 登录鉴权
- JWT Token 登录认证
- 密码加密存储
- 自动 Token 刷新

### 成员管理
- 成员列表查询（支持关键词搜索、分页）
- 新增成员
- 编辑成员
- 删除成员
- 成员状态管理

### 任务管理
- 任务看板视图（TODO/IN_PROGRESS/DONE）
- 拖拽状态流转
- 任务筛选和搜索
- 新增/编辑/删除任务
- 任务优先级设置
- 任务负责人分配
- 任务时间管理

### 评论功能
- 任务评论查看
- 发表评论
- 删除自己的评论

## 项目结构

```
TaskManageTool/
├── backend/                  # 后端项目
│   ├── src/main/java/com/taskmanage/
│   │   ├── config/          # 配置类（JWT、Security、Web）
│   │   ├── controller/      # 控制器层
│   │   ├── dto/             # 数据传输对象
│   │   ├── entity/          # 实体类
│   │   ├── interceptor/     # 拦截器
│   │   ├── mapper/          # MyBatis Mapper
│   │   ├── utils/           # 工具类
│   │   └── vo/              # 视图对象
│   ├── src/main/resources/
│   │   ├── sql/             # 数据库建表脚本
│   │   └── application.yml  # 配置文件
│   └── pom.xml
└── frontend/                # 前端项目
    ├── src/
    │   ├── api/             # API 接口
    │   ├── components/      # 组件
    │   ├── router/          # 路由
    │   ├── store/           # 状态管理
    │   └── views/           # 页面视图
    ├── index.html
    ├── package.json
    └── vite.config.js
```

## 快速开始

### 1. 数据库准备

```sql
-- 执行 backend/src/main/resources/sql/schema.sql 创建数据库和表
```

默认管理员账号：`admin` / `admin123`

### 2. 后端启动

```bash
cd backend
# 修改 application.yml 中的数据库连接信息
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 3. 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务将在 http://localhost:3000 启动

## API 接口

### 认证接口
- `POST /auth/login` - 用户登录

### 成员管理接口
- `GET /member/list` - 获取成员列表
- `GET /member/{id}` - 获取成员详情
- `POST /member/create` - 创建成员
- `PUT /member/update` - 更新成员
- `DELETE /member/delete/{id}` - 删除成员

### 任务管理接口
- `GET /task/list` - 获取任务列表
- `GET /task/kanban` - 获取看板数据
- `GET /task/{id}` - 获取任务详情
- `POST /task/create` - 创建任务
- `PUT /task/update` - 更新任务
- `PUT /task/status/{id}` - 更新任务状态
- `DELETE /task/delete/{id}` - 删除任务

### 评论接口
- `GET /comment/task/{taskId}` - 获取任务评论
- `GET /comment/{id}` - 获取评论详情
- `POST /comment/create` - 创建评论
- `DELETE /comment/delete/{id}` - 删除评论

## 配置说明

### 后端配置 (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/task_manage?...
    username: root
    password: root

jwt:
  secret: your-secret-key-change-in-production
  expiration: 86400000  # Token 过期时间（毫秒）

server:
  port: 8080
```

### 前端配置 (vite.config.js)

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 注意事项

1. 生产环境请修改 JWT secret 密钥
2. 建议配置 HTTPS
3. 数据库密码请在配置文件中修改
4. 前端请求需携带 Authorization Header: `Bearer {token}`