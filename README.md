# Holmes 参数校验框架

> 基于Spring AOP的接口入参/出参自动校验框架，支持Apollo配置中心动态下发校验规则，附带零依赖可视化配置工作台 Holmes Studio。

## 1. 基本介绍

Holmes 是一个轻量级的 Java 参数校验框架，通过在方法上添加 `@Holmes` 注解，配合 JSON 格式的校验策略配置，即可实现接口入参和出参的自动校验。

**核心特性：**
- 基于 AOP 无侵入式校验，对业务代码零污染
- 支持入参校验和出参校验
- 支持多种数据类型：`String`、`Integer`、`Long`、`Double`、`BigDecimal`、`Date`、`Boolean`、`Enum`、`List/Set/数组`（Array）、自定义对象（Domain，支持嵌套对象递归校验）
- 支持 SpEL 表达式进行复杂的自定义校验
- 支持校验异常模式和告警模式两种处理方式
- 支持 Apollo 配置中心动态下发和更新校验规则
- 支持本地 properties 文件配置校验规则
- **启动时按方法签名自动生成缺失的规则骨架**，冷启动不再卡人（已有配置永远优先）
- **Holmes Studio 可视化工作台**：树形编辑 / 表格批量编辑 / JSON 预览 / 模拟校验 / 配置体检，一键导出 Apollo 配置
- **热路径深度优化**：表达式 / 正则 / 反射 / 子节点索引多级缓存 + 失败时才格式化消息，完整树校验稳态约 300 万 ops/s

## 2. 项目结构

```
holmes
├── holmes-core       框架核心（AOP拦截器、类型执行器、规则模型、SpEL工具、启动装配）
├── holmes-example    Spring Boot 示例工程 + 全部测试（含吞吐基准）
└── holmes-studio     可视化配置工作台（单文件 index.html，零依赖，浏览器直接打开）
```

## 3. 快速开始

### 3.1 Maven 依赖

```xml
<dependency>
    <groupId>cn.promptness</groupId>
    <artifactId>holmes-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 3.2 启用 Holmes

在 Spring Boot 启动类上添加 `@EnableHolmes` 注解：

```java
@SpringBootApplication
@EnableHolmes(
    basePackages = {"cn.promptness.example.domain"},  // Domain对象所在包路径
    resources = {"classpath:/holmes.properties"}        // 本地规则配置文件
)
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 3.3 使用 @Holmes 注解

在需要校验的方法上添加 `@Holmes` 注解：

```java
@Holmes(
    inStrategyKey = "'inGetBook'",          // 入参校验规则key（SpEL表达式）
    outStrategyKey = "'outGetBook'",        // 出参校验规则key（SpEL表达式）
    uniqueKey = "#book.id",                 // 校验标识（SpEL表达式，用于定位问题）
    describe = "获取书籍参数校验"             // 校验描述
)
public Book getBook(Book book) {
    // ...
}
```

### 3.4 第一次运行没有规则？

什么都不配也能启动：框架会在启动完成后扫描所有 `@Holmes` 方法，按方法签名自动生成规则骨架（只做必填校验），详见 [第 7 节](#7-规则骨架自动生成)。想可视化地补全阈值 / 正则 / 告警规则，用 [Holmes Studio](#6-holmes-studio-可视化工作台) 编辑后导出到 Apollo。

## 4. 校验规则配置

校验规则以 JSON 格式配置，支持两种方式：

### 4.1 本地 properties 文件

```properties
inGetBook={"nodeKey":"inGetBook","strategy":{"open":true,"valueType":"ROOT"},"strategyNodeList":[...]}
outGetBook={"nodeKey":"outGetBook","strategy":{"open":true,"valueType":"ROOT"},"strategyNodeList":[...]}
```

### 4.2 Apollo 配置中心

在 Apollo 中创建 `holmes` namespace，key 为策略名，value 为策略 JSON。配置变更实时生效，无需重启。

### 4.3 策略节点结构

```json
{
  "nodeKey": "字段名/策略名",
  "strategy": {
    "open": true,                    // 是否开启校验
    "valueType": "STRING",           // 值类型: STRING/INTEGER/LONG/DOUBLE/BIG_DECIMAL/DATE/BOOLEAN/ENUM/ARRAY/DOMAIN/ROOT
    "description": "字段描述",
    "allowNull": false,              // 是否允许为空
    "defaultValue": "",              // 默认值（allowNull=true时，值等于默认值也视为空）
    "minLength": 1,                  // 最小值/最小长度（不写=不校验该项）
    "maxLength": 100,                // 最大值/最大长度（不写=不校验该项）
    "pattern": "\\d+",               // 正则表达式（仅STRING类型）
    "enumStrategyList": ["A","B"],   // 枚举值列表（仅ENUM类型）
    "spElExpressionList": [],        // 自定义SpEL校验表达式
    "alarm": {                       // 告警规则（结构同strategy，独立配置告警阈值）
      "open": true,
      "allowNull": false,
      "maxLength": 200
    }
  },
  "strategyNodeList": []             // 子节点列表（DOMAIN/ARRAY/ROOT类型使用）
}
```

> **阈值留空表示不校验**：`minLength` / `maxLength` / `defaultValue` 不写（null）即跳过对应检查。不要随手写 `0`——`0` 是有效阈值（例如 `maxLength:0` 会让所有非空字符串校验失败）。自动生成的骨架与 Studio 的精简导出都遵循这一约定。

## 5. 支持的校验类型

| ValueType     | Java类型               | 校验项                          |
|---------------|------------------------|-------------------------------|
| `STRING`      | String                 | 正则、最小/最大长度               |
| `INTEGER`     | Integer / int          | 最小值、最大值                   |
| `LONG`        | Long / long            | 最小值、最大值                   |
| `DOUBLE`      | Double / double        | 最小值、最大值                   |
| `BIG_DECIMAL` | BigDecimal             | 最小值、最大值                   |
| `DATE`        | Date                   | 最小时间戳、最大时间戳            |
| `BOOLEAN`     | Boolean / boolean      | 枚举值告警                      |
| `ENUM`        | Enum                   | 枚举值列表                      |
| `ARRAY`       | List / Set / 数组       | 集合大小、SpEL、子元素校验        |
| `DOMAIN`      | 自定义对象              | SpEL、递归校验子字段（含嵌套对象） |
| `ROOT`        | 根节点                  | SpEL跨对象组合校验               |

## 6. Holmes Studio 可视化工作台

`holmes-studio/index.html` 是一个**零依赖单文件** Web 应用：双击用浏览器打开即可，无需构建、无需服务器。编辑内容自动保存在浏览器 localStorage，刷新不丢。界面为清新浅色主题（薄荷白底 + 青瓷绿主色），窄屏自动切换抽屉布局。

### 6.1 四个编辑视图

| 视图 | 能力 |
|------|------|
| **规则树** | 层级展开 / 折叠、拖拽排序与跨父节点移动、类型芯片、启用开关、行内快捷添加、节点过滤 |
| **批量表格** | 全字段平铺编辑、关键字过滤、多选 + 批量应用（类型 / 必填 / 开关等）、一键定位到树 |
| **JSON 预览** | 语法高亮、精简 / 完整切换、格式化切换、Apollo properties 行预览 |
| **模拟校验** | 按规则一键生成样例 JSON，运行与线上一致的校验逻辑，逐条展示错误 / 告警 / 跳过 |

右侧检查器编辑选中节点的全部字段：基础信息、阈值、正则、枚举列表、SpEL 表达式列表、独立的告警规则区。底部「配置体检」实时列出错误 / 提醒 / 提示（如零阈值陷阱、ARRAY 子节点不同名、正则非法），点击直接定位问题节点。

### 6.2 冷启动：没有现成规则树也能开始

新建策略时支持三种来源自动生成规则树：

- **样例 JSON**：粘贴一段真实请求 / 响应，自动推断类型与嵌套结构
- **Java 实体类**：粘贴实体类 / 枚举源码，递归展开字段（含嵌套对象、集合泛型、枚举常量）
- **字段清单**：逐行 `字段 类型 描述`，支持点路径与缩进嵌套

另有内置模板、快捷添加（回车连续添加字段）、批量粘贴字段清单。也可以直接粘贴既有 JSON / properties 导入，或拖拽文件导入。

### 6.3 导出到 Apollo / 本地文件

导出菜单提供：

- 复制当前策略 Apollo Value（粘贴到 `holmes` namespace 对应 key 的 value）
- 复制策略 Key / 下载当前策略 `.json`
- 复制全部 properties / 下载 `holmes.properties`（所有策略合并为 `key=value` 行）
- 精简导出开关：去除空字符串 / 空列表，配置更干净

### 6.4 快捷键

| 按键 | 作用 |
|------|------|
| `Ctrl/Cmd + Z` | 撤销 |
| `Ctrl/Cmd + Y` 或 `Ctrl/Cmd + Shift + Z` | 重做 |
| `Ctrl/Cmd + S` | 下载 holmes.properties |
| `Delete` / `Backspace` | 删除选中节点（可撤销） |
| `Esc` | 关闭弹窗 / 弹层 / 抽屉 |

删除等破坏性操作均有 toast 提示与「撤销」按钮。

### 6.5 推荐工作流

```
启动示例工程（自动生成骨架） → 配置 holmes.init.export 导出 properties
→ Studio 导入编辑（阈值/正则/告警/模拟校验/体检） → 复制 Apollo Value 粘贴发布
```

## 7. 规则骨架自动生成

`HolmesStrategyInitializer` 在 `ApplicationReadyEvent` 时（本地文件与 Apollo 加载之后）扫描容器内所有 Bean 的 `@Holmes` 方法，调用 `StrategyNodeUtil.initStrategy(Class)` 按方法签名生成规则骨架，`putIfAbsent` 补入策略表——**已有配置永远优先，不会覆盖**。

生成规则：

- 静态 SpEL key（如 `'inCreateOrder'`）生成 ROOT 骨架；动态 key（依赖运行时参数）无法静态求值，跳过
- 入参：ROOT 下按形参名逐个生成节点；出参：ROOT 下挂与策略 key 同名的节点（void 方法不生成出参）
- `DOMAIN` 递归展开子字段（含未注册到 basePackages 的嵌套 POJO）；`ARRAY` 子节点与父节点同名，泛型元素类型自动解析
- 枚举常量自动填入 `enumStrategyList`；循环引用自动截断；裸集合不猜测元素类型；不支持的类型（如 `Map`、`Object`）跳过而不是生成 null 子节点
- 骨架只做必填校验：`open=true`、`allowNull=false`，阈值 / 正则 / 默认值留空待配置，无零阈值陷阱

相关配置：

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `holmes.init.switch` | `true` | 启动时自动生成缺失的规则骨架 |
| `holmes.init.export` | 空 | 生成骨架的导出路径（properties 格式），可直接粘贴到 Apollo 或导入 Studio |

```properties
holmes.init.export=./holmes-skeleton.properties
```

## 8. SpEL 表达式校验

### 8.1 节点级SpEL

在 `spElExpressionList` 中配置，`#param` 代表当前节点值：

```
#param.firstRepayDate > #param.paymentTime
```

### 8.2 根节点级SpEL

可调用静态方法做跨对象校验，形参名需与方法签名一致，返回值统一为 `#result`：

```
T(cn.promptness.holmes.core.check.BookCheck).check(#bookDetail,#result,#validateResult)
```

## 9. 配置项

| 配置项                   | 默认值  | 说明                                      |
|--------------------------|---------|------------------------------------------|
| `holmes.alarm.switch`    | `true`  | true=告警模式（打日志）；false=异常模式（抛异常） |
| `holmes.print.switch`    | `false` | 是否打印校验耗时（关闭时不构建 StopWatch，零计时开销） |
| `holmes.init.switch`     | `true`  | 启动时自动生成缺失的规则骨架（已有配置优先）   |
| `holmes.init.export`     | 空      | 骨架导出 properties 文件路径                |
| `holmes.user.list`       | 空      | 接收告警的人员列表                           |
| `holmes.message.topic`   | 空      | MQ告警消息Topic                            |

## 10. 性能设计

校验发生在每次接口调用的热路径上，框架做了系统性优化：

| 优化点 | 说明 |
|--------|------|
| 消息懒格式化 | 校验消息改为 `format + args` 变参重载，**只有失败时才拼接字符串**，通过路径零消息开销 |
| SpEL 缓存 | `Expression` 按表达式串缓存；`'literal'` 形式的策略 key 走字面量快速路径，不进 SpEL 解析器 |
| 正则缓存 | `Pattern` 按正则串缓存编译结果，字符串校验不再重复 compile |
| 反射缓存 | Domain 字段 `Field[]` 按类缓存并预设 `setAccessible`，跳过 static / synthetic 字段 |
| 子节点索引 | `StrategyNode.childMap()` 惰性构建子节点 Map（transient + volatile，不参与 fastjson / Jackson 序列化），DOMAIN / ARRAY / 拦截器按名查找 O(1) |
| 执行器分派 | `EnumMap<ValueType, Executor>` 替代字符串匹配 |
| 拦截器瘦身 | 去除冗余注解查找；`print.switch=false` 时不构建 StopWatch；SpEL 列表 null 安全；按形参名直接匹配子节点 |
| 告警过滤缓存 | `MessageTask` 忽略规则解析结果缓存（volatile 不可变持有者），配置串不变不重复反序列化 |
| 阈值比较修正 | INTEGER 阈值按 long 比较，超出 int 范围的阈值不再抛 NumberFormatException |

**吞吐基准**（`ValidationBenchmarkTest`，JDK 1.8 / Windows / 手工装配不启动容器，含嵌套对象 + 集合 + 数组的完整订单树；数值随机器而异，仅看量级）：

| 场景 | 优化前 | 优化后 | 提升 |
|------|--------|--------|------|
| A 完整树校验 | ~26.6 μs/op | ~2.6 μs/op（稳态 ~0.34 μs/op，约 300 万 ops/s） | ~10×（稳态 ~78×） |
| B 树 + 字符串正则 | ~26.3 μs/op | ~0.69 μs/op | ~38× |
| C 策略 key SpEL 解析 | ~522 ns/op | ~36 ns/op | ~14× |

## 11. 注意事项

1. 如果上一层级是 `ARRAY` 类型的校验节点，那么下一层级的 `nodeKey` 需和上一级保持一致
2. 非 `ROOT` 校验节点自定义 SpEL 表达式时，当前节点的值统一 key 为 `param`
   - 例：`#param.firstRepayDate > #param.paymentTime`
3. `ROOT` 节点自定义校验时，自定义校验方法的形参列表命名需和切面方法中形参列表命名一致，其中返回值统一为 `result`
   - 例：`T(cn.promptness.holmes.core.check.BookCheck).check(#bookDetail,#result,#validateResult)`
4. `@Holmes` 注解中的 `inStrategyKey`/`outStrategyKey` 支持 SpEL 表达式，可动态选择校验策略；动态 key 不参与启动骨架生成
5. Apollo 配置中心为可选依赖，不引入 Apollo 时框架仍可正常使用本地配置文件模式
6. 阈值 / 正则 / 默认值**留空即不校验**，避免误写 `0` 造成全量拦截（Studio 配置体检会专门检查这类陷阱）
7. 规则树发布后视为不可变结构，`childMap()` 索引缓存才会安全生效；通过 `setStrategyNodeList` 修改子节点会自动清空缓存

## 12. 测试与基准

```bash
# 全部测试（示例工程含 Spring 容器端到端校验）
mvn -pl holmes-example -am test

# 只跑吞吐基准
mvn -pl holmes-example -am test -Dtest=ValidationBenchmarkTest
```

| 测试类 | 覆盖 |
|--------|------|
| `HolmesTest` | Spring 容器内端到端入参 / 出参校验 |
| `StrategyNodeInitTest` | 骨架生成：结构 / 泛型 / 枚举 / 循环截断 / 无零阈值陷阱 / 序列化无缓存泄漏 / Apollo JSON 往返后可直接校验真实对象 |
| `HolmesStrategyInitializerTest` | 启动自动补齐缺失策略、已有配置优先、骨架导出 |
| `ValidationBenchmarkTest` | 热路径吞吐基准（树校验 / 正则 / SpEL key 解析） |