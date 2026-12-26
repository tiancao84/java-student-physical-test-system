# 学生体测数据管理系统

Java 课程设计，小组组队完成。C/S 架构的学生体质测试数据管理程序：客户端 GUI 录入与查询，Socket 与服务端通信，服务端经 JDBC 存取 MySQL，附数据统计分析和 PDF 报表导出。

## 结构

`src/` 下 9 个源文件，按包划分：

| 文件 | 作用 |
| --- | --- |
| `Main.java` | 程序入口 |
| `ClientGUI.java` | Swing 客户端界面 |
| `ClientNetwork.java` | 客户端 Socket 通信（端口 8888，对象序列化传输） |
| `Server.java` | 服务端，监听 8888 端口处理请求 |
| `Student.java` | 学生实体类（可序列化） |
| `StudentDAO.java` | 数据访问层，增删改查 |
| `DBUtil.java` | JDBC 连接工具 |
| `DataAnalyzer.java` | 体测数据统计分析 |
| `PDFReportGenerator.java` | iText 生成 PDF 报表 |

## 运行说明

- 依赖：MySQL、MySQL Connector/J、iText
- 数据库连接已脱敏：运行前设置环境变量 `DB_USER`、`DB_PASSWORD`，并把 `DBUtil.java` 里的 `your_database` 改成自己的库名
- 先启动服务端，再启动客户端

## 说明

课程设计作品，代码为学习用途。仓库只含源码，不含报告与演示材料。
