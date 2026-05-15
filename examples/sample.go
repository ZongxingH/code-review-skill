package main

import (
	"database/sql"
	"fmt"
	"os"
)

// 问题1: 缺少包注释

// 问题2: 全局变量
var dbPassword = "password123" // 问题3: 硬编码密码

// User 结构体缺少注释
type User struct {
	ID    int64
	Name  string
	Email string
}

// 问题4: 函数缺少注释
func GetUser(id int64) *User {
	// 问题5: 未检查数据库连接错误
	db, _ := sql.Open("mysql", "user:"+dbPassword+"@/dbname")

	// 问题6: 未关闭数据库连接
	// defer db.Close() 缺失

	// 问题7: SQL 注入风险
	query := fmt.Sprintf("SELECT * FROM users WHERE id = %d", id)

	var user User
	// 问题8: 未检查查询错误
	row := db.QueryRow(query)
	row.Scan(&user.ID, &user.Name, &user.Email)

	return &user
}

// 问题9: 函数命名不规范（应该是 getUserByEmail）
func get_user_by_email(email string) *User {
	// 问题10: 重复的数据库连接代码
	db, _ := sql.Open("mysql", "user:"+dbPassword+"@/dbname")

	query := "SELECT * FROM users WHERE email = '" + email + "'" // 问题11: SQL 注入

	var user User
	row := db.QueryRow(query)
	row.Scan(&user.ID, &user.Name, &user.Email)

	return &user
}

// 问题12: 函数缺少错误返回值
func ReadConfig(path string) string {
	// 问题13: 未检查文件打开错误
	file, _ := os.Open(path)

	// 问题14: 未关闭文件

	data := make([]byte, 1024)
	// 问题15: 未检查读取错误
	n, _ := file.Read(data)

	return string(data[:n])
}

// 问题16: 可能除零
func Average(numbers []int) int {
	sum := 0
	for _, num := range numbers {
		sum += num
	}
	return sum / len(numbers) // 如果 numbers 为空会 panic
}

// 问题17: 数组越界风险
func GetFirstElement(items []string) string {
	return items[0] // 如果 items 为空会 panic
}

// 问题18: 数据竞争
type Counter struct {
	count int
}

func (c *Counter) Increment() {
	c.count++ // 多个 goroutine 同时调用会有数据竞争
}

// 问题19: goroutine 泄漏
func StartWorker() {
	go func() {
		for {
			// 问题20: 没有退出条件
			doWork()
		}
	}()
}

func doWork() {
	// 模拟工作
}

// 问题21: 不安全的类型断言
func ProcessValue(v interface{}) {
	str := v.(string) // 如果 v 不是 string 会 panic
	fmt.Println(str)
}

// 问题22: defer 在循环中使用
func ProcessFiles(files []string) {
	for _, file := range files {
		f, _ := os.Open(file)
		defer f.Close() // 所有文件都在函数结束时才关闭
		// 处理文件
	}
}

// 问题23: 循环中重复计算
func PrintItems(items []string) {
	for i := 0; i < len(items); i++ { // 每次都计算 len(items)
		fmt.Println(items[i])
	}
}

// 问题24: 字符串拼接性能问题
func ConcatStrings(items []string) string {
	result := ""
	for _, item := range items {
		result += item + "," // 循环中使用 + 拼接
	}
	return result
}

func main() {
	// 问题25: 未检查返回值
	user := GetUser(1)
	fmt.Println(user.Name) // user 可能为 nil

	// 问题26: 忽略错误
	config := ReadConfig("config.txt")
	fmt.Println(config)
}
