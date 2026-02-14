---
name: android-ai
description: Android 开发专家技能，当我的任务提及项目规范时,包含 创建结构,创建feature 等使用改技能。
---

# Android-AI 开发技能

这是 Android 开发的专家技能，提供现代化的 Android 开发指导。

## 使用时机

- 创建新的 Android 项目
- 编写或修改 Kotlin/Compose 代码
- 设计应用架构（MVI）
- 配置项目依赖
- 遇到 Android 相关问题时

## 技术栈

- **语言**: Kotlin 2.0+
- **UI**: Jetpack Compose (BOM 2024.12.01)
- **架构**: MVI (Model-View-Intent)
- **依赖注入**: Hilt
- **网络**: Retrofit + OkHttp + Kotlin Serialization
- **数据库**: Room
- **异步**: Kotlin Coroutines + Flow

## 核心原则

### 1. MVI 架构

详细规范请查看 [android-mvi-rules.mdc](rules:android-mvi-rules.mdc)

### 2. 项目模块结构

详细规范请查看 [android-project-structure.mdc](rules:android-project-structure.mdc)

### 3. 依赖管理

```
feature/
├── presentation/
│   ├── screen/          # Compose 页面
│   ├── viewmodel/       # ViewModel
│   └── state/           # State & Intent
├── domain/
│   ├── model/           # 领域模型
│   ├── repository/      # 仓库接口
│   └── usecase/         # 用例
└── data/
    ├── repository/      # 仓库实现
    ├── local/           # 本地数据源
    └── remote/          # 远程数据源
```

### 3. 依赖管理

- 使用 Gradle Version Catalog (libs.versions.toml)
- 优先稳定版本，兼容性优于最新版
- 定期检查依赖更新

## 代码规范

### 命名约定

详细命名规范请查看 [android-coding-standards.mdc](rules:android-coding-standards.mdc)

### Compose 最佳实践

- 使用 `remember` 和 `rememberSaveable`
- 状态提升到最小必要范围
- 使用 `derivedStateOf` 优化重计算
- 避免在 Composable 中直接调用 suspend 函数
- ViewModel 中使用 `StateFlow`

## 代码模板

MVI 架构代码模板位于 `templates/` 目录：

- [MVI State 模板](templates/mvi/01-state.kt)
- [MVI Intent 模板](templates/mvi/02-intent.kt)
- [MVI ViewModel 模板](templates/mvi/03-viewmodel.kt)
- [MVI Screen 模板](templates/mvi/04-screen.kt)

Gradle 模板：

- [版本管理模板](templates/gradle/libs.versions.toml)

## 参考文档

详细开发指南位于 `docs/` 目录：

- [项目规范指南](docs/01-project-standards.md)
- [MVI 架构详解](docs/02-mvi-architecture.md)
- [Jetpack 依赖库指南](docs/03-jetpack-libraries.md)

## 依赖版本

推荐使用以下稳定版本（2024年12月）：

```toml
kotlin = "2.0.21"
composeBom = "2024.12.01"
coreKtx = "1.10.1"
lifecycleRuntimeKtx = "2.6.1"
activityCompose = "1.8.0"
hilt = "2.50"
room = "2.6.1"
retrofit = "2.9.0"
```
