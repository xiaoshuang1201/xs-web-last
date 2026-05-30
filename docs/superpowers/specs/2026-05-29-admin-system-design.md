# 新鼎电炉科技 · 后台管理系统 设计规格

**日期：** 2026-05-29  
**版本：** V 1.0.0  
**状态：** 设计确认

---

## 一、概述

### 1.1 背景

新鼎电炉科技官网（`xs-web-last`）已有前端展示和智能客服，但所有内容更新都需要修改代码或数据库。需要一套后台管理系统，让管理员可以在浏览器中管理产品、新闻、FAQ 等内容。

### 1.2 目标

- 第一版实现最小可用后台：登录 + 产品管理 + 新闻管理 + Agent（FAQ/Prompt）管理 + 询价/报修查看
- 架构复用现有 Spring Boot 后端，新增独立 Vue 3 前端应用
- 简单的单账号 JWT 认证，不建用户体系

### 1.3 范围

**包含：**
- 登录 / 登出
- 仪表盘（统计卡片）
- 产品 CRUD
- 新闻 CRUD（新建 news 表 + 前端 News 实体）
- Agent FAQ 管理（读写 faq-data.json）
- Agent System Prompt 管理（数据库配置表）
- 询价记录只读列表
- 报修记录只读列表

**不包含：**
- 多用户 / 角色权限
- 图片上传（第一版用 URL 填入）
- 询价/报修状态变更（第二版加）
- 数据导出
- 操作日志

---

## 二、架构设计

### 2.1 部署拓扑

```
Nginx :80/:443
├─ /            → xs-web-frontend (Astro 静态文件)
├─ /admin       → xs-web-admin (Vue SPA 静态文件) 🆕
└─ /api/*       → 反向代理 → Spring Boot :8080
   ├─ /api/products    公开
   ├─ /api/inquiry     公开
   ├─ /api/repair      公开
   ├─ /api/chat        公开
   └─ /api/admin/*     JWT 拦截 🆕
```

### 2.2 项目结构

```
xs-web-last/
├─ xs-web-frontend/    # Astro 5 + React — 不变
├─ xs-web-backend/     # Spring Boot 3 — 扩展
│  ├─ config/JwtInterceptor.java    🆕
│  ├─ config/WebConfig.java        🆕 (注册拦截器)
│  ├─ controller/AdminController.java    🆕
│  ├─ controller/admin/              🆕
│  │  ├─ AdminProductController.java
│  │  ├─ AdminNewsController.java
│  │  ├─ AdminFaqController.java
│  │  └─ AdminConfigController.java
│  ├─ entity/News.java               🆕
│  ├─ entity/AdminConfig.java        🆕
│  ├─ repository/NewsRepository.java 🆕
│  ├─ repository/AdminConfigRepository.java 🆕
│  ├─ service/NewsService.java       🆕
│  ├─ service/AdminConfigService.java 🆕
│  ├─ dto/LoginRequest.java          🆕
│  └─ dto/NewsRequest.java           🆕
└─ xs-web-admin/       # Vue 3 + Vite + Ant Design Vue 4 🆕
   ├─ src/
   │  ├─ pages/
   │  │  ├─ Login.vue
   │  │  ├─ Dashboard.vue
   │  │  ├─ products/
   │  │  │  ├─ ProductList.vue
   │  │  │  └─ ProductForm.vue
   │  │  ├─ news/
   │  │  │  ├─ NewsList.vue
   │  │  │  └─ NewsForm.vue
   │  │  └─ agent/
   │  │     ├─ FaqManage.vue
   │  │     └─ PromptEditor.vue
   │  ├─ router/index.ts
   │  ├─ api/              # axios 封装
   │  ├─ layouts/AdminLayout.vue
   │  └─ App.vue
   ├─ vite.config.ts
   └─ package.json
```

### 2.3 认证流程

```
1. 管理员访问 /admin → Vue Router 检查 token
2. 无 token → 跳转 /admin/login
3. 输入账号密码 → POST /api/admin/login
4. 后端校验（application.yml 中的 admin.username / admin.password）→ 返回 JWT
5. 前端存 token 到 localStorage，axios 拦截器自动附加 Authorization header
6. Spring Boot JwtInterceptor → 拦截 /api/admin/* → 校验 token
7. token 过期或无效 → 返回 401 → 前端跳转登录页
```

### 2.4 技术选型

| 层 | 技术 | 说明 |
|----|------|------|
| 前端框架 | Vue 3 + Composition API | 和 React（官网组件）隔离 |
| UI 组件 | Ant Design Vue 4 | Table/Form/Modal 开箱即用 |
| 构建 | Vite | 快速 |
| HTTP | axios | 拦截器统一加 token |
| 路由 | Vue Router 4 | History mode |
| 后端认证 | Spring Boot HandlerInterceptor + jjwt | 不改现有 Controller |
| JWT 库 | io.jsonwebtoken:jjwt-api:0.12.5 | 轻量 |

---

## 三、页面设计

### 3.1 AdminLayout

```
┌──────────────────────────────────────────────┐
│  Top Bar: Logo | 新鼎电炉管理后台       退出   │
├────────────┬─────────────────────────────────┤
│ 侧边栏      │                                 │
│             │                                 │
│ 📊 仪表盘    │          内容区                  │
│ 📦 产品管理  │      <router-view />            │
│   - 产品列表  │                                 │
│   - 新增产品  │                                 │
│ 📰 新闻管理  │                                 │
│   - 新闻列表  │                                 │
│   - 新增新闻  │                                 │
│ 🤖 Agent   │                                 │
│   - FAQ 管理 │                                 │
│   - Prompt  │                                 │
│ 📋 询价记录  │                                 │
│ 🔧 报修记录  │                                 │
│             │                                 │
└────────────┴─────────────────────────────────┘
```

### 3.2 各页面详述

**登录页**
- 居中白色卡片，公司 logo + 标题
- 账号输入框 + 密码输入框 + "登录"按钮
- 表单校验：账号密码不能为空
- 登录失败：message.error 提示"账号或密码错误"
- 登录成功：跳转到仪表盘

**仪表盘**
- 4 个统计卡片：产品总数、新闻总数、今日询价数、待处理报修数
- 一行 `a-row + a-col` 布局

**产品管理**
- 产品列表页：`a-table` 展示，列：名称、型号、分类、功率范围、操作（编辑 / 删除按钮）
- 新增/编辑弹窗：`a-modal` + `a-form`，字段：name、model、category、powerRange、description、imageUrl、sortOrder
- 删除：`a-popconfirm` 二次确认

**新闻管理**
- 新闻列表页：`a-table`，列：标题、发布时间、操作
- 新增/编辑弹窗：`a-modal` + `a-form`，字段：title、summary、content（textarea）、coverUrl、publishedAt（日期选择器）
- 删除二次确认

**Agent FAQ 管理**
- 表格：问题、答案、操作
- 新增/编辑弹窗：question + answer 两个 textarea
- 删除确认

**Agent Prompt 管理**
- 单独的文本编辑页
- `a-textarea` 大文本框显示当前 prompt
- "保存"按钮

**询价记录 / 报修记录**
- 只读表格，无操作按钮
- 询价列：公司名、联系人、电话、产品型号、提交时间、备注
- 报修列：公司名、联系人、电话、设备型号、故障描述、提交时间

---

## 四、API 设计

### 4.1 Admin 认证

```
POST /api/admin/login
Request:  { "username": "admin", "password": "xxx" }
Response: { "token": "eyJ...", "expiresIn": 7200 }
Error:    401 { "message": "账号或密码错误" }
```

### 4.2 仪表盘

```
GET /api/admin/dashboard
Response: {
  "productCount": 12,
  "newsCount": 5,
  "todayInquiryCount": 3,
  "pendingRepairCount": 2
}
```

### 4.3 产品管理（扩展现有 Product 实体）

```
GET    /api/admin/products          → 产品列表（含 id/model/category/sortOrder）
POST   /api/admin/products          → 新增产品
PUT    /api/admin/products/{id}     → 编辑产品
DELETE /api/admin/products/{id}     → 删除产品
```

### 4.4 新闻管理（新建 News 实体）

```
GET    /api/admin/news              → 新闻列表
POST   /api/admin/news              → 新增新闻
PUT    /api/admin/news/{id}         → 编辑新闻
DELETE /api/admin/news/{id}         → 删除新闻
```

### 4.5 FAQ 管理（JSON 文件）

```
GET    /api/admin/faq               → 获取所有 FAQ
POST   /api/admin/faq               → 新增 FAQ
PUT    /api/admin/faq/{index}       → 编辑 FAQ（按数组索引）
DELETE /api/admin/faq/{index}       → 删除 FAQ
```

### 4.6 System Prompt 管理（数据库）

```
GET    /api/admin/prompt            → 获取当前 prompt
PUT    /api/admin/prompt            → 更新 prompt { "prompt": "..." }
```

### 4.7 询价/报修查看

```
GET    /api/admin/inquiries         → 询价列表（分页）
GET    /api/admin/repairs           → 报修列表（分页）
```

### 4.8 公开 API 调整

现有 `GET /api/products` 和 `GET /api/products/{id}` 不变，继续公开访问。

新增 `GET /api/news` 和 `GET /api/news/{id}`（公开，前端官网调用）。

---

## 五、数据设计

### 5.1 新建表

**news**

```sql
CREATE TABLE news (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    summary      VARCHAR(500),
    content      TEXT NOT NULL,
    cover_url    VARCHAR(500),
    published_at DATETIME NOT NULL,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

**admin_config**

```sql
CREATE TABLE admin_config (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key    VARCHAR(100) UNIQUE NOT NULL,
    config_value  TEXT NOT NULL,
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 5.2 application.yml 新增配置

```yaml
admin:
  username: admin
  password: ${ADMIN_PASSWORD:admin123}

jwt:
  secret: ${JWT_SECRET:xdinglu-jwt-secret-change-in-production}
  expiration: 7200  # 2小时
```

### 5.3 无需变更

- `products` 表 — 现有字段已覆盖 CRUD 需求
- `inquiries` 表 — 只读，不改
- `repairs` 表 — 只读，不改
- FAQ — 继续用 `faq-data.json` 文件

---

## 六、Nginx 配置变更

```nginx
# 新增 admin 路径
location /admin {
    alias /www/wwwroot/xdinglu/admin;
    try_files $uri $uri/ /admin/index.html;
}

# /api/* 不变
location /api/ {
    proxy_pass http://localhost:8080/api/;
    # ... 不变
}
```

---

## 七、自检清单

- [x] **Placeholder 扫描**：无 TBD / TODO
- [x] **内部一致性**：API 路径、数据库字段、页面组件名称全部对齐
- [x] **Scope 检查**：聚焦第一版 MVP，不含用户体系、图片上传、状态流转等
- [x] **歧义检查**：所有字段类型、API 返回格式、拦截器行为均已明确
