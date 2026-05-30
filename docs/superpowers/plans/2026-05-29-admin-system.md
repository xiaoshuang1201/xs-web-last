# 新鼎电炉科技 · 后台管理系统 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a complete admin management system with product/news CRUD, agent (FAQ/prompt) management, inquiry/repair viewing, and JWT authentication.

**Architecture:** Extend existing Spring Boot backend with JWT-protected `/api/admin/*` endpoints. Create a new independent Vue 3 + Ant Design Vue 4 frontend in `xs-web-admin/`. Nginx serves admin SPA at `/admin` path.

**Tech Stack:** Spring Boot 3.2.5, jjwt 0.12.5, JPA/Hibernate, MySQL · Vue 3, Vite, Ant Design Vue 4, Vue Router 4, axios

---

## Phase 1: Backend — Auth Infrastructure

### Task 1.1: Add JWT Dependency

**Files:**
- Modify: `E:/xs-web-last/xs-web-backend/pom.xml:51`

- [ ] **Step 1: Add jjwt dependencies to pom.xml**

In `E:/xs-web-last/xs-web-backend/pom.xml`, add after line 51 (after the spring-boot-starter-test dependency):

```xml
        <!-- JWT -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>0.12.5</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>0.12.5</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>0.12.5</version>
            <scope>runtime</scope>
        </dependency>
```

- [ ] **Step 2: Verify Maven resolves dependencies**

Run: `cd E:/xs-web-last/xs-web-backend && mvn dependency:resolve -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/pom.xml
git commit -m "feat(admin): add jjwt dependencies for JWT auth"
```

---

### Task 1.2: Create JwtUtil

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/JwtUtil.java`

- [ ] **Step 1: Create JwtUtil class**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/JwtUtil.java`:

```java
package com.xdinglu.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expiration;

    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration * 1000);
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/config/JwtUtil.java
git commit -m "feat(admin): add JwtUtil for token generation and validation"
```

---

### Task 1.3: Create JwtInterceptor

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/JwtInterceptor.java`

- [ ] **Step 1: Create JwtInterceptor**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/JwtInterceptor.java`:

```java
package com.xdinglu.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"未登录，请先登录\"}");
            return false;
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.isTokenValid(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"登录已过期，请重新登录\"}");
            return false;
        }

        return true;
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/config/JwtInterceptor.java
git commit -m "feat(admin): add JwtInterceptor for /api/admin/* protection"
```

---

### Task 1.4: Create WebConfig to register interceptor

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/WebConfig.java`

- [ ] **Step 1: Create WebConfig**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/config/WebConfig.java`:

```java
package com.xdinglu.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/admin/**")
                .excludePathPatterns("/api/admin/login");
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/config/WebConfig.java
git commit -m "feat(admin): register JwtInterceptor for /api/admin/** paths"
```

---

### Task 1.5: Create LoginRequest DTO and AdminController login endpoint

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/LoginRequest.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/AdminController.java`

- [ ] **Step 1: Create LoginRequest DTO**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/LoginRequest.java`:

```java
package com.xdinglu.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "请输入账号")
    private String username;

    @NotBlank(message = "请输入密码")
    private String password;
}
```

- [ ] **Step 2: Create AdminController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/AdminController.java`:

```java
package com.xdinglu.controller;

import com.xdinglu.config.JwtUtil;
import com.xdinglu.dto.LoginRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final JwtUtil jwtUtil;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        if (!adminUsername.equals(request.getUsername())
                || !adminPassword.equals(request.getPassword())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "账号或密码错误"));
        }

        String token = jwtUtil.generateToken(adminUsername);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "expiresIn", 7200
        ));
    }
}
```

- [ ] **Step 3: Add admin and jwt config to application.yml**

In `E:/xs-web-last/xs-web-backend/src/main/resources/application.yml`, add at the end:

```yaml
admin:
  username: admin
  password: ${ADMIN_PASSWORD:admin123}

jwt:
  secret: ${JWT_SECRET:xdinglu-jwt-secret-change-in-production-32chars-min}
  expiration: 7200
```

- [ ] **Step 4: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/dto/LoginRequest.java
git add xs-web-backend/src/main/java/com/xdinglu/controller/AdminController.java
git add xs-web-backend/src/main/resources/application.yml
git commit -m "feat(admin): add login endpoint with JWT token generation"
```

---

## Phase 2: Backend — News Entity + CRUD

### Task 2.1: Create News entity

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/News.java`

- [ ] **Step 1: Create News entity**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/News.java`:

```java
package com.xdinglu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "news")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String summary;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    @Column(name = "published_at", nullable = false)
    private LocalDateTime publishedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/entity/News.java
git commit -m "feat(admin): add News entity"
```

---

### Task 2.2: Create NewsRepository

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/NewsRepository.java`

- [ ] **Step 1: Create NewsRepository**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/NewsRepository.java`:

```java
package com.xdinglu.repository;

import com.xdinglu.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NewsRepository extends JpaRepository<News, Long> {
    List<News> findAllByOrderByPublishedAtDesc();
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/repository/NewsRepository.java
git commit -m "feat(admin): add NewsRepository"
```

---

### Task 2.3: Create NewsRequest DTO

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/NewsRequest.java`

- [ ] **Step 1: Create NewsRequest DTO**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/dto/NewsRequest.java`:

```java
package com.xdinglu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NewsRequest {

    @NotBlank(message = "请输入标题")
    @Size(max = 200, message = "标题最长200个字符")
    private String title;

    @Size(max = 500, message = "摘要最长500个字符")
    private String summary;

    @NotBlank(message = "请输入正文")
    private String content;

    @Size(max = 500, message = "封面图URL最长500个字符")
    private String coverUrl;

    private LocalDateTime publishedAt;
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/dto/NewsRequest.java
git commit -m "feat(admin): add NewsRequest DTO"
```

---

### Task 2.4: Create NewsService

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/NewsService.java`

- [ ] **Step 1: Create NewsService**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/NewsService.java`:

```java
package com.xdinglu.service;

import com.xdinglu.dto.NewsRequest;
import com.xdinglu.entity.News;
import com.xdinglu.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NewsService {

    private final NewsRepository newsRepository;

    public List<News> findAll() {
        return newsRepository.findAllByOrderByPublishedAtDesc();
    }

    public News findById(Long id) {
        return newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("新闻不存在"));
    }

    public News create(NewsRequest request) {
        News news = new News();
        news.setTitle(request.getTitle());
        news.setSummary(request.getSummary());
        news.setContent(request.getContent());
        news.setCoverUrl(request.getCoverUrl());
        news.setPublishedAt(request.getPublishedAt() != null
                ? request.getPublishedAt() : LocalDateTime.now());
        return newsRepository.save(news);
    }

    public News update(Long id, NewsRequest request) {
        News news = findById(id);
        news.setTitle(request.getTitle());
        news.setSummary(request.getSummary());
        news.setContent(request.getContent());
        news.setCoverUrl(request.getCoverUrl());
        if (request.getPublishedAt() != null) {
            news.setPublishedAt(request.getPublishedAt());
        }
        return newsRepository.save(news);
    }

    public void delete(Long id) {
        News news = findById(id);
        newsRepository.delete(news);
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/service/NewsService.java
git commit -m "feat(admin): add NewsService with full CRUD"
```

---

### Task 2.5: Create AdminNewsController and public NewsController

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminNewsController.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/NewsController.java`

- [ ] **Step 1: Create package for admin controllers**

Run: `mkdir -p "E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin"`

- [ ] **Step 2: Create AdminNewsController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminNewsController.java`:

```java
package com.xdinglu.controller.admin;

import com.xdinglu.dto.NewsRequest;
import com.xdinglu.entity.News;
import com.xdinglu.service.NewsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/news")
@RequiredArgsConstructor
public class AdminNewsController {

    private final NewsService newsService;

    @GetMapping
    public ResponseEntity<List<News>> list() {
        return ResponseEntity.ok(newsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<News> detail(@PathVariable Long id) {
        return ResponseEntity.ok(newsService.findById(id));
    }

    @PostMapping
    public ResponseEntity<News> create(@Valid @RequestBody NewsRequest request) {
        return ResponseEntity.ok(newsService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<News> update(@PathVariable Long id, @Valid @RequestBody NewsRequest request) {
        return ResponseEntity.ok(newsService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        newsService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
```

- [ ] **Step 3: Create public NewsController for the website frontend**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/NewsController.java`:

```java
package com.xdinglu.controller;

import com.xdinglu.entity.News;
import com.xdinglu.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping
    public ResponseEntity<List<News>> list() {
        return ResponseEntity.ok(newsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<News> detail(@PathVariable Long id) {
        return ResponseEntity.ok(newsService.findById(id));
    }
}
```

- [ ] **Step 4: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/controller/admin/
git add xs-web-backend/src/main/java/com/xdinglu/controller/NewsController.java
git commit -m "feat(admin): add News admin CRUD and public news API"
```

---

## Phase 3: Backend — Admin Product CRUD

### Task 3.1: Add CRUD methods to ProductService

**Files:**
- Modify: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ProductService.java`

- [ ] **Step 1: Edit ProductService to add create/update/delete**

Replace the entire file `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ProductService.java`:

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

    public Product create(Product product) {
        return productRepository.save(product);
    }

    public Product update(Long id, Product updated) {
        Product product = findById(id);
        product.setName(updated.getName());
        product.setModel(updated.getModel());
        product.setCategory(updated.getCategory());
        product.setPowerRange(updated.getPowerRange());
        product.setFrequencyRange(updated.getFrequencyRange());
        product.setVoltage(updated.getVoltage());
        product.setDescription(updated.getDescription());
        product.setFeatures(updated.getFeatures());
        product.setSpecs(updated.getSpecs());
        product.setImageUrl(updated.getImageUrl());
        product.setSortOrder(updated.getSortOrder());
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/service/ProductService.java
git commit -m "feat(admin): add create/update/delete to ProductService"
```

---

### Task 3.2: Create AdminProductController

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminProductController.java`

- [ ] **Step 1: Create AdminProductController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminProductController.java`:

```java
package com.xdinglu.controller.admin;

import com.xdinglu.entity.Product;
import com.xdinglu.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> list() {
        return ResponseEntity.ok(productService.findAll(null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> detail(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        return ResponseEntity.ok(productService.create(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product product) {
        return ResponseEntity.ok(productService.update(id, product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminProductController.java
git commit -m "feat(admin): add AdminProductController with full CRUD"
```

---

## Phase 4: Backend — FAQ & Prompt Management

### Task 4.1: Create AdminFaqController

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminFaqController.java`

- [ ] **Step 1: Create AdminFaqController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminFaqController.java`:

```java
package com.xdinglu.controller.admin;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xdinglu.rag.FaqEntry;
import com.xdinglu.rag.FaqLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/faq")
@RequiredArgsConstructor
public class AdminFaqController {

    private final FaqLoader faqLoader;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping
    public ResponseEntity<List<FaqEntry>> list() {
        return ResponseEntity.ok(faqLoader.getEntries());
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> add(@RequestBody FaqEntry entry) throws Exception {
        List<FaqEntry> entries = faqLoader.getEntries();
        entry.setId(entries.stream().mapToLong(FaqEntry::getId).max().orElse(0) + 1);
        entries.add(entry);
        saveToFile(entries);
        return ResponseEntity.ok(Map.of("message", "添加成功"));
    }

    @PutMapping("/{index}")
    public ResponseEntity<Map<String, String>> update(@PathVariable int index,
                                                       @RequestBody FaqEntry entry) throws Exception {
        List<FaqEntry> entries = faqLoader.getEntries();
        if (index < 0 || index >= entries.size()) {
            return ResponseEntity.badRequest().body(Map.of("message", "索引无效"));
        }
        entry.setId(entries.get(index).getId());
        entries.set(index, entry);
        saveToFile(entries);
        return ResponseEntity.ok(Map.of("message", "更新成功"));
    }

    @DeleteMapping("/{index}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable int index) throws Exception {
        List<FaqEntry> entries = faqLoader.getEntries();
        if (index < 0 || index >= entries.size()) {
            return ResponseEntity.badRequest().body(Map.of("message", "索引无效"));
        }
        entries.remove(index);
        saveToFile(entries);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    private void saveToFile(List<FaqEntry> entries) throws Exception {
        File file = new File("src/main/resources/faq-data.json");
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, entries);
        faqLoader.getEntries().clear();
        faqLoader.getEntries().addAll(entries);
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminFaqController.java
git commit -m "feat(admin): add AdminFaqController for FAQ CRUD via JSON file"
```

---

### Task 4.2: Create AdminConfig entity, repository, and controller for System Prompt

**Files:**
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/AdminConfig.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/AdminConfigRepository.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/AdminConfigService.java`
- Create: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminConfigController.java`

- [ ] **Step 1: Create AdminConfig entity**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/entity/AdminConfig.java`:

```java
package com.xdinglu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;

    @Column(name = "config_value", nullable = false, columnDefinition = "TEXT")
    private String configValue;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 2: Create AdminConfigRepository**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/AdminConfigRepository.java`:

```java
package com.xdinglu.repository;

import com.xdinglu.entity.AdminConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminConfigRepository extends JpaRepository<AdminConfig, Long> {
    Optional<AdminConfig> findByConfigKey(String configKey);
}
```

- [ ] **Step 3: Create AdminConfigService**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/AdminConfigService.java`:

```java
package com.xdinglu.service;

import com.xdinglu.entity.AdminConfig;
import com.xdinglu.repository.AdminConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminConfigService {

    private final AdminConfigRepository configRepository;

    public String get(String key, String defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(AdminConfig::getConfigValue)
                .orElse(defaultValue);
    }

    public void set(String key, String value) {
        AdminConfig config = configRepository.findByConfigKey(key)
                .orElseGet(() -> AdminConfig.builder().configKey(key).build());
        config.setConfigValue(value);
        configRepository.save(config);
    }
}
```

- [ ] **Step 4: Create AdminConfigController**

`E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminConfigController.java`:

```java
package com.xdinglu.controller.admin;

import com.xdinglu.service.AdminConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminConfigController {

    private final AdminConfigService configService;

    @GetMapping("/prompt")
    public ResponseEntity<Map<String, String>> getPrompt() {
        String prompt = configService.get("system_prompt", "");
        return ResponseEntity.ok(Map.of("prompt", prompt));
    }

    @PutMapping("/prompt")
    public ResponseEntity<Map<String, String>> updatePrompt(@RequestBody Map<String, String> body) {
        String prompt = body.getOrDefault("prompt", "");
        configService.set("system_prompt", prompt);
        return ResponseEntity.ok(Map.of("message", "保存成功"));
    }
}
```

- [ ] **Step 5: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 6: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/entity/AdminConfig.java
git add xs-web-backend/src/main/java/com/xdinglu/repository/AdminConfigRepository.java
git add xs-web-backend/src/main/java/com/xdinglu/service/AdminConfigService.java
git add xs-web-backend/src/main/java/com/xdinglu/controller/admin/AdminConfigController.java
git commit -m "feat(admin): add AdminConfig entity, service, and system prompt management API"
```

---

### Task 4.3: Update ChatService to use dynamic system prompt from AdminConfig

**Files:**
- Modify: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ChatService.java`

- [ ] **Step 1: Inject AdminConfigService and update buildSystemPrompt**

In `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/service/ChatService.java`, add a new field and update the `buildSystemPrompt()` method.

Add this field after the existing `@Value` fields:

```java
    private final AdminConfigService configService;
```

Replace the `buildSystemPrompt()` method with:

```java
    private String buildSystemPrompt() {
        String customPrompt = configService.get("system_prompt", "");
        if (customPrompt != null && !customPrompt.isBlank()) {
            return customPrompt;
        }

        // fallback to default prompt
        List<Product> products = productService.findAll(null);
        StringBuilder productInfo = new StringBuilder();
        for (Product p : products) {
            productInfo.append(String.format("- %s (%s): %s, 功率%s\n",
                    p.getName(), p.getModel(), p.getDescription(), p.getPowerRange()));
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
```

- [ ] **Step 2: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/service/ChatService.java
git commit -m "feat(admin): ChatService reads dynamic system prompt from AdminConfig"
```

---

## Phase 5: Backend — Inquiry/Repair List + Dashboard

### Task 5.1: Add list endpoints for inquiries and repairs to AdminController

**Files:**
- Modify: `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/AdminController.java`

- [ ] **Step 1: Add inquiry and repair list endpoints**

In `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/controller/AdminController.java`, add these imports at the top:

```java
import com.xdinglu.entity.Inquiry;
import com.xdinglu.entity.Repair;
import com.xdinglu.repository.InquiryRepository;
import com.xdinglu.repository.RepairRepository;
```

Add two new fields:

```java
    private final InquiryRepository inquiryRepository;
    private final RepairRepository repairRepository;
```

Replace the class with the complete version (login + dashboard + list endpoints):

```java
package com.xdinglu.controller;

import com.xdinglu.config.JwtUtil;
import com.xdinglu.dto.LoginRequest;
import com.xdinglu.entity.Inquiry;
import com.xdinglu.entity.Repair;
import com.xdinglu.repository.InquiryRepository;
import com.xdinglu.repository.RepairRepository;
import com.xdinglu.repository.NewsRepository;
import com.xdinglu.repository.ProductRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final JwtUtil jwtUtil;
    private final InquiryRepository inquiryRepository;
    private final RepairRepository repairRepository;
    private final ProductRepository productRepository;
    private final NewsRepository newsRepository;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        if (!adminUsername.equals(request.getUsername())
                || !adminPassword.equals(request.getPassword())) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "账号或密码错误"));
        }

        String token = jwtUtil.generateToken(adminUsername);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "expiresIn", 7200
        ));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(Map.of(
                "productCount", productRepository.count(),
                "newsCount", newsRepository.count(),
                "todayInquiryCount", inquiryRepository.countByCreatedAtAfter(
                        LocalDate.now().atStartOfDay()),
                "pendingRepairCount", repairRepository.countByStatus("pending")
        ));
    }

    @GetMapping("/inquiries")
    public ResponseEntity<List<Inquiry>> inquiries() {
        return ResponseEntity.ok(inquiryRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/repairs")
    public ResponseEntity<List<Repair>> repairs() {
        return ResponseEntity.ok(repairRepository.findAllByOrderByCreatedAtDesc());
    }
}
```

- [ ] **Step 2: Add missing repository methods**

Check if repositories need the new query methods.

In `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/InquiryRepository.java`, make sure these methods exist:

```java
package com.xdinglu.repository;

import com.xdinglu.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    List<Inquiry> findAllByOrderByCreatedAtDesc();
    long countByCreatedAtAfter(LocalDateTime after);
}
```

In `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/RepairRepository.java`, make sure these methods exist:

```java
package com.xdinglu.repository;

import com.xdinglu.entity.Repair;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairRepository extends JpaRepository<Repair, Long> {
    List<Repair> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
}
```

In `E:/xs-web-last/xs-web-backend/src/main/java/com/xdinglu/repository/ProductRepository.java`, make sure count() is available (inherited from JpaRepository):

```java
package com.xdinglu.repository;

import com.xdinglu.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findAllByOrderBySortOrderAsc();
    List<Product> findByCategoryOrderBySortOrderAsc(String category);
}
```

- [ ] **Step 3: Verify compilation**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 4: Commit**

```bash
cd E:/xs-web-last
git add xs-web-backend/src/main/java/com/xdinglu/controller/AdminController.java
git add xs-web-backend/src/main/java/com/xdinglu/repository/
git commit -m "feat(admin): add dashboard, inquiry list, and repair list endpoints"
```

---

## Phase 6: Frontend — Scaffold Vue 3 Admin Project

### Task 6.1: Create Vue 3 + Vite project and install dependencies

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/package.json`
- Create: `E:/xs-web-last/xs-web-admin/vite.config.ts`
- Create: `E:/xs-web-last/xs-web-admin/tsconfig.json`
- Create: `E:/xs-web-last/xs-web-admin/tsconfig.node.json`
- Create: `E:/xs-web-last/xs-web-admin/index.html`

- [ ] **Step 1: Create project directory**

Run: `mkdir -p "E:/xs-web-last/xs-web-admin/src"`

- [ ] **Step 2: Create package.json**

`E:/xs-web-last/xs-web-admin/package.json`:

```json
{
  "name": "xs-web-admin",
  "version": "1.0.0",
  "private": true,
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vue-tsc --noEmit && vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "ant-design-vue": "^4.2.0",
    "@ant-design/icons-vue": "^7.0.0",
    "axios": "^1.7.0",
    "vue": "^3.4.0",
    "vue-router": "^4.3.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "typescript": "^5.4.0",
    "vite": "^5.2.0",
    "vue-tsc": "^2.0.0"
  }
}
```

- [ ] **Step 3: Create vite.config.ts**

`E:/xs-web-last/xs-web-admin/vite.config.ts`:

```typescript
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  base: '/admin/',
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    outDir: 'dist',
  },
});
```

- [ ] **Step 4: Create tsconfig.json**

`E:/xs-web-last/xs-web-admin/tsconfig.json`:

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "module": "ESNext",
    "moduleResolution": "bundler",
    "jsx": "preserve",
    "strict": true,
    "esModuleInterop": true,
    "skipLibCheck": true,
    "paths": {
      "@/*": ["./src/*"]
    }
  },
  "include": ["src/**/*.ts", "src/**/*.d.ts", "src/**/*.vue"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

- [ ] **Step 5: Create tsconfig.node.json**

`E:/xs-web-last/xs-web-admin/tsconfig.node.json`:

```json
{
  "compilerOptions": {
    "composite": true,
    "module": "ESNext",
    "moduleResolution": "bundler",
    "allowSyntheticDefaultImports": true
  },
  "include": ["vite.config.ts"]
}
```

- [ ] **Step 6: Create index.html**

`E:/xs-web-last/xs-web-admin/index.html`:

```html
<!DOCTYPE html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>新鼎电炉 - 管理后台</title>
  </head>
  <body>
    <div id="app"></div>
    <script type="module" src="/src/main.ts"></script>
  </body>
</html>
```

- [ ] **Step 7: Install dependencies**

Run: `cd E:/xs-web-last/xs-web-admin && npm install`
Expected: packages installed without errors

- [ ] **Step 8: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/
git commit -m "feat(admin): scaffold Vue 3 + Vite admin frontend project"
```

---

## Phase 7: Frontend — Entry Point, Router, API Layer, Login

### Task 7.1: Create main.ts, App.vue, router, and API layer

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/main.ts`
- Create: `E:/xs-web-last/xs-web-admin/src/App.vue`
- Create: `E:/xs-web-last/xs-web-admin/src/router/index.ts`
- Create: `E:/xs-web-last/xs-web-admin/src/api/index.ts`
- Create: `E:/xs-web-last/xs-web-admin/src/env.d.ts`

- [ ] **Step 1: Create type declarations**

`E:/xs-web-last/xs-web-admin/src/env.d.ts`:

```typescript
/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue';
  const component: DefineComponent<{}, {}, any>;
  export default component;
}
```

- [ ] **Step 2: Create main.ts**

`E:/xs-web-last/xs-web-admin/src/main.ts`:

```typescript
import { createApp } from 'vue';
import Antd from 'ant-design-vue';
import 'ant-design-vue/dist/reset.css';
import App from './App.vue';
import router from './router';

const app = createApp(App);
app.use(Antd);
app.use(router);
app.mount('#app');
```

- [ ] **Step 3: Create API layer**

`E:/xs-web-last/xs-web-admin/src/api/index.ts`:

```typescript
import axios from 'axios';
import { message } from 'ant-design-vue';
import router from '../router';

const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('admin_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('admin_token');
      message.error('登录已过期，请重新登录');
      router.push('/login');
    } else {
      message.error(error.response?.data?.message || '请求失败');
    }
    return Promise.reject(error);
  },
);

export default api;
```

- [ ] **Step 4: Create router**

`E:/xs-web-last/xs-web-admin/src/router/index.ts`:

```typescript
import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
  history: createWebHistory('/admin/'),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../pages/Login.vue'),
    },
    {
      path: '/',
      component: () => import('../layouts/AdminLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'Dashboard',
          component: () => import('../pages/Dashboard.vue'),
        },
        {
          path: 'products',
          name: 'Products',
          component: () => import('../pages/products/ProductList.vue'),
        },
        {
          path: 'news',
          name: 'News',
          component: () => import('../pages/news/NewsList.vue'),
        },
        {
          path: 'agent/faq',
          name: 'FaqManage',
          component: () => import('../pages/agent/FaqManage.vue'),
        },
        {
          path: 'agent/prompt',
          name: 'PromptEditor',
          component: () => import('../pages/agent/PromptEditor.vue'),
        },
        {
          path: 'inquiries',
          name: 'Inquiries',
          component: () => import('../pages/InquiryList.vue'),
        },
        {
          path: 'repairs',
          name: 'Repairs',
          component: () => import('../pages/RepairList.vue'),
        },
      ],
    },
  ],
});

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('admin_token');
  if (to.meta.requiresAuth && !token) {
    next('/login');
  } else if (to.path === '/login' && token) {
    next('/');
  } else {
    next();
  }
});

export default router;
```

- [ ] **Step 5: Create App.vue**

`E:/xs-web-last/xs-web-admin/src/App.vue`:

```vue
<template>
  <router-view />
</template>
```

- [ ] **Step 6: Verify dev server starts**

Run: `cd E:/xs-web-last/xs-web-admin && npx vite --host 2>&1 | head -5`
Expected: Vite dev server starts on localhost:5173

- [ ] **Step 7: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/
git commit -m "feat(admin): add main.ts, router, API layer, and App.vue"
```

---

### Task 7.2: Create Login page

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/pages/Login.vue`

- [ ] **Step 1: Create Login.vue**

`E:/xs-web-last/xs-web-admin/src/pages/Login.vue`:

```vue
<template>
  <div class="min-h-screen bg-gray-100 flex items-center justify-center">
    <div class="bg-white rounded-lg shadow-md p-8 w-full max-w-sm">
      <h1 class="text-2xl font-bold text-center mb-2">新鼎电炉科技</h1>
      <p class="text-gray-500 text-center mb-6">管理后台</p>
      <a-form :model="form" @finish="handleLogin" layout="vertical">
        <a-form-item label="账号" name="username" :rules="[{ required: true, message: '请输入账号' }]">
          <a-input v-model:value="form.username" size="large" placeholder="请输入账号" />
        </a-form-item>
        <a-form-item label="密码" name="password" :rules="[{ required: true, message: '请输入密码' }]">
          <a-input-password v-model:value="form.password" size="large" placeholder="请输入密码" />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit" size="large" block :loading="loading">
            登录
          </a-button>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import api from '../api';

const router = useRouter();
const loading = ref(false);
const form = reactive({ username: '', password: '' });

async function handleLogin() {
  loading.value = true;
  try {
    const res = await api.post('/admin/login', form);
    localStorage.setItem('admin_token', res.data.token);
    message.success('登录成功');
    router.push('/');
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false;
  }
}
</script>
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/pages/Login.vue
git commit -m "feat(admin): add Login page"
```

---

## Phase 8: Frontend — AdminLayout + Dashboard

### Task 8.1: Create AdminLayout

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/layouts/AdminLayout.vue`

- [ ] **Step 1: Create AdminLayout.vue**

`E:/xs-web-last/xs-web-admin/src/layouts/AdminLayout.vue`:

```vue
<template>
  <a-layout class="min-h-screen">
    <a-layout-sider v-model:collapsed="collapsed" collapsible breakpoint="lg">
      <div class="text-white text-center py-4 font-bold text-lg whitespace-nowrap">
        {{ collapsed ? '新鼎' : '新鼎电炉管理后台' }}
      </div>
      <a-menu theme="dark" mode="inline" :selected-keys="[currentKey]" @click="handleMenuClick">
        <a-menu-item key="dashboard">
          <dashboard-outlined />
          <span>仪表盘</span>
        </a-menu-item>
        <a-sub-menu key="products">
          <template #title>
            <appstore-outlined />
            <span>产品管理</span>
          </template>
          <a-menu-item key="products/list">产品列表</a-menu-item>
        </a-sub-menu>
        <a-sub-menu key="news">
          <template #title>
            <read-outlined />
            <span>新闻管理</span>
          </template>
          <a-menu-item key="news/list">新闻列表</a-menu-item>
        </a-sub-menu>
        <a-sub-menu key="agent">
          <template #title>
            <robot-outlined />
            <span>Agent 管理</span>
          </template>
          <a-menu-item key="agent/faq">FAQ 管理</a-menu-item>
          <a-menu-item key="agent/prompt">Prompt 编辑</a-menu-item>
        </a-sub-menu>
        <a-menu-item key="inquiries">
          <mail-outlined />
          <span>询价记录</span>
        </a-menu-item>
        <a-menu-item key="repairs">
          <tool-outlined />
          <span>报修记录</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="bg-white px-6 flex justify-between items-center border-b">
        <span class="text-gray-500 text-sm">欢迎回来</span>
        <a-button type="link" danger @click="handleLogout">退出登录</a-button>
      </a-layout-header>
      <a-layout-content class="m-6 p-6 bg-white rounded-lg">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import {
  DashboardOutlined,
  AppstoreOutlined,
  ReadOutlined,
  RobotOutlined,
  MailOutlined,
  ToolOutlined,
} from '@ant-design/icons-vue';

const router = useRouter();
const route = useRoute();
const collapsed = ref(false);

const currentKey = computed(() => {
  const path = route.path;
  if (path === '/') return 'dashboard';
  if (path === '/inquiries') return 'inquiries';
  if (path === '/repairs') return 'repairs';
  const match = path.match(/^\/([\w-]+)/);
  return match ? `${match[1]}/list` : 'dashboard';
});

const menuKeyToPath: Record<string, string> = {
  dashboard: '/',
  'products/list': '/products',
  'news/list': '/news',
  'agent/faq': '/agent/faq',
  'agent/prompt': '/agent/prompt',
  inquiries: '/inquiries',
  repairs: '/repairs',
};

function handleMenuClick({ key }: { key: string }) {
  const path = menuKeyToPath[key];
  if (path) router.push(path);
}

function handleLogout() {
  localStorage.removeItem('admin_token');
  router.push('/login');
}
</script>
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/layouts/AdminLayout.vue
git commit -m "feat(admin): add AdminLayout with sidebar navigation"
```

---

### Task 8.2: Create Dashboard page

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/pages/Dashboard.vue`

- [ ] **Step 1: Create Dashboard.vue**

`E:/xs-web-last/xs-web-admin/src/pages/Dashboard.vue`:

```vue
<template>
  <div>
    <h2 class="text-xl font-bold mb-6">仪表盘</h2>
    <a-spin :spinning="loading">
      <a-row :gutter="16">
        <a-col :span="6">
          <a-card>
            <a-statistic title="产品总数" :value="data.productCount" suffix="个">
              <template #prefix><appstore-outlined /></template>
            </a-statistic>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card>
            <a-statistic title="新闻总数" :value="data.newsCount" suffix="篇">
              <template #prefix><read-outlined /></template>
            </a-statistic>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card>
            <a-statistic title="今日询价" :value="data.todayInquiryCount" suffix="条">
              <template #prefix><mail-outlined /></template>
            </a-statistic>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card>
            <a-statistic title="待处理报修" :value="data.pendingRepairCount" suffix="条" :value-style="{ color: data.pendingRepairCount > 0 ? '#cf1322' : undefined }">
              <template #prefix><tool-outlined /></template>
            </a-statistic>
          </a-card>
        </a-col>
      </a-row>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue';
import {
  AppstoreOutlined,
  ReadOutlined,
  MailOutlined,
  ToolOutlined,
} from '@ant-design/icons-vue';
import api from '../api';

const loading = ref(false);
const data = reactive({
  productCount: 0,
  newsCount: 0,
  todayInquiryCount: 0,
  pendingRepairCount: 0,
});

onMounted(async () => {
  loading.value = true;
  try {
    const res = await api.get('/admin/dashboard');
    Object.assign(data, res.data);
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false;
  }
});
</script>
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/pages/Dashboard.vue
git commit -m "feat(admin): add Dashboard with statistics cards"
```

---

## Phase 9: Frontend — Product Management

### Task 9.1: Create ProductList and ProductForm pages

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/pages/products/ProductList.vue`
- Create: `E:/xs-web-last/xs-web-admin/src/pages/products/ProductForm.vue`

- [ ] **Step 1: Create ProductList.vue**

`E:/xs-web-last/xs-web-admin/src/pages/products/ProductList.vue`:

```vue
<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-xl font-bold">产品管理</h2>
      <a-button type="primary" @click="openForm(null)">新增产品</a-button>
    </div>
    <a-table :columns="columns" :data-source="products" :loading="loading" row-key="id" size="middle">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'action'">
          <a-space>
            <a type="link" @click="openForm(record)">编辑</a>
            <a-popconfirm title="确认删除此产品？" @confirm="handleDelete(record.id)">
              <a type="link" danger>删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    <ProductForm v-model:open="formOpen" :record="editing" @saved="fetchProducts" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';
import ProductForm from './ProductForm.vue';

const columns = [
  { title: '名称', dataIndex: 'name', key: 'name' },
  { title: '型号', dataIndex: 'model', key: 'model' },
  { title: '分类', dataIndex: 'category', key: 'category' },
  { title: '功率范围', dataIndex: 'powerRange', key: 'powerRange' },
  { title: '操作', key: 'action', width: 150 },
];

const products = ref([]);
const loading = ref(false);
const formOpen = ref(false);
const editing = ref<any>(null);

async function fetchProducts() {
  loading.value = true;
  try {
    const res = await api.get('/admin/products');
    products.value = res.data;
  } finally {
    loading.value = false;
  }
}

function openForm(record: any) {
  editing.value = record ? { ...record } : null;
  formOpen.value = true;
}

async function handleDelete(id: number) {
  await api.delete(`/admin/products/${id}`);
  message.success('删除成功');
  fetchProducts();
}

onMounted(fetchProducts);
</script>
```

- [ ] **Step 2: Create ProductForm.vue**

`E:/xs-web-last/xs-web-admin/src/pages/products/ProductForm.vue`:

```vue
<template>
  <a-modal :open="open" :title="record ? '编辑产品' : '新增产品'" @ok="handleSubmit" @cancel="$emit('update:open', false)" :confirm-loading="submitting" width="640px">
    <a-form :model="form" layout="vertical">
      <a-row :gutter="16">
        <a-col :span="12">
          <a-form-item label="产品名称" required>
            <a-input v-model:value="form.name" />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="型号" required>
            <a-input v-model:value="form.model" />
          </a-form-item>
        </a-col>
      </a-row>
      <a-row :gutter="16">
        <a-col :span="8">
          <a-form-item label="分类">
            <a-input v-model:value="form.category" />
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="功率范围">
            <a-input v-model:value="form.powerRange" placeholder="如: 100kW-2000kW" />
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="频率范围">
            <a-input v-model:value="form.frequencyRange" placeholder="如: 500Hz-8000Hz" />
          </a-form-item>
        </a-col>
      </a-row>
      <a-form-item label="电压">
        <a-input v-model:value="form.voltage" />
      </a-form-item>
      <a-form-item label="产品描述">
        <a-textarea v-model:value="form.description" :rows="3" />
      </a-form-item>
      <a-form-item label="产品特性(JSON)">
        <a-textarea v-model:value="form.features" :rows="3" placeholder='["特性1","特性2"]' />
      </a-form-item>
      <a-form-item label="详细参数(JSON)">
        <a-textarea v-model:value="form.specs" :rows="3" placeholder='[{"name":"电压","value":"380V"}]' />
      </a-form-item>
      <a-row :gutter="16">
        <a-col :span="16">
          <a-form-item label="图片URL">
            <a-input v-model:value="form.imageUrl" />
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="排序">
            <a-input-number v-model:value="form.sortOrder" :min="0" class="w-full" />
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';

const props = defineProps<{ open: boolean; record: any }>();
const emit = defineEmits(['update:open', 'saved']);

const submitting = ref(false);
const form = reactive({
  name: '',
  model: '',
  category: '',
  powerRange: '',
  frequencyRange: '',
  voltage: '',
  description: '',
  features: '',
  specs: '',
  imageUrl: '',
  sortOrder: 0,
});

watch(() => props.record, (val) => {
  if (val) {
    Object.assign(form, {
      name: val.name || '',
      model: val.model || '',
      category: val.category || '',
      powerRange: val.powerRange || '',
      frequencyRange: val.frequencyRange || '',
      voltage: val.voltage || '',
      description: val.description || '',
      features: val.features || '',
      specs: val.specs || '',
      imageUrl: val.imageUrl || '',
      sortOrder: val.sortOrder || 0,
    });
  } else {
    Object.keys(form).forEach((k) => (form as any)[k] = k === 'sortOrder' ? 0 : '');
  }
}, { immediate: true });

async function handleSubmit() {
  submitting.value = true;
  try {
    const payload = { ...form };
    if (props.record?.id) {
      await api.put(`/admin/products/${props.record.id}`, payload);
    } else {
      await api.post('/admin/products', payload);
    }
    message.success(props.record ? '更新成功' : '新增成功');
    emit('update:open', false);
    emit('saved');
  } finally {
    submitting.value = false;
  }
}
</script>
```

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/pages/products/
git commit -m "feat(admin): add Product management list and form pages"
```

---

## Phase 10: Frontend — News Management

### Task 10.1: Create NewsList and NewsForm pages

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/pages/news/NewsList.vue`
- Create: `E:/xs-web-last/xs-web-admin/src/pages/news/NewsForm.vue`

- [ ] **Step 1: Create NewsList.vue**

`E:/xs-web-last/xs-web-admin/src/pages/news/NewsList.vue`:

```vue
<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-xl font-bold">新闻管理</h2>
      <a-button type="primary" @click="openForm(null)">新增新闻</a-button>
    </div>
    <a-table :columns="columns" :data-source="newsList" :loading="loading" row-key="id" size="middle">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'publishedAt'">
          {{ formatDate(record.publishedAt) }}
        </template>
        <template v-if="column.key === 'action'">
          <a-space>
            <a type="link" @click="openForm(record)">编辑</a>
            <a-popconfirm title="确认删除此新闻？" @confirm="handleDelete(record.id)">
              <a type="link" danger>删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    <NewsForm v-model:open="formOpen" :record="editing" @saved="fetchNews" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';
import NewsForm from './NewsForm.vue';

const columns = [
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '发布时间', key: 'publishedAt', width: 180 },
  { title: '操作', key: 'action', width: 150 },
];

const newsList = ref([]);
const loading = ref(false);
const formOpen = ref(false);
const editing = ref<any>(null);

function formatDate(date: string) {
  if (!date) return '';
  return new Date(date).toLocaleString('zh-CN');
}

async function fetchNews() {
  loading.value = true;
  try {
    const res = await api.get('/admin/news');
    newsList.value = res.data;
  } finally {
    loading.value = false;
  }
}

function openForm(record: any) {
  editing.value = record ? { ...record } : null;
  formOpen.value = true;
}

async function handleDelete(id: number) {
  await api.delete(`/admin/news/${id}`);
  message.success('删除成功');
  fetchNews();
}

onMounted(fetchNews);
</script>
```

- [ ] **Step 2: Create NewsForm.vue**

`E:/xs-web-last/xs-web-admin/src/pages/news/NewsForm.vue`:

```vue
<template>
  <a-modal :open="open" :title="record ? '编辑新闻' : '新增新闻'" @ok="handleSubmit" @cancel="$emit('update:open', false)" :confirm-loading="submitting" width="720px">
    <a-form :model="form" layout="vertical">
      <a-form-item label="标题" required>
        <a-input v-model:value="form.title" />
      </a-form-item>
      <a-form-item label="摘要">
        <a-textarea v-model:value="form.summary" :rows="2" />
      </a-form-item>
      <a-form-item label="正文" required>
        <a-textarea v-model:value="form.content" :rows="8" />
      </a-form-item>
      <a-row :gutter="16">
        <a-col :span="16">
          <a-form-item label="封面图URL">
            <a-input v-model:value="form.coverUrl" />
          </a-form-item>
        </a-col>
        <a-col :span="8">
          <a-form-item label="发布时间">
            <a-date-picker v-model:value="form.publishedAt" show-time class="w-full" />
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue';
import { message } from 'ant-design-vue';
import dayjs from 'dayjs';
import api from '../../api';

const props = defineProps<{ open: boolean; record: any }>();
const emit = defineEmits(['update:open', 'saved']);

const submitting = ref(false);
const form = reactive({
  title: '',
  summary: '',
  content: '',
  coverUrl: '',
  publishedAt: null as any,
});

watch(() => props.record, (val) => {
  if (val) {
    form.title = val.title || '';
    form.summary = val.summary || '';
    form.content = val.content || '';
    form.coverUrl = val.coverUrl || '';
    form.publishedAt = val.publishedAt ? dayjs(val.publishedAt) : null;
  } else {
    form.title = '';
    form.summary = '';
    form.content = '';
    form.coverUrl = '';
    form.publishedAt = null;
  }
}, { immediate: true });

async function handleSubmit() {
  submitting.value = true;
  try {
    const payload = {
      title: form.title,
      summary: form.summary,
      content: form.content,
      coverUrl: form.coverUrl,
      publishedAt: form.publishedAt ? form.publishedAt.toISOString() : null,
    };
    if (props.record?.id) {
      await api.put(`/admin/news/${props.record.id}`, payload);
    } else {
      await api.post('/admin/news', payload);
    }
    message.success(props.record ? '更新成功' : '新增成功');
    emit('update:open', false);
    emit('saved');
  } finally {
    submitting.value = false;
  }
}
</script>
```

- [ ] **Step 3: Install dayjs**

Run: `cd E:/xs-web-last/xs-web-admin && npm install dayjs`

- [ ] **Step 4: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/pages/news/
git add xs-web-admin/package.json xs-web-admin/package-lock.json
git commit -m "feat(admin): add News management list and form pages"
```

---

## Phase 11: Frontend — Agent Management

### Task 11.1: Create FAQ management page

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/pages/agent/FaqManage.vue`

- [ ] **Step 1: Create FaqManage.vue**

`E:/xs-web-last/xs-web-admin/src/pages/agent/FaqManage.vue`:

```vue
<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-xl font-bold">FAQ 问答管理</h2>
      <a-button type="primary" @click="openForm(null)">新增 FAQ</a-button>
    </div>
    <a-table :columns="columns" :data-source="faqs" :loading="loading" row-key="index" size="middle">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'question'">
          <span class="truncate block max-w-[300px]">{{ record.question }}</span>
        </template>
        <template v-if="column.key === 'answer'">
          <span class="truncate block max-w-[400px]">{{ record.answer }}</span>
        </template>
        <template v-if="column.key === 'action'">
          <a-space>
            <a type="link" @click="openForm(record)">编辑</a>
            <a-popconfirm title="确认删除此 FAQ？" @confirm="handleDelete(record.index)">
              <a type="link" danger>删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    <a-modal :open="formOpen" :title="editing ? '编辑 FAQ' : '新增 FAQ'" @ok="handleSubmit" @cancel="formOpen = false" :confirm-loading="submitting" width="640px">
      <a-form layout="vertical">
        <a-form-item label="问题" required>
          <a-textarea v-model:value="form.question" :rows="2" />
        </a-form-item>
        <a-form-item label="答案" required>
          <a-textarea v-model:value="form.answer" :rows="4" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="分类">
              <a-input v-model:value="form.category" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="关键词(逗号分隔)">
              <a-input v-model:value="form.keywords" />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';

const columns = [
  { title: '问题', key: 'question' },
  { title: '答案', key: 'answer' },
  { title: '分类', dataIndex: 'category', key: 'category', width: 100 },
  { title: '操作', key: 'action', width: 150 },
];

const faqs = ref([]);
const loading = ref(false);
const formOpen = ref(false);
const editing = ref<any>(null);
const submitting = ref(false);
const form = reactive({ question: '', answer: '', category: '', keywords: '' });

async function fetchFaqs() {
  loading.value = true;
  try {
    const res = await api.get('/admin/faq');
    faqs.value = res.data.map((item: any, index: number) => ({ ...item, index }));
  } finally {
    loading.value = false;
  }
}

function openForm(record: any) {
  editing.value = record;
  if (record) {
    form.question = record.question || '';
    form.answer = record.answer || '';
    form.category = record.category || '';
    form.keywords = record.keywords || '';
  } else {
    form.question = '';
    form.answer = '';
    form.category = '';
    form.keywords = '';
  }
  formOpen.value = true;
}

async function handleSubmit() {
  submitting.value = true;
  try {
    const payload = {
      question: form.question,
      answer: form.answer,
      category: form.category,
      keywords: form.keywords,
    };
    if (editing.value) {
      await api.put(`/admin/faq/${editing.value.index}`, payload);
    } else {
      await api.post('/admin/faq', payload);
    }
    message.success('保存成功');
    formOpen.value = false;
    fetchFaqs();
  } finally {
    submitting.value = false;
  }
}

async function handleDelete(index: number) {
  await api.delete(`/admin/faq/${index}`);
  message.success('删除成功');
  fetchFaqs();
}

onMounted(fetchFaqs);
</script>
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/pages/agent/FaqManage.vue
git commit -m "feat(admin): add FAQ management page"
```

---

### Task 11.2: Create Prompt editor page

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/pages/agent/PromptEditor.vue`

- [ ] **Step 1: Create PromptEditor.vue**

`E:/xs-web-last/xs-web-admin/src/pages/agent/PromptEditor.vue`:

```vue
<template>
  <div>
    <h2 class="text-xl font-bold mb-4">System Prompt 编辑</h2>
    <p class="text-gray-500 mb-4">自定义智能客服的 System Prompt。留空则使用默认 Prompt（根据产品数据库自动生成）。</p>
    <a-spin :spinning="loading">
      <a-textarea v-model:value="prompt" :rows="15" placeholder="输入自定义 System Prompt..." />
      <div class="mt-4">
        <a-button type="primary" @click="handleSave" :loading="saving">保存</a-button>
        <a-button class="ml-2" @click="handleReset">恢复默认</a-button>
      </div>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';

const prompt = ref('');
const loading = ref(false);
const saving = ref(false);

onMounted(async () => {
  loading.value = true;
  try {
    const res = await api.get('/admin/prompt');
    prompt.value = res.data.prompt || '';
  } finally {
    loading.value = false;
  }
});

async function handleSave() {
  saving.value = true;
  try {
    await api.put('/admin/prompt', { prompt: prompt.value });
    message.success('保存成功');
  } finally {
    saving.value = false;
  }
}

function handleReset() {
  prompt.value = '';
}
</script>
```

- [ ] **Step 2: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/pages/agent/PromptEditor.vue
git commit -m "feat(admin): add System Prompt editor page"
```

---

## Phase 12: Frontend — Inquiry & Repair Lists

### Task 12.1: Create InquiryList and RepairList pages

**Files:**
- Create: `E:/xs-web-last/xs-web-admin/src/pages/InquiryList.vue`
- Create: `E:/xs-web-last/xs-web-admin/src/pages/RepairList.vue`

- [ ] **Step 1: Create InquiryList.vue**

`E:/xs-web-last/xs-web-admin/src/pages/InquiryList.vue`:

```vue
<template>
  <div>
    <h2 class="text-xl font-bold mb-4">询价记录</h2>
    <a-table :columns="columns" :data-source="inquiries" :loading="loading" row-key="id" size="middle">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'createdAt'">
          {{ formatDate(record.createdAt) }}
        </template>
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === 'pending' ? 'orange' : 'green'">
            {{ record.status === 'pending' ? '待处理' : '已处理' }}
          </a-tag>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import api from '../../api';

const columns = [
  { title: '公司', dataIndex: 'company', key: 'company' },
  { title: '联系人', dataIndex: 'name', key: 'name' },
  { title: '电话', dataIndex: 'phone', key: 'phone' },
  { title: '产品型号', dataIndex: 'productModel', key: 'productModel' },
  { title: '需求描述', dataIndex: 'description', key: 'description', ellipsis: true },
  { title: '状态', key: 'status', width: 100 },
  { title: '提交时间', key: 'createdAt', width: 180 },
];

const inquiries = ref([]);
const loading = ref(false);

function formatDate(date: string) {
  if (!date) return '';
  return new Date(date).toLocaleString('zh-CN');
}

onMounted(async () => {
  loading.value = true;
  try {
    const res = await api.get('/admin/inquiries');
    inquiries.value = res.data;
  } finally {
    loading.value = false;
  }
});
</script>
```

- [ ] **Step 2: Create RepairList.vue**

`E:/xs-web-last/xs-web-admin/src/pages/RepairList.vue`:

```vue
<template>
  <div>
    <h2 class="text-xl font-bold mb-4">报修记录</h2>
    <a-table :columns="columns" :data-source="repairs" :loading="loading" row-key="id" size="middle">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'createdAt'">
          {{ formatDate(record.createdAt) }}
        </template>
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === 'pending' ? 'orange' : 'green'">
            {{ record.status === 'pending' ? '待处理' : '已处理' }}
          </a-tag>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import api from '../../api';

const columns = [
  { title: '联系人', dataIndex: 'name', key: 'name' },
  { title: '电话', dataIndex: 'phone', key: 'phone' },
  { title: '设备型号', dataIndex: 'deviceModel', key: 'deviceModel' },
  { title: '故障描述', dataIndex: 'description', key: 'description', ellipsis: true },
  { title: '状态', key: 'status', width: 100 },
  { title: '提交时间', key: 'createdAt', width: 180 },
];

const repairs = ref([]);
const loading = ref(false);

function formatDate(date: string) {
  if (!date) return '';
  return new Date(date).toLocaleString('zh-CN');
}

onMounted(async () => {
  loading.value = true;
  try {
    const res = await api.get('/admin/repairs');
    repairs.value = res.data;
  } finally {
    loading.value = false;
  }
});
</script>
```

- [ ] **Step 3: Commit**

```bash
cd E:/xs-web-last
git add xs-web-admin/src/pages/InquiryList.vue
git add xs-web-admin/src/pages/RepairList.vue
git commit -m "feat(admin): add Inquiry and Repair list pages"
```

---

## Phase 13: Build Verification

### Task 13.1: Verify backend compiles and frontend builds

- [ ] **Step 1: Verify backend compiles**

Run: `cd E:/xs-web-last/xs-web-backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 2: Verify frontend builds**

Run: `cd E:/xs-web-last/xs-web-admin && npm run build`
Expected: Build succeeds, dist/ folder created

- [ ] **Step 3: Commit any final changes**

```bash
cd E:/xs-web-last
git add -A
git status
```
