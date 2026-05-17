# 图书管理系统

> 软件工程专业毕业设计项目

## 一、项目简介

图书管理系统是一个基于前后端分离架构的 Web 应用，采用 Spring Boot + Vue 3 技术栈开发。系统分为管理端和用户端两个界面，管理员可以管理图书、用户、借阅记录和公告，普通用户可以浏览图书、申请借阅、查看借阅记录等。

## 二、技术栈

### 后端
- Spring Boot 2.7.18
- MyBatis-Plus 3.5.3
- MySQL 8.0
- JWT（jjwt 0.9.1）
- Hutool 5.8.25

### 前端
- Vue 3 + Composition API
- Vite 4
- Element Plus 2.3
- Vue Router 4
- Pinia 2
- Axios

## 三、项目结构

```
book-manage/
├── backend/                     # 后端项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/bookmanage/
│       │   ├── BookManageApplication.java   # 启动类
│       │   ├── config/                      # 配置类
│       │   ├── controller/                  # 控制器层
│       │   ├── entity/                      # 实体类
│       │   ├── exception/                   # 异常处理
│       │   ├── interceptor/                 # 拦截器
│       │   ├── mapper/                      # 数据访问层
│       │   ├── service/                     # 业务逻辑层
│       │   │   └── impl/
│       │   └── utils/                       # 工具类
│       └── resources/
│           ├── application.yml              # 配置文件
│           ├── schema.sql                   # 建表SQL
│           └── mapper/                      # MyBatis XML
├── frontend/                    # 前端项目
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/                 # API接口
│       ├── assets/styles/       # 全局样式
│       ├── layouts/             # 布局组件
│       ├── router/              # 路由配置
│       ├── stores/              # Pinia状态管理
│       └── views/               # 页面组件
│           ├── admin/           # 管理端页面
│           └── user/            # 用户端页面
└── README.md
```

## 四、功能模块

### 管理端
- 首页数据看板（图书/用户/借阅/逾期统计）
- 用户管理（增删改查、启用/禁用）
- 图书分类管理
- 图书管理（增删改查、库存管理）
- 借阅管理（审核、归还、逾期标记）
- 公告管理
- 操作日志
- 系统设置

### 用户端
- 首页（推荐图书、最新图书、公告）
- 图书浏览和搜索
- 图书详情和申请借阅
- 我的借阅记录
- 个人中心（信息修改、密码修改）

## 五、运行说明

### 1. 环境要求
- JDK 8+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- npm 8+

### 2. 数据库配置

```sql
-- 创建数据库
CREATE DATABASE book_manage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 导入数据
-- 执行 backend/src/main/resources/schema.sql
```

### 3. 后端启动

```bash
cd backend

# 修改 src/main/resources/application.yml 中的数据库连接信息
# 默认：localhost:3306, root/123456

# 编译运行
mvn spring-boot:run

# 后端运行在 http://localhost:8088
```

### 4. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 前端运行在 http://localhost:5173
```

### 5. 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 测试用户1 | user1 | 123456 |
| 测试用户2 | user2 | 123456 |

### 6. 访问地址

- 用户端首页：http://localhost:5173/home
- 用户端登录：http://localhost:5173/login
- 管理端登录：http://localhost:5173/admin/login

## 六、数据库设计

| 表名 | 说明 |
|------|------|
| admin | 管理员表 |
| user | 用户表 |
| book_category | 图书分类表 |
| book | 图书表 |
| borrow_record | 借阅记录表 |
| notice | 公告表 |
| operation_log | 操作日志表 |

### 借阅状态说明
- 0：待审核
- 1：借阅中
- 2：已归还
- 3：已拒绝
- 4：已逾期

## 七、毕设答辩要点

### 系统背景
随着图书馆藏书量不断增加，传统的人工管理方式已无法满足需求。本系统旨在实现图书信息的数字化管理，提高图书借阅效率，方便读者查阅和借还图书。

### 需求分析
- 管理员需要对图书、用户、借阅记录进行全面管理
- 用户需要方便地检索图书、申请借阅、查看借阅状态
- 系统需要自动化处理逾期提醒、库存管理等功能

### 技术选型理由
- Spring Boot：简化配置，快速搭建后端服务
- MyBatis-Plus：简化数据库操作，提高开发效率
- Vue 3：组合式API，更好的代码组织和复用
- JWT：无状态认证，适合前后端分离架构
- Element Plus：丰富的UI组件，统一的设计风格

### 系统亮点
1. 前后端完全分离，职责清晰
2. JWT无状态认证，支持角色权限控制
3. RESTful API设计，接口规范
4. 统一的响应格式和异常处理
5. 完整的借阅流程（申请→审核→借阅→归还）
6. 数据统计看板，直观展示运营数据
