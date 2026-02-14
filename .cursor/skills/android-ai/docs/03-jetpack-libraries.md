# Jetpack 依赖库指南

## 1. 核心依赖版本

基于兼容性和稳定性，以下是推荐的版本组合（2024年12月）：

### 兼容性矩阵

| 组件 | 版本 | 说明 |
|------|------|------|
| Kotlin | 2.0.21 | 稳定版，支持 Compose 编译器 |
| Compose BOM | 2024.12.01 | 统一管理 Compose 版本 |
| Android Gradle Plugin | 9.0.1 | 稳定版 |
| Min SDK | 24 | 覆盖 99% 设备 |
| Target SDK | 35 | 最新稳定版 |

### AndroidX 核心库

```toml
[versions]
coreKtx = "1.13.1"
lifecycleRuntimeKtx = "2.8.7"
activityCompose = "1.9.2"
viewmodelCompose = "2.8.7"
navigationCompose = "2.8.5"
```

## 2. 依赖分类

### 2.1 UI 层 (Compose)

```toml
# Compose BOM (推荐)
compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }

# UI
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }

# Material 3
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }

# Foundation
compose-foundation = { group = "androidx.compose.foundation", name = "foundation" }
```

### 2.2 生命周期

```toml
lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "viewmodelCompose" }
lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeKtx" }
```

### 2.3 导航

```toml
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
```

### 2.4 依赖注入 (Hilt)

```toml
hilt-android = "2.50"
hilt-compiler = "2.50"
hilt-navigation-compose = "1.2.0"
```

### 2.5 网络层

```toml
retrofit = "2.9.0"
retrofit-kotlinx-serialization = "1.0.0"
okhttp = "4.12.0"
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
kotlinx-serialization-json = "1.6.3"
```

### 2.6 本地存储

```toml
room-runtime = "2.6.1"
room-ktx = "2.6.1"
room-compiler = "2.6.1"
datastore-preferences = "1.1.1"
```

### 2.7 图片加载

```toml
coil-compose = "2.6.0"
```

## 3. 使用 BOM 的最佳实践

### 3.1 为什么使用 BOM？

- **版本一致性**: 自动确保所有 Compose 库版本兼容
- **简化管理**: 只需更新 BOM 版本即可更新所有 Compose 依赖
- **减少冲突**: 自动解决传递依赖版本冲突

### 3.2 使用方式

```kotlin
// build.gradle.kts (app 模块)
dependencies {
    // 导入 BOM，不需要指定版本
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    
    // 使用 BOM 管理的版本
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    
    // 调试依赖
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

### 3.3 注意事项

- BOM 不包含 Kotlin 和 Compose Compiler
- 某些库（如 Activity Compose）不在 BOM 中，需要单独指定版本

## 4. 常见问题

### 4.1 Compose Compiler 版本不匹配

```
错误: Kotlin compiler version does not match
```

**解决方案**: 确保 Compose Compiler 版本与 Kotlin 版本完全一致

```kotlin
composeOptions {
    kotlinCompilerExtensionVersion = "2.0.21"  // Kotlin 2.0.x
}
```

### 4.2 Hilt 依赖缺失

**解决方案**: 确保同时添加

```kotlin
// 需要同时包含
implementation("com.google.dagger:hilt-android:2.50")
kapt("com.google.dagger:hilt-compiler:2.50")
implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
```

### 4.3 Room 版本不兼容

**解决方案**: Room 版本应与 Kotlin 版本匹配

| Kotlin | Room |
|--------|------|
| 1.9.x | 2.6.1 |
| 2.0.x | 2.6.1+ |

## 5. 推荐版本速查

```toml
[versions]
# 核心
kotlin = "2.0.21"
agp = "9.0.1"

# AndroidX
coreKtx = "1.13.1"
lifecycleRuntimeKtx = "2.8.7"
activityCompose = "1.9.2"
navigationCompose = "2.8.5"
composeBom = "2024.12.01"

# 第三方
hilt = "2.50"
retrofit = "2.9.0"
okhttp = "4.12.0"
room = "2.6.1"
coil = "2.6.0"
```
