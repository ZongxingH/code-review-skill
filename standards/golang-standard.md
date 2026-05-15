# Golang 代码规范

## 命名规范

### 包名（Package Names）
- 使用小写字母，不使用下划线或驼峰命名
- 简短且有意义，通常是单个单词
- 避免使用泛化的名称如 `util`、`common`、`base`
- 示例：`http`、`json`、`strings`

### 变量名（Variable Names）
- 使用驼峰命名法（camelCase）
- 局部变量名应简短，作用域越小名字越短
- 全局变量和导出变量使用完整的描述性名称
- 缩写词保持一致的大小写（如 `URL`、`HTTP`、`ID`）
- 示例：
  - 好：`userID`、`httpClient`、`maxRetries`
  - 差：`user_id`、`HttpClient`、`max_retries`

### 函数名（Function Names）
- 使用驼峰命名法
- 导出函数首字母大写，私有函数首字母小写
- 函数名应该是动词或动词短语
- 示例：
  - 导出：`GetUser`、`CreateOrder`、`ValidateInput`
  - 私有：`parseConfig`、`handleError`、`validateEmail`

### 常量名（Constant Names）
- 使用驼峰命名法，导出常量首字母大写
- 不使用全大写加下划线的方式
- 示例：
  - 好：`MaxConnections`、`DefaultTimeout`
  - 差：`MAX_CONNECTIONS`、`DEFAULT_TIMEOUT`

### 接口名（Interface Names）
- 单方法接口通常以 `-er` 结尾
- 示例：`Reader`、`Writer`、`Formatter`、`Handler`

### 结构体名（Struct Names）
- 使用驼峰命名法，导出结构体首字母大写
- 避免使用 `get`、`set` 等前缀
- 示例：`User`、`HTTPClient`、`DatabaseConfig`

## 代码格式

### 缩进和空格
- 使用 `gofmt` 或 `goimports` 格式化代码
- 使用 tab 进行缩进
- 运算符两侧添加空格
- 逗号后添加空格

### 行长度
- 建议每行不超过 100-120 个字符
- 过长的行应该合理换行

### 导入（Imports）
- 使用 `goimports` 自动管理导入
- 导入分组：标准库、第三方库、本地包
- 组之间用空行分隔
- 示例：
```go
import (
    "context"
    "fmt"
    "time"

    "github.com/gin-gonic/gin"
    "github.com/redis/go-redis/v9"

    "myproject/internal/config"
    "myproject/internal/models"
)
```

### 函数声明
- 函数参数过多时应该换行
- 返回值较多时使用命名返回值
- 示例：
```go
func CreateUser(
    ctx context.Context,
    name string,
    email string,
    age int,
) (*User, error) {
    // ...
}
```

### 代码块
- 左大括号不换行
- `if`、`for`、`switch` 等语句的大括号必须存在
- 示例：
```go
if err != nil {
    return err
}
```

## 注释规范

### 包注释
- 每个包都应该有包注释
- 包注释位于 package 语句之前
- 以 "Package <name>" 开头
- 示例：
```go
// Package http provides HTTP client and server implementations.
package http
```

### 函数注释
- 导出函数必须有注释
- 注释以函数名开头
- 描述函数的功能、参数和返回值
- 示例：
```go
// GetUser retrieves a user by ID from the database.
// It returns an error if the user is not found or if a database error occurs.
func GetUser(ctx context.Context, id int64) (*User, error) {
    // ...
}
```

### 结构体和接口注释
- 导出的类型必须有注释
- 注释以类型名开头
- 示例：
```go
// User represents a user in the system.
type User struct {
    ID    int64
    Name  string
    Email string
}

// UserRepository defines methods for user data access.
type UserRepository interface {
    GetByID(ctx context.Context, id int64) (*User, error)
    Create(ctx context.Context, user *User) error
}
```

### 行内注释
- 用于解释复杂的逻辑
- 不要注释显而易见的代码
- 注释应该解释"为什么"而不是"是什么"

## 错误处理

### 错误检查
- 必须检查所有可能返回错误的函数
- 不要使用 `_` 忽略错误，除非有充分理由
- 示例：
```go
// 好
data, err := os.ReadFile("config.json")
if err != nil {
    return fmt.Errorf("failed to read config: %w", err)
}

// 差
data, _ := os.ReadFile("config.json")
```

### 错误包装
- 使用 `fmt.Errorf` 和 `%w` 包装错误
- 提供足够的上下文信息
- 示例：
```go
if err := db.Save(user); err != nil {
    return fmt.Errorf("failed to save user %d: %w", user.ID, err)
}
```

### 错误返回
- 错误应该是函数的最后一个返回值
- 成功时返回 `nil` 错误
- 示例：
```go
func DoSomething() (result string, err error) {
    // ...
}
```

## 并发安全

### Goroutine 使用
- 避免 goroutine 泄漏，确保 goroutine 能够正常退出
- 使用 context 控制 goroutine 生命周期
- 示例：
```go
func worker(ctx context.Context) {
    for {
        select {
        case <-ctx.Done():
            return
        default:
            // do work
        }
    }
}
```

### 互斥锁
- 使用 `sync.Mutex` 或 `sync.RWMutex` 保护共享资源
- 锁的粒度要合适，避免持锁时间过长
- 使用 defer 确保锁被释放

### Channel 使用
- 明确 channel 的所有权和关闭责任
- 发送方负责关闭 channel
- 不要向已关闭的 channel 发送数据

## 资源管理

### defer 语句
- 使用 defer 关闭资源（文件、连接等）
- defer 语句应该紧跟在资源获取之后
- 示例：
```go
file, err := os.Open("data.txt")
if err != nil {
    return err
}
defer file.Close()
```

### Context 使用
- 长时间运行的操作应该接受 context 参数
- context 应该是函数的第一个参数
- 不要在结构体中存储 context
- 示例：
```go
func FetchData(ctx context.Context, url string) ([]byte, error) {
    req, err := http.NewRequestWithContext(ctx, "GET", url, nil)
    // ...
}
```

## 代码组织

### 文件组织
- 相关的类型和函数放在同一个文件中
- 文件名使用小写和下划线
- 测试文件以 `_test.go` 结尾

### 包组织
- 按功能而不是类型组织包
- 避免循环依赖
- 包的依赖应该是单向的

### 代码顺序
- 常量、变量、类型、函数的顺序
- 导出的声明在前，私有的在后
- 相关的代码放在一起

## 性能考虑

### 字符串拼接
- 大量字符串拼接使用 `strings.Builder`
- 避免在循环中使用 `+` 拼接字符串

### 切片预分配
- 已知大小时预分配切片容量
- 示例：`make([]int, 0, expectedSize)`

### 避免不必要的分配
- 重用对象，使用 `sync.Pool`
- 避免在热路径中创建大量临时对象

## 测试规范

### 测试函数命名
- 测试函数以 `Test` 开头
- 基准测试以 `Benchmark` 开头
- 示例测试以 `Example` 开头

### 表驱动测试
- 使用表驱动测试处理多个测试案例
- 示例：
```go
func TestAdd(t *testing.T) {
    tests := []struct {
        name string
        a, b int
        want int
    }{
        {"positive", 1, 2, 3},
        {"negative", -1, -2, -3},
        {"zero", 0, 0, 0},
    }

    for _, tt := range tests {
        t.Run(tt.name, func(t *testing.T) {
            got := Add(tt.a, tt.b)
            if got != tt.want {
                t.Errorf("Add(%d, %d) = %d, want %d", tt.a, tt.b, got, tt.want)
            }
        })
    }
}
```

## 其他最佳实践

### 接口设计
- 接口应该小而专注
- 接受接口，返回具体类型
- 在使用方定义接口，而不是实现方

### 零值可用
- 设计类型时考虑零值的可用性
- 零值应该是有意义且安全的

### 避免全局变量
- 尽量避免使用全局变量
- 使用依赖注入传递依赖

### 使用标准库
- 优先使用标准库
- 引入第三方库前要慎重考虑
