# 软件工程实训任务一：代码规范与标注 —— 实训报告

> 项目：World of Zuul（文本探险游戏基础框架）
> 来源：fork 自 `github.com/wutaise/world-of-zuul-1-template`，后续开发均在个人仓库 `LZX-0671/world-of-zuul-1-template` 中完成。
> 开发语言：Java　｜　构建与测试：Maven + JUnit 5

---

## 1. 任务概述

本次实训围绕样例工程 `world-of-zuul` 展开，主要完成了以下四类工作：

1. **阅读理解与结构分析**：在本地运行样例工程，精读全部源码，并使用 UML 类图描述系统的组成及类之间的关系；
2. **代码规范与标注**：按 Javadoc 规范对本次涉及的源代码补充类、方法、参数与语句级注释，统一命名风格；
3. **功能改进与扩充**：在保持原有功能可用的前提下，完成了 4 项功能扩充（`back`、`look` + 房间物品、`take`/`drop` + 负重限制、`items`）；
4. **单元测试与版本管理**：使用 JUnit 5 编写单元测试，共 44 项用例全部通过；按"小功能提交、完整功能推送"的策略进行 Git 版本维护。

本报告重点说明**样例工程的代码结构分析**与**功能改进的实现说明**。

---

## 2. 样例工程代码结构分析

### 2.1 工程目录结构

```
world-of-zuul-1-template/
├── src/cn/edu/whut/sept/zuul/     # 主源代码目录
│   ├── Main.java                  # 程序入口
│   ├── Game.java                  # 游戏主控类
│   ├── Parser.java                # 命令解析器
│   ├── CommandWords.java          # 合法命令字表
│   ├── Command.java               # 命令对象
│   └── Room.java                  # 房间类
├── test/cn/edu/whut/sept/zuul/    # 单元测试目录（本次新增）
├── pom.xml                        # Maven 构建配置（本次新增）
├── README.md                      # 任务说明
└── REPORT.md                      # 本报告
```

### 2.2 原始样例工程的 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -printWelcome() void
        -processCommand(Command) boolean
        -printHelp() void
        -goRoom(Command) void
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll() void
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String)
        +setExit(String, Room) void
        +getShortDescription() String
        +getLongDescription() String
        +getExit(String) Room
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : currentRoom
    Game ..> Command : 处理
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Room "1" --> "*" Room : exits 相邻房间
```

### 2.3 各部件职责说明

| 类 | 职责 | 关键成员 |
|---|---|---|
| `Main` | 程序入口，创建 `Game` 实例并调用 `play()` | `main(String[])` |
| `Game` | 游戏主控：创建迷宫、驱动主循环、分派并执行用户命令 | `parser`、`currentRoom`、`play()`、`processCommand()` |
| `Parser` | 从标准输入读取一行，按空格切分为最多两个词，校验首词后封装为 `Command` | `getCommand()`、`showCommands()` |
| `CommandWords` | 维护合法命令字数组，负责命令校验与帮助列表输出 | `validCommands`、`isCommand()` |
| `Command` | 值对象，封装"命令词 + 第二个词"，并提供未知命令/参数判断 | `isUnknown()`、`hasSecondWord()` |
| `Room` | 表示房间，保存描述与"方向 → 相邻房间"的映射 | `exits`、`setExit()`、`getExit()` |

### 2.4 运行流程

```mermaid
flowchart TD
    A[Main.main] --> B[new Game]
    B --> C[createRooms 构建迷宫]
    C --> D[Game.play 打印欢迎信息]
    D --> E{parser.getCommand 读取命令}
    E --> F[processCommand 分派]
    F -->|go| G[goRoom 移动房间]
    F -->|help| H[printHelp 输出命令表]
    F -->|quit| I[quit 结束循环]
    G --> E
    H --> E
    I --> J[打印 Good bye 并退出]
```

### 2.5 样例工程的设计特点与可改进点

通过精读源码，发现原始框架存在以下主要问题，构成本次改进的依据：

1. **命令分派方式不易扩展**：`processCommand()` 使用一串 `else if` 判断命令字。每新增一个命令都要修改该方法，违反开放-封闭原则，方法会随功能增加持续膨胀。
2. **缺少"物品"抽象**：房间只有出口，没有任何物件，游戏内容单薄，无法支撑拾取/丢弃等玩法。
3. **缺少"玩家"抽象**：玩家状态（位置、背包、负重）全部散落在 `Game` 中，没有独立的领域对象。
4. **没有移动历史**：只能向前移动，无法回退到上一个房间。
5. **迷宫硬编码**：`createRooms()` 中写死房间与出口，数据与逻辑耦合。
6. **没有自动化测试**：初始工程不含任何测试用例，修改缺乏回归保障。

> 说明：第 1 点（用命令模式重构 `processCommand()`）是 README 中给出的结构优化提示。本次实践优先完成指定的功能扩充，该重构作为后续改进方向列于第 8 节，未在本次提交中实施。

---

## 3. 代码规范与标注

- 对本次修改涉及的 `Game`、`CommandWords`、`Room` 以及新增的 `Item`、`Player`，按 **Javadoc 规范**补充了类注释、方法注释、`@param` / `@return` / `@throws` 说明，并对关键语句（如压栈时机、超重拒绝）增加了行内注释。
- 字段统一使用 `private`；不再变化的状态使用 `final`（如 `Item.name/weight`、`Player.maxWeight`）。
- 集合类型明确声明为 `LinkedHashMap<String, Item>` 等具体语义类型，保证展示顺序稳定。
- 新增方法命名采用小驼峰、见名知义（`getTotalItemWeight`、`canCarry`、`printItemLines` 等）。
- 引入 Maven 统一管理构建与依赖，通过 `pom.xml` 配置 JUnit 5 与 UTF-8 编码，屏蔽 IDE 差异。

---

## 4. 功能改进与扩充实现说明

本次共完成 4 项功能扩充。所有改动均保持原有命令（`go`/`help`/`quit`）行为不变。

### 4.1 功能一：`back` 回退命令

**需求**：记录玩家走过的房间；输入 `back` 返回上一个房间。

**设计思路**：采用**栈**保存移动历史。`go` 成功移动前把"当前房间"压栈，`back` 时从栈顶弹出并设为当前房间。栈天然满足"后进先出"，与"回到上一个房间"的语义完全一致。

**实现要点**：
- `Game` 新增字段 `Stack<Room> roomHistory`，在构造方法中初始化；
- `goRoom()` 中只有**成功移动**才压栈，非法出口不污染历史；
- `goBack()` 处理三种情况：带多余参数提示 `Back what?`；栈空提示 `You can't go back any further!`；否则弹出并打印房间描述；
- `CommandWords` 注册 `back`，`processCommand()` 增加对应分派分支。

**边界处理**：在起点连续执行 `back` 不会改变位置，只会给出提示。

### 4.2 功能二：房间物品 + `look` 查看物品

**需求**：新增 `Item` 类（名称、描述、重量）；房间可存放任意数量物品；`look` 显示房间描述、出口和房间内物品。

**设计思路**：
- 新增 `Item` 值对象，三个属性均为 `final`，构造时校验重量非负；
- `Room` 使用 `LinkedHashMap<String, Item>` 按名称存放物品，既支持按名查找，又保持放入顺序，使输出可预测；
- 提供 `getFullDescription()` = 房间描述 + 出口 + 物品清单，`look` 命令直接调用它；
- `Game.createRooms()` 为五个房间配置初始物品（实验室放 2 件，用于演示"任意数量"）。

**实现要点**：
- `Room` 新增 `addItem/getItem/removeItem/getItems/getItemString/getFullDescription`；
- `CommandWords` 注册 `look`，`Game` 新增 `look()` 方法；带参数时提示 `Look what?`。

### 4.3 功能三：`Player` 类与 `take` / `drop`

**需求**：新增 `Player` 类保存背包和重量上限；`take` 拿取物品、`drop` 放回物品；超过负重时给出提示。

**设计思路**：
- 新增 `Player` 领域对象，封装姓名、背包（`LinkedHashMap<String, Item>`）和负重上限（默认 10）；
- 负重判定集中在 `Player.canCarry()`：`当前总重 + 待加入重量 <= 上限`；
- `addItem()` 是"原子"操作：超重直接返回 `false`，不修改背包，避免状态不一致；
- `Game` 持有 `Player` 实例，`take`/`drop` 只负责协调"房间"与"背包"两个容器之间的物品转移。

**实现要点**：
- `take <名称>`：房间无此物 → 提示；背包超重 → 打印当前重量、物品重量与上限，物品留在房间；成功则从房间移除并加入背包；
- `drop <名称>`：背包无此物 → 提示；成功则从背包移除并放回当前房间；
- 缺少第二个词时分别提示 `Take what?` / `Drop what?`；
- `CommandWords` 注册 `take`、`drop`。

### 4.4 功能四：`items` 命令

**需求**：显示当前房间内的物品、玩家背包中的物品，以及各自的总重量和负重上限。

**设计思路**：一次命令给出完整物品视图，避免用户反复执行 `look` 与推测负重。房间与背包分别统计，共用同一个逐行打印辅助方法，保证输出格式一致。

**实现要点**：
- `Room` 新增 `getTotalItemWeight()`，与 `Player.getTotalWeight()` 对称；
- `Game.showItems()` 依次输出：
  - `Items in this room:` + 房间物品清单 + `Room total weight: N`
  - `Your backpack:` + 背包清单 + `Backpack total weight: 当前 / 上限`
- 空清单显示 `nothing here`；带多余参数提示 `Items what?`；
- `CommandWords` 注册 `items`，因此 `help` 命令会自动列出它。

**输出示例**：

```
> items
Items in this room:
  lamp (weight: 3) - a brass lamp
Room total weight: 3

Your backpack:
  nothing here
Backpack total weight: 0 / 10
```

### 4.5 扩充后的完整 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class Game {
        -Parser parser
        -Room currentRoom
        -Player player
        -Stack~Room~ roomHistory
        +Game()
        +play() void
        +getCurrentRoom() Room
        -createRooms() void
        -processCommand(Command) boolean
        -goRoom(Command) void
        -goBack(Command) void
        -look(Command) void
        -takeItem(Command) void
        -dropItem(Command) void
        -showItems(Command) void
        -printItemLines(Collection~Item~) void
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll() void
    }
    class Command {
        -String commandWord
        -String secondWord
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        -LinkedHashMap~String, Item~ items
        +setExit(String, Room) void
        +addItem(Item) void
        +getItem(String) Item
        +removeItem(String) Item
        +getItems() Collection~Item~
        +getTotalItemWeight() int
        +getFullDescription() String
    }
    class Item {
        -String name
        -String description
        -int weight
        +getName() String
        +getDescription() String
        +getWeight() int
        +getLongDescription() String
    }
    class Player {
        -String name
        -LinkedHashMap~String, Item~ items
        -int maxWeight
        +getTotalWeight() int
        +getMaxWeight() int
        +canCarry(Item) boolean
        +addItem(Item) boolean
        +removeItem(String) Item
        +getItems() Collection~Item~
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 持有
    Game --> Room : currentRoom / roomHistory
    Game --> Player : 持有
    Game ..> Command : 处理
    Game ..> Item : createRooms 创建
    Parser --> CommandWords : 持有
    Parser ..> Command : 创建
    Room "1" --> "*" Room : exits
    Room "1" --> "*" Item : items
    Player "1" --> "*" Item : backpack
```

### 4.6 当前支持的命令

| 命令 | 功能 | 来源 |
|---|---|---|
| `go <方向>` | 移动到指定方向的房间 | 原始 |
| `help` | 显示命令列表 | 原始 |
| `quit` | 退出游戏 | 原始 |
| `back` | 回到上一个房间 | 本次扩充 |
| `look` | 查看房间描述、出口与物品 | 本次扩充 |
| `take <物品>` | 拾取房间物品（受负重限制） | 本次扩充 |
| `drop <物品>` | 把背包物品放回房间 | 本次扩充 |
| `items` | 查看房间/背包物品及重量 | 本次扩充 |

---

## 5. 单元测试

### 5.1 测试环境

在工程根目录新增 `pom.xml`，保留原有 `src` 目录结构，另设 `test` 目录作为测试源码根目录：

- JUnit Jupiter `5.10.2`
- maven-surefire-plugin `3.1.2`
- maven-compiler-plugin `3.11.0`（Java 17 兼容级别）

### 5.2 测试用例清单

| 测试类 | 用例数 | 覆盖内容 |
|---|---:|---|
| `GameTest` | 7 | 移动记录历史、连续移动累加、非法移动不记录、`back` 回退、逐层回退、起点提示、命令注册 |
| `ItemTest` | 4 | 属性存取、展示格式、负重量拒绝、零重量允许 |
| `RoomTest` | 7 | 空房间、多物品存放、查找/移除、清单展示、完整描述、总重量统计 |
| `LookCommandTest` | 5 | `look` 注册、输出房间/出口/物品、移动后查看、多物品房间、非法参数 |
| `PlayerTest` | 8 | 初始状态、正常放入、超重拒绝、恰好达上限、累计超重、移除、清单、负上限拒绝 |
| `TakeDropCommandTest` | 8 | 命令注册、`take`/`drop` 转移、物件不存在提示、缺参提示、超重拒绝 |
| `ItemsCommandTest` | 5 | 命令注册、初始视图、取物后视图、双边都有物品的总重量、非法参数 |
| **合计** | **44** | 全部通过，无失败、无错误 |

### 5.3 测试结果

```
Tests run: 44, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 6. 版本管理记录

按"每个小功能完成并测试通过后先 commit，一个完整功能完成后再 push"的策略提交，提交信息均标注扩展的功能：

| 提交 | 说明 |
|---|---|
| `f144b29` | feat: 记录玩家走过的房间历史并搭建 JUnit 5 单元测试环境 |
| `957387c` | feat: 实现 back 命令，支持回到上一个房间 |
| `128d082` | feat(功能2-房间物品): 新增 Item 类，Room 支持存放多个物品 |
| `4ec5b04` | feat(功能2-look命令): 注册 look 命令并输出房间/出口/物品清单 |
| `00d89a1` | feat(功能3-Player): 新增 Player 类与负重限制逻辑 |
| `1d3bb5b` | feat(功能3-take/drop): 物品转移与超重拒绝提示 |
| `46a7a17` | feat(功能4-items): 房间/背包物品及重量总览 |

所有提交均已推送到个人 fork 的 `master` 分支，本地与远程保持同步。

---

## 7. 构建与运行方式

**在 IDEA 中**：直接运行 `cn.edu.whut.sept.zuul.Main`；测试类可通过 JUnit 5 运行。

**命令行**：

```bash
mvn -o test                                   # 运行全部单元测试
mvn -o compile exec:java ...                  # 或编译后运行 Main
java -cp target/classes cn.edu.whut.sept.zuul.Main
```

游戏启动后按提示输入命令，例如：

```
> look
> take lamp
> items
> go south
> back
> quit
```

---

## 8. 总结与后续改进方向

本次实训在理解样例工程的基础上，完成了从"结构分析 → 代码标注 → 功能扩充 → 单元测试 → 版本管理"的完整实践闭环。四项扩充功能均通过单元测试与端到端实测，原有功能保持兼容。

受限于时间与任务范围，以下改进尚未实施，可作为后续工作：

1. **用命令模式重构 `processCommand()`**：将每个命令封装为实现统一接口的 `CommandHandler`，用 `Map<String, Handler>` 注册与查找，新增命令时无需再修改分派方法，从根本上解决 README 指出的设计缺陷。
2. **玩家位置下沉到 `Player`**：当前"当前房间"仍由 `Game` 维护，可迁移到 `Player` 中，使玩家状态更内聚。
3. **迷宫数据外置**：将房间与出口配置从 `createRooms()` 移到配置文件，降低数据与逻辑耦合。
4. **补充魔法饼干等扩展玩法**：在负重机制之上增加可提升上限的道具，进一步验证架构的可扩展性。
