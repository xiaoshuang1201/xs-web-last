# 新鼎电炉科技官网 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a company website (7 pages) with AI customer service (DeepSeek + RAG), inquiry/repair forms, and email notifications for 新鼎电炉科技有限公司.

**Architecture:** Astro + React islands for frontend (static content pages, React for chat/forms), Spring Boot 3 REST API backend, MySQL for data, JSON-file RAG for FAQ matching, QQ SMTP for email. Frontend static files and Spring Boot jar both deployed on 腾讯云 + 宝塔, Nginx reverse-proxies /api/* to :8080.

**Tech Stack:** Astro 5, React 18, Tailwind CSS, TypeScript · Spring Boot 3, Maven, Spring Data JPA, MySQL 8 · DeepSeek API, QQ SMTP

---

## Phase 1: Project Scaffolding

### Task 1.1: Initialize Backend Spring Boot Project

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/pom.xml`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/XdingluApplication.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/resources/application.yml`

- [ ] **Step 1: Create pom.xml with Spring Boot 3, JPA, MySQL, Mail, Lombok, Web dependencies**

`E:/xs-web-last/xs-web-backend/pom.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

    <groupId>com.xdinglu</groupId>
    <artifactId>xs-web-backend</artifactId>
    <version>1.0.0</version>
    <name>xdinglu-backend</name>
    <description>新鼎电炉科技官网后端</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- JPA + MySQL -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Mail (QQ SMTP) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-mail</artifactId>
        </dependency>

        <!-- Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create Spring Boot application main class**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/XdingluApplication.java`:
```java
package com.xdinglu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class XdingluApplication {
    public static void main(String[] args) {
        SpringApplication.run(XdingluApplication.class, args);
    }
}
```

- [ ] **Step 3: Create application.yml with MySQL, Mail, and DeepSeek config**

`E:/xs-web-last/xs-web-backend/src/main/resources/application.yml`:
```yaml
server:
  port: 8080

spring:
  profiles:
    active: dev

  datasource:
    url: jdbc:mysql://localhost:3306/xdinglu?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
    username: root
    password: ${DB_PASSWORD:root}
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect

  mail:
    host: smtp.qq.com
    port: 587
    username: ${MAIL_USERNAME:your-email@qq.com}
    password: ${MAIL_PASSWORD:your-smtp-auth-code}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true

deepseek:
  api-key: ${DEEPSEEK_API_KEY:your-api-key}
  api-url: https://api.deepseek.com/v1/chat/completions
  model: deepseek-chat

app:
  admin-email: ${ADMIN_EMAIL:admin@xdinglu.com}
  company-name: 新鼎电炉科技有限公司
  company-phone: 400-xxx-xxxx
```

- [ ] **Step 4: Create application-dev.yml for local development**

`E:/xs-web-last/xs-web-backend/src/main/resources/application-dev.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/xdinglu?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
  jpa:
    show-sql: true

logging:
  level:
    com.xdinglu: DEBUG
```

- [ ] **Step 5: Verify Maven build compiles**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 6: Commit**

```bash
cd E:/xs-web-last && git init && git add xs-web-backend/ && git commit -m "feat: init Spring Boot 3 project with JPA, Mail, MySQL"
```

---

### Task 1.2: Initialize Frontend Astro Project

**Files:**
- Create: `E:/xs-web-last/xs-web-frontend/package.json`
- Create: `E:/xs-web-last/xs-web-frontend/astro.config.mjs`
- Create: `E:/xs-web-last/xs-web-frontend/tailwind.config.js`
- Create: `E:/xs-web-last/xs-web-frontend/tsconfig.json`
- Create: `E:/xs-web-last/xs-web-frontend/src/styles/global.css`
- Create: `E:/xs-web-last/xs-web-frontend/src/layouts/MainLayout.astro`

- [ ] **Step 1: Create package.json**

`E:/xs-web-last/xs-web-frontend/package.json`:
```json
{
  "name": "xs-web-frontend",
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "astro dev",
    "build": "astro build",
    "preview": "astro preview"
  },
  "dependencies": {
    "astro": "^5.0.0",
    "react": "^18.3.1",
    "react-dom": "^18.3.1"
  },
  "devDependencies": {
    "@astrojs/react": "^4.0.0",
    "@astrojs/tailwind": "^5.0.0",
    "@types/react": "^18.3.0",
    "@types/react-dom": "^18.3.0",
    "tailwindcss": "^3.4.0",
    "typescript": "^5.4.0"
  }
}
```

- [ ] **Step 2: Create astro.config.mjs**

`E:/xs-web-last/xs-web-frontend/astro.config.mjs`:
```js
import { defineConfig } from 'astro/config';
import react from '@astrojs/react';
import tailwind from '@astrojs/tailwind';

export default defineConfig({
  integrations: [react(), tailwind()],
  output: 'static',
  build: {
    assets: 'assets'
  }
});
```

- [ ] **Step 3: Create tailwind.config.js**

`E:/xs-web-last/xs-web-frontend/tailwind.config.js`:
```js
/** @type {import('tailwindcss').Config} */
export default {
  content: ['./src/**/*.{astro,html,js,jsx,md,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: { DEFAULT: '#1e40af', light: '#3b82f6', dark: '#1e3a8a' },
        accent: { DEFAULT: '#f59e0b', light: '#fbbf24', dark: '#b45309' },
      },
      fontFamily: {
        sans: ['"Noto Sans SC"', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
```

- [ ] **Step 4: Create tsconfig.json**

`E:/xs-web-last/xs-web-frontend/tsconfig.json`:
```json
{
  "extends": "astro/tsconfigs/strict",
  "compilerOptions": {
    "jsx": "react-jsx",
    "jsxImportSource": "react"
  }
}
```

- [ ] **Step 5: Create global CSS with Tailwind directives**

`E:/xs-web-last/xs-web-frontend/src/styles/global.css`:
```css
@tailwind base;
@tailwind components;
@tailwind utilities;

@layer base {
  html {
    scroll-behavior: smooth;
  }
  body {
    @apply text-gray-900 bg-white font-sans;
  }
}
```

- [ ] **Step 6: Create MainLayout.astro**

`E:/xs-web-last/xs-web-frontend/src/layouts/MainLayout.astro`:
```astro
---
import '../styles/global.css';

interface Props {
  title: string;
  description?: string;
}

const { title, description = '新鼎电炉科技 - IGBT中频炉专业制造商' } = Astro.props;
---

<!doctype html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <meta name="description" content={description} />
    <title>{title} | 新鼎电炉科技</title>
    <link rel="icon" type="image/x-icon" href="/favicon.ico" />
  </head>
  <body>
    <slot />
  </body>
</html>
```

- [ ] **Step 7: Install dependencies and verify build**

Run:
```bash
cd E:/xs-web-last/xs-web-frontend && npm install && npm run build
```
Expected: Build completes without errors

- [ ] **Step 8: Commit**

```bash
cd E:/xs-web-last && git add xs-web-frontend/ && git commit -m "feat: init Astro + React + Tailwind frontend project"
```

---

## Phase 2: Backend Entities & DB

### Task 2.1: Create JPA Entities

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/Product.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/Inquiry.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/Repair.java`

- [ ] **Step 1: Create Product entity**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/Product.java`:
```java
package com.xdinglu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 50)
    private String category;

    @Column(name = "power_range", length = 100)
    private String powerRange;

    @Column(name = "frequency_range", length = 100)
    private String frequencyRange;

    @Column(length = 50)
    private String voltage;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String features;  // JSON array of feature strings

    @Column(columnDefinition = "TEXT")
    private String specs;     // JSON object of param-name -> param-value

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 2: Create Inquiry entity**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/Inquiry.java`:
```java
package com.xdinglu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inquiries")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_model", length = 100)
    private String productModel;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 100)
    private String company;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 20)
    @Builder.Default
    private String status = "pending";

    @Column(name = "email_sent")
    @Builder.Default
    private Boolean emailSent = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 3: Create Repair entity**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/Repair.java`:
```java
package com.xdinglu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "repairs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Repair {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "device_model", nullable = false, length = 100)
    private String deviceModel;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 20)
    @Builder.Default
    private String status = "pending";

    @Column(name = "email_sent")
    @Builder.Default
    private Boolean emailSent = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 4: Verify JPA schema generation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
cd E:/xs-web-last && git add xs-web-backend/src/main/java/com/xdinglu/entity/ && git commit -m "feat: add Product, Inquiry, Repair JPA entities"
```

---

### Task 2.2: Create Repositories and DTOs

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/ProductRepository.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/InquiryRepository.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/RepairRepository.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/InquiryRequest.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/RepairRequest.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/ChatRequest.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/ChatResponse.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/CorsConfig.java`

- [ ] **Step 1: Create ProductRepository**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/ProductRepository.java`:
```java
package com.xdinglu.repository;

import com.xdinglu.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryOrderBySortOrderAsc(String category);
    List<Product> findAllByOrderBySortOrderAsc();
}
```

- [ ] **Step 2: Create InquiryRepository**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/InquiryRepository.java`:
```java
package com.xdinglu.repository;

import com.xdinglu.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
}
```

- [ ] **Step 3: Create RepairRepository**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/RepairRepository.java`:
```java
package com.xdinglu.repository;

import com.xdinglu.entity.Repair;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairRepository extends JpaRepository<Repair, Long> {
}
```

- [ ] **Step 4: Create DTOs**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/InquiryRequest.java`:
```java
package com.xdinglu.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class InquiryRequest {

    private String productModel;

    @NotBlank(message = "请输入姓名")
    @Size(min = 2, max = 20, message = "姓名2-20个字符")
    private String name;

    @NotBlank(message = "请输入手机号码")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String phone;

    @Size(max = 100, message = "公司名称最长100个字符")
    private String company;

    @NotBlank(message = "请输入需求描述")
    @Size(min = 10, max = 500, message = "需求描述10-500个字符")
    private String description;
}
```

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/RepairRequest.java`:
```java
package com.xdinglu.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RepairRequest {

    @NotBlank(message = "请输入姓名")
    @Size(min = 2, max = 20, message = "姓名2-20个字符")
    private String name;

    @NotBlank(message = "请输入手机号码")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String phone;

    @NotBlank(message = "请选择设备型号")
    private String deviceModel;

    @PastOrPresent(message = "购买日期不能是未来日期")
    private LocalDate purchaseDate;

    @NotBlank(message = "请输入故障描述")
    @Size(min = 20, max = 500, message = "故障描述20-500个字符")
    private String description;
}
```

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/ChatRequest.java`:
```java
package com.xdinglu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class ChatRequest {

    @NotBlank(message = "消息不能为空")
    @Size(max = 500, message = "消息最长500个字符")
    private String message;

    private List<ChatMessage> history;

    @Data
    public static class ChatMessage {
        private String role;
        private String content;
    }
}
```

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/ChatResponse.java`:
```java
package com.xdinglu.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String reply;
    private String source;     // "faq" | "deepseek" | "fallback"
    private List<String> suggestions;
}
```

- [ ] **Step 5: Create CORS config**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/CorsConfig.java`:
```java
package com.xdinglu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return new CorsFilter(source);
    }
}
```

- [ ] **Step 6: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
cd E:/xs-web-last && git add xs-web-backend/src/main/java/com/xdinglu/repository/ xs-web-backend/src/main/java/com/xdinglu/dto/ xs-web-backend/src/main/java/com/xdinglu/config/ && git commit -m "feat: add JPA repositories, DTOs, and CORS config"
```

---

## Phase 3: Backend Product API

### Task 3.1: Product Controller & Service

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ProductService.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/ProductController.java`

- [ ] **Step 1: Create ProductService**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ProductService.java`:
```java
package com.xdinglu.service;

import com.xdinglu.entity.Product;
import com.xdinglu.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> findAll(String category) {
        if (category != null && !category.isBlank()) {
            return productRepository.findByCategoryOrderBySortOrderAsc(category);
        }
        return productRepository.findAllByOrderBySortOrderAsc();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在"));
    }
}
```

- [ ] **Step 2: Create ProductController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/ProductController.java`:
```java
package com.xdinglu.controller;

import com.xdinglu.entity.Product;
import com.xdinglu.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> list(@RequestParam(required = false) String category) {
        return ResponseEntity.ok(productService.findAll(category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> detail(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }
}
```

- [ ] **Step 3: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 4: Commit**

```bash
cd E:/xs-web-last && git add xs-web-backend/src/main/java/com/xdinglu/service/ProductService.java xs-web-backend/src/main/java/com/xdinglu/controller/ProductController.java && git commit -m "feat: add Product CRUD API"
```

---

## Phase 4: Backend Inquiry & Repair + Email

### Task 4.1: Email Service

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/EmailService.java`

- [ ] **Step 1: Create EmailService**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/EmailService.java`:
```java
package com.xdinglu.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.admin-email}")
    private String adminEmail;

    @Value("${app.company-name}")
    private String companyName;

    @Async
    public void sendInquiryNotification(String name, String phone, String company, String productModel, String description) {
        String subject = "【" + companyName + "】新的询价 | 来自 " + name;
        String body = buildInquiryBody(name, phone, company, productModel, description);
        send(subject, body);
    }

    @Async
    public void sendRepairNotification(String name, String phone, String deviceModel, String purchaseDate, String description) {
        String subject = "【" + companyName + "】新的报修 | 来自 " + name;
        String body = buildRepairBody(name, phone, deviceModel, purchaseDate, description);
        send(subject, body);
    }

    private void send(String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(adminEmail);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
            log.info("邮件发送成功: {}", subject);
        } catch (MessagingException e) {
            log.error("邮件发送失败: {}", subject, e);
        }
    }

    private String buildInquiryBody(String name, String phone, String company, String productModel, String description) {
        return String.format("""
                <h3>新的询价提交</h3>
                <table border="1" cellpadding="8" cellspacing="0" style="border-collapse:collapse">
                    <tr><td><b>姓名</b></td><td>%s</td></tr>
                    <tr><td><b>电话</b></td><td>%s</td></tr>
                    <tr><td><b>公司</b></td><td>%s</td></tr>
                    <tr><td><b>关注产品</b></td><td>%s</td></tr>
                    <tr><td><b>需求描述</b></td><td>%s</td></tr>
                </table>
                """, name, phone, company != null ? company : "未填写",
                productModel != null ? productModel : "未指定", description);
    }

    private String buildRepairBody(String name, String phone, String deviceModel, String purchaseDate, String description) {
        return String.format("""
                <h3>新的报修提交</h3>
                <table border="1" cellpadding="8" cellspacing="0" style="border-collapse:collapse">
                    <tr><td><b>姓名</b></td><td>%s</td></tr>
                    <tr><td><b>电话</b></td><td>%s</td></tr>
                    <tr><td><b>设备型号</b></td><td>%s</td></tr>
                    <tr><td><b>购买日期</b></td><td>%s</td></tr>
                    <tr><td><b>故障描述</b></td><td>%s</td></tr>
                </table>
                """, name, phone, deviceModel, purchaseDate != null ? purchaseDate : "未填写", description);
    }
}
```

- [ ] **Step 2: Enable async in XdingluApplication**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/XdingluApplication.java`:
```java
package com.xdinglu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class XdingluApplication {
    public static void main(String[] args) {
        SpringApplication.run(XdingluApplication.class, args);
    }
}
```

- [ ] **Step 3: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 4: Commit**

```bash
cd E:/xs-web-last && git add xs-web-backend/src/main/java/com/xdinglu/service/EmailService.java xs-web-backend/src/main/java/com/xdinglu/XdingluApplication.java && git commit -m "feat: add QQ SMTP email notification service"
```

---

### Task 4.2: Inquiry & Repair Controllers

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/InquiryService.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/RepairService.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/InquiryController.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/RepairController.java`

- [ ] **Step 1: Create InquiryService**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/InquiryService.java`:
```java
package com.xdinglu.service;

import com.xdinglu.dto.InquiryRequest;
import com.xdinglu.entity.Inquiry;
import com.xdinglu.repository.InquiryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final EmailService emailService;

    public void submit(InquiryRequest request) {
        Inquiry inquiry = Inquiry.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .company(request.getCompany())
                .productModel(request.getProductModel())
                .description(request.getDescription())
                .build();

        inquiryRepository.save(inquiry);
        log.info("询价已保存: id={}, name={}", inquiry.getId(), inquiry.getName());

        // 异步发邮件，失败不影响主流程
        try {
            emailService.sendInquiryNotification(
                    inquiry.getName(), inquiry.getPhone(), inquiry.getCompany(),
                    inquiry.getProductModel(), inquiry.getDescription());
        } catch (Exception e) {
            log.error("发送询价邮件异常: {}", e.getMessage());
        }
    }
}
```

- [ ] **Step 2: Create RepairService**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/RepairService.java`:
```java
package com.xdinglu.service;

import com.xdinglu.dto.RepairRequest;
import com.xdinglu.entity.Repair;
import com.xdinglu.repository.RepairRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RepairService {

    private final RepairRepository repairRepository;
    private final EmailService emailService;

    public void submit(RepairRequest request) {
        Repair repair = Repair.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .deviceModel(request.getDeviceModel())
                .purchaseDate(request.getPurchaseDate())
                .description(request.getDescription())
                .build();

        repairRepository.save(repair);
        log.info("报修已保存: id={}, name={}", repair.getId(), repair.getName());

        try {
            emailService.sendRepairNotification(
                    repair.getName(), repair.getPhone(), repair.getDeviceModel(),
                    repair.getPurchaseDate() != null ? repair.getPurchaseDate().toString() : null,
                    repair.getDescription());
        } catch (Exception e) {
            log.error("发送报修邮件异常: {}", e.getMessage());
        }
    }
}
```

- [ ] **Step 3: Create InquiryController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/InquiryController.java`:
```java
package com.xdinglu.controller;

import com.xdinglu.dto.InquiryRequest;
import com.xdinglu.service.InquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/inquiry")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryService inquiryService;

    @PostMapping
    public ResponseEntity<Map<String, String>> submit(@Valid @RequestBody InquiryRequest request) {
        inquiryService.submit(request);
        return ResponseEntity.ok(Map.of("message", "提交成功！我们会在24小时内联系您。"));
    }
}
```

- [ ] **Step 4: Create RepairController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/RepairController.java`:
```java
package com.xdinglu.controller;

import com.xdinglu.dto.RepairRequest;
import com.xdinglu.service.RepairService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/repair")
@RequiredArgsConstructor
public class RepairController {

    private final RepairService repairService;

    @PostMapping
    public ResponseEntity<Map<String, String>> submit(@Valid @RequestBody RepairRequest request) {
        repairService.submit(request);
        return ResponseEntity.ok(Map.of("message", "报修提交成功！我们会在2小时内联系您。"));
    }
}
```

- [ ] **Step 5: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 6: Commit**

```bash
cd E:/xs-web-last && git add xs-web-backend/src/main/java/com/xdinglu/service/InquiryService.java xs-web-backend/src/main/java/com/xdinglu/service/RepairService.java xs-web-backend/src/main/java/com/xdinglu/controller/InquiryController.java xs-web-backend/src/main/java/com/xdinglu/controller/RepairController.java && git commit -m "feat: add inquiry and repair form APIs with email"
```

---

## Phase 5: Backend Chat API (RAG + DeepSeek)

### Task 5.1: RAG FAQ Loader & Simple Vector Matcher

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/rag/FaqEntry.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/rag/FaqLoader.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/rag/SimpleVectorMatcher.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/resources/faq-data.json`

- [ ] **Step 1: Create FaqEntry model (separate from JPA entity)**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/rag/FaqEntry.java`:
```java
package com.xdinglu.rag;

import lombok.Data;
import java.util.List;

@Data
public class FaqEntry {
    private int id;
    private String question;
    private String answer;
    private String category;
    private String keywords;
}
```

- [ ] **Step 2: Create FaqLoader to read JSON from classpath**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/rag/FaqLoader.java`:
```java
package com.xdinglu.rag;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class FaqLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Getter
    private List<FaqEntry> entries = new ArrayList<>();

    @PostConstruct
    public void load() {
        try {
            ClassPathResource resource = new ClassPathResource("faq-data.json");
            InputStream is = resource.getInputStream();
            entries = objectMapper.readValue(is, new TypeReference<List<FaqEntry>>() {});
            log.info("FAQ 加载成功，共 {} 条", entries.size());
        } catch (Exception e) {
            log.warn("FAQ 加载失败，将只使用 DeepSeek: {}", e.getMessage());
            entries = new ArrayList<>();
        }
    }
}
```

- [ ] **Step 3: Create SimpleVectorMatcher with cosine similarity**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/rag/SimpleVectorMatcher.java`:
```java
package com.xdinglu.rag;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class SimpleVectorMatcher {

    private static final double THRESHOLD = 0.8;

    /**
     * 简单的TF-IDF + 余弦相似度匹配
     */
    public Optional<FaqEntry> match(String query, List<FaqEntry> entries) {
        if (entries.isEmpty()) return Optional.empty();

        Map<String, Double> queryVec = tokenize(query);

        FaqEntry best = null;
        double bestScore = 0;

        for (FaqEntry entry : entries) {
            String text = entry.getQuestion() + " " + entry.getKeywords();
            Map<String, Double> entryVec = tokenize(text);
            double score = cosineSimilarity(queryVec, entryVec);

            if (score > bestScore) {
                bestScore = score;
                best = entry;
            }
        }

        if (best != null && bestScore >= THRESHOLD) {
            return Optional.of(best);
        }
        return Optional.empty();
    }

    /**
     * 简单中文分词 + TF权重
     */
    private Map<String, Double> tokenize(String text) {
        // 简单实现：2-gram + 空格分词
        Map<String, Double> tf = new HashMap<>();
        String cleaned = text.toLowerCase().replaceAll("[^\\u4e00-\\u9fa5a-z0-9 ]", " ");

        // 1-gram
        for (String word : cleaned.split("\\s+")) {
            if (word.length() >= 1) {
                tf.merge(word, 1.0, Double::sum);
            }
        }

        // 2-gram for Chinese characters
        StringBuilder chinese = new StringBuilder();
        for (char c : cleaned.toCharArray()) {
            if (c >= 0x4e00 && c <= 0x9fff) {
                chinese.append(c);
            } else {
                if (chinese.length() > 0) addBigrams(tf, chinese.toString());
                chinese.setLength(0);
            }
        }
        if (chinese.length() > 0) addBigrams(tf, chinese.toString());

        return tf;
    }

    private void addBigrams(Map<String, Double> tf, String s) {
        for (int i = 0; i < s.length() - 1; i++) {
            tf.merge(s.substring(i, i + 2), 1.0, Double::sum);
        }
    }

    /**
     * 余弦相似度
     */
    private double cosineSimilarity(Map<String, Double> a, Map<String, Double> b) {
        Set<String> allKeys = new HashSet<>(a.keySet());
        allKeys.addAll(b.keySet());

        double dotProduct = 0, normA = 0, normB = 0;
        for (String key : allKeys) {
            double va = a.getOrDefault(key, 0.0);
            double vb = b.getOrDefault(key, 0.0);
            dotProduct += va * vb;
            normA += va * va;
            normB += vb * vb;
        }
        if (normA == 0 || normB == 0) return 0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
```

- [ ] **Step 4: Create sample faq-data.json**

`E:/xs-web-last/xs-web-backend/src/main/resources/faq-data.json`:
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
    "answer": "新鼎电炉提供：① 设备安装调试指导 ② 操作人员培训 ③ 一年质保期内免费维修 ④ 终身技术支持 ⑤ 48小时内响应报修。",
    "category": "after-sales",
    "keywords": "售后,保修,维修,培训,安装"
  },
  {
    "id": 3,
    "question": "IGBT中频炉的功率范围是多少？",
    "answer": "我们的IGBT中频炉功率范围从50kW到5000kW，可根据客户需求定制。常用规格包括100kW、250kW、500kW、1000kW、2000kW等。",
    "category": "product",
    "keywords": "功率,规格,参数,多少,范围"
  },
  {
    "id": 4,
    "question": "如何联系新鼎电炉？",
    "answer": "您可以拨打400-xxx-xxxx联系我们，或通过官网在线询价表单提交需求，我们会在24小时内回复。公司地址请查看'关于我们'页面。",
    "category": "company",
    "keywords": "联系,电话,地址,怎么联系,在哪"
  },
  {
    "id": 5,
    "question": "设备出现故障怎么办？",
    "answer": "您可以通过官网'售后报修'页面提交报修信息，我们会在2小时内联系您。或直接拨打售后热线400-xxx-xxxx。请准备好设备型号和故障现象描述。",
    "category": "after-sales",
    "keywords": "故障,坏了,维修,报修,坏了怎么办"
  }
]
```

- [ ] **Step 5: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 6: Commit**

```bash
cd E:/xs-web-last && git add xs-web-backend/src/main/java/com/xdinglu/rag/ xs-web-backend/src/main/resources/faq-data.json && git commit -m "feat: add RAG FAQ loader and simple vector matcher"
```

---

### Task 5.2: DeepSeek API + Chat Service

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/DeepSeekConfig.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ChatService.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/ChatController.java`

- [ ] **Step 1: Create DeepSeekConfig for RestTemplate**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/DeepSeekConfig.java`:
```java
package com.xdinglu.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Configuration
public class DeepSeekConfig {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Bean
    public RestTemplate deepseekRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(Collections.singletonList((request, body, execution) -> {
            request.getHeaders().setBearerAuth(apiKey);
            request.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return execution.execute(request, body);
        }));
        return restTemplate;
    }
}
```

- [ ] **Step 2: Create ChatService with RAG → DeepSeek fallback logic**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ChatService.java`:
```java
package com.xdinglu.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.xdinglu.dto.ChatRequest;
import com.xdinglu.dto.ChatResponse;
import com.xdinglu.entity.Product;
import com.xdinglu.rag.FaqEntry;
import com.xdinglu.rag.FaqLoader;
import com.xdinglu.rag.SimpleVectorMatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final FaqLoader faqLoader;
    private final SimpleVectorMatcher matcher;
    private final ProductService productService;
    private final RestTemplate deepseekRestTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${deepseek.api-url}")
    private String apiUrl;

    @Value("${deepseek.model}")
    private String model;

    @Value("${app.company-name}")
    private String companyName;

    public ChatResponse chat(ChatRequest request) {
        // 1. 先尝试 RAG 匹配
        Optional<FaqEntry> match = matcher.match(request.getMessage(), faqLoader.getEntries());
        if (match.isPresent()) {
            FaqEntry entry = match.get();
            return ChatResponse.builder()
                    .reply(entry.getAnswer())
                    .source("faq")
                    .suggestions(List.of("还有其他问题吗？", "需要询价？", "我要报修"))
                    .build();
        }

        // 2. 未命中，调用 DeepSeek
        try {
            String reply = callDeepSeek(request);
            return ChatResponse.builder()
                    .reply(reply)
                    .source("deepseek")
                    .suggestions(List.of("还有其他问题吗？", "需要询价？"))
                    .build();
        } catch (Exception e) {
            log.error("DeepSeek API 调用异常", e);
            return fallback();
        }
    }

    private String callDeepSeek(ChatRequest request) throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", model);

        ArrayNode messages = body.putArray("messages");

        // 系统提示词
        ObjectNode sysMsg = objectMapper.createObjectNode();
        sysMsg.put("role", "system");
        sysMsg.put("content", buildSystemPrompt());
        messages.add(sysMsg);

        // 历史消息
        if (request.getHistory() != null) {
            for (ChatRequest.ChatMessage msg : request.getHistory()) {
                ObjectNode m = objectMapper.createObjectNode();
                m.put("role", msg.getRole());
                m.put("content", msg.getContent());
                messages.add(m);
            }
        }

        // 当前问题
        ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", request.getMessage());
        messages.add(userMsg);

        body.put("temperature", 0.7);
        body.put("max_tokens", 800);

        String response = deepseekRestTemplate.postForObject(apiUrl, body.toString(), String.class);
        JsonNode root = objectMapper.readTree(response);
        return root.path("choices").get(0).path("message").path("content").asText();
    }

    private String buildSystemPrompt() {
        List<Product> products = productService.findAll(null);
        StringBuilder productInfo = new StringBuilder();
        for (Product p : products) {
            productInfo.append(String.format("- %s (%s): %s, 功率%s", p.getName(), p.getModel(), p.getDescription(), p.getPowerRange()));
        }

        return String.format("""
                你是%s的智能客服助手。请根据以下产品信息回答用户问题：
                
                产品列表：
                %s
                
                规则：
                1. 只回答电炉产品、选型、售后相关的问题
                2. 遇到询价需求，引导用户填写在线询价表单
                3. 遇到报修需求，引导用户填写售后报修表单
                4. 回答简洁专业，不超过300字
                5. 无法回答时，建议用户拨打公司电话
                """, companyName, productInfo.toString());
    }

    private ChatResponse fallback() {
        return ChatResponse.builder()
                .reply("抱歉，服务暂时繁忙，请稍后重试。您也可以直接拨打我们的咨询电话，我们会尽快为您服务。")
                .source("fallback")
                .suggestions(List.of("在线询价", "售后报修", "产品中心"))
                .build();
    }
}
```

- [ ] **Step 3: Create ChatController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/ChatController.java`:
```java
package com.xdinglu.controller;

import com.xdinglu.dto.ChatRequest;
import com.xdinglu.dto.ChatResponse;
import com.xdinglu.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatService.chat(request));
    }
}
```

- [ ] **Step 4: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
cd E:/xs-web-last && git add xs-web-backend/src/main/java/com/xdinglu/config/DeepSeekConfig.java xs-web-backend/src/main/java/com/xdinglu/service/ChatService.java xs-web-backend/src/main/java/com/xdinglu/controller/ChatController.java && git commit -m "feat: add DeepSeek chat API with RAG fallback"
```

---

## Phase 6: Frontend Layout & Shared Components

### Task 6.1: Navigation and Footer Components

**Files:**
- Create: `E:/xs-web-last/xs-web-frontend/src/components/Navigation.tsx`
- Create: `E:/xs-web-last/xs-web-frontend/src/components/Footer.tsx`
- Modify: `E:/xs-web-last/xs-web-frontend/src/layouts/MainLayout.astro`

- [ ] **Step 1: Create Navigation component**

`E:/xs-web-last/xs-web-frontend/src/components/Navigation.tsx`:
```tsx
import { useState } from 'react';

const NAV_ITEMS = [
  { label: '首页', href: '/' },
  { label: '产品中心', href: '/products' },
  { label: '关于我们', href: '/about' },
  { label: '新闻案例', href: '/news' },
  { label: '在线询价', href: '/inquiry' },
];

export default function Navigation() {
  const [menuOpen, setMenuOpen] = useState(false);

  return (
    <nav className="bg-white shadow-sm sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex items-center justify-between h-16">
          {/* Logo */}
          <a href="/" className="flex items-center gap-2">
            <span className="text-xl font-bold text-primary">新鼎电炉</span>
          </a>

          {/* Desktop Nav */}
          <div className="hidden md:flex items-center gap-6">
            {NAV_ITEMS.map(item => (
              <a
                key={item.href}
                href={item.href}
                className="text-gray-700 hover:text-primary transition-colors text-sm font-medium"
              >
                {item.label}
              </a>
            ))}
          </div>

          {/* Mobile Hamburger */}
          <button
            className="md:hidden p-2"
            onClick={() => setMenuOpen(!menuOpen)}
            aria-label="菜单"
          >
            <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              {menuOpen
                ? <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                : <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
              }
            </svg>
          </button>
        </div>

        {/* Mobile Menu */}
        {menuOpen && (
          <div className="md:hidden border-t py-2">
            {NAV_ITEMS.map(item => (
              <a
                key={item.href}
                href={item.href}
                className="block px-2 py-3 text-gray-700 hover:bg-gray-50 rounded transition-colors"
                onClick={() => setMenuOpen(false)}
              >
                {item.label}
              </a>
            ))}
          </div>
        )}
      </div>
    </nav>
  );
}
```

- [ ] **Step 2: Create Footer component**

`E:/xs-web-last/xs-web-frontend/src/components/Footer.tsx`:
```tsx
export default function Footer() {
  return (
    <footer className="bg-gray-900 text-gray-300 mt-auto">
      <div className="max-w-7xl mx-auto px-4 py-12">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          {/* Company Info */}
          <div>
            <h3 className="text-white font-bold text-lg mb-3">新鼎电炉科技有限公司</h3>
            <p className="text-sm leading-relaxed">
              专注IGBT中频炉研发制造<br />
              为客户提供高效节能的感应加热解决方案
            </p>
          </div>

          {/* Quick Links */}
          <div>
            <h4 className="text-white font-semibold mb-3">快速链接</h4>
            <div className="space-y-2 text-sm">
              <a href="/products" className="block hover:text-white transition-colors">产品中心</a>
              <a href="/inquiry" className="block hover:text-white transition-colors">在线询价</a>
              <a href="/repair" className="block hover:text-white transition-colors">售后报修</a>
              <a href="/customer-service" className="block hover:text-white transition-colors">智能客服</a>
            </div>
          </div>

          {/* Contact */}
          <div>
            <h4 className="text-white font-semibold mb-3">联系我们</h4>
            <div className="space-y-2 text-sm">
              <p>📞 400-xxx-xxxx</p>
              <p>📧 contact@xdinglu.com</p>
              <p>📍 公司地址（待填写）</p>
            </div>
          </div>
        </div>

        <div className="border-t border-gray-700 mt-8 pt-6 text-center text-xs text-gray-500">
          <p>© {new Date().getFullYear()} 新鼎电炉科技有限公司 All rights reserved.</p>
          <p className="mt-1">ICP备案号：待申请</p>
        </div>
      </div>
    </footer>
  );
}
```

- [ ] **Step 3: Update MainLayout to include Navigation and Footer**

`E:/xs-web-last/xs-web-frontend/src/layouts/MainLayout.astro`:
```astro
---
import '../styles/global.css';
import Navigation from '../components/Navigation';
import Footer from '../components/Footer';

interface Props {
  title: string;
  description?: string;
}

const { title, description = '新鼎电炉科技 - IGBT中频炉专业制造商' } = Astro.props;
---

<!doctype html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <meta name="description" content={description} />
    <title>{title} | 新鼎电炉科技</title>
    <link rel="icon" type="image/x-icon" href="/favicon.ico" />
  </head>
  <body class="min-h-screen flex flex-col bg-white">
    <Navigation client:load />
    <main class="flex-1">
      <slot />
    </main>
    <Footer client:load />
  </body>
</html>
```

- [ ] **Step 4: Verify frontend builds**

Run: `cd E:/xs-web-last/xs-web-frontend && npm run build`
Expected: Build completes successfully

- [ ] **Step 5: Commit**

```bash
cd E:/xs-web-last && git add xs-web-frontend/src/components/Navigation.tsx xs-web-frontend/src/components/Footer.tsx xs-web-frontend/src/layouts/MainLayout.astro && git commit -m "feat: add Navigation and Footer components"
```

---

## Phase 7: Frontend Static Pages (Home, About, News)

### Task 7.1: Home Page

**Files:**
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/index.astro`

- [ ] **Step 1: Create Home page**

`E:/xs-web-last/xs-web-frontend/src/pages/index.astro`:
```astro
---
import MainLayout from '../layouts/MainLayout.astro';
---

<MainLayout title="首页" description="新鼎电炉科技 - IGBT中频炉专业制造商，提供高效节能的感应加热解决方案">
  <!-- Hero -->
  <section class="bg-gradient-to-br from-primary-dark via-primary to-primary-light text-white py-20 md:py-32">
    <div class="max-w-7xl mx-auto px-4 text-center">
      <h1 class="text-4xl md:text-5xl font-bold mb-4">新鼎电炉科技</h1>
      <p class="text-lg md:text-xl text-blue-100 mb-8 max-w-2xl mx-auto">
        专注IGBT中频炉研发制造 · 为客户提供高效节能的感应加热解决方案
      </p>
      <div class="flex gap-4 justify-center">
        <a href="/products" class="bg-white text-primary px-6 py-3 rounded-lg font-semibold hover:bg-blue-50 transition-colors">
          查看产品
        </a>
        <a href="/customer-service" class="border border-white text-white px-6 py-3 rounded-lg font-semibold hover:bg-white/10 transition-colors">
          在线咨询
        </a>
      </div>
    </div>
  </section>

  <!-- Core Advantages -->
  <section class="py-16 bg-white">
    <div class="max-w-7xl mx-auto px-4">
      <h2 class="text-3xl font-bold text-center mb-12">为什么选择新鼎电炉</h2>
      <div class="grid grid-cols-1 md:grid-cols-4 gap-6">
        <div class="text-center p-6 rounded-xl border hover:shadow-lg transition-shadow">
          <div class="text-4xl mb-3">⚡</div>
          <h3 class="font-bold text-lg mb-2">技术领先</h3>
          <p class="text-gray-600 text-sm">IGBT全数字控制技术，效率≥95%</p>
        </div>
        <div class="text-center p-6 rounded-xl border hover:shadow-lg transition-shadow">
          <div class="text-4xl mb-3">🛡️</div>
          <h3 class="font-bold text-lg mb-2">品质保障</h3>
          <p class="text-gray-600 text-sm">严格品控体系，核心部件一年质保</p>
        </div>
        <div class="text-center p-6 rounded-xl border hover:shadow-lg transition-shadow">
          <div class="text-4xl mb-3">🚀</div>
          <h3 class="font-bold text-lg mb-2">快速响应</h3>
          <p class="text-gray-600 text-sm">售后48小时内响应，终身技术支持</p>
        </div>
        <div class="text-center p-6 rounded-xl border hover:shadow-lg transition-shadow">
          <div class="text-4xl mb-3">🏭</div>
          <h3 class="font-bold text-lg mb-2">案例丰富</h3>
          <p class="text-gray-600 text-sm">服务数百家企业，覆盖多个行业</p>
        </div>
      </div>
    </div>
  </section>

  <!-- Product Preview (placeholder until data integration) -->
  <section class="py-16 bg-gray-50">
    <div class="max-w-7xl mx-auto px-4">
      <h2 class="text-3xl font-bold text-center mb-4">主打产品</h2>
      <p class="text-center text-gray-500 mb-10">IGBT中频炉系列，功率覆盖50kW-5000kW</p>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="bg-white rounded-xl shadow-sm border p-6 hover:shadow-md transition-shadow">
          <div class="h-40 bg-gray-100 rounded-lg mb-4 flex items-center justify-center text-gray-400">
            产品图片
          </div>
          <h3 class="font-bold text-lg mb-1">IGBT中频炉-标准型</h3>
          <p class="text-sm text-gray-500 mb-3">功率100kW-2000kW，适用于金属熔炼、锻造加热</p>
          <a href="/products/1" class="text-primary font-medium text-sm hover:underline">了解详情 →</a>
        </div>
        <div class="bg-white rounded-xl shadow-sm border p-6 hover:shadow-md transition-shadow">
          <div class="h-40 bg-gray-100 rounded-lg mb-4 flex items-center justify-center text-gray-400">
            产品图片
          </div>
          <h3 class="font-bold text-lg mb-1">IGBT中频炉-节能型</h3>
          <p class="text-sm text-gray-500 mb-3">能效比更高，适合对电费敏感的大功率场景</p>
          <a href="/products/2" class="text-primary font-medium text-sm hover:underline">了解详情 →</a>
        </div>
        <div class="bg-white rounded-xl shadow-sm border p-6 hover:shadow-md transition-shadow">
          <div class="h-40 bg-gray-100 rounded-lg mb-4 flex items-center justify-center text-gray-400">
            产品图片
          </div>
          <h3 class="font-bold text-lg mb-1">IGBT中频炉-定制型</h3>
          <p class="text-sm text-gray-500 mb-3">按需定制功率、频率、冷却方式</p>
          <a href="/products/3" class="text-primary font-medium text-sm hover:underline">了解详情 →</a>
        </div>
      </div>
      <div class="text-center mt-8">
        <a href="/products" class="inline-block border-2 border-primary text-primary px-8 py-3 rounded-lg font-semibold hover:bg-primary hover:text-white transition-colors">
          查看全部产品
        </a>
      </div>
    </div>
  </section>

  <!-- CTA -->
  <section class="py-16 bg-accent">
    <div class="max-w-3xl mx-auto px-4 text-center">
      <h2 class="text-2xl md:text-3xl font-bold text-white mb-4">有项目需求？让我们为您提供专业方案</h2>
      <p class="text-amber-100 mb-8">填写询价表单，我们24小时内响应</p>
      <a href="/inquiry" class="inline-block bg-white text-accent-dark px-8 py-3 rounded-lg font-bold hover:bg-amber-50 transition-colors">
        立即询价
      </a>
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 2: Verify build**

Run: `cd E:/xs-web-last/xs-web-frontend && npm run build`
Expected: Build completes, homepage generated

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last && git add xs-web-frontend/src/pages/index.astro && git commit -m "feat: add Home page with hero, advantages, product preview, and CTA"
```

---

### Task 7.2: About & News Pages (Static Content)

**Files:**
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/about.astro`
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/news/index.astro`
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/news/[slug].astro`

- [ ] **Step 1: Create About page**

`E:/xs-web-last/xs-web-frontend/src/pages/about.astro`:
```astro
---
import MainLayout from '../layouts/MainLayout.astro';
---

<MainLayout title="关于我们">
  <section class="py-16">
    <div class="max-w-4xl mx-auto px-4">
      <h1 class="text-3xl font-bold mb-8 text-center">关于新鼎电炉</h1>

      <!-- Company Intro -->
      <div class="prose max-w-none mb-12">
        <p class="text-lg text-gray-600 leading-relaxed">
          新鼎电炉科技有限公司是一家专注于IGBT中频炉研发、制造和销售的高新技术企业。公司拥有雄厚的技术研发实力和丰富的行业经验，致力于为客户提供高效、节能、可靠的感应加热设备。
        </p>
      </div>

      <!-- Certificates Placeholder -->
      <h2 class="text-2xl font-bold mb-6">资质证书</h2>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-12">
        {[1,2,3,4].map(i => (
          <div class="aspect-[3/4] bg-gray-100 rounded-lg flex items-center justify-center text-gray-400">
            证书 {i}
          </div>
        ))}
      </div>

      <!-- Timeline -->
      <h2 class="text-2xl font-bold mb-6">发展历程</h2>
      <div class="space-y-6 relative before:absolute before:left-4 before:top-0 before:bottom-0 before:w-0.5 before:bg-gray-200">
        {[
          { year: '2018', event: '公司成立，进军中频炉市场' },
          { year: '2019', event: '首台IGBT中频炉交付客户使用' },
          { year: '2020', event: '通过ISO9001质量管理体系认证' },
          { year: '2022', event: '年产能突破100台' },
          { year: '2024', event: '产品升级，全线切换新一代IGBT模块' },
        ].map(item => (
          <div class="flex gap-6 relative">
            <div class="w-8 h-8 bg-primary rounded-full flex-shrink-0 flex items-center justify-center relative z-10">
              <div class="w-2 h-2 bg-white rounded-full"></div>
            </div>
            <div>
              <span class="font-bold text-primary">{item.year}</span>
              <p class="text-gray-600">{item.event}</p>
            </div>
          </div>
        ))}
      </div>

      <!-- Contact -->
      <div class="mt-12 p-8 bg-gray-50 rounded-xl">
        <h2 class="text-2xl font-bold mb-4">联系我们</h2>
        <div class="space-y-2 text-gray-600">
          <p>📞 电话：400-xxx-xxxx</p>
          <p>📧 邮箱：contact@xdinglu.com</p>
          <p>📍 地址：待填写</p>
        </div>
        <div class="mt-4 h-64 bg-gray-200 rounded-lg flex items-center justify-center text-gray-400">
          地图位置（待嵌入）
        </div>
      </div>
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 2: Create News Listing page**

`E:/xs-web-last/xs-web-frontend/src/pages/news/index.astro`:
```astro
---
import MainLayout from '../../layouts/MainLayout.astro';

// Static news data (replace with API call later)
const newsItems = [
  { slug: '1', title: '新鼎电炉参加2025国际铸造展', date: '2025-05-15', category: '公司新闻', summary: '新鼎电炉携最新IGBT中频炉产品亮相2025国际铸造展览会，获得广泛关注。' },
  { slug: '2', title: '公司获评省级专精特新企业', date: '2025-03-20', category: '公司新闻', summary: '新鼎电炉科技有限公司成功入选省级"专精特新"中小企业名单。' },
  { slug: '3', title: '某大型铸造企业采用新鼎IGBT中频炉', date: '2025-01-10', category: '客户案例', summary: '该企业引入新鼎1000kW IGBT中频炉后，单位能耗降低15%，年节省电费超50万元。' },
];
---

<MainLayout title="新闻案例">
  <section class="py-16">
    <div class="max-w-4xl mx-auto px-4">
      <h1 class="text-3xl font-bold mb-8 text-center">新闻案例</h1>

      <!-- Category Tabs -->
      <div class="flex gap-4 mb-8 justify-center">
        <button class="px-4 py-2 bg-primary text-white rounded-full text-sm font-medium">全部</button>
        <button class="px-4 py-2 bg-gray-100 text-gray-600 rounded-full text-sm font-medium hover:bg-gray-200">公司新闻</button>
        <button class="px-4 py-2 bg-gray-100 text-gray-600 rounded-full text-sm font-medium hover:bg-gray-200">客户案例</button>
      </div>

      <!-- News List -->
      <div class="space-y-6">
        {newsItems.map(item => (
          <a href={`/news/${item.slug}`} class="block p-6 border rounded-xl hover:shadow-md transition-shadow">
            <div class="flex items-center gap-3 mb-2">
              <span class="text-xs bg-primary/10 text-primary px-2 py-1 rounded">{item.category}</span>
              <span class="text-xs text-gray-400">{item.date}</span>
            </div>
            <h2 class="text-xl font-bold mb-2 hover:text-primary transition-colors">{item.title}</h2>
            <p class="text-gray-500 text-sm">{item.summary}</p>
          </a>
        ))}
      </div>
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 3: Create News Detail page**

`E:/xs-web-last/xs-web-frontend/src/pages/news/[slug].astro`:
```astro
---
import MainLayout from '../../layouts/MainLayout.astro';

// In production, fetch from API
const newsContent = {
  title: '新鼎电炉参加2025国际铸造展',
  date: '2025-05-15',
  category: '公司新闻',
  body: '新鼎电炉携最新IGBT中频炉产品亮相2025国际铸造展览会，展示了50kW-5000kW全系列产品。展会期间，公司与多家国内外客户达成初步合作意向。',
};
---

<MainLayout title={newsContent.title}>
  <article class="py-16">
    <div class="max-w-3xl mx-auto px-4">
      <div class="mb-8">
        <span class="text-sm bg-primary/10 text-primary px-3 py-1 rounded-full">{newsContent.category}</span>
        <span class="text-sm text-gray-400 ml-3">{newsContent.date}</span>
      </div>
      <h1 class="text-3xl font-bold mb-8">{newsContent.title}</h1>
      <div class="prose max-w-none text-gray-700 leading-relaxed">
        <p>{newsContent.body}</p>
      </div>
      <div class="mt-12 pt-6 border-t">
        <a href="/news" class="text-primary hover:underline">← 返回新闻列表</a>
      </div>
    </div>
  </article>
</MainLayout>
```

- [ ] **Step 4: Verify build**

Run: `cd E:/xs-web-last/xs-web-frontend && npm run build`
Expected: Build completes, all pages generated

- [ ] **Step 5: Commit**

```bash
cd E:/xs-web-last && git add xs-web-frontend/src/pages/about.astro xs-web-frontend/src/pages/news/ && git commit -m "feat: add About and News pages"
```

---

## Phase 8: Frontend Product Pages

### Task 8.1: API Helper + Product Pages

**Files:**
- Create: `E:/xs-web-last/xs-web-frontend/src/lib/api.ts`
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/products/index.astro`
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/products/[id].astro`
- Create: `E:/xs-web-last/xs-web-frontend/src/components/CompareBar.tsx`

- [ ] **Step 1: Create API helper**

`E:/xs-web-last/xs-web-frontend/src/lib/api.ts`:
```typescript
const API_BASE = import.meta.env.PUBLIC_API_URL || '/api';

export interface Product {
  id: number;
  model: string;
  name: string;
  category: string;
  powerRange: string;
  frequencyRange: string;
  voltage: string;
  description: string;
  features: string;
  specs: string;
  imageUrl: string;
}

export interface ChatResponse {
  reply: string;
  source: string;
  suggestions: string[];
}

export async function fetchProducts(category?: string): Promise<Product[]> {
  const params = category ? `?category=${encodeURIComponent(category)}` : '';
  const res = await fetch(`${API_BASE}/products${params}`);
  if (!res.ok) throw new Error('Failed to fetch products');
  return res.json();
}

export async function fetchProduct(id: number): Promise<Product> {
  const res = await fetch(`${API_BASE}/products/${id}`);
  if (!res.ok) throw new Error('Product not found');
  return res.json();
}

export async function sendChat(message: string, history: { role: string; content: string }[] = []): Promise<ChatResponse> {
  const res = await fetch(`${API_BASE}/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message, history }),
  });
  if (!res.ok) throw new Error('Chat request failed');
  return res.json();
}

export async function submitInquiry(data: Record<string, string>): Promise<{ message: string }> {
  const res = await fetch(`${API_BASE}/inquiry`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || '提交失败');
  }
  return res.json();
}

export async function submitRepair(data: Record<string, string>): Promise<{ message: string }> {
  const res = await fetch(`${API_BASE}/repair`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || '提交失败');
  }
  return res.json();
}
```

- [ ] **Step 2: Create Product Listing page (SSR with Astro)**

`E:/xs-web-last/xs-web-frontend/src/pages/products/index.astro`:
```astro
---
import MainLayout from '../../layouts/MainLayout.astro';

// In production, fetch from Spring Boot. For static build, use placeholder data.
const products = [
  { id: 1, model: 'XD-IGBT-100', name: 'IGBT中频炉 100kW', category: 'IGBT中频炉', powerRange: '100kW', description: '标准型IGBT中频炉', imageUrl: '' },
  { id: 2, model: 'XD-IGBT-250', name: 'IGBT中频炉 250kW', category: 'IGBT中频炉', powerRange: '250kW', description: '标准型IGBT中频炉', imageUrl: '' },
  { id: 3, model: 'XD-IGBT-500', name: 'IGBT中频炉 500kW', category: 'IGBT中频炉', powerRange: '500kW', description: '节能型IGBT中频炉', imageUrl: '' },
];

const categories = ['全部', 'IGBT中频炉', 'KGPS中频炉', '配件'];
---

<MainLayout title="产品中心" description="新鼎电炉IGBT中频炉全系列产品，功率50kW-5000kW">
  <section class="py-16">
    <div class="max-w-7xl mx-auto px-4">
      <h1 class="text-3xl font-bold mb-8 text-center">产品中心</h1>

      <!-- Category Filter -->
      <div class="flex gap-3 mb-10 justify-center flex-wrap">
        {categories.map(cat => (
          <button class="px-4 py-2 rounded-full text-sm font-medium border border-gray-300 hover:border-primary hover:text-primary transition-colors">
            {cat}
          </button>
        ))}
      </div>

      <!-- Product Grid -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {products.map(p => (
          <div class="border rounded-xl overflow-hidden hover:shadow-lg transition-shadow group">
            <div class="h-48 bg-gray-100 flex items-center justify-center text-gray-400">
              产品图片
            </div>
            <div class="p-5">
              <span class="text-xs text-primary font-medium bg-primary/5 px-2 py-1 rounded">{p.category}</span>
              <h3 class="font-bold text-lg mt-2">{p.name}</h3>
              <p class="text-sm text-gray-500 mt-1">型号：{p.model} | 功率：{p.powerRange}</p>
              <div class="flex gap-3 mt-4">
                <a href={`/products/${p.id}`} class="flex-1 text-center border border-primary text-primary py-2 rounded-lg text-sm font-medium hover:bg-primary hover:text-white transition-colors">
                  了解详情
                </a>
                <a href={`/inquiry?model=${p.model}`} class="flex-1 text-center bg-accent text-white py-2 rounded-lg text-sm font-medium hover:bg-accent-dark transition-colors">
                  立即询价
                </a>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 3: Create Product Detail page**

`E:/xs-web-last/xs-web-frontend/src/pages/products/[id].astro`:
```astro
---
import MainLayout from '../../layouts/MainLayout.astro';

// Placeholder - in production, fetch from API
const product = {
  id: 1,
  name: 'IGBT中频炉 100kW',
  model: 'XD-IGBT-100',
  category: 'IGBT中频炉',
  description: '适用于金属熔炼、锻造加热的标准型IGBT中频炉',
  powerRange: '100kW',
  frequencyRange: '500Hz-2000Hz',
  voltage: '380V/50Hz',
  features: JSON.stringify(['IGBT全数字控制', '效率≥95%', '功率因数≥0.95', '多重保护功能', '触摸屏操作界面']),
  specs: JSON.stringify({ '额定功率': '100kW', '频率范围': '500Hz-2000Hz', '输入电压': '380V/50Hz', '冷却方式': '水冷', '控制方式': '全数字DSP' }),
  imageUrl: '',
};
---

<MainLayout title={product.name} description={`${product.name} - ${product.description}`}>
  <section class="py-12">
    <div class="max-w-6xl mx-auto px-4">
      <!-- Breadcrumb -->
      <div class="text-sm text-gray-400 mb-6">
        <a href="/" class="hover:text-primary">首页</a> /
        <a href="/products" class="hover:text-primary">产品中心</a> /
        <span class="text-gray-600">{product.model}</span>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-10">
        <!-- Product Image -->
        <div class="aspect-square bg-gray-100 rounded-xl flex items-center justify-center text-gray-400">
          产品大图
        </div>

        <!-- Product Info -->
        <div>
          <span class="text-sm text-primary bg-primary/5 px-3 py-1 rounded-full">{product.category}</span>
          <h1 class="text-2xl md:text-3xl font-bold mt-3">{product.name}</h1>
          <p class="text-gray-500 mt-2">型号：{product.model}</p>
          <p class="text-gray-600 mt-4 leading-relaxed">{product.description}</p>

          <div class="mt-6 flex gap-4">
            <a href={`/inquiry?model=${product.model}`} class="bg-accent text-white px-8 py-3 rounded-lg font-semibold hover:bg-accent-dark transition-colors">
              立即询价
            </a>
            <button class="border-2 border-primary text-primary px-6 py-3 rounded-lg font-semibold hover:bg-primary hover:text-white transition-colors">
              加入对比
            </button>
          </div>
        </div>
      </div>

      <!-- Specs Table -->
      <div class="mt-16">
        <h2 class="text-2xl font-bold mb-6">技术参数</h2>
        <div class="overflow-x-auto">
          <table class="w-full border-collapse">
            <tbody>
              {Object.entries(JSON.parse(product.specs)).map(([key, value]) => (
                <tr class="border-b">
                  <td class="py-3 px-4 bg-gray-50 font-medium w-40 text-gray-700">{key}</td>
                  <td class="py-3 px-4 text-gray-600">{String(value)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <!-- Features -->
      <div class="mt-12">
        <h2 class="text-2xl font-bold mb-6">产品特点</h2>
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          {JSON.parse(product.features).map((feat: string) => (
            <div class="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
              <span class="text-primary">✓</span>
              <span>{feat}</span>
            </div>
          ))}
        </div>
      </div>

      <!-- Related Products -->
      <div class="mt-16">
        <h2 class="text-2xl font-bold mb-6">相关产品</h2>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div class="border rounded-xl p-4 text-center hover:shadow transition-shadow">
            <div class="h-32 bg-gray-100 rounded-lg mb-3"></div>
            <h4 class="font-semibold">IGBT中频炉 250kW</h4>
            <a href="/products/2" class="text-primary text-sm hover:underline">了解详情 →</a>
          </div>
        </div>
      </div>
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 4: Create CompareBar component**

`E:/xs-web-last/xs-web-frontend/src/components/CompareBar.tsx`:
```tsx
import { useState } from 'react';

export default function CompareBar() {
  const [items, setItems] = useState<string[]>([]);

  // Simplified - full implementation connects to CompareContext
  if (items.length < 2) return null;

  return (
    <div className="fixed bottom-0 left-0 right-0 bg-white border-t shadow-lg z-40 py-3 px-4">
      <div className="max-w-7xl mx-auto flex items-center justify-between">
        <div className="flex items-center gap-4">
          <span className="font-medium">已选 {items.length} 款产品</span>
          {items.map((item, i) => (
            <span key={i} class="bg-gray-100 px-3 py-1 rounded text-sm">{item}</span>
          ))}
        </div>
        <div className="flex gap-3">
          <button className="text-sm text-gray-500 hover:text-red-500">清空</button>
          <button className="bg-primary text-white px-6 py-2 rounded-lg text-sm font-semibold">开始对比</button>
        </div>
      </div>
    </div>
  );
}
```

- [ ] **Step 5: Verify frontend builds**

Run: `cd E:/xs-web-last/xs-web-frontend && npm run build`
Expected: Build completes

- [ ] **Step 6: Commit**

```bash
cd E:/xs-web-last && git add xs-web-frontend/src/lib/api.ts xs-web-frontend/src/pages/products/ xs-web-frontend/src/components/CompareBar.tsx && git commit -m "feat: add Product listing, detail pages and API helper"
```

---

## Phase 9: Frontend Form Pages (Inquiry, Repair)

### Task 9.1: Inquiry & Repair Form Components

**Files:**
- Create: `E:/xs-web-last/xs-web-frontend/src/components/InquiryForm.tsx`
- Create: `E:/xs-web-last/xs-web-frontend/src/components/RepairForm.tsx`
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/inquiry.astro`
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/repair.astro`

- [ ] **Step 1: Create InquiryForm React component**

`E:/xs-web-last/xs-web-frontend/src/components/InquiryForm.tsx`:
```tsx
import { useState, type FormEvent } from 'react';
import { submitInquiry } from '../lib/api';

interface FieldErrors {
  name?: string;
  phone?: string;
  description?: string;
}

export default function InquiryForm() {
  const [form, setForm] = useState({ productModel: '', name: '', phone: '', company: '', description: '' });
  const [errors, setErrors] = useState<FieldErrors>({});
  const [status, setStatus] = useState<'idle' | 'loading' | 'success' | 'error'>('idle');
  const [message, setMessage] = useState('');

  function validate(): boolean {
    const errs: FieldErrors = {};
    if (!form.name || form.name.length < 2) errs.name = '请输入真实姓名（至少2个字符）';
    if (!/^1[3-9]\d{9}$/.test(form.phone)) errs.phone = '请输入正确的手机号码';
    if (!form.description || form.description.length < 10) errs.description = '请至少输入10个字描述您的需求';
    setErrors(errs);
    return Object.keys(errs).length === 0;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!validate()) return;

    setStatus('loading');
    try {
      const res = await submitInquiry(form);
      setStatus('success');
      setMessage(res.message || '提交成功！我们会在24小时内联系您。');
    } catch (err: any) {
      setStatus('error');
      setMessage(err.message || '提交失败，请检查填写内容后重试');
    }
  }

  if (status === 'success') {
    return (
      <div className="text-center py-16">
        <div className="text-5xl mb-4">✅</div>
        <h3 className="text-xl font-bold text-green-600 mb-2">提交成功！</h3>
        <p className="text-gray-500">{message}</p>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="max-w-lg mx-auto space-y-5">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">关注产品（可选）</label>
        <select
          value={form.productModel}
          onChange={e => setForm({ ...form, productModel: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
        >
          <option value="">请选择</option>
          <option value="XD-IGBT-100">XD-IGBT-100 (100kW)</option>
          <option value="XD-IGBT-250">XD-IGBT-250 (250kW)</option>
          <option value="XD-IGBT-500">XD-IGBT-500 (500kW)</option>
          <option value="other">其他/待定</option>
        </select>
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">姓名 *</label>
        <input
          type="text"
          value={form.name}
          onChange={e => setForm({ ...form, name: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
          placeholder="您的姓名"
          maxLength={20}
        />
        {errors.name && <p className="text-red-500 text-xs mt-1">{errors.name}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">手机号码 *</label>
        <input
          type="tel"
          value={form.phone}
          onChange={e => setForm({ ...form, phone: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
          placeholder="11位手机号码"
          maxLength={11}
        />
        {errors.phone && <p className="text-red-500 text-xs mt-1">{errors.phone}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">公司名称（可选）</label>
        <input
          type="text"
          value={form.company}
          onChange={e => setForm({ ...form, company: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
          placeholder="您的公司"
          maxLength={50}
        />
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">需求描述 *</label>
        <textarea
          value={form.description}
          onChange={e => setForm({ ...form, description: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
          rows={4}
          placeholder="请描述您的需求，至少10个字..."
          maxLength={500}
        />
        <div className="flex justify-between mt-1">
          {errors.description && <p className="text-red-500 text-xs">{errors.description}</p>}
          <p className="text-xs text-gray-400 ml-auto">{form.description.length}/500</p>
        </div>
      </div>

      {status === 'error' && (
        <div className="bg-red-50 text-red-600 px-4 py-3 rounded-lg text-sm">{message}</div>
      )}

      <button
        type="submit"
        disabled={status === 'loading'}
        className="w-full bg-accent text-white py-3 rounded-lg font-semibold hover:bg-accent-dark transition-colors disabled:opacity-50"
      >
        {status === 'loading' ? '正在提交...' : '提交询价'}
      </button>
    </form>
  );
}
```

- [ ] **Step 2: Create RepairForm React component**

`E:/xs-web-last/xs-web-frontend/src/components/RepairForm.tsx`:
```tsx
import { useState, type FormEvent } from 'react';
import { submitRepair } from '../lib/api';

interface FieldErrors {
  name?: string;
  phone?: string;
  deviceModel?: string;
  description?: string;
  purchaseDate?: string;
}

export default function RepairForm() {
  const [form, setForm] = useState({ name: '', phone: '', deviceModel: '', purchaseDate: '', description: '' });
  const [errors, setErrors] = useState<FieldErrors>({});
  const [status, setStatus] = useState<'idle' | 'loading' | 'success' | 'error'>('idle');
  const [message, setMessage] = useState('');

  function validate(): boolean {
    const errs: FieldErrors = {};
    if (!form.name || form.name.length < 2) errs.name = '请输入真实姓名';
    if (!/^1[3-9]\d{9}$/.test(form.phone)) errs.phone = '请输入正确的手机号码';
    if (!form.deviceModel) errs.deviceModel = '请选择设备型号';
    if (!form.description || form.description.length < 20) errs.description = '请至少输入20个字描述故障现象';
    if (form.purchaseDate && new Date(form.purchaseDate) > new Date()) errs.purchaseDate = '购买日期不能是未来日期';
    setErrors(errs);
    return Object.keys(errs).length === 0;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!validate()) return;

    setStatus('loading');
    try {
      const res = await submitRepair(form);
      setStatus('success');
      setMessage(res.message || '报修提交成功！我们会在2小时内联系您。');
    } catch (err: any) {
      setStatus('error');
      setMessage(err.message || '提交失败，请重试');
    }
  }

  if (status === 'success') {
    return (
      <div className="text-center py-16">
        <div className="text-5xl mb-4">✅</div>
        <h3 className="text-xl font-bold text-green-600 mb-2">报修已提交</h3>
        <p className="text-gray-500">{message}</p>
      </div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="max-w-lg mx-auto space-y-5">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">姓名 *</label>
        <input type="text" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" maxLength={20} />
        {errors.name && <p className="text-red-500 text-xs mt-1">{errors.name}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">手机号码 *</label>
        <input type="tel" value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" maxLength={11} />
        {errors.phone && <p className="text-red-500 text-xs mt-1">{errors.phone}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">设备型号 *</label>
        <select value={form.deviceModel} onChange={e => setForm({ ...form, deviceModel: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none">
          <option value="">请选择</option>
          <option value="XD-IGBT-100">XD-IGBT-100</option>
          <option value="XD-IGBT-250">XD-IGBT-250</option>
          <option value="XD-IGBT-500">XD-IGBT-500</option>
          <option value="other">其他型号</option>
        </select>
        {errors.deviceModel && <p className="text-red-500 text-xs mt-1">{errors.deviceModel}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">购买日期（可选）</label>
        <input type="date" value={form.purchaseDate} onChange={e => setForm({ ...form, purchaseDate: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none" max={new Date().toISOString().split('T')[0]} />
        {errors.purchaseDate && <p className="text-red-500 text-xs mt-1">{errors.purchaseDate}</p>}
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">故障描述 *</label>
        <textarea value={form.description} onChange={e => setForm({ ...form, description: e.target.value })}
          className="w-full border rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-primary/20 focus:border-primary outline-none"
          rows={4} placeholder="请详细描述故障现象，至少20个字..." maxLength={500} />
        <div className="flex justify-between mt-1">
          {errors.description && <p className="text-red-500 text-xs">{errors.description}</p>}
          <p className="text-xs text-gray-400 ml-auto">{form.description.length}/500</p>
        </div>
      </div>

      {status === 'error' && (
        <div className="bg-red-50 text-red-600 px-4 py-3 rounded-lg text-sm">{message}</div>
      )}

      <button type="submit" disabled={status === 'loading'}
        className="w-full bg-primary text-white py-3 rounded-lg font-semibold hover:bg-primary-dark transition-colors disabled:opacity-50">
        {status === 'loading' ? '正在提交...' : '提交报修'}
      </button>
    </form>
  );
}
```

- [ ] **Step 3: Create Inquiry page**

`E:/xs-web-last/xs-web-frontend/src/pages/inquiry.astro`:
```astro
---
import MainLayout from '../layouts/MainLayout.astro';
import InquiryForm from '../components/InquiryForm';
---

<MainLayout title="在线询价">
  <section class="py-16">
    <div class="max-w-2xl mx-auto px-4">
      <h1 class="text-3xl font-bold mb-2 text-center">在线询价</h1>
      <p class="text-gray-500 text-center mb-10">填写下方表单，我们将在24小时内与您联系</p>
      <InquiryForm client:load />
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 4: Create Repair page**

`E:/xs-web-last/xs-web-frontend/src/pages/repair.astro`:
```astro
---
import MainLayout from '../layouts/MainLayout.astro';
import RepairForm from '../components/RepairForm';
---

<MainLayout title="售后报修">
  <section class="py-16">
    <div class="max-w-2xl mx-auto px-4">
      <h1 class="text-3xl font-bold mb-2 text-center">售后报修</h1>
      <p class="text-gray-500 text-center mb-10">填写下方报修表单，我们将在2小时内联系您</p>
      <RepairForm client:load />
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 5: Verify build**

Run: `cd E:/xs-web-last/xs-web-frontend && npm run build`
Expected: Build completes

- [ ] **Step 6: Commit**

```bash
cd E:/xs-web-last && git add xs-web-frontend/src/components/InquiryForm.tsx xs-web-frontend/src/components/RepairForm.tsx xs-web-frontend/src/pages/inquiry.astro xs-web-frontend/src/pages/repair.astro && git commit -m "feat: add Inquiry and Repair form pages with validation"
```

---

## Phase 10: Frontend Chat Widget & Customer Service Page

### Task 10.1: Chat Components

**Files:**
- Create: `E:/xs-web-last/xs-web-frontend/src/components/ChatWindow.tsx`
- Create: `E:/xs-web-last/xs-web-frontend/src/components/ChatWidget.tsx`
- Create: `E:/xs-web-last/xs-web-frontend/src/pages/customer-service.astro`

- [ ] **Step 1: Create ChatWindow React component**

`E:/xs-web-last/xs-web-frontend/src/components/ChatWindow.tsx`:
```tsx
import { useState, useRef, useEffect, type FormEvent } from 'react';
import { sendChat } from '../lib/api';

interface Message {
  role: 'user' | 'assistant';
  content: string;
  source?: string;
  suggestions?: string[];
}

const QUICK_QUESTIONS = [
  'IGBT中频炉有什么优势？',
  '售后服务包括哪些？',
  '如何询价？',
];

interface Props {
  fullPage?: boolean;
}

export default function ChatWindow({ fullPage = false }: Props) {
  const [messages, setMessages] = useState<Message[]>([
    { role: 'assistant', content: '您好！我是新鼎电炉智能助手 👋\n可以问我：产品参数、选型建议、售后流程、询价方式…', suggestions: QUICK_QUESTIONS },
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  async function handleSend(e?: FormEvent) {
    e?.preventDefault();
    if (!input.trim() || loading) return;

    const userMsg = input.trim();
    setInput('');
    setMessages(prev => [...prev, { role: 'user', content: userMsg }]);
    setLoading(true);

    try {
      const history = messages
        .filter(m => m.role !== 'assistant' || !m.suggestions) // exclude welcome messages from history
        .map(m => ({ role: m.role, content: m.content }));
      const res = await sendChat(userMsg, history);
      setMessages(prev => [...prev, { role: 'assistant', content: res.reply, source: res.source, suggestions: res.suggestions }]);
    } catch {
      setMessages(prev => [...prev, { role: 'assistant', content: '抱歉，服务繁忙，请稍后重试或致电400-xxx-xxxx。' }]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className={`flex flex-col ${fullPage ? 'h-[70vh]' : 'h-[400px]'}`}>
      {/* Messages */}
      <div className="flex-1 overflow-y-auto p-4 space-y-3">
        {messages.map((msg, i) => (
          <div key={i}>
            <div className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}>
              <div className={`max-w-[80%] px-4 py-2.5 rounded-2xl text-sm leading-relaxed whitespace-pre-wrap ${
                msg.role === 'user'
                  ? 'bg-primary text-white rounded-br-md'
                  : 'bg-gray-100 text-gray-800 rounded-bl-md'
              }`}>
                {msg.content}
                {msg.source === 'faq' && (
                  <div className="text-xs text-gray-400 mt-1">📚 来自知识库</div>
                )}
              </div>
            </div>
            {/* Suggestions */}
            {msg.suggestions && i === messages.length - 1 && (
              <div className="flex flex-wrap gap-2 mt-2 ml-2">
                {msg.suggestions.map((q, j) => (
                  <button
                    key={j}
                    onClick={() => { setInput(q); handleSend(); }}
                    className="text-xs bg-white border px-3 py-1.5 rounded-full hover:bg-gray-50 transition-colors text-gray-600"
                  >
                    {q}
                  </button>
                ))}
              </div>
            )}
          </div>
        ))}
        {loading && (
          <div className="flex justify-start">
            <div className="bg-gray-100 px-4 py-3 rounded-2xl rounded-bl-md">
              <div className="flex gap-1">
                <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0s' }}></span>
                <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0.2s' }}></span>
                <span className="w-2 h-2 bg-gray-400 rounded-full animate-bounce" style={{ animationDelay: '0.4s' }}></span>
              </div>
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      {/* Input */}
      <form onSubmit={handleSend} className="border-t p-3 flex gap-2">
        <input
          type="text"
          value={input}
          onChange={e => setInput(e.target.value)}
          placeholder="输入您的问题..."
          className="flex-1 border rounded-full px-4 py-2 text-sm outline-none focus:border-primary"
          maxLength={500}
          disabled={loading}
        />
        <button
          type="submit"
          disabled={loading || !input.trim()}
          className="bg-primary text-white w-10 h-10 rounded-full flex items-center justify-center hover:bg-primary-dark transition-colors disabled:opacity-50 flex-shrink-0"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8" />
          </svg>
        </button>
      </form>
    </div>
  );
}
```

- [ ] **Step 2: Create floating ChatWidget component**

`E:/xs-web-last/xs-web-frontend/src/components/ChatWidget.tsx`:
```tsx
import { useState } from 'react';
import ChatWindow from './ChatWindow';

export default function ChatWidget() {
  const [open, setOpen] = useState(false);

  return (
    <>
      {/* Floating Button */}
      <button
        onClick={() => setOpen(!open)}
        className="fixed bottom-6 right-6 z-50 w-14 h-14 bg-primary text-white rounded-full shadow-lg hover:bg-primary-dark transition-all flex items-center justify-center"
        aria-label="智能客服"
      >
        {open ? (
          <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        ) : (
          <svg className="w-7 h-7" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V8a2 2 0 012-2h14a2 2 0 012 2v6a2 2 0 01-2 2h-5l-5 5v-5z" />
          </svg>
        )}
      </button>

      {/* Chat Window */}
      {open && (
        <div className="fixed bottom-24 right-6 z-50 w-[360px] max-w-[calc(100vw-3rem)] bg-white rounded-2xl shadow-2xl border overflow-hidden">
          {/* Header */}
          <div className="bg-primary text-white px-4 py-3 flex items-center justify-between">
            <div>
              <h3 className="font-semibold text-sm">智能客服</h3>
              <p className="text-xs text-blue-200">新鼎电炉 AI 助手</p>
            </div>
            <a href="/customer-service" className="text-xs text-blue-200 hover:text-white underline">
              展开全屏
            </a>
          </div>
          <ChatWindow />
        </div>
      )}
    </>
  );
}
```

- [ ] **Step 3: Create Customer Service full-page**

`E:/xs-web-last/xs-web-frontend/src/pages/customer-service.astro`:
```astro
---
import MainLayout from '../layouts/MainLayout.astro';
import ChatWindow from '../components/ChatWindow';
---

<MainLayout title="智能客服">
  <section class="py-12">
    <div class="max-w-4xl mx-auto px-4">
      <h1 class="text-2xl font-bold mb-2">智能客服</h1>
      <p class="text-gray-500 mb-6">AI 助手为您解答产品、选型、售后等问题</p>

      <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <!-- Chat Area -->
        <div class="lg:col-span-2 bg-white rounded-2xl border shadow-sm overflow-hidden" style="min-height: 60vh;">
          <ChatWindow client:load fullPage={true} />
        </div>

        <!-- Quick Links Sidebar -->
        <div class="space-y-4">
          <div class="bg-gray-50 rounded-xl p-5">
            <h3 class="font-semibold mb-3">快速入口</h3>
            <div class="space-y-2">
              <a href="/products" class="block p-3 bg-white rounded-lg border text-sm hover:border-primary transition-colors">
                📦 浏览产品
              </a>
              <a href="/inquiry" class="block p-3 bg-white rounded-lg border text-sm hover:border-primary transition-colors">
                📝 在线询价
              </a>
              <a href="/repair" class="block p-3 bg-white rounded-lg border text-sm hover:border-primary transition-colors">
                🔧 售后报修
              </a>
            </div>
          </div>

          <div class="bg-accent/5 rounded-xl p-5">
            <h3 class="font-semibold mb-2">📞 直接联系</h3>
            <p class="text-sm text-gray-600">电话：400-xxx-xxxx</p>
            <p class="text-sm text-gray-600">工作时间：周一至周五 8:00-18:00</p>
          </div>
        </div>
      </div>
    </div>
  </section>
</MainLayout>
```

- [ ] **Step 4: Update MainLayout to include ChatWidget on all pages**

Edit `E:/xs-web-last/xs-web-frontend/src/layouts/MainLayout.astro`, add ChatWidget import after Footer:

```astro
---
import '../styles/global.css';
import Navigation from '../components/Navigation';
import Footer from '../components/Footer';
import ChatWidget from '../components/ChatWidget';

interface Props {
  title: string;
  description?: string;
}

const { title, description = '新鼎电炉科技 - IGBT中频炉专业制造商' } = Astro.props;
---

<!doctype html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <meta name="description" content={description} />
    <title>{title} | 新鼎电炉科技</title>
    <link rel="icon" type="image/x-icon" href="/favicon.ico" />
  </head>
  <body class="min-h-screen flex flex-col bg-white">
    <Navigation client:load />
    <main class="flex-1">
      <slot />
    </main>
    <Footer client:load />
    <ChatWidget client:load />
  </body>
</html>
```

- [ ] **Step 5: Verify build**

Run: `cd E:/xs-web-last/xs-web-frontend && npm run build`
Expected: Build completes with all pages including customer-service

- [ ] **Step 6: Commit**

```bash
cd E:/xs-web-last && git add xs-web-frontend/src/components/ChatWindow.tsx xs-web-frontend/src/components/ChatWidget.tsx xs-web-frontend/src/pages/customer-service.astro xs-web-frontend/src/layouts/MainLayout.astro && git commit -m "feat: add ChatWidget (floating + full-page) and Customer Service page"
```

---

## Phase 11: Seed Data & Deployment Config

### Task 11.1: SQL Seed Data & Nginx Config

**Files:**
- Create: `E:/xs-web-last/deploy/nginx.conf`
- Create: `E:/xs-web-last/deploy/init-data.sql`

- [ ] **Step 1: Create Nginx config for 宝塔**

`E:/xs-web-last/deploy/nginx.conf`:
```nginx
server {
    listen 80;
    server_name www.xdinglu.com xdinglu.com;

    # 静态文件（前端 Astro build 产出）
    root /www/wwwroot/xdinglu/dist;
    index index.html;

    # 前端静态页面
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 反向代理到 Spring Boot
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # SSE for streaming (future)
        proxy_buffering off;
        proxy_cache off;
    }

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

- [ ] **Step 2: Create database init SQL with sample data**

`E:/xs-web-last/deploy/init-data.sql`:
```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS xdinglu DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE xdinglu;

-- 产品数据
INSERT INTO products (model, name, category, power_range, frequency_range, voltage, description, features, specs, sort_order, created_at) VALUES
('XD-IGBT-100', 'IGBT中频炉 100kW', 'IGBT中频炉', '100kW', '500Hz-2000Hz', '380V/50Hz',
 '适用于小型金属熔炼和锻造加热的标准型IGBT中频炉，采用新一代IGBT模块，效率高达95%。',
 '["IGBT全数字DSP控制","效率≥95%","功率因数≥0.95","多重保护功能","触摸屏人机界面","模块化设计"]',
 '{"额定功率":"100kW","频率范围":"500Hz-2000Hz","输入电压":"380V/50Hz","冷却方式":"水冷","控制方式":"全数字DSP","功率因数":"≥0.95","效率":"≥95%","防护等级":"IP54"}',
 1, NOW()),

('XD-IGBT-250', 'IGBT中频炉 250kW', 'IGBT中频炉', '250kW', '500Hz-2000Hz', '380V/50Hz',
 '中型IGBT中频炉，适用于中等规模金属熔炼、锻造加热和热处理场景。',
 '["IGBT全数字DSP控制","效率≥95%","功率因数≥0.95","多重保护功能","触摸屏人机界面","模块化设计"]',
 '{"额定功率":"250kW","频率范围":"500Hz-2000Hz","输入电压":"380V/50Hz","冷却方式":"水冷","控制方式":"全数字DSP","功率因数":"≥0.95","效率":"≥95%","防护等级":"IP54"}',
 2, NOW()),

('XD-IGBT-500', 'IGBT中频炉 500kW', 'IGBT中频炉', '500kW', '500Hz-1500Hz', '380V/50Hz',
 '大功率IGBT中频炉，专为大型铸造和锻造企业设计，节能效果显著。',
 '["IGBT全数字DSP控制","效率≥96%","功率因数≥0.96","智能温控系统","多重保护功能","远程监控接口"]',
 '{"额定功率":"500kW","频率范围":"500Hz-1500Hz","输入电压":"380V/50Hz","冷却方式":"水冷","控制方式":"全数字DSP","功率因数":"≥0.96","效率":"≥96%","防护等级":"IP54"}',
 3, NOW()),

('XD-IGBT-1000', 'IGBT中频炉 1000kW', 'IGBT中频炉', '1000kW', '300Hz-1000Hz', '380V/660V',
 '超大功率IGBT中频炉，满足大型钢铁企业的重载需求，能效行业领先。',
 '["IGBT全数字DSP控制","效率≥96%","功率因数≥0.96","智能温控系统","多重保护功能","远程监控接口","双电源冗余设计"]',
 '{"额定功率":"1000kW","频率范围":"300Hz-1000Hz","输入电压":"380V/660V可选","冷却方式":"水冷","控制方式":"全数字DSP","功率因数":"≥0.96","效率":"≥96%","防护等级":"IP54"}',
 4, NOW()),

('XD-IGBT-2000', 'IGBT中频炉 2000kW', 'IGBT中频炉', '2000kW', '200Hz-800Hz', '660V',
 '旗舰级超大功率IGBT中频炉，满足超高功率需求的工业场景。',
 '["IGBT全数字DSP控制","效率≥96%","功率因数≥0.96","智能温控系统","多重保护功能","远程监控接口","双电源冗余设计","定制化冷却系统"]',
 '{"额定功率":"2000kW","频率范围":"200Hz-800Hz","输入电压":"660V","冷却方式":"水冷+风冷混合","控制方式":"全数字DSP","功率因数":"≥0.96","效率":"≥96%","防护等级":"IP54"}',
 5, NOW());
```

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last && git add deploy/ && git commit -m "feat: add Nginx config and DB seed data for deployment"
```

---

## Phase 12: Integration Validation

### Task 12.1: End-to-End Verification

- [ ] **Step 1: Build backend and verify**

```bash
cd E:/xs-web-last/xs-web-backend && mvn clean package -DskipTests
```
Expected: BUILD SUCCESS, jar file in `target/xs-web-backend-1.0.0.jar`

- [ ] **Step 2: Build frontend and verify all pages exist**

```bash
cd E:/xs-web-last/xs-web-frontend && npm run build
```
Expected: Build completes. Check `dist/` contains:
- `index.html`
- `products/index.html`, `products/1/index.html`, etc.
- `about/index.html`
- `news/index.html`, `news/1/index.html`, etc.
- `inquiry/index.html`
- `repair/index.html`
- `customer-service/index.html`

- [ ] **Step 3: Verify frontend dev server**

```bash
cd E:/xs-web-last/xs-web-frontend && npm run dev
```
Expected: Dev server starts, open http://localhost:4321 to verify all pages render correctly

- [ ] **Step 4: Verify backend API starts**

```bash
cd E:/xs-web-last/xs-web-backend && java -jar target/xs-web-backend-1.0.0.jar --spring.profiles.active=dev
```
Expected: Spring Boot starts on :8080, verify with `curl http://localhost:8080/api/products` returns product list

- [ ] **Step 5: Commit final state**

```bash
cd E:/xs-web-last && git add -A && git commit -m "chore: final integration verification"
```

---

## Summary

| Phase | Tasks | What Gets Built |
|-------|-------|-----------------|
| 1 | 1.1-1.2 | Project scaffolding (Spring Boot + Astro) |
| 2 | 2.1-2.2 | Entities, repos, DTOs, CORS |
| 3 | 3.1 | Product API (list + detail) |
| 4 | 4.1-4.2 | Email service + Inquiry/Repair APIs |
| 5 | 5.1-5.2 | RAG FAQ loader + DeepSeek Chat API |
| 6 | 6.1 | Navigation, Footer, MainLayout |
| 7 | 7.1-7.2 | Home, About, News pages |
| 8 | 8.1 | Product listing + detail pages |
| 9 | 9.1 | Inquiry + Repair form pages |
| 10 | 10.1 | Chat widget + Customer service page |
| 11 | 11.1 | Nginx config + seed data |
| 12 | 12.1 | Build verification |

**Total files to create:** ~35+ source files across frontend and backend
**Estimated effort:** 12 phases, ~40 tasks
