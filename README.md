# HỆ THỐNG QUẢN LỶ TASK CÁ NHÂN
## Personal Task Manager - Clean Architecture Implementation

---

## 📋 MỤC LỤC
1. [Tổng quan](#tổng-quan)
2. [Kiến trúc hệ thống](#kiến-trúc-hệ-thống)
3. [Cấu trúc project](#cấu-trúc-project)
4. [Chi tiết các layer](#chi-tiết-các-layer)
5. [Hướng dẫn sử dụng](#hướng-dẫn-sử-dụng)
6. [Phân tích ưu nhược điểm](#phân-tích-ưu-nhược-điểm)
7. [Câu trả lời các câu hỏi vấn đáp](#câu-trả-lời-các-câu-hỏi-vấn-đáp)

---

## 1. TỔNG QUAN

Hệ thống quản lý task cá nhân được xây dựng theo **Clean Architecture** của Uncle Bob, tuân thủ nghiêm ngặt **Dependency Rule** và các nguyên tắc SOLID.

### Tính năng chính:
- ✅ Tạo task mới
- ✅ Cập nhật trạng thái task (TODO → DOING → DONE)
- ✅ Xem danh sách task theo trạng thái
- ✅ Xóa task
- ✅ Validation và business rules

### Business Rules được implement:
1. **Title không được rỗng** - Bắt buộc mọi task phải có tiêu đề
2. **Không cho phép chuyển từ DONE về TODO** - Task đã hoàn thành không thể quay lại
3. **Chỉ cho phép các trạng thái hợp lệ** - TODO, DOING, DONE

---

## 2. KIẾN TRÚC HỆ THỐNG

### 2.1 Sơ đồ Clean Architecture

```
┌──────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                    │
│  ┌──────────────────┐        ┌────────────────────┐     │
│  │  ConsoleApp      │───────>│ TaskController     │     │
│  │  (UI)            │        │ (Thin Controller)  │     │
│  └──────────────────┘        └────────────────────┘     │
│                                       │                   │
│                                       ▼                   │
├──────────────────────────────────────────────────────────┤
│                   APPLICATION LAYER                      │
│  ┌─────────────────────────────────────────────────┐    │
│  │              USE CASES                          │    │
│  │  • CreateTask                                   │    │
│  │  • UpdateTaskStatus                             │    │
│  │  • GetTasksByStatus                             │    │
│  │  • DeleteTask                                   │    │
│  └─────────────────────────────────────────────────┘    │
│                         │                                │
│                         ▼                                │
│  ┌─────────────────────────────────────────────────┐    │
│  │         PORTS (Interfaces)                      │    │
│  │  • TaskRepository                               │    │
│  └─────────────────────────────────────────────────┘    │
│                                                          │
├──────────────────────────────────────────────────────────┤
│                     DOMAIN LAYER                         │
│  ┌─────────────────────────────────────────────────┐    │
│  │  ENTITIES          │    VALUE OBJECTS           │    │
│  │  • Task            │    • TaskId               │    │
│  │                    │    • TaskStatus           │    │
│  └─────────────────────────────────────────────────┘    │
│                                                          │
├──────────────────────────────────────────────────────────┤
│                 INFRASTRUCTURE LAYER                     │
│  ┌─────────────────────────────────────────────────┐    │
│  │         IMPLEMENTATIONS                         │    │
│  │  • InMemoryTaskRepository                       │    │
│  │  (Có thể thay bằng DB, File, etc.)             │    │
│  └─────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────┘
```

### 2.2 Dependency Rule

```
Presentation ──────> Application ──────> Domain
                          ▲
Infrastructure ───────────┘
```

**Nguyên tắc quan trọng:**
- Các layer bên ngoài phụ thuộc vào layer bên trong
- Domain Layer không phụ thuộc vào bất kỳ layer nào
- Application Layer chỉ phụ thuộc Domain
- Infrastructure implement interface từ Application

---

## 3. CẤU TRÚC PROJECT

```
TaskManagement/
├── src/
│   └── main/
│       └── java/
│           └── vn/uit/cleanarchitecture/
│               ├── domain/                        # DOMAIN LAYER
│               │   ├── entities/
│               │   │   └── Task.java             # Entity thuần, không annotation
│               │   └── valueobjects/
│               │       ├── TaskId.java           # Value Object bất biến
│               │       └── TaskStatus.java       # Enum với business rule
│               │
│               ├── application/                   # APPLICATION LAYER
│               │   ├── usecases/
│               │   │   ├── CreateTask.java       # Use case tạo task
│               │   │   ├── UpdateTaskStatus.java # Use case cập nhật
│               │   │   ├── GetTasksByStatus.java # Use case truy vấn
│               │   │   └── DeleteTask.java       # Use case xóa
│               │   ├── ports/
│               │   │   └── TaskRepository.java   # Interface repository
│               │   └── dto/
│               │       ├── CreateTaskRequest.java
│               │       ├── UpdateTaskStatusRequest.java
│               │       └── TaskResponse.java
│               │
│               ├── infrastructure/                # INFRASTRUCTURE LAYER
│               │   └── repositories/
│               │       └── InMemoryTaskRepository.java
│               │
│               ├── presentation/                  # PRESENTATION LAYER
│               │   ├── controllers/
│               │   │   └── TaskController.java   # Controller mỏng
│               │   ├── console/
│               │   │   └── ConsoleApp.java       # Console UI
│               │   └── dto/
│               │       ├── HttpCreateTaskRequest.java
│               │       └── HttpUpdateTaskStatusRequest.java
│               │
│               ├── Main.java                     # Entry point & DI config
│        
│
└── pom.xml
```

---

## 4. CHI TIẾT CÁC LAYER

### 4.1 Domain Layer (Business Core)

#### Task Entity
```java
public class Task {
    private final TaskId id;
    private String title;
    private String description;
    private TaskStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Business Rules enforced
    public void updateStatus(TaskStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException("Cannot transition...");
        }
        this.status = newStatus;
    }
}
```

**Đặc điểm:**
- ✅ Không có annotation framework (@Entity, @Table, etc.)
- ✅ Business rules nằm trong entity
- ✅ Immutable ID
- ✅ Factory methods thay vì constructor public

#### Value Objects
- **TaskId**: UUID, bất biến, tự validate
- **TaskStatus**: Enum với method `canTransitionTo()` implement business rule

### 4.2 Application Layer (Use Cases)

#### CreateTask Use Case
```java
public class CreateTask {
    private final TaskRepository taskRepository;
    
    public TaskResponse execute(CreateTaskRequest request) {
        Task task = Task.create(request.getTitle(), request.getDescription());
        taskRepository.save(task);
        return TaskResponse.fromDomain(task);
    }
}
```

**Đặc điểm:**
- ✅ Single Responsibility - mỗi use case 1 nhiệm vụ
- ✅ Không phụ thuộc framework, DB, HTTP
- ✅ Chỉ depend vào Domain và Port (interface)
- ✅ DTO mapping tách biệt domain entity

#### Repository Port (Interface)
```java
public interface TaskRepository {
    void save(Task task);
    Optional<Task> findById(TaskId id);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findAll();
    void delete(TaskId id);
    boolean exists(TaskId id);
}
```

### 4.3 Infrastructure Layer

#### InMemoryTaskRepository
```java
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<TaskId, Task> storage = new ConcurrentHashMap<>();
    
    @Override
    public void save(Task task) {
        storage.put(task.getId(), task);
    }
    // ... implementations
}
```

**Đặc điểm:**
- ✅ Implement interface từ Application
- ✅ Dependency đảo ngược (Dependency Inversion)
- ✅ Dễ thay đổi (In-memory → DB → File) không ảnh hưởng business logic

### 4.4 Presentation Layer

#### TaskController
```java
public class TaskController {
    private final CreateTask createTask;
    private final UpdateTaskStatus updateTaskStatus;
    // ...
    
    public TaskResponse createTask(HttpCreateTaskRequest httpRequest) {
        CreateTaskRequest request = new CreateTaskRequest(
            httpRequest.getTitle(), httpRequest.getDescription()
        );
        return createTask.execute(request);
    }
}
```

**Đặc điểm:**
- ✅ Thin controller - KHÔNG có business logic
- ✅ Chỉ làm: nhận request → map DTO → gọi use case → trả response
- ✅ Dependency Injection qua constructor

---

## 5. HƯỚNG DẪN SỬ DỤNG

### 5.1 Compile Project

```bash
# Sử dụng javac
javac -d target/classes -sourcepath src/main/java src/main/java/vn/uit/cleanarchitecture/Main.java

# Hoặc sử dụng Maven (nếu có)
mvn clean compile
```

### 5.2 Chạy Console Application

```bash
java -cp target/classes vn.uit.cleanarchitecture.Main
```

### 5.3 Chạy Demo (Test tự động)

```bash
javac -d target/classes -sourcepath src/main/java src/main/java/vn/uit/cleanarchitecture/Demo.java
java -cp target/classes vn.uit.cleanarchitecture.Demo
```

### 5.4 Sử dụng Console App

Menu có các tùy chọn:
1. **Create New Task** - Tạo task mới
2. **Update Task Status** - Cập nhật trạng thái
3. **View Tasks by Status** - Xem theo trạng thái (TODO/DOING/DONE)
4. **View All Tasks** - Xem tất cả tasks
5. **Delete Task** - Xóa task
0. **Exit** - Thoát

---

## 6. PHÂN TÍCH ƯU NHƯỢC ĐIỂM

### 6.1 Ưu điểm Clean Architecture

#### ✅ 1. Testability (Dễ test)
- **Domain Layer**: Test thuần túy business logic, không cần mock framework
- **Use Cases**: Test với mock repository, không cần database thật
- **Infrastructure**: Test riêng biệt implementation

```java
// Example: Test use case dễ dàng
@Test
public void testCreateTask() {
    TaskRepository mockRepo = mock(TaskRepository.class);
    CreateTask useCase = new CreateTask(mockRepo);
    
    TaskResponse result = useCase.execute(
        new CreateTaskRequest("Test", "Description")
    );
    
    verify(mockRepo).save(any(Task.class));
    assertEquals("Test", result.getTitle());
}
```

#### ✅ 2. Independence (Độc lập framework)
- Không bị "khóa chết" vào framework cụ thể
- Có thể thay đổi framework mà không ảnh hưởng business logic
- Domain layer hoàn toàn pure Java

#### ✅ 3. Maintainability (Dễ bảo trì)
- Mỗi layer có trách nhiệm rõ ràng
- Thay đổi UI không ảnh hưởng business logic
- Thay đổi database không ảnh hưởng use cases

#### ✅ 4. Scalability (Dễ mở rộng)
- Thêm use case mới không ảnh hưởng code cũ
- Thêm repository implementation mới (SQL, NoSQL, File)
- Thêm presentation layer mới (REST API, GraphQL, gRPC)

**Ví dụ mở rộng:**
```
Current: Console App
Add: REST API Controller (cùng dùng TaskController)
Add: GraphQL Endpoint (cùng dùng Use Cases)
Add: gRPC Service (cùng dùng Domain)
```

#### ✅ 5. Business Logic Protection
- Business rules được bảo vệ trong Domain
- Không thể bypass validation từ presentation layer
- Single source of truth cho business logic

### 6.2 Nhược điểm Clean Architecture

#### ❌ 1. Complexity (Phức tạp)
- **Nhiều layer**: 4 layers vs 3 layers (MVC)
- **Nhiều class**: Entity, DTO, Request, Response
- **Learning curve**: Cần thời gian để hiểu và áp dụng đúng

**So sánh:**
```
Clean Architecture:
Task.java (Entity)
TaskResponse.java (Application DTO)
HttpCreateTaskRequest.java (Presentation DTO)
CreateTaskRequest.java (Application Request)
= 4 files cho 1 concept

MVC:
Task.java (Model)
= 1 file
```

#### ❌ 2. Boilerplate Code
- Nhiều code mapping giữa các layer
- DTOs cho mỗi layer
- Interfaces và implementations

#### ❌ 3. Over-engineering cho dự án nhỏ
- Không cần thiết cho CRUD đơn giản
- Tốn thời gian setup ban đầu
- Có thể làm chậm development ở giai đoạn đầu

#### ❌ 4. Performance Overhead (nhỏ)
- Nhiều layer mapping
- Nhiều object creation
- (Nhưng thường không đáng kể trong thực tế)

### 6.3 Khi nào nên dùng Clean Architecture?

#### ✅ Nên dùng khi:
- Dự án lớn, phức tạp, sống lâu (5-10 năm)
- Team đông, nhiều developers
- Business logic phức tạp, thay đổi thường xuyên
- Cần test coverage cao
- Muốn tách biệt business logic khỏi framework

#### ❌ Không nên dùng khi:
- Dự án nhỏ, CRUD đơn giản
- Prototype, MVP nhanh
- Team nhỏ (1-2 người), deadline gấp
- Business logic đơn giản, ít thay đổi

---

## 7. CÂU TRẢ LỜI CÁC CÂU HỎI VẤN ĐÁP

### Câu 1: Nếu đổi DB, layer nào thay đổi?

**Trả lời:** Chỉ thay đổi **Infrastructure Layer**

**Giải thích chi tiết:**
```java
// HIỆN TẠI: InMemoryTaskRepository
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<TaskId, Task> storage = new ConcurrentHashMap<>();
    // ...
}

// ĐỔI SANG: DatabaseTaskRepository
public class DatabaseTaskRepository implements TaskRepository {
    private final Connection connection;
    
    @Override
    public void save(Task task) {
        String sql = "INSERT INTO tasks ...";
        // JDBC code
    }
}

// ĐỔI SANG: MongoTaskRepository  
public class MongoTaskRepository implements TaskRepository {
    private final MongoCollection<Document> collection;
    
    @Override
    public void save(Task task) {
        Document doc = new Document("id", task.getId().getValue());
        collection.insertOne(doc);
    }
}
```

**Chỉ cần thay đổi trong Main.java:**
```java
// Thay đổi DẠY DUY NHẤT
TaskRepository taskRepository = new DatabaseTaskRepository(); // Hoặc MongoTaskRepository
```

**Không cần thay đổi:**
- ✅ Domain (Task, TaskId, TaskStatus) - vẫn nguyên
- ✅ Application (Use Cases, DTOs) - vẫn nguyên
- ✅ Presentation (Controllers, ConsoleApp) - vẫn nguyên

### Câu 2: Vì sao Entity không nên chứa @Entity?

**Trả lời:** Vì annotation tạo ra **dependency vào framework**, vi phạm Clean Architecture

**Giải thích chi tiết:**

#### ❌ SAI - Entity có annotation:
```java
@Entity
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    // Business logic BỊ RÀNG BUỘC bởi JPA
}
```

**Vấn đề:**
1. **Coupling với framework**: Entity phụ thuộc vào JPA/Hibernate
2. **Khó test**: Cần JPA environment để test
3. **Vi phạm Dependency Rule**: Domain phụ thuộc Infrastructure
4. **Giới hạn thiết kế**: Phải follow JPA rules (public constructor, etc.)

#### ✅ ĐÚNG - Entity thuần:
```java
public class Task {
    private final TaskId id;
    private String title;
    
    // Pure business logic, no framework dependency
    public void updateStatus(TaskStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException("...");
        }
    }
}
```

**Lợi ích:**
1. **Framework independent**: Không phụ thuộc JPA, Hibernate, etc.
2. **Dễ test**: Pure Java object
3. **Tuân thủ Clean Architecture**: Domain không biết Infrastructure
4. **Linh hoạt**: Tự do thiết kế theo business needs

**Giải pháp:** Dùng **Mapper** trong Infrastructure layer:
```java
// Infrastructure layer
public class TaskJpaMapper {
    public TaskJpaEntity toJpaEntity(Task domain) {
        TaskJpaEntity jpa = new TaskJpaEntity();
        jpa.setId(domain.getId().getValue());
        jpa.setTitle(domain.getTitle());
        return jpa;
    }
    
    public Task toDomain(TaskJpaEntity jpa) {
        return Task.reconstruct(
            TaskId.of(jpa.getId()),
            jpa.getTitle(),
            // ...
        );
    }
}
```

### Câu 3: Validation nên nằm ở đâu?

**Trả lời:** Tùy loại validation

#### 1. Business Validation → **Domain Layer**
```java
// Domain Entity
public class Task {
    private static void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }
    }
    
    public void updateStatus(TaskStatus newStatus) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException("Cannot transition from DONE to TODO");
        }
    }
}
```

**Lý do:** Đây là business rule, phải enforce ở mọi nơi

#### 2. Input Validation → **Application Layer** (Use Case)
```java
// Use Case
public class CreateTask {
    public TaskResponse execute(CreateTaskRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        // Additional validation if needed
        Task task = Task.create(request.getTitle(), request.getDescription());
        // ...
    }
}
```

**Lý do:** Validate input trước khi vào domain

#### 3. Format Validation → **Presentation Layer**
```java
// Controller hoặc DTO
public class HttpCreateTaskRequest {
    @NotNull
    @Size(min = 1, max = 200)
    private String title;
    
    @Email
    private String assigneeEmail;
}
```

**Lý do:** Validate format HTTP request, JSON schema, etc.

**Tóm tắt:**
```
Presentation: Format validation (JSON, HTTP)
      ↓
Application: Input validation (null check, DTO validation)
      ↓
Domain: Business validation (business rules)
```

### Câu 4: So sánh Clean Architecture và MVC

#### Bảng so sánh:

| Tiêu chí | Clean Architecture | MVC |
|----------|-------------------|-----|
| **Số layer** | 4 (Domain, Application, Infrastructure, Presentation) | 3 (Model, View, Controller) |
| **Dependency Rule** | Nghiêm ngặt, từ ngoài vào trong | Linh hoạt, có thể vi phạm |
| **Business Logic** | Domain Layer (protected) | Model (thường lẫn với data access) |
| **Testability** | Rất cao (mỗi layer độc lập) | Trung bình |
| **Complexity** | Cao hơn | Đơn giản hơn |
| **Framework Independence** | Có | Không (thường tight coupling) |
| **Use Cases** | Explicit (mỗi use case 1 class) | Implicit (trong Controller) |
| **Phù hợp** | Dự án lớn, phức tạp | Dự án nhỏ, CRUD đơn giản |

#### Chi tiết so sánh:

**MVC Traditional:**
```
View (JSP) → Controller (Servlet) → Model (Entity + DAO)
                                        ↓
                                    Database
```

**Vấn đề MVC:**
- Controller thường chứa business logic
- Model lẫn lộn entity và data access
- Khó test vì tight coupling với database
- Framework dependency ở mọi nơi

**Clean Architecture:**
```
Presentation → Application (Use Cases) → Domain (Pure Business Logic)
                     ↑
              Infrastructure
```

**Ưu điểm Clean Architecture so với MVC:**
1. **Business Logic được bảo vệ** trong Domain
2. **Use Cases rõ ràng**, dễ hiểu intent của hệ thống
3. **Dễ test** từng layer độc lập
4. **Framework independent** - không bị khóa vào Spring, Hibernate, etc.
5. **Dễ mở rộng** - thêm feature không ảnh hưởng code cũ

**Khi nào dùng cái nào:**
- **MVC**: CRUD app, admin panel, prototype nhanh
- **Clean Architecture**: Enterprise app, domain phức tạp, long-term project
---

## AUTHOR
**Project:** Personal Task Manager - Clean Architecture Implementation  
**Purpose:** Educational - Clean Architecture Practice  
**Date:** December 2025


