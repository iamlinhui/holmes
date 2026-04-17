# Holmes 参数校验框架

> 基于Spring AOP的接口入参/出参自动校验框架，支持Apollo配置中心动态下发校验规则。

## 1. 基本介绍

Holmes 是一个轻量级的 Java 参数校验框架，通过在方法上添加 `@Holmes` 注解，配合 JSON 格式的校验策略配置，即可实现接口入参和出参的自动校验。

**核心特性：**
- 基于 AOP 无侵入式校验，对业务代码零污染
- 支持入参校验和出参校验
- 支持多种数据类型：`String`、`Integer`、`Long`、`Double`、`BigDecimal`、`Date`、`Boolean`、`Enum`、`List/Set`（Array）、自定义对象（Domain）
- 支持 SpEL 表达式进行复杂的自定义校验
- 支持校验异常模式和告警模式两种处理方式
- 支持 Apollo 配置中心动态下发和更新校验规则
- 支持本地 properties 文件配置校验规则

## 2. 快速开始

### 2.1 Maven 依赖

```xml
<dependency>
    <groupId>cn.promptness</groupId>
    <artifactId>holmes-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2.2 启用 Holmes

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

### 2.3 使用 @Holmes 注解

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

## 3. 校验规则配置

校验规则以 JSON 格式配置，支持两种方式：

### 3.1 本地 properties 文件

```properties
inGetBook={"nodeKey":"inGetBook","strategy":{"open":true,"valueType":"ROOT"},"strategyNodeList":[...]}
outGetBook={"nodeKey":"outGetBook","strategy":{"open":true,"valueType":"ROOT"},"strategyNodeList":[...]}
```

### 3.2 Apollo 配置中心

在 Apollo 中创建 `holmes` namespace，key 为策略名，value 为策略 JSON。

### 3.3 策略节点结构

```json
{
  "nodeKey": "字段名/策略名",
  "strategy": {
    "open": true,                    // 是否开启校验
    "valueType": "STRING",           // 值类型: STRING/INTEGER/LONG/DOUBLE/BIG_DECIMAL/DATE/BOOLEAN/ENUM/ARRAY/DOMAIN/ROOT
    "description": "字段描述",
    "allowNull": false,              // 是否允许为空
    "defaultValue": "",              // 默认值（allowNull=true时，值等于默认值也视为空）
    "minLength": 0,                  // 最小值/最小长度
    "maxLength": 100,                // 最大值/最大长度
    "pattern": "\\d+",              // 正则表达式（仅STRING类型）
    "enumStrategyList": ["A","B"],   // 枚举值列表（仅ENUM类型）
    "spElExpressionList": [],        // 自定义SpEL校验表达式
    "alarm": {                       // 告警规则（结构同strategy，独立配置告警阈值）
      "open": true,
      "allowNull": false,
      "minLength": 0,
      "maxLength": 0
    }
  },
  "strategyNodeList": []             // 子节点列表（DOMAIN/ARRAY/ROOT类型使用）
}
```

## 4. 支持的校验类型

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
| `ARRAY`       | List / Set             | 集合大小、SpEL、子元素校验        |
| `DOMAIN`      | 自定义对象              | SpEL、递归校验子字段             |
| `ROOT`        | 根节点                  | SpEL跨对象组合校验               |

## 5. SpEL 表达式校验

### 5.1 节点级SpEL

在 `spElExpressionList` 中配置，`#param` 代表当前节点值：

```
#param.firstRepayDate > #param.paymentTime
```

### 5.2 根节点级SpEL

可调用静态方法做跨对象校验，形参名需与方法签名一致，返回值统一为 `#result`：

```
T(cn.promptness.holmes.core.check.BookCheck).check(#bookDetail,#result,#validateResult)
```

## 6. 配置项

| 配置项                   | 默认值  | 说明                                      |
|--------------------------|---------|------------------------------------------|
| `holmes.alarm.switch`    | `true`  | true=告警模式（打日志）；false=异常模式（抛异常） |
| `holmes.print.switch`    | `false` | 是否打印校验耗时                            |
| `holmes.user.list`       | 空      | 接收告警的人员列表                           |
| `holmes.message.topic`   | 空      | MQ告警消息Topic                            |

## 7. 注意事项

1. 如果上一层级是 `ARRAY` 类型的校验节点，那么下一层级的 `nodeKey` 需和上一级保持一致
2. 非 `ROOT` 校验节点自定义 SpEL 表达式时，当前节点的值统一 key 为 `param`
   - 例：`#param.firstRepayDate > #param.paymentTime`
3. `ROOT` 节点自定义校验时，自定义校验方法的形参列表命名需和切面方法中形参列表命名一致，其中返回值统一为 `result`
   - 例：`T(cn.promptness.holmes.core.check.BookCheck).check(#bookDetail,#result,#validateResult)`
4. `@Holmes` 注解中的 `inStrategyKey`/`outStrategyKey` 支持 SpEL 表达式，可动态选择校验策略
5. Apollo 配置中心为可选依赖，不引入 Apollo 时框架仍可正常使用本地配置文件模式
