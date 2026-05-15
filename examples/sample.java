package com.example.demo;

import java.io.*;
import java.sql.*;
import java.util.*;

// 问题1: 类缺少 Javadoc 注释

public class UserService {

    // 问题2: 硬编码密码
    private static final String DB_PASSWORD = "password123";

    // 问题3: 全局可变状态
    public static int requestCount = 0;

    // 问题4: 字段缺少注释
    private Connection connection;

    // 问题5: 方法缺少 Javadoc 注释
    // 问题6: 未声明抛出的异常
    public User getUser(Long id) {
        try {
            // 问题7: 未检查连接是否为 null
            // 问题8: SQL 注入风险
            String query = "SELECT * FROM users WHERE id = " + id;
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            // 问题9: 未检查结果集是否有数据
            rs.next();
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setName(rs.getString("name"));
            user.setEmail(rs.getString("email"));

            // 问题10: 未关闭资源
            // rs.close(), stmt.close() 缺失

            return user;
        } catch (Exception e) {
            // 问题11: 空的 catch 块，吞掉了异常
            return null;
        }
    }

    // 问题12: 方法命名不规范（应该是 getUserByEmail）
    public User get_user_by_email(String email) throws SQLException {
        // 问题13: SQL 注入风险
        String query = "SELECT * FROM users WHERE email = '" + email + "'";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(query);

        if (rs.next()) {
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setName(rs.getString("name"));
            user.setEmail(rs.getString("email"));
            return user;
        }

        // 问题14: 返回 null 而不是 Optional
        return null;
    }

    // 问题15: 未使用 try-with-resources
    public String readFile(String path) {
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(path));
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
            return content.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } finally {
            // 问题16: 关闭资源时未处理异常
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                // 忽略异常
            }
        }
    }

    // 问题17: 可能除零
    public int average(List<Integer> numbers) {
        int sum = 0;
        for (int num : numbers) {
            sum += num;
        }
        return sum / numbers.size(); // 如果 numbers 为空会抛出异常
    }

    // 问题18: 数组越界风险
    public String getFirstElement(String[] items) {
        return items[0]; // 如果 items 为空会抛出异常
    }

    // 问题19: 线程不安全
    public class Counter {
        private int count = 0;

        public void increment() {
            count++; // 多线程访问会有数据竞争
        }

        public int getCount() {
            return count;
        }
    }

    // 问题20: 未检查参数是否为 null
    public void processUser(User user) {
        // 问题21: 直接使用可能为 null 的对象
        String name = user.getName();
        System.out.println(name.toUpperCase()); // name 可能为 null
    }

    // 问题22: 字符串比较错误
    public boolean isActive(String status) {
        // 问题23: 应该使用 equals 而不是 ==
        if (status == "ACTIVE") {
            return true;
        }
        return false;
    }

    // 问题24: 循环中字符串拼接性能问题
    public String concatStrings(List<String> items) {
        String result = "";
        for (String item : items) {
            result += item + ","; // 应该使用 StringBuilder
        }
        return result;
    }

    // 问题25: 使用原始类型而不是泛型
    public List getUsers() {
        List users = new ArrayList(); // 应该使用 List<User>
        // ...
        return users;
    }

    // 问题26: 捕获通用异常
    public void saveUser(User user) {
        try {
            // 保存用户
        } catch (Exception e) { // 应该捕获具体的异常类型
            e.printStackTrace();
        }
    }

    // 问题27: 资源泄漏
    public void writeToFile(String content, String path) throws IOException {
        FileWriter writer = new FileWriter(path);
        writer.write(content);
        // 问题28: 未关闭 writer
    }

    // 问题29: 不必要的装箱拆箱
    public Integer calculate(Integer a, Integer b) {
        return new Integer(a.intValue() + b.intValue()); // 应该直接使用 a + b
    }

    // 问题30: 浮点数比较
    public boolean areEqual(double a, double b) {
        return a == b; // 应该使用 epsilon 比较
    }

    // 问题31: 死锁风险
    private final Object lock1 = new Object();
    private final Object lock2 = new Object();

    public void method1() {
        synchronized (lock1) {
            synchronized (lock2) {
                // 操作
            }
        }
    }

    public void method2() {
        synchronized (lock2) { // 锁的顺序不一致，可能死锁
            synchronized (lock1) {
                // 操作
            }
        }
    }
}

// 问题32: 类缺少访问修饰符
class User {
    // 问题33: 字段应该是私有的
    public Long id;
    public String name;
    public String email;

    // 问题34: 缺少 getter 和 setter

    // 问题35: 未重写 equals 和 hashCode
}
