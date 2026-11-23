# 游戏租号后端架构

> 范围：独立 Spring Boot 后端仓库：账号租赁、订单、钱包与管理 API。
> 状态：**源码现状**。核对日期：2026-11-23；基于 `main` 的源码快照 [b1abcb3d646c](https://github.com/15811079534/game-rental-backend/commit/b1abcb3d646cd4bd9424bc9509378cef973b0c68)。这是仓库源码与配置视图，不是线上部署验收。

## 逻辑分层

![游戏租号后端逻辑分层](diagrams/rental-api-logical.png)

入口 `BackendApplication` 启用 Mapper 扫描与定时任务。控制器、Service、Mapper 和实体组成一个 Java 17 / Spring Boot 3.2.2 应用，覆盖账号出租、订单、余额、号主收益、消息、审核与纠纷处理。

当前数据源配置使用 MySQL；订单创建通过 Redisson 获取账号维度锁。`OrderTask` 在同一进程每分钟处理超过五分钟的待付款订单。H2 只在 POM 中声明，图中不把它当成第二个运行数据源。

认证由 MVC 拦截器解析 Bearer JWT 并设置用户上下文。`CredentialCipher` 使用 AES/GCM 处理账号凭证。支付宝服务有 PC/WAP 表单构建、验签和退款调用；这些代码存在不等于支付闭环已经可用。

## 核心运行关系

![游戏租号后端运行关系](diagrams/rental-api-runtime.png)

支付线表示代码接口，不能据此宣称回调闭环有效。

未引入其他仓库的前端、部署结构或私有实现。

## 源码依据

| 关注点 | 仓库内依据 |
|---|---|
| 入口与数据源 | [`pom.xml`](../pom.xml)、[`src/main/java/com/rental/backend/BackendApplication.java`](../src/main/java/com/rental/backend/BackendApplication.java)、[`src/main/resources/application.yml`](../src/main/resources/application.yml) |
| 认证与凭证 | [`src/main/java/com/rental/backend/config/WebConfig.java`](../src/main/java/com/rental/backend/config/WebConfig.java)、[`src/main/java/com/rental/backend/interceptor/AuthenticationInterceptor.java`](../src/main/java/com/rental/backend/interceptor/AuthenticationInterceptor.java)、[`src/main/java/com/rental/backend/utils/CredentialCipher.java`](../src/main/java/com/rental/backend/utils/CredentialCipher.java) |
| 订单与调度 | [`src/main/java/com/rental/backend/service/impl/OrderServiceImpl.java`](../src/main/java/com/rental/backend/service/impl/OrderServiceImpl.java)、[`src/main/java/com/rental/backend/task/OrderTask.java`](../src/main/java/com/rental/backend/task/OrderTask.java) |
| 支付接入 | [`src/main/java/com/rental/backend/controller/PaymentController.java`](../src/main/java/com/rental/backend/controller/PaymentController.java)、[`src/main/java/com/rental/backend/service/AlipayService.java`](../src/main/java/com/rental/backend/service/AlipayService.java) |

## 边界与限制

- `PaymentController.notify` 调用 `pay(..., "ALIPAY")`，而本快照 `OrderServiceImpl.pay` 只接受余额支付；JWT 拦截配置也没有放行支付回调。因此图中保留接入点并明确未闭环。
- 本图只描述本公开仓库，未补入其他仓库代码，也未判断真实数据库、Redis 或支付商户配置是否可用。
- 未读取实际 .env、运行迁移或启动服务；文档不是安全、支付或生产可用性验收。

## 图源与维护

可编辑源文件：[ `rental-api-architecture.drawio` ](diagrams/rental-api-architecture.drawio)。修改应用入口、业务边界、接口、存储或外部集成时，同步更新本节说明、图源与 PNG 预览；先编辑 `.drawio` 中的原生图形，再逐页导出并检查文字、连线和缩略图。

本次已在本地检查 XML 结构、路由和 PNG 可读性；PNG 来自同一图源的本地渲染，未经过原生 draw.io 桌面编辑器导出验证。图中逻辑层与模块不自动代表独立进程。
