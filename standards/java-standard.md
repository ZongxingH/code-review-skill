# Java 代码规范

## 命名规范

### 包名（Package Names）
- 全部小写字母
- 使用反向域名命名
- 避免使用下划线
- 示例：`com.company.project.module`

### 类名（Class Names）
- 使用大驼峰命名法（PascalCase）
- 名词或名词短语
- 避免使用缩写，除非是广为人知的缩写
- 示例：
  - 好：`UserService`、`OrderController`、`DatabaseConnection`
  - 差：`userservice`、`Orderctrl`、`DBConn`

### 接口名（Interface Names）
- 使用大驼峰命名法
- 通常是形容词或名词
- 不要使用 `I` 前缀
- 示例：
  - 好：`Serializable`、`Comparable`、`UserRepository`
  - 差：`IUserRepository`、`ISerializable`

### 方法名（Method Names）
- 使用小驼峰命名法（camelCase）
- 动词或动词短语
- 示例：
  - 好：`getUserById`、`calculateTotal`、`isValid`
  - 差：`GetUserById`、`calculate_total`、`valid`

### 变量名（Variable Names）
- 使用小驼峰命名法
- 有意义的名称，避免单字母变量（除了循环计数器）
- 布尔变量使用 `is`、`has`、`can` 等前缀
- 示例：
  - 好：`userId`、`maxRetryCount`、`isActive`、`hasPermission`
  - 差：`user_id`、`max_retry_count`、`active`

### 常量名（Constant Names）
- 全部大写字母
- 单词之间使用下划线分隔
- 示例：
  - 好：`MAX_SIZE`、`DEFAULT_TIMEOUT`、`API_BASE_URL`
  - 差：`maxSize`、`defaultTimeout`、`apiBaseUrl`

### 枚举类型（Enum Types）
- 枚举类名使用大驼峰命名法
- 枚举值全部大写，使用下划线分隔
- 示例：
```java
public enum OrderStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    CANCELLED
}
```

## 代码格式

### 缩进和空格
- 使用 4 个空格进行缩进，不使用 tab
- 运算符两侧添加空格
- 逗号后添加空格
- 关键字后添加空格（如 `if`、`for`、`while`）

### 行长度
- 每行不超过 120 个字符
- 过长的行应该合理换行

### 大括号
- 左大括号不换行（K&R 风格）
- 右大括号单独一行
- 即使只有一行代码也要使用大括号
- 示例：
```java
// 好
if (condition) {
    doSomething();
}

// 差
if (condition)
    doSomething();
```

### 导入（Imports）
- 不使用通配符导入（`import java.util.*`）
- 导入分组：
  1. Java 标准库
  2. 第三方库
  3. 本地包
- 组之间用空行分隔
- 按字母顺序排序
- 示例：
```java
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.company.project.model.User;
import com.company.project.repository.UserRepository;
```

### 空行使用
- 类成员之间添加空行
- 方法之间添加空行
- 逻辑块之间添加空行提高可读性

### 方法声明
- 参数过多时应该换行，每个参数一行
- 示例：
```java
public User createUser(
        String name,
        String email,
        int age,
        String address,
        String phoneNumber) {
    // ...
}
```

## 注释规范

### 类注释
- 使用 Javadoc 格式
- 描述类的用途和职责
- 包含作者和创建日期（可选）
- 示例：
```java
/**
 * Service class for managing user operations.
 * Provides methods for creating, updating, and retrieving users.
 *
 * @author John Doe
 * @since 1.0
 */
public class UserService {
    // ...
}
```

### 方法注释
- 公共方法必须有 Javadoc 注释
- 描述方法功能、参数、返回值和异常
- 示例：
```java
/**
 * Retrieves a user by their unique identifier.
 *
 * @param userId the unique identifier of the user
 * @return the User object if found
 * @throws UserNotFoundException if the user does not exist
 * @throws DatabaseException if a database error occurs
 */
public User getUserById(Long userId) throws UserNotFoundException, DatabaseException {
    // ...
}
```

### 字段注释
- 公共字段和重要的私有字段应该有注释
- 使用单行注释或 Javadoc
- 示例：
```java
/** Maximum number of retry attempts */
private static final int MAX_RETRIES = 3;

// Current connection pool size
private int poolSize;
```

### 行内注释
- 用于解释复杂的逻辑
- 不要注释显而易见的代码
- 注释应该解释"为什么"而不是"是什么"
- 示例：
```java
// 好：解释为什么
// Use a larger buffer size to reduce I/O operations
byte[] buffer = new byte[8192];

// 差：重复代码
// Create a new ArrayList
List<String> list = new ArrayList<>();
```

## 异常处理

### 异常捕获
- 不要捕获通用的 Exception，除非有充分理由
- 捕获具体的异常类型
- 不要忽略异常（空 catch 块）
- 示例：
```java
// 好
try {
    processData(data);
} catch (IOException e) {
    logger.error("Failed to process data", e);
    throw new DataProcessingException("Data processing failed", e);
}

// 差
try {
    processData(data);
} catch (Exception e) {
    // 忽略异常
}
```

### 异常抛出
- 使用有意义的异常类型
- 提供详细的错误信息
- 保留原始异常（使用异常链）
- 示例：
```java
if (user == null) {
    throw new UserNotFoundException("User not found with id: " + userId);
}
```

### 资源管理
- 使用 try-with-resources 自动关闭资源
- 示例：
```java
// 好
try (BufferedReader reader = new BufferedReader(new FileReader("file.txt"))) {
    String line = reader.readLine();
    // ...
} catch (IOException e) {
    logger.error("Failed to read file", e);
}

// 差
BufferedReader reader = null;
try {
    reader = new BufferedReader(new FileReader("file.txt"));
    String line = reader.readLine();
} finally {
    if (reader != null) {
        reader.close();
    }
}
```

## 类设计

### 单一职责原则
- 每个类应该只有一个职责
- 类名应该清晰地表达其职责

### 封装
- 字段应该是私有的
- 提供公共的 getter 和 setter 方法（如果需要）
- 不要暴露内部实现细节

### 继承和接口
- 优先使用组合而不是继承
- 面向接口编程
- 抽象类用于共享代码，接口用于定义契约

### 访问修饰符
- 使用最严格的访问级别
- 默认使用 private，只在必要时放宽
- 顺序：public → protected → package-private → private

## 方法设计

### 方法长度
- 方法应该简短且专注
- 建议不超过 50 行
- 复杂方法应该拆分成多个小方法

### 参数数量
- 方法参数不应超过 5 个
- 参数过多时考虑使用参数对象

### 返回值
- 避免返回 null，考虑使用 Optional
- 集合类型返回空集合而不是 null
- 示例：
```java
// 好
public Optional<User> findUserById(Long id) {
    // ...
}

public List<User> getAllUsers() {
    List<User> users = repository.findAll();
    return users != null ? users : Collections.emptyList();
}

// 差
public User findUserById(Long id) {
    // 可能返回 null
}
```

## 并发编程

### 线程安全
- 明确标注线程安全性
- 使用 `@ThreadSafe`、`@NotThreadSafe` 注解（如果使用 JSR-305）
- 使用同步机制保护共享状态

### 同步
- 使用 synchronized 关键字或 Lock 接口
- 同步块应该尽可能小
- 避免在同步块中调用外部方法
- 示例：
```java
private final Object lock = new Object();
private int counter = 0;

public void increment() {
    synchronized (lock) {
        counter++;
    }
}
```

### 并发工具
- 优先使用 java.util.concurrent 包中的工具
- 使用 ExecutorService 管理线程池
- 使用 CountDownLatch、CyclicBarrier 等同步工具

## 集合使用

### 接口类型
- 变量声明使用接口类型
- 示例：
```java
// 好
List<String> names = new ArrayList<>();
Map<String, Integer> scores = new HashMap<>();

// 差
ArrayList<String> names = new ArrayList<>();
HashMap<String, Integer> scores = new HashMap<>();
```

### 泛型
- 始终使用泛型，避免原始类型
- 示例：
```java
// 好
List<String> names = new ArrayList<>();

// 差
List names = new ArrayList();
```

### 不可变集合
- 考虑使用不可变集合提高安全性
- 使用 Collections.unmodifiableList() 或 List.of()

## 字符串处理

### 字符串拼接
- 少量拼接使用 `+` 运算符
- 循环中拼接使用 StringBuilder
- 示例：
```java
// 好
StringBuilder sb = new StringBuilder();
for (String item : items) {
    sb.append(item).append(", ");
}
String result = sb.toString();

// 差
String result = "";
for (String item : items) {
    result += item + ", ";
}
```

### 字符串比较
- 使用 equals() 而不是 ==
- 常量放在前面避免 NullPointerException
- 示例：
```java
// 好
if ("ACTIVE".equals(status)) {
    // ...
}

// 差
if (status.equals("ACTIVE")) {
    // 如果 status 为 null 会抛出异常
}
```

## 空值处理

### Null 检查
- 在方法入口检查参数是否为 null
- 使用 Objects.requireNonNull()
- 示例：
```java
public void processUser(User user) {
    Objects.requireNonNull(user, "User cannot be null");
    // ...
}
```

### Optional 使用
- 使用 Optional 表示可能不存在的值
- 不要将 Optional 用作字段类型
- 不要将 Optional 用作方法参数
- 示例：
```java
public Optional<User> findUserByEmail(String email) {
    User user = repository.findByEmail(email);
    return Optional.ofNullable(user);
}

// 使用
findUserByEmail(email).ifPresent(user -> {
    // 处理用户
});
```

## 日志规范

### 日志级别
- ERROR: 错误信息，需要立即处理
- WARN: 警告信息，可能导致问题
- INFO: 重要的业务流程信息
- DEBUG: 调试信息
- TRACE: 详细的跟踪信息

### 日志内容
- 包含足够的上下文信息
- 不要记录敏感信息（密码、密钥等）
- 使用参数化日志避免字符串拼接
- 示例：
```java
// 好
logger.info("User {} logged in from IP {}", userId, ipAddress);
logger.error("Failed to process order {}", orderId, exception);

// 差
logger.info("User " + userId + " logged in from IP " + ipAddress);
```

## 测试规范

### 测试命名
- 测试类以 Test 结尾：`UserServiceTest`
- 测试方法描述测试场景：`shouldReturnUserWhenIdExists()`
- 使用 given-when-then 或 arrange-act-assert 模式

### 测试覆盖
- 单元测试覆盖核心业务逻辑
- 测试正常情况和异常情况
- 测试边界条件

### 测试独立性
- 测试之间不应该有依赖
- 每个测试应该可以独立运行
- 使用 @Before/@BeforeEach 设置测试环境

### 断言
- 使用有意义的断言消息
- 一个测试方法关注一个测试点
- 示例：
```java
@Test
public void shouldReturnUserWhenIdExists() {
    // Given
    Long userId = 1L;
    User expectedUser = new User(userId, "John Doe");
    when(repository.findById(userId)).thenReturn(Optional.of(expectedUser));

    // When
    User actualUser = userService.getUserById(userId);

    // Then
    assertNotNull(actualUser, "User should not be null");
    assertEquals(expectedUser.getId(), actualUser.getId());
    assertEquals(expectedUser.getName(), actualUser.getName());
}
```

## 性能考虑

### 对象创建
- 避免在循环中创建不必要的对象
- 重用对象，使用对象池

### 集合初始化
- 已知大小时指定初始容量
- 示例：`new ArrayList<>(expectedSize)`

### 字符串操作
- 避免频繁的字符串拼接
- 使用 StringBuilder 或 StringBuffer

### 数据库操作
- 使用批量操作减少数据库访问
- 使用连接池管理数据库连接
- 避免 N+1 查询问题

## 安全规范

### 输入验证
- 验证所有外部输入
- 使用白名单而不是黑名单
- 防止 SQL 注入、XSS 等攻击

### 敏感数据
- 不要在日志中记录敏感信息
- 不要硬编码密码和密钥
- 使用加密存储敏感数据

### 权限控制
- 实施最小权限原则
- 验证用户权限
- 使用安全的认证和授权机制

## 其他最佳实践

### 常量定义
- 避免魔法数字和字符串
- 使用常量或枚举
- 示例：
```java
// 好
private static final int MAX_RETRY_COUNT = 3;
private static final String STATUS_ACTIVE = "ACTIVE";

// 差
if (retryCount > 3) { ... }
if ("ACTIVE".equals(status)) { ... }
```

### 代码复用
- 遵循 DRY 原则（Don't Repeat Yourself）
- 提取公共代码到工具类或基类
- 使用设计模式解决常见问题

### 依赖注入
- 使用依赖注入而不是直接创建依赖
- 便于测试和维护
- 示例：
```java
// 好：使用构造器注入
@Service
public class UserService {
    private final UserRepository repository;

    @Autowired
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
}

// 差：直接创建依赖
public class UserService {
    private UserRepository repository = new UserRepositoryImpl();
}
```

### 不可变性
- 优先使用不可变对象
- 使用 final 关键字
- 不可变对象是线程安全的
- 示例：
```java
public final class User {
    private final Long id;
    private final String name;

    public User(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // 只提供 getter，不提供 setter
    public Long getId() { return id; }
    public String getName() { return name; }
}
```
