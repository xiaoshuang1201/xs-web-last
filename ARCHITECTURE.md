# 新鼎电炉科技 · 官网 & 智能客服 技术架构设计

**日期：** 2026-05-29  
**版本：** V 1.0.0

---

## 一、技术选型总览

| 层 | 技术 | 说明 |
|---|------|------|
| 前端框架 | Astro 5 + React 18（岛屿架构） | 内容页零JS秒开，客服/表单用React嵌入 |
| 样式 | Tailwind CSS | 原子化CSS，快速开发 |
| 后端框架 | Spring Boot 3 + Maven | REST API，运行在 :8080 |
| ORM | Spring Data JPA | 快速 CRUD |
| 数据库 | MySQL | 宝塔自带，3 张核心表 |
| AI 大模型 | DeepSeek API | 智能客服回答生成 |
| RAG | JSON 问答集 + 余弦相似度匹配 | 简单可控，改 JSON 重启即生效 |
| 邮件 | QQ SMTP + Spring Boot Mail | 询价/报修提交通知管理员 |
| 部署 | 宝塔面板（Nginx + Java 项目） | 静态文件直出 + /api 反向代理 Spring Boot |

---

## 二、部署架构

```
腾讯云服务器
└─ 宝塔 Linux 面板 11.4.0
   ├─ Nginx :80/:443
   │   ├─ /*        → Astro 静态文件 (HTML/CSS/JS)
   │   └─ /api/*    → 反向代理 → localhost:8080
   ├─ MySQL
   │   └─ 3 张业务表
   └─ Java 项目 (Spring Boot :8080)
       ├─ /api/chat       → 智能客服
       ├─ /api/inquiry    → 在线询价
       ├─ /api/repair     → 售后报修
       └─ /api/products   → 产品数据

外部依赖：
  ├─ DeepSeek API（https://api.deepseek.com）
  └─ QQ SMTP（smtp.qq.com）
```

---

## 三、项目结构

### 前端：xs-web-frontend

```
xs-web-frontend/
├─ public/                # 静态资源
│  ├─ images/             # 产品图、公司实拍图
│  │  ├─ products/        # 产品图片
│  │  ├─ company/         # 工厂/办公环境
│  │  └─ certificates/    # 资质证书
│  └─ favicon.ico
├─ src/
│  ├─ pages/              # Astro 页面（7个主页面）
│  │  ├─ index.astro              # 首页
│  │  ├─ products/
│  │  │  ├─ index.astro           # 产品中心
│  │  │  └─ [id].astro            # 产品详情
│  │  ├─ about.astro              # 关于我们
│  │  ├─ news/
│  │  │  ├─ index.astro           # 新闻案例列表
│  │  │  └─ [slug].astro          # 新闻详情
│  │  ├─ inquiry.astro            # 在线询价
│  │  ├─ repair.astro             # 售后报修
│  │  └─ customer-service.astro   # 智能客服（全屏页）
│  ├─ components/          # React 岛屿组件
│  │  ├─ ChatWidget.tsx           # 悬浮客服按钮 + 小窗
│  │  ├─ ChatWindow.tsx           # 对话窗口
│  │  ├─ InquiryForm.tsx          # 询价表单
│  │  ├─ RepairForm.tsx           # 报修表单
│  │  ├─ CompareBar.tsx           # 产品对比栏
│  │  ├─ Navigation.tsx           # 顶部导航 + 移动端汉堡菜单
│  │  └─ Footer.tsx               # 页脚
│  ├─ lib/                 # 工具函数
│  │  └─ api.ts                   # 后端 API 调用封装
│  ├─ styles/              # 全局样式
│  │  └─ global.css
│  └─ layouts/             # Astro 布局
│     └─ MainLayout.astro
├─ astro.config.mjs
├─ tailwind.config.js
├─ tsconfig.json
└─ package.json
```

### 后端：xs-web-backend

```
xs-web-backend/
├─ src/main/java/com/xdinglu/
│  ├─ XdingluApplication.java          # 启动类
│  ├─ controller/
│  │  ├─ ChatController.java           # POST /api/chat
│  │  ├─ InquiryController.java        # POST /api/inquiry
│  │  ├─ RepairController.java         # POST /api/repair
│  │  └─ ProductController.java        # GET /api/products
│  ├─ service/
│  │  ├─ ChatService.java              # 客服逻辑（RAG → DeepSeek）
│  │  ├─ RagService.java               # JSON问答匹配
│  │  ├─ InquiryService.java
│  │  ├─ RepairService.java
│  │  ├─ ProductService.java
│  │  └─ EmailService.java             # QQ SMTP 邮件
│  ├─ entity/
│  │  ├─ Inquiry.java
│  │  ├─ Repair.java
│  │  ├─ Product.java
│  ├─ repository/                       # JPA Repository
│  │  ├─ InquiryRepository.java
│  │  ├─ RepairRepository.java
│  │  └─ ProductRepository.java
│  ├─ dto/
│  │  ├─ ChatRequest.java
│  │  ├─ ChatResponse.java
│  │  ├─ InquiryRequest.java
│  │  └─ RepairRequest.java
│  ├─ config/
│  │  ├─ CorsConfig.java               # 跨域配置
│  │  └─ DeepSeekConfig.java           # DeepSeek API 配置
│  └─ rag/
│     ├─ SimpleVectorMatcher.java      # 余弦相似度计算
│     └─ FaqLoader.java               # JSON 问答集加载
├─ src/main/resources/
│  ├─ application.yml                   # 主配置
│  ├─ application-dev.yml              # 开发环境
│  ├─ application-prod.yml             # 生产环境
│  └─ faq-data.json                     # RAG 问答集
└─ pom.xml
```

---

## 四、数据库设计

### 表结构（3 张核心表 + 1 个 JSON 文件）

**1. products — 产品表**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 自增 |
| model | VARCHAR(100) | 产品型号 |
| name | VARCHAR(200) | 产品名称 |
| category | VARCHAR(50) | 分类（KGPS/IGBT/配件） |
| power_range | VARCHAR(100) | 功率范围 |
| frequency_range | VARCHAR(100) | 频率范围 |
| voltage | VARCHAR(50) | 输入电压 |
| description | TEXT | 产品描述 |
| features | TEXT | 产品特点（JSON数组） |
| specs | TEXT | 完整参数表（JSON） |
| image_url | VARCHAR(500) | 产品图片 |
| sort_order | INT | 排序 |
| created_at | DATETIME | 创建时间 |

**2. inquiries — 询价表**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 自增 |
| product_model | VARCHAR(100) | 感兴趣的产品型号（可选） |
| name | VARCHAR(50) | 联系人姓名 |
| phone | VARCHAR(20) | 联系电话 |
| company | VARCHAR(100) | 公司名称（可选） |
| description | TEXT | 需求描述 |
| status | VARCHAR(20) | 状态（pending/contacted/closed） |
| email_sent | BOOLEAN | 邮件是否发送成功 |
| created_at | DATETIME | 提交时间 |

**3. repairs — 报修表**

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 自增 |
| name | VARCHAR(50) | 联系人姓名 |
| phone | VARCHAR(20) | 联系电话 |
| device_model | VARCHAR(100) | 设备型号 |
| purchase_date | DATE | 购买日期（可选） |
| description | TEXT | 故障描述 |
| status | VARCHAR(20) | 状态（pending/processing/done） |
| email_sent | BOOLEAN | 邮件是否发送成功 |
| created_at | DATETIME | 提交时间 |

**4. FAQ 问答集（V1 用 JSON 文件，不入库）**

> MVP 阶段 FAQ 存储在 `src/main/resources/faq-data.json`，修改后重启生效。
> 后续迭代可迁入 MySQL 表 `faq_entries`。

---

## 五、核心数据流

### 智能客服流程

```
用户输入问题
  ↓
POST /api/chat { message, history }
  ↓
ChatService 处理：
  1. 用 RagService 匹配 faq-data.json
     - 问题向量化（简单分词 + TF-IDF）
     - 余弦相似度计算
     - 匹配阈值：≥ 0.8 视为命中
  2. 命中 → 返回 FAQ 答案（标注"来自知识库"）
  3. 未命中 → 调用 DeepSeek API
     - 系统提示词限定为电炉行业知识
     - 上下文注入产品参数
  4. DeepSeek 返回 → 流式输出给前端
  5. 超时（>10s）→ 返回降级文案
```

### 询价/报修流程

```
用户提交表单
  ↓
POST /api/inquiry 或 /api/repair
  ↓
前端校验 → 后端校验
  ↓（失败）→ 400 + 错误详情
  ↓（成功）
Service 写入 MySQL
  ↓
EmailService 异步发邮件
  ├─ 成功 → email_sent = true
  └─ 失败 → email_sent = false，记录日志（用户端无感）
  ↓
返回 200 + 成功信息
```

---

## 六、RAG 问答集格式

`src/main/resources/faq-data.json`：

```json
[
  {
    "id": 1,
    "question": "IGBT中频炉和KGPS中频炉有什么区别？",
    "answer": "IGBT中频炉采用IGBT模块作为功率器件，具有效率高（≥95%）、功率因数高（≥0.95）、谐波小等优点。KGPS采用晶闸管（可控硅），成本较低但效率约90%。IGBT更节能，适合对电费敏感的客户。",
    "category": "selection",
    "keywords": "IGBT,KGPS,区别,对比,选型"
  },
  {
    "id": 2,
    "question": "你们的售后服务包括哪些？",
    "answer": "新鼎电炉提供：① 设备安装调试指导 ② 操作人员培训 ③ 一年质保期内免费维修 ④ 终身技术支持 ⑤ 48小时内响应报修。售后热线：400-xxx-xxxx。",
    "category": "after-sales",
    "keywords": "售后,保修,维修,培训,安装"
  }
]
```

### RAG 匹配策略

- **分词**：结巴分词（HanLP 轻量版）或简单中文分词
- **向量化**：TF-IDF 词频向量
- **相似度**：余弦相似度
- **阈值**：≥ 0.8 返回 FAQ 答案，< 0.8 走 DeepSeek
- **冷启动**：无问答集时全部走 DeepSeek

---

## 七、API 接口设计

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/products | 产品列表（支持 category 参数筛选） |
| GET | /api/products/{id} | 产品详情 |
| POST | /api/chat | 智能客服对话 |
| POST | /api/inquiry | 提交询价 |
| POST | /api/repair | 提交报修 |

### Chat 请求/响应格式

```json
// Request
{
  "message": "IGBT中频炉的功率范围是多少？",
  "history": [
    { "role": "user", "content": "..." },
    { "role": "assistant", "content": "..." }
  ]
}

// Response
{
  "reply": "我们的IGBT中频炉功率范围从50kW到5000kW...",
  "source": "faq",       // "faq" | "deepseek" | "fallback"
  "suggestions": [
    "能效比是多少？",
    "价格大概多少？"
  ]
}
```

---

## 八、开发环境

| 工具 | 版本要求 |
|------|----------|
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 20+ |
| MySQL | 8.0+ (宝塔自带) |
| 宝塔面板 | 11.4.0 |

---

## 九、部署步骤概览

1. **宝塔安装环境**：Nginx + MySQL + Java 项目（JDK17）
2. **前端构建**：`npm run build` → 产出 `dist/` 静态文件
3. **后端构建**：`mvn package -Pprod` → 产出 `target/xdinglu.jar`
4. **Nginx 配置**：
   - 静态文件指向 `dist/` 目录
   - `/api/*` 反向代理到 `localhost:8080`
5. **启动后端**：宝塔 Java 项目管理器启动 jar
6. **初始化数据**：导入产品数据 + FAQ 问答集
7. **配置域名 + SSL**（宝塔一键操作）
