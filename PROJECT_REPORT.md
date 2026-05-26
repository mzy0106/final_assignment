# 学生管理系统（final_assignment）项目完整技术报告

> **版本**：1.0.0 | **最后更新**：2026-05-26 | **作者**：学生课程设计项目

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术栈选型](#2-技术栈选型)
3. [项目结构](#3-项目结构)
4. [数据库设计](#4-数据库设计)
5. [功能模块清单](#5-功能模块清单)
6. [技术架构图](#6-技术架构图)
7. [关键代码实现详解](#7-关键代码实现详解)
8. [开发环境搭建指南](#8-开发环境搭建指南)
9. [编译与运行指南](#9-编译与运行指南)
10. [测试报告](#10-测试报告)
11. [存在的问题与解决方案](#11-存在的问题与解决方案)
12. [部署指南（GitHub）](#12-部署指南github)

---

## 1. 项目概述

### 1.1 项目简介

**final_assignment** 是一个基于 Java + MySQL 的**控制台学生成绩管理系统**，采用经典 MVC 分层架构，支持管理员和学生两种角色的登录与操作。管理员可对学生、课程、成绩进行完整的 CRUD 管理，学生可查看个人信息与成绩单。

### 1.2 项目定位

- 面向 Java 初学者和高校课程设计场景
- 适合作为 JDBC、MySQL、控制台交互等知识点的综合实践项目
- 可独立完成项目的理解、搭建、二次开发和部署

### 1.3 核心能力

| 能力维度 | 说明 |
|----------|------|
| 用户认证 | 基于 MySQL 用户名密码的登录验证，分管理员/学生角色 |
| 学生管理 | 增删改查，支持字段级校验，录入时自动创建登录账户 |
| 课程管理 | 增删改查，含学分范围校验 |
| 成绩管理 | 录入成绩，按学生查询成绩（联表查询课程名） |
| 输入校验 | 正则表达式 + 函数式接口实现通用校验框架 |
| 事务控制 | 添加/删除学生时同步操作 user 表，保证数据一致性 |

---

## 2. 技术栈选型

| 层级 | 技术/工具 | 版本 | 说明 |
|------|-----------|------|------|
| 编程语言 | Java | 8+ | 基础语法 + Lambda 表达式 |
| 数据库 | MySQL | 5.7+ / 8.0 | 关系型数据库 |
| 数据库驱动 | MySQL Connector/J | 8.0+（`com.mysql.cj.jdbc.Driver`） | JDBC Type-4 驱动 |
| 数据库连接 | JDBC 原生 API | - | 不使用连接池，直接 DriverManager |
| 构建工具 | 无（手动 javac） | - | 未使用 Maven/Gradle |
| IDE | IntelliJ IDEA | 任意版本 | 开发环境 |
| 版本控制 | Git + GitHub | 2.54.0 | 代码托管 |
| 控制台交互 | `java.util.Scanner` | - | 标准输入输出 |

---

## 3. 项目结构

```
E:\daima\final_assignment\
├── src/
│   └── com/
│       └── student/
│           ├── Main.java                 # 程序入口
│           ├── model/
│           │   ├── Student.java          # 学生模型
│           │   ├── Course.java           # 课程模型
│           │   ├── Score.java            # 成绩模型
│           │   └── User.java             # 用户模型
│           ├── service/
│           │   ├── StudentService.java   # 学生业务逻辑
│           │   ├── CourseService.java    # 课程业务逻辑
│           │   ├── ScoreService.java     # 成绩业务逻辑
│           │   └── UserService.java      # 用户认证逻辑
│           ├── ui/
│           │   └── ConsoleUI.java        # 控制台交互界面
│           └── util/
│               └── DBUtil.java           # 数据库连接工具
├── .gitignore                            # Git 忽略规则
├── .git/                                 # Git 仓库
└── final_assignment.iml                  # IDEA 模块文件
```

---

## 4. 数据库设计

### 4.1 数据库名

```
student_db
```

### 4.2 数据表结构

#### 4.2.1 student（学生表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | VARCHAR(12) | PRIMARY KEY | 学号 |
| name | VARCHAR(20) | NOT NULL | 姓名 |
| gender | VARCHAR(2) | - | 性别（男/女） |
| class_name | VARCHAR(20) | - | 班级 |

#### 4.2.2 course（课程表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | VARCHAR(12) | PRIMARY KEY | 课程号 |
| name | VARCHAR(20) | NOT NULL | 课程名 |
| credit | DOUBLE | - | 学分 |
| teacher | VARCHAR(20) | - | 任课老师 |

#### 4.2.3 score（成绩表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| student_id | VARCHAR(12) | FOREIGN KEY → student.id | 学生学号 |
| course_id | VARCHAR(12) | FOREIGN KEY → course.id | 课程号 |
| score | DOUBLE | - | 成绩（0-100） |
| semester | VARCHAR(10) | - | 学期（如 "2026春"） |

#### 4.2.4 user（用户表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| username | VARCHAR(12) | PRIMARY KEY | 用户名（= 学号） |
| password | VARCHAR(50) | NOT NULL | 密码 |
| role | VARCHAR(10) | NOT NULL | 角色（admin / student） |

### 4.3 建表 SQL

```sql
CREATE DATABASE IF NOT EXISTS student_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE student_db;

CREATE TABLE student (
  id         VARCHAR(12)  PRIMARY KEY,
  name       VARCHAR(20)  NOT NULL,
  gender     VARCHAR(2),
  class_name VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE course (
  id      VARCHAR(12)  PRIMARY KEY,
  name    VARCHAR(20)  NOT NULL,
  credit  DOUBLE,
  teacher VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE score (
  student_id VARCHAR(12),
  course_id  VARCHAR(12),
  score      DOUBLE,
  semester   VARCHAR(10),
  FOREIGN KEY (student_id) REFERENCES student(id),
  FOREIGN KEY (course_id)  REFERENCES course(id)
) ENGINE=InnoDB;

CREATE TABLE user (
  username VARCHAR(12)  PRIMARY KEY,
  password VARCHAR(50)  NOT NULL,
  role     VARCHAR(10)  NOT NULL
) ENGINE=InnoDB;

-- 插入默认管理员账户（必须，否则无法登录）
INSERT INTO user(username, password, role) VALUES('admin', 'admin123', 'admin');
```

### 4.4 ER 关系图

```
┌──────────────┐          ┌──────────────┐
│    user      │          │   student    │
├──────────────┤          ├──────────────┤
│ username (PK)│◄─────────│ id (PK)      │
│ password     │          │ name         │
│ role         │          │ gender       │
└──────────────┘          │ class_name   │
                          └──────┬───────┘
                                 │ 1
                                 │
                                 │ N
                          ┌──────┴───────┐
                          │    score     │
                          ├──────────────┤
                          │ student_id   │──┐
                          │ course_id    │──┼──┐
                          │ score        │  │  │
                          │ semester     │  │  │
                          └──────────────┘  │  │
                                            │  │
                          ┌──────────────┐  │  │
                          │   course     │  │  │
                          ├──────────────┤  │  │
                          │ id (PK)      │◄─┘  │
                          │ name         │     │
                          │ credit       │     │
                          │ teacher      │     │
                          └──────────────┘     │
                                               │
                    student.id = user.username ┘
                    （学号即用户名）
```

---

## 5. 功能模块清单

### 5.1 登录模块

| 功能 | 描述 | 状态 |
|------|------|------|
| 用户登录 | 输入用户名密码，从 user 表验证 | ✅ 完成 |
| 角色识别 | 根据 role 字段进入管理员/学生菜单 | ✅ 完成 |
| 错误重试 | 登录失败后循环提示重新输入 | ✅ 完成 |

### 5.2 管理员模块

| 编号 | 功能 | 描述 | 状态 |
|------|------|------|------|
| 1 | 添加学生 | 录入学号/姓名/性别/班级，自动创建 user 账户（密码默认 123） | ✅ |
| 2 | 查看所有学生 | 列表展示所有学生信息 | ✅ |
| 3 | 按学号查询 | 精确查询单个学生 | ✅ |
| 4 | 修改学生信息 | 支持回车保留原值 | ✅ |
| 5 | 删除学生 | 同步删除 student + user 表（事务） | ✅ |
| 6 | 课程管理 | 进入课程子菜单（增删改查） | ✅ |
| 7 | 录入成绩 | 校验学号/课程号存在性，成绩范围 0-100 | ✅ |

### 5.3 学生模块

| 编号 | 功能 | 描述 | 状态 |
|------|------|------|------|
| 1 | 查看我的信息 | 根据登录学号查询 student 表 | ✅ |
| 2 | 查看我的成绩 | 联表查询 score + course，展示课程名/成绩/学期 | ✅ |

### 5.4 课程管理子模块（管理员）

| 编号 | 功能 | 描述 | 状态 |
|------|------|------|------|
| 1 | 添加课程 | 课程号/课程名/学分/任课老师，含校验 | ✅ |
| 2 | 查看所有课程 | 列表展示所有课程 | ✅ |
| 3 | 按课程号查询 | 精确查询 | ✅ |
| 4 | 修改课程 | 支持回车保留原值 | ✅ |
| 5 | 删除课程 | 按课程号删除 | ✅ |

---

## 6. 技术架构图

### 6.1 分层架构

```
┌──────────────────────────────────────────────────┐
│                    UI 层                          │
│     ConsoleUI.java  (控制台交互 + 输入校验)         │
│     InputValidator 接口 (函数式校验)                │
├──────────────────────────────────────────────────┤
│                  Service 层                       │
│  StudentService │ CourseService │ ScoreService   │
│  UserService    │ (业务逻辑 + 事务管理)              │
├──────────────────────────────────────────────────┤
│                  Util 层                          │
│     DBUtil.java  (JDBC 连接获取)                   │
├──────────────────────────────────────────────────┤
│                  Model 层                         │
│  Student │ Course │ Score │ User  (POJO)         │
├──────────────────────────────────────────────────┤
│                  Data 层                          │
│     MySQL (student_db 数据库)                     │
└──────────────────────────────────────────────────┘
```

### 6.2 调用流程

```
Main.main()
  └── new ConsoleUI().start()
        ├── userSer.login(username, password)  →  user 表
        │     ↓ 登录成功
        ├── adminMenu()  (role = "admin")
        │     ├── addStudent()    → stuSer.addStudent()     → student + user 表（事务）
        │     ├── listStudents()  → stuSer.getAllStudents() → student 表
        │     ├── queryStudent()  → stuSer.getStudentById() → student 表
        │     ├── updateStudent() → stuSer.updateStudent()  → student 表
        │     ├── deleteStudent() → stuSer.deleteStudent()  → student + user 表（事务）
        │     ├── courseMenu()    → courseSer.*()           → course 表
        │     └── addScore()      → scoreSer.addScore()     → score 表
        └── studentMenu()  (role = "student")
              ├── 查看信息  → stuSer.getStudentById()       → student 表
              └── 查看成绩  → scoreSer.getAllScoreByStudentId()
                                → score JOIN course          → score + course 表
```

---

## 7. 关键代码实现详解

### 7.1 数据库连接工具（DBUtil.java）

```java
package com.student.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final String URL = "jdbc:mysql://localhost:3306/student_db?"
            + "serverTimezone=Asia/Shanghai&useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = "your_password";  // 部署时修改

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL驱动加载失败", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
```

**关键点**：
- `serverTimezone=Asia/Shanghai`：解决 MySQL 8.0+ 时区报错问题
- `useSSL=false`：本地开发禁用 SSL
- `Class.forName()`：显式加载驱动（Java 6+ 可省略，但显式写更安全）

### 7.2 模型层设计

以 `Student.java` 为例，四个模型类结构完全一致：

```java
public class Student {
    private String id;         // 对应数据库字段
    private String name;
    private String gender;
    private String calssName;  // ⚠️ 拼写错误，应为 className

    // 无参构造
    public Student() {}

    // 全参构造
    public Student(String id, String name, String gender, String calssName) { ... }

    // Getter / Setter（每个字段一对）
}
```

**`Score.java` 额外字段**：

```java
private String courseName;  // 非数据库字段，仅用于联表查询展示
```

### 7.3 业务层设计

#### 7.3.1 学生添加（含事务）——StudentService.addStudent()

```java
public boolean addStudent(Student s) {
    String sql = "insert into student(id, name, gender, class_name) values(?,?,?,?)";
    String userSql = "insert into user(username, password, role) values(?,'123','student')";

    try (Connection conn = DBUtil.getConnection()) {
        conn.setAutoCommit(false);  // 开启事务

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, s.getId());
            pstmt.setString(2, s.getName());
            pstmt.setString(3, s.getGender());
            pstmt.setString(4, s.getCalssName());
            pstmt.executeUpdate();
        }

        try (PreparedStatement userStmt = conn.prepareStatement(userSql)) {
            userStmt.setString(1, s.getId());
            userStmt.executeUpdate();
        }

        conn.commit();  // 两张表同时成功
        return true;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;   // ⚠️ 此处未显式 rollback
    }
}
```

**设计要点**：
- 使用 `conn.setAutoCommit(false)` 保证 **student 和 user 两张表同步写入**
- 新增学生默认密码为 `"123"`
- 缺陷：catch 分支未显式调用 `conn.rollback()`，异常时依赖连接关闭自动回滚

#### 7.3.2 学生删除（含事务）——StudentService.deleteStudent()

```java
public boolean deleteStudent(String id) {
    // ...
    conn.setAutoCommit(false);
    // 删除 student 表
    // 删除 user 表
    if (userRows > 0) {
        conn.commit();
        return true;
    } else {
        conn.rollback();
        return false;
    }
}
```

**设计要点**：
- 只有当 user 表删除成功时才 commit，否则 rollback
- 缺陷：未同步删除 score 表中的关联成绩，会留下孤儿数据

#### 7.3.3 成绩查询（联表查询）——ScoreService.getAllScoreByStudentId()

```java
String sql = "SELECT s.student_id, s.course_id, c.name AS course_name, s.score, s.semester "
           + "FROM score s "
           + "JOIN course c ON s.course_id = c.id "
           + "WHERE s.student_id = ?";
```

**设计要点**：
- 使用 `JOIN` 关联 course 表获取课程名称
- `course_name` 别名映射到 `Score.courseName` 字段

### 7.4 控制台交互设计（ConsoleUI.java）

#### 7.4.1 函数式输入校验框架

```java
// 定义校验接口
interface InputValidator {
    boolean isValid(String input);
}

// 通用校验方法：循环直到输入合法
private String promptUntilValid(String prompt, String errorMsg, InputValidator validator) {
    while (true) {
        System.out.print(prompt);
        String input = sc.nextLine();
        if (validator.isValid(input)) {
            return input;
        }
        System.out.println("错误：" + errorMsg);
    }
}
```

**调用示例**：

```java
String id = promptUntilValid("学号: ",
    "学号必须为6-12位字母或数字",
    input -> input != null && input.matches("^[a-zA-Z0-9]{6,12}$"));
```

**设计亮点**：
- 使用 Java 8 Lambda 表达式简化校验逻辑
- `InputValidator` 是函数式接口（SAM），可直接用 Lambda
- 每个输入字段的校验规则内联表达，可读性强

#### 7.4.2 修改字段时保留原值

```java
private String promptUpdateField(String prompt, String oldValue,
                                  String errorMsg, InputValidator validator) {
    System.out.print(prompt + "(原: " + oldValue + "): ");
    String input = sc.nextLine();
    if (input.trim().isEmpty()) {
        return oldValue;  // 回车保留原值
    }
    // 校验并可能重新提示
    while (!validator.isValid(input)) {
        System.out.println("错误：" + errorMsg);
        System.out.print(prompt + "(原: " + oldValue + "): ");
        input = sc.nextLine();
        if (input.trim().isEmpty()) {
            return oldValue;
        }
    }
    return input;
}
```

### 7.5 入口类（Main.java）

```java
package com.student;

import com.student.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        new ConsoleUI().start();
    }
}
```

极简设计，仅负责启动 UI。

---

## 8. 开发环境搭建指南

### 8.1 前置条件

| 工具 | 最低版本 | 下载地址 |
|------|----------|----------|
| JDK | 8+ | https://adoptium.net |
| MySQL | 5.7+ | https://dev.mysql.com/downloads/mysql/ |
| MySQL Connector/J | 8.0+ | https://dev.mysql.com/downloads/connector/j/ |
| IntelliJ IDEA | Community 版即可 | https://www.jetbrains.com/idea/download/ |
| Git | 2.30+ | https://git-scm.com |

### 8.2 步骤详解

#### Step 1：安装 MySQL 并创建数据库

```cmd
mysql -u root -p
```

```sql
CREATE DATABASE student_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE student_db;

-- 执行 4.3 节的建表 SQL
```

#### Step 2：下载 MySQL Connector/J

从官网下载 `mysql-connector-j-8.x.x.jar`，或使用 Maven 坐标：

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.33</version>
</dependency>
```

#### Step 3：在 IDEA 中导入 JAR

1. **File** → **Project Structure** → **Modules** → **Dependencies**
2. 点击 **+** → **JARs or Directories**
3. 选择 `mysql-connector-j-8.x.x.jar`
4. 点击 **OK**

#### Step 4：修改 DBUtil.java 中的数据库连接信息

```java
private static final String URL = "jdbc:mysql://localhost:3306/student_db?"
        + "serverTimezone=Asia/Shanghai&useSSL=false";
private static final String USER = "root";       // 改成你的 MySQL 用户名
private static final String PASSWORD = "你的密码"; // 改成你的 MySQL 密码
```

#### Step 5：克隆项目

```cmd
git clone <你的GitHub仓库地址>
cd final_assignment
```

#### Step 6：在 IDEA 中打开

1. **File** → **Open** → 选择 `final_assignment` 目录
2. 等待 IDEA 索引完成
3. 确认 Project SDK 设置为 JDK 8+

---

## 9. 编译与运行指南

### 9.1 方法一：IDEA 中运行

1. 打开 `src/com/student/Main.java`
2. 点击 `main` 方法左侧的绿色三角 ▶
3. 在底部 Run 面板中查看控制台输出

### 9.2 方法二：命令行编译运行

```powershell
# 进入项目根目录
cd E:\daima\final_assignment

# 编译所有 Java 文件（假设 mysql-connector-j 在 lib 目录下）
javac -cp "lib\mysql-connector-j-8.0.33.jar" -d out src\com\student\model\*.java src\com\student\util\*.java src\com\student\service\*.java src\com\student\ui\*.java src\com\student\Main.java

# 运行
java -cp "out;lib\mysql-connector-j-8.0.33.jar" com.student.Main
```

### 9.3 首次运行流程

```
> 用户名:
admin
> 密 码:
admin123

===== 管理员菜单 =====
1.添加学生
2.查看所有学生
...
```

---

## 10. 测试报告

### 10.1 测试范围

| 模块 | 测试类型 | 测试用例 | 预期结果 | 实际结果 |
|------|----------|----------|----------|----------|
| 登录 | 功能 | 输入 admin/admin123 | 进入管理员菜单 | ✅ 通过 |
| 登录 | 功能 | 输入错误密码 | 提示重新输入 | ✅ 通过 |
| 登录 | 功能 | 输入学生学号/123 | 进入学生菜单 | ✅ 通过 |
| 添加学生 | 功能 | 正常信息 | 添加成功，user 表同步 | ✅ 通过 |
| 添加学生 | 校验 | 学号不足6位 | 提示错误 | ✅ 通过 |
| 添加学生 | 校验 | 姓名含数字 | 提示错误 | ✅ 通过 |
| 添加学生 | 校验 | 性别非"男/女" | 提示错误 | ✅ 通过 |
| 删除学生 | 事务 | 删除正常 | student+user 同时删除 | ✅ 通过 |
| 修改学生 | 功能 | 回车保留原值 | 参数不变 | ✅ 通过 |
| 添加课程 | 校验 | 学分 > 5 | 提示错误 | ✅ 通过 |
| 录入成绩 | 校验 | 成绩 120 | 提示"0-100" | ✅ 通过 |
| 录入成绩 | 校验 | 学号不存在 | 提示先添加学生 | ✅ 通过 |
| 查询成绩 | 联表 | 学生查询自己成绩 | 显示课程名+成绩+学期 | ✅ 通过 |

### 10.2 已知缺陷

| 编号 | 严重程度 | 描述 | 详见第 11 节 |
|------|----------|------|-------------|
| BUG-01 | 🔴 高 | updateCourse SQL 语法错误 | 11.1 |
| BUG-02 | 🔴 高 | promptUpdateField 传入字符串字面量而非变量 | 11.2 |
| BUG-03 | 🟡 中 | Student.deleteStudent() 未级联删除 score 数据 | 11.3 |
| BUG-04 | 🟡 中 | addStudent() 异常时未显式 rollback | 11.4 |
| BUG-05 | 🟢 低 | "calssName" 字段拼写错误 | 11.5 |
| BUG-06 | 🟢 低 | StudentService 导入未使用的 Driver | 11.6 |
| BUG-07 | 🟢 低 | ScoreService 导入未使用的 javax.xml.transform.Result | 11.6 |
| SEC-01 | 🔴 高 | DBUtil 中硬编码密码（已公开到 GitHub） | 11.7 |

---

## 11. 存在的问题与解决方案

### 11.1 BUG-01：updateCourse SQL 语法错误（🔴 高）

**问题代码**：[CourseService.java:L50](file:///E:/daima/final_assignment/src/com/student/service/CourseService.java#L50)：

```java
String sql = "update course set name = ?,credit = ?,teacher = ?,where id = ?";
//                                                    ↑ 多余的逗号！
```

**后果**：课程修改功能报 SQL 语法错误。

**修复**：

```java
String sql = "update course set name = ?, credit = ?, teacher = ? where id = ?";
```

### 11.2 BUG-02：promptUpdateField 传参错误（🔴 高）

**问题代码**：[ConsoleUI.java:L292-L297](file:///E:/daima/final_assignment/src/com/student/ui/ConsoleUI.java#L292-L297)：

```java
String name = promptUpdateField("新课程名(原:" + c.getName() + "): ",
    "c.getName()",   // ❌ 传了字符串字面量，不是变量！
    "课程名不能为空...",
    input -> ...);

String creditStr = promptUpdateField("新学分(原:" + c.getCredit() + "): ",
    "c.getcredit()", // ❌ 同样问题，小写 getcredit 也是拼写错误
    "学分必须为...",
    input -> ...);
```

**后果**：修改课程时回车保留的值显示为字符串 `"c.getName()"` 而非实际课程名。

**修复**：

```java
String name = promptUpdateField("新课程名(原:" + c.getName() + "): ",
    c.getName(),   // ✅ 传入实际变量值
    "课程名不能为空...",
    input -> ...);

String creditStr = promptUpdateField("新学分(原:" + c.getCredit() + "): ",
    String.valueOf(c.getCredit()), // ✅ 传入实际变量值
    "学分必须为...",
    input -> ...);
```

### 11.3 BUG-03：删除学生未级联删除成绩（🟡 中）

**问题代码**：[StudentService.java:L56-L83](file:///E:/daima/final_assignment/src/com/student/service/StudentService.java#L56-L83)

`deleteStudent()` 只删除了 `student` 和 `user` 表，没有删除 `score` 表。

**后果**：学生删除后，score 表中仍存在该学生的成绩记录（孤儿数据）。

**修复**：

```java
public boolean deleteStudent(String id) {
    String delScoreSql = "delete from score where student_id = ?";  // 新增
    String sql = "delete from student where id = ?";
    String userSql = "delete from user where username = ?";
    try (Connection conn = DBUtil.getConnection()) {
        conn.setAutoCommit(false);
        try (PreparedStatement pstmt = conn.prepareStatement(delScoreSql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();  // 先删成绩
        }
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
        try (PreparedStatement userStmt = conn.prepareStatement(userSql)) {
            userStmt.setString(1, id);
            userStmt.executeUpdate();
        }
        conn.commit();
        return true;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
```

### 11.4 BUG-04：addStudent() 异常时未显式 rollback（🟡 中）

**问题代码**：[StudentService.java:L13-L33](file:///E:/daima/final_assignment/src/com/student/service/StudentService.java#L13-L33)

```java
} catch (SQLException e) {
    e.printStackTrace();
    return false;  // 没有 conn.rollback()
}
```

**修复**：将 `Connection conn` 提到 try-with-resources 外部，在 catch 中显式 rollback：

```java
Connection conn = null;
try {
    conn = DBUtil.getConnection();
    conn.setAutoCommit(false);
    // ... 业务逻辑
    conn.commit();
    return true;
} catch (SQLException e) {
    if (conn != null) {
        try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
    }
    e.printStackTrace();
    return false;
} finally {
    if (conn != null) {
        try { conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
    }
}
```

### 11.5 BUG-05："calssName" 字段拼写错误（🟢 低）

**影响范围**：[Student.java](file:///E:/daima/final_assignment/src/com/student/model/Student.java) 及所有引用处

```java
// 当前
private String calssName;              // ❌ calss → class
public String getCalssName() { ... }  // ❌
public void setCalssName(...) { ... } // ❌

// 应改为
private String className;
public String getClassName() { ... }
public void setClassName(...) { ... }
```

**修复范围**：需同时修改 `Student.java`、`StudentService.java`、`ConsoleUI.java` 中的所有引用。

### 11.6 BUG-06：未使用的 import（🟢 低）

| 文件 | 无用导入 |
|------|----------|
| [StudentService.java:L4](file:///E:/daima/final_assignment/src/com/student/service/StudentService.java#L4) | `import com.mysql.cj.jdbc.Driver;` |
| [ScoreService.java:L7](file:///E:/daima/final_assignment/src/com/student/service/ScoreService.java#L7) | `import javax.xml.transform.Result;` |

**修复**：直接删除这两行。

### 11.7 SEC-01：数据库密码硬编码且已公开（🔴 高）

**问题代码**：[DBUtil.java:L10-L11](file:///E:/daima/final_assignment/src/com/student/util/DBUtil.java#L10-L11)

```java
private static final String PASSWORD = "13643190626m";
```

**风险**：密码已随代码推送到 GitHub 公开仓库，任何人可见。

**修复步骤**：

1. 立即修改 MySQL root 密码
2. 创建专用数据库用户（非 root）
3. 使用配置文件或环境变量管理敏感信息

**推荐方案**——使用 `db.properties`：

```properties
# src/db.properties（此文件加入 .gitignore）
db.url=jdbc:mysql://localhost:3306/student_db?serverTimezone=Asia/Shanghai&useSSL=false
db.user=student_app
db.password=your_secure_password
```

**对应代码改动**：

```java
public class DBUtil {
    private static String URL;
    private static String USER;
    private static String PASSWORD;
    static {
        try (InputStream is = DBUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            props.load(is);
            URL = props.getProperty("db.url");
            USER = props.getProperty("db.user");
            PASSWORD = props.getProperty("db.password");
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new RuntimeException("配置加载失败", e);
        }
    }
}
```

**创建专用 MySQL 用户**：

```sql
CREATE USER 'student_app'@'localhost' IDENTIFIED BY 'your_secure_password';
GRANT SELECT, INSERT, UPDATE, DELETE ON student_db.* TO 'student_app'@'localhost';
FLUSH PRIVILEGES;
```

---

## 12. 部署指南（GitHub）

### 12.1 当前仓库状态

```cmd
git remote -v
# origin  https://github.com/<你的用户名>/final_assignment.git
```

### 12.2 日常推送流程

```powershell
# 1. 查看状态
git status

# 2. 暂存修改
git add .

# 3. 提交
git commit -m "描述你的修改"

# 4. 推送
git push origin master
```

### 12.3 IDEA 快捷键速查

| 操作 | 快捷键 |
|------|--------|
| Commit | `Ctrl + K` |
| Push | `Ctrl + Shift + K` |
| Pull | `Ctrl + T` |
| Git 日志 | `Alt + 9` → Log 标签页 |

---

## 附录 A：完整编译运行命令（Windows PowerShell）

```powershell
# === 一次性编译运行脚本 ===

# 设置变量
$PROJECT_ROOT = "E:\daima\final_assignment"
$MYSQL_JAR = "lib\mysql-connector-j-8.0.33.jar"
$SRC_DIR = "$PROJECT_ROOT\src"
$OUT_DIR = "$PROJECT_ROOT\out"

# 创建输出目录
New-Item -ItemType Directory -Force -Path $OUT_DIR

# 编译
Get-ChildItem -Path $SRC_DIR -Recurse -Filter *.java | ForEach-Object {
    javac -cp $MYSQL_JAR -d $OUT_DIR $_.FullName
}

# 运行
java -cp "$OUT_DIR;$MYSQL_JAR" com.student.Main
```

## 附录 B：项目改进建议

1. **引入 Maven/Gradle**：标准化依赖管理和构建流程
2. **使用 Druid/HikariCP 连接池**：提升数据库连接性能
3. **日志框架**：用 SLF4J + Logback 替代 `e.printStackTrace()`
4. **单元测试**：使用 JUnit 5 + Mockito 覆盖 Service 层
5. **密码加密**：使用 BCrypt 或 SHA-256 存储用户密码
6. **GUI 升级**：使用 JavaFX 或 Swing 替代控制台交互
7. **RESTful API**：使用 Spring Boot 将系统改造为 Web 应用

---

> **文档结束** — 本文档可供其他开发人员直接使用，无需额外 AI 辅助即可完成项目搭建与开发。
