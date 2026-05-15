# 常见逻辑错误检查规则

本文档定义了代码审查中需要检查的常见逻辑错误。这些规则适用于所有编程语言。

## 1. 空指针/空引用错误

### 1.1 未检查空值就使用
**严重程度**: Critical

**描述**: 在使用对象、指针或引用之前，没有检查其是否为 null/nil。

**检查点**:
- 函数参数未进行空值检查
- 函数返回值可能为空但未检查
- 数组/切片/列表访问前未检查是否为空
- Map/字典查找后未检查结果

**示例**:
```go
// 错误：未检查 user 是否为 nil
func GetUserName(user *User) string {
    return user.Name  // 如果 user 为 nil 会 panic
}

// 正确：检查空值
func GetUserName(user *User) string {
    if user == nil {
        return ""
    }
    return user.Name
}
```

```java
// 错误：未检查返回值
User user = userRepository.findById(id);
String name = user.getName();  // user 可能为 null

// 正确：检查空值
User user = userRepository.findById(id);
if (user != null) {
    String name = user.getName();
}
```

## 2. 资源泄漏

### 2.1 未关闭文件句柄
**严重程度**: Critical

**描述**: 打开文件后未正确关闭，导致文件句柄泄漏。

**检查点**:
- 文件打开后是否有对应的关闭操作
- 是否使用 defer（Go）或 try-with-resources（Java）
- 异常情况下是否能保证资源被释放

**示例**:
```go
// 错误：未关闭文件
func ReadFile(path string) ([]byte, error) {
    file, err := os.Open(path)
    if err != nil {
        return nil, err
    }
    return io.ReadAll(file)  // 文件未关闭
}

// 正确：使用 defer 关闭
func ReadFile(path string) ([]byte, error) {
    file, err := os.Open(path)
    if err != nil {
        return nil, err
    }
    defer file.Close()
    return io.ReadAll(file)
}
```

### 2.2 未关闭数据库连接
**严重程度**: Critical

**描述**: 数据库连接、HTTP 连接等网络资源未正确关闭。

**检查点**:
- 数据库连接是否正确关闭
- HTTP 客户端响应体是否关闭
- 连接池是否正确管理

### 2.3 未释放锁
**严重程度**: Critical

**描述**: 获取锁后未释放，可能导致死锁。

**检查点**:
- 加锁后是否有对应的解锁操作
- 是否使用 defer 或 finally 确保锁被释放
- 异常情况下锁是否能被释放

## 3. 错误处理缺失

### 3.1 忽略错误返回值
**严重程度**: Critical

**描述**: 函数返回错误但未检查，可能导致程序在错误状态下继续执行。

**检查点**:
- 所有返回错误的函数调用是否检查了错误
- 是否使用 `_` 忽略错误（除非有充分理由）
- 错误是否被适当处理或传播

**示例**:
```go
// 错误：忽略错误
data, _ := os.ReadFile("config.json")
config := parseConfig(data)  // data 可能为空

// 正确：检查错误
data, err := os.ReadFile("config.json")
if err != nil {
    return fmt.Errorf("failed to read config: %w", err)
}
config := parseConfig(data)
```

### 3.2 空的 catch 块
**严重程度**: Warning

**描述**: 捕获异常但不做任何处理，隐藏了错误。

**检查点**:
- catch 块是否为空
- 是否至少记录了日志
- 是否应该重新抛出异常

## 4. 并发安全问题

### 4.1 数据竞争
**严重程度**: Critical

**描述**: 多个 goroutine/线程同时访问共享变量，且至少有一个是写操作，没有适当的同步。

**检查点**:
- 共享变量是否有适当的锁保护
- 是否使用了线程安全的数据结构
- 是否正确使用了原子操作

**示例**:
```go
// 错误：数据竞争
type Counter struct {
    count int
}

func (c *Counter) Increment() {
    c.count++  // 多个 goroutine 同时调用会有数据竞争
}

// 正确：使用互斥锁
type Counter struct {
    mu    sync.Mutex
    count int
}

func (c *Counter) Increment() {
    c.mu.Lock()
    defer c.mu.Unlock()
    c.count++
}
```

### 4.2 死锁风险
**严重程度**: Critical

**描述**: 多个锁的获取顺序不一致，可能导致死锁。

**检查点**:
- 是否存在嵌套锁
- 锁的获取顺序是否一致
- 是否有超时机制

### 4.3 Goroutine 泄漏
**严重程度**: Critical

**描述**: 启动的 goroutine 无法正常退出，导致资源泄漏。

**检查点**:
- goroutine 是否有退出条件
- 是否使用 context 控制生命周期
- channel 是否会被阻塞

**示例**:
```go
// 错误：goroutine 可能泄漏
func StartWorker() {
    go func() {
        for {
            // 没有退出条件，goroutine 永远不会结束
            doWork()
        }
    }()
}

// 正确：使用 context 控制
func StartWorker(ctx context.Context) {
    go func() {
        for {
            select {
            case <-ctx.Done():
                return
            default:
                doWork()
            }
        }
    }()
}
```

## 5. 数组/切片操作错误

### 5.1 数组越界
**严重程度**: Critical

**描述**: 访问数组/切片时索引超出范围。

**检查点**:
- 访问数组前是否检查索引范围
- 循环边界是否正确
- 切片操作是否会越界

**示例**:
```go
// 错误：可能越界
func GetFirst(items []string) string {
    return items[0]  // 如果 items 为空会 panic
}

// 正确：检查长度
func GetFirst(items []string) string {
    if len(items) == 0 {
        return ""
    }
    return items[0]
}
```

### 5.2 切片容量问题
**严重程度**: Warning

**描述**: 频繁的切片扩容导致性能问题。

**检查点**:
- 已知大小时是否预分配容量
- 是否在循环中频繁 append

## 6. 类型转换错误

### 6.1 不安全的类型断言
**严重程度**: Critical

**描述**: 类型断言失败会导致 panic。

**检查点**:
- 类型断言是否检查了 ok 返回值
- 是否使用了 type switch

**示例**:
```go
// 错误：不检查类型断言
func ProcessValue(v interface{}) {
    str := v.(string)  // 如果 v 不是 string 会 panic
    fmt.Println(str)
}

// 正确：检查类型断言
func ProcessValue(v interface{}) {
    str, ok := v.(string)
    if !ok {
        fmt.Println("not a string")
        return
    }
    fmt.Println(str)
}
```

### 6.2 数值类型转换溢出
**严重程度**: Warning

**描述**: 数值类型转换可能导致溢出或精度丢失。

**检查点**:
- 大类型转小类型是否检查范围
- 浮点数转整数是否考虑精度丢失

## 7. 逻辑错误

### 7.1 条件判断错误
**严重程度**: Warning

**描述**: 条件判断逻辑错误，如使用 `=` 而不是 `==`。

**检查点**:
- 比较运算符是否正确
- 逻辑运算符优先级是否正确
- 是否存在永真或永假的条件

### 7.2 循环条件错误
**严重程度**: Warning

**描述**: 循环条件设置不当，导致无限循环或提前退出。

**检查点**:
- 循环变量是否正确更新
- 循环条件是否会满足
- 是否存在死循环

**示例**:
```go
// 错误：死循环
for i := 0; i < 10; {
    fmt.Println(i)
    // 忘记更新 i，导致死循环
}

// 正确：正确更新循环变量
for i := 0; i < 10; i++ {
    fmt.Println(i)
}
```

### 7.3 除零错误
**严重程度**: Critical

**描述**: 除法或取模运算的除数可能为零。

**检查点**:
- 除法运算前是否检查除数
- 是否有可能出现除零的情况

**示例**:
```go
// 错误：可能除零
func Average(sum, count int) int {
    return sum / count  // count 可能为 0
}

// 正确：检查除数
func Average(sum, count int) int {
    if count == 0 {
        return 0
    }
    return sum / count
}
```

## 8. 安全漏洞

### 8.1 SQL 注入
**严重程度**: Critical

**描述**: 直接拼接 SQL 语句，存在 SQL 注入风险。

**检查点**:
- 是否使用参数化查询
- 是否直接拼接用户输入到 SQL 语句
- 是否使用 ORM 或查询构建器

**示例**:
```go
// 错误：SQL 注入风险
query := "SELECT * FROM users WHERE name = '" + userName + "'"
db.Query(query)

// 正确：使用参数化查询
query := "SELECT * FROM users WHERE name = ?"
db.Query(query, userName)
```

### 8.2 XSS 攻击
**严重程度**: Critical

**描述**: 未转义用户输入直接输出到 HTML，存在 XSS 风险。

**检查点**:
- 用户输入是否经过转义
- 是否使用了安全的模板引擎
- 是否设置了正确的 Content-Type

### 8.3 硬编码敏感信息
**严重程度**: Critical

**描述**: 密码、密钥等敏感信息硬编码在代码中。

**检查点**:
- 是否存在硬编码的密码
- 是否存在硬编码的 API 密钥
- 是否存在硬编码的数据库连接字符串

**示例**:
```go
// 错误：硬编码密码
const dbPassword = "mypassword123"

// 正确：从环境变量或配置文件读取
dbPassword := os.Getenv("DB_PASSWORD")
```

### 8.4 路径遍历
**严重程度**: Critical

**描述**: 未验证文件路径，可能导致访问任意文件。

**检查点**:
- 文件路径是否经过验证
- 是否检查了路径中的 `..`
- 是否限制了访问范围

## 9. 性能问题

### 9.1 循环中的重复计算
**严重程度**: Warning

**描述**: 在循环中重复计算不变的值。

**检查点**:
- 循环中是否有可以提取到外部的计算
- 是否缓存了重复的查询结果

**示例**:
```go
// 错误：重复计算
for i := 0; i < len(items); i++ {  // 每次都计算 len(items)
    process(items[i])
}

// 正确：提取到外部
n := len(items)
for i := 0; i < n; i++ {
    process(items[i])
}
```

### 9.2 字符串拼接性能问题
**严重程度**: Warning

**描述**: 在循环中使用 `+` 拼接字符串，性能低下。

**检查点**:
- 是否在循环中拼接字符串
- 是否使用了 StringBuilder/strings.Builder

### 9.3 不必要的对象创建
**严重程度**: Warning

**描述**: 在热路径中创建大量临时对象。

**检查点**:
- 是否可以重用对象
- 是否可以使用对象池

## 10. 其他常见错误

### 10.1 时区问题
**严重程度**: Warning

**描述**: 时间处理未考虑时区，可能导致错误。

**检查点**:
- 时间比较是否考虑时区
- 是否统一使用 UTC
- 时间格式化是否正确

### 10.2 浮点数比较
**严重程度**: Warning

**描述**: 直接比较浮点数相等，可能因精度问题导致错误。

**检查点**:
- 是否使用 epsilon 比较浮点数
- 是否考虑了精度问题

**示例**:
```go
// 错误：直接比较
if a == b {  // a, b 是 float64
    // ...
}

// 正确：使用 epsilon
const epsilon = 1e-9
if math.Abs(a - b) < epsilon {
    // ...
}
```

### 10.3 字符串编码问题
**严重程度**: Warning

**描述**: 未正确处理字符串编码，可能导致乱码。

**检查点**:
- 是否指定了正确的编码
- 是否处理了多字节字符
- 字符串长度计算是否正确（字节 vs 字符）

### 10.4 整数溢出
**严重程度**: Warning

**描述**: 整数运算可能溢出。

**检查点**:
- 大数运算是否检查溢出
- 是否使用了合适的数据类型
- 乘法运算前是否检查范围

### 10.5 Map 并发读写
**严重程度**: Critical

**描述**: 在 Go 中，普通 map 不是并发安全的。

**检查点**:
- map 是否被多个 goroutine 访问
- 是否使用了 sync.Map 或加锁保护
- 是否存在并发读写

### 10.6 defer 在循环中使用
**严重程度**: Warning

**描述**: 在循环中使用 defer 可能导致资源延迟释放。

**检查点**:
- 循环中是否使用了 defer
- 是否应该立即释放资源
- 是否应该使用匿名函数包装

**示例**:
```go
// 错误：defer 在循环中累积
for _, file := range files {
    f, _ := os.Open(file)
    defer f.Close()  // 所有文件都在函数结束时才关闭
    process(f)
}

// 正确：使用匿名函数
for _, file := range files {
    func() {
        f, _ := os.Open(file)
        defer f.Close()  // 每次循环结束时关闭
        process(f)
    }()
}
```

## 检查优先级

1. **Critical（严重）**: 必须修复，会导致程序崩溃、安全漏洞或数据损坏
2. **Warning（警告）**: 应该修复，可能导致问题或性能下降
3. **Suggestion（建议）**: 建议改进，提高代码质量和可维护性

## 使用说明

在代码审查时，应该：
1. 按照优先级检查问题
2. 对于 Critical 级别的问题，必须要求修复
3. 对于 Warning 级别的问题，建议修复
4. 对于 Suggestion 级别的问题，可以作为改进建议

审查报告中应该：
1. 明确标注问题的严重程度
2. 指出问题所在的具体位置（文件名和行号）
3. 说明问题的原因和可能的后果
4. 提供修复建议或示例代码
