# 图书管理系统
---
## 项目结构
```text
BMS
├── data/book_data.txt
├── src/main/java/prev/sympsel/
│   ├── database/DatabaseManager.java
│   ├── entity/
│   │   ├── Book.java
│   │   ├── BookManageSystem.java
│   │   └── ConstValue.java
│   ├── json/ParseJson.java
│   ├── ui/
│   │   ├── AddBookView.java
│   │   ├── InputWindows.java
│   │   ├── LimitAndAverageView.java
│   │   ├── ModifyBookView.java
│   │   ├── ResultSetView.java
│   │   ├── SelectView.java
│   │   └── SuperView.java
├── └── util/View.java
├── config.json
├── pom.xml
└── README.md
```
* `data/book_data.txt` 存放图书数据，本来打算用纯数据库实现的，但是实验要求要基于顺序表实现，所以用了`ArrayList`存储数据，`HashMap`存储图书数量，此文件仅作为数据的模拟输出，实际数据由数据库保存
* `database/DatabaseManager` 数据库管理类，封装了一些数据库操作，主要功能：数据库的连接和创建`bms_db`、图书表`books`的创建
* `entity`
* * `Book` 图书类，封装了图书的属性，图书编号、标题、价格（没有数量，数量的管理由管理图书的容器实现）
* * `BookManageSystem` 管理图书的容器类，内含线性表，哈希表。主要功能：添加图书、删除图书、修改图书
* * `ConstValue` 存放常量，如数据库连接信息、数据库字段限制
* `json/ParseJson` 用于解析配置文件`config.json`
* `ui/*` 用户界面包，包含系统所需的基本所有视图，其中SelectView、SuperView为小组实现，其余为AI辅助生成
* `util/View.java` 封装了一些视图样式等复用代码
* `config.json` 配置文件，存放数据库连接信息、数据库属性限制
* `pom.xml` maven项目配置文件。依赖包有`org.projectlombok`（简化代码的注解）、`mysql`（连接MySQL数据库，用于JDBC编程）、`com.formdev`（无关重要的UI主题）、`com.google.code.gson`（Json文件的解析库）
* `README.md` 项目说明文档，就是此文件

## 使用方法及运行环境
### 运行环境
* 操作系统 `Windows10/11`、`MacOS`
* 开发环境的JDK版本为`JDK22`，其它环境可能需要微调
* 在本机或目标服务器上安装有`MySQL80`服务
* 保证配置文件`config.json`数据完整

### 运行方式
运行`Main.java`
或 运行
`mvn clean package`再运行
`java -jar BMS.jar`（确保有java22运行环境）

## 后续优化方向
* 可以添加`log`文件夹存储日志信息
* 修改为纯数据库实现，目前增删改用的是顺序表实现，可以添加一个`查询`的菜单栏，可以输入sql代码进行精细查询
* 目前字段为硬编码的`id`, `title`, `price`, `count`，后续可以优化为可以灵活添加新的字段，如作者信息，图书简介等等

## 默认config.json配置（备份）
```json
{
  "connect": {
    "host": "127.0.0.1",
    "user": "root",
    "password": "密",
    "port": 3306,
    "database": "bms_db"
  },
  "table": {
    "name": "books"
  },
  "limit": {
    "id_length": 13,
    "title_max_length": 50,
    "price_max_length": 5
  },
  "path": {
    "books_save": "data/book_data.txt"
  }
}
```