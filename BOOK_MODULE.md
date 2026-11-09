# Book 模块 ChengYe

按小组最新版分工表，每条记录代表一本实体副本。Asset Number 是主键，编辑时保持原值。同一 ISBN 可以对应多本实体书。书目还保存出版社、出版日期、书架位置、入库日期和可借状态。

- `BookManagementView` 是纯 JavaFX 页面。馆员可以新增、查看、编辑、删除，会员可以浏览和查看。输入书名、作者或 ISBN 会立即更新列表，类别与状态筛选可组合使用。
- `BookDAO` 通过 JDBC 读写 `BOOKS`。SQL 用 `PreparedStatement` 绑定参数，连接、语句和结果集用 try-with-resources 关闭。页面在后台执行数据库操作，每次成功写入后重新读取数据库。
- 新增默认状态是 `AVAILABLE`。馆员可以在 `AVAILABLE` 和 `LOST` 之间调整状态。`BORROWED` 和 `RESERVED` 由借还书模块管理，馆员仍可编辑这些副本的书目信息。保存时检查原状态，避免用旧表单覆盖借还产生的新状态。

## 本地运行

1. 准备 JDK 17、与你的系统匹配的 JavaFX 17 SDK，以及 `ojdbc11.jar`。
2. 在一个空的 Oracle 开发 schema 中执行 [database/books.sql](database/books.sql)。这是根据现有项目骨架写的临时表定义。团队联调前请 KM 确认表名、列名、类型、状态和连接方式。如果已有团队表，先比较列定义，再调整 `BookDAO`，不要重复建表。
3. 配置三个环境变量 `SMART_LIBRARY_DB_URL`、`SMART_LIBRARY_DB_USER`、`SMART_LIBRARY_DB_PASSWORD`。URL 示例为 `jdbc:oracle:thin:@//localhost:1521/XEPDB1`，实际地址和服务名由 KM 提供。
4. 在项目根目录编译并启动。下面是 macOS/Linux 命令，Windows 的 classpath 分隔符是分号。

```bash
JFX_LIB=/path/to/javafx-sdk-17/lib
OJDBC_JAR=/path/to/ojdbc11.jar
mkdir -p bin
javac -encoding UTF-8 --module-path "$JFX_LIB" --add-modules javafx.controls \
  -d bin $(find src -name '*.java')
java --module-path "$JFX_LIB" --add-modules javafx.controls \
  -cp "bin:$OJDBC_JAR" com.smartlibrary.view.book.BookCatalogApp --librarian
```

独立入口用于开发演示。省略 `--librarian` 即可看会员界面。接到团队导航时，从已登录的会话取得馆员权限并传给 `new BookManagementView(isLibrarian)`，将页面放进 `MainLayout` 的内容区，离开页面后调用 `close()`。需要重新读取借还状态时调用 `refresh()`。

## 数据库联调

- 初始仓库的 `BookDAO`、`DatabaseConnection` 和 `LoanDAO` 都是占位类。本模块实现了前两个类中书目运行所需的功能。实际 Oracle 服务、账号和团队最终 DDL 待 KM 确认。
- `LOANS.ASSET_NUMBER` 应建立指向 `BOOKS.ASSET_NUMBER` 的外键，沿用 Oracle 默认的限制删除行为，以保留历史记录。等 `LoanDAO` 提供按资产编号查询的接口后，可以接入详情页的借阅历史。
- 已用 JDK 17 / JavaFX 17 编译全项目，并用隔离的 H2 Oracle 兼容模式验证 JDBC 读写、重复资产号、相同 ISBN 的不同副本、外键保护及过期状态编辑。JavaFX 流程验证了新增、详情、修改、删除、即时组合筛选和会员界面。真实 Oracle 端到端测试待环境就绪。

## 演示顺序

用馆员模式新增两本同 ISBN、不同 Asset Number 的书。输入作者或书名，选择类别和可借状态。打开一条记录查看详情，编辑其书架位置并刷新，最后删除没有借阅记录的测试副本。切换到会员模式展示只读目录。
