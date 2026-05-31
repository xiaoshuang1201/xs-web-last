# 新鼎电炉科技 · 官网 & 智能客服系统

IGBT 中频炉制造商官网，含 AI 智能客服（DeepSeek + RAG）和管理后台。

## 技术栈

| 模块 | 技术 |
|------|------|
| 官网前端 | Astro 5 + React 18 + Tailwind CSS + GSAP |
| 管理后台 | Vue 3 + Ant Design Vue 4 + Vite |
| 后端 | Spring Boot 3 + JPA + MySQL |
| AI | DeepSeek API + 本地 FAQ 向量匹配 |
| 部署 | 腾讯云 + 宝塔面板 + Nginx |

## 项目结构

```
xs-web-last/
├── xs-web-frontend/      # 官网（Astro）
│   ├── src/pages/         # 页面：首页、产品、新闻、询价、报修、客服
│   ├── src/components/    # React 组件：导航、客服小窗、表单
│   └── src/layouts/       # 布局
├── xs-web-admin/          # 后台管理（Vue 3）
│   ├── src/pages/         # 登录、仪表盘、产品/新闻/FAQ 管理
│   └── src/api/           # API 封装
├── xs-web-backend/        # 后端（Spring Boot）
│   ├── controller/        # REST API
│   ├── service/           # 业务逻辑
│   ├── entity/            # 数据模型
│   ├── rag/               # FAQ 向量匹配
│   └── config/            # JWT、CORS 配置
├── deploy/                # 部署文件
│   ├── nginx.conf
│   └── init-data.sql
└── docs/                  # 设计文档 & 实施计划
```

## 本地开发

### 前端（官网）
```bash
cd xs-web-frontend
npm install
npm run dev        # 开发模式
npm run build      # 构建
```

### 前端（后台）
```bash
cd xs-web-admin
npm install
npm run dev
npm run build
```

### 后端
```bash
cd xs-web-backend
mvn spring-boot:run
```

需配置 `application.yml` 中的数据库、DeepSeek API Key、邮箱 SMTP。

## 部署

1. 构建前端：`npm run build`（官网和后台各一次）
2. 构建后端：`mvn package -DskipTests`
3. 上传至服务器 `/www/wwwroot/xdinglu/`
4. 配置 Nginx：`/` 指向官网 dist，`/admin` 指向后台 dist，`/api/` 代理到 `localhost:8080`
5. 启动后端：宝塔 Java 项目添加 jar，端口 8080

环境变量：
```
DB_PASSWORD=数据库密码
ADMIN_PASSWORD=管理员密码
DEEPSEEK_API_KEY=sk-xxx
MAIL_USERNAME=发件邮箱
MAIL_PASSWORD=邮箱SMTP授权码
JWT_SECRET=至少32位随机字符串
```

## 后台管理

访问 `/admin`，默认账号 `admin`。

功能：产品管理、新闻管理、FAQ 问答管理、System Prompt 编辑、询价/报修查看。

## 智能客服

- **FAQ 匹配**：从 `faq-data.json` 中检索预设问答对
- **AI 回复**：FAQ 未命中时调用 DeepSeek API，结合产品数据实时生成回答
- 在后台 "Agent 管理" 中可编辑 FAQ 和 System Prompt

## License

MIT
