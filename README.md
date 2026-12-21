# 班级学生成绩管理系统（Java EE 课程设计）

> 课程：Java EE 及高级开发课程设计
> 抽题编号：课题 J（4A 班级学生成绩管理）
> 姓名：陆晓林　学号：24110741042　班级：24 级软件工程 1 班

## 一、题目与业务背景

面向高校班级的成绩管理场景：任课教师需要按课程录入、修改、删除学生成绩，并查看各课程的分数分布；学生需要随时查询本人各科成绩，但不应看到他人成绩。

系统以「班级—课程—成绩」三者为核心对象，在一台 Linux 服务器上完成部署，浏览器即可访问，不依赖任何客户端安装。

> 版本沿革：本项目在本人前期课程作业的实现基础上迭代优化。需求、架构与测试文档均为本次重新编写，代码按课程设计的仓库规范重组目录，并补充了分页排序、多教师账号、异常页统一处理等能力。

## 二、技术栈

| 层次 | 技术选型 | 版本 |
| --- | --- | --- |
| 控制层 | Apache Struts 2 | 2.5.x |
| 视图层 | JSP + JSTL + EL | 2.3 / 1.2 |
| 数据访问 | 原生 JDBC + PreparedStatement | JDK 8 内置 |
| 数据库 | MySQL | 8.0 |
| 构建 | Apache Maven（war 打包） | 3.6+ |
| 运行容器 | Apache Tomcat | 9.0 |
| 运行环境 | JDK | 1.8 |

## 三、运行步骤

### 1. 准备环境

- JDK 1.8，`JAVA_HOME` 已配置
- Maven 3.6 及以上
- MySQL 8.0，服务已启动
- Tomcat 9.0，`CATALINA_HOME` 指向其安装目录

### 2. 初始化数据库

```bash
mysql -uroot -p < db/init.sql
```

脚本会创建 `grade_management` 库、四张表并写入初始数据：3 位教师、10 名学生、3 门课程、15 条成绩。

### 3. 配置数据库连接

编辑 `src/main/resources/db.properties`，把账号口令改成本机 MySQL 的值：

```properties
jdbc.username=root
jdbc.password=你的密码
```

也可以不改文件，改用环境变量注入（优先级最高）：

```bash
export DB_PASSWORD=你的密码
```

### 4. 构建

```bash
mvn clean package
```

产物：`target/grade-management.war`

### 5. 部署与启动

```bash
cp target/grade-management.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```

### 6. 访问

```
http://服务器IP:8080/grade-management/
```

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 教师 | T001 / T002 / T003 | 123456 |
| 学生 | S2026001 ~ S2026010 | 123456 |

## 四、目录说明

```
.
├── README.md              本文件
├── AI_LOG.md              AI 协作记录
├── .gitignore             排除编译产物、IDE 配置与本地密钥
├── db/
│   └── init.sql           建库、建表与初始化数据（一键执行）
├── docs/
│   ├── 需求/              需求规格说明书（按轮次迭代）
│   ├── 设计/              架构设计说明书、数据库设计说明书、接口清单
│   └── 测试/              测试用例集、测试报告、缺陷登记
├── pom.xml                Maven 构建配置
└── src/
    └── main/
        ├── java/com/grademgmt/
        │   ├── action/        控制层：登录、成绩、学生
        │   ├── interceptor/   登录与角色校验拦截器
        │   ├── dao/           数据访问层
        │   ├── entity/        实体
        │   └── util/          连接管理等工具
        ├── resources/         struts.xml、db.properties
        └── webapp/            JSP 页面与 web.xml
```

## 五、功能概览

- 登录与角色分离：教师、学生两类账号，登录后进入各自界面
- 教师端：成绩列表（课程筛选、关键字搜索、分页、表头排序）、录入、修改、删除、课程统计
- 学生端：仅能查询本人成绩与平均分
- 统一异常页：500/404 不向用户暴露堆栈

## 六、AI 工具使用声明

本项目在开发过程中使用了 AI 辅助工具，使用范围与留痕方式遵循课程要求：

| 级别 | 用途 | 留痕位置 |
| --- | --- | --- |
| L1（自由使用） | 代码补全、语法查询、报错解释、注释润色 | 本文件声明 |
| L2（须声明） | 需求文档草案、架构方案比选、数据库设计草案 | `AI_LOG.md` 逐条记录 |

详细记录见 [AI_LOG.md](AI_LOG.md)。所有 AI 产出均经本人核对、修改后才采纳，核心业务逻辑与最终取舍由本人负责。