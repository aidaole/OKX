# Android 项目规范

## 1. 项目结构

### 1.1 模块划分

```
app/
├── core/                      # 核心模块
│   ├── common/              # 通用工具类
│   ├── design-system/       # UI 设计系统
│   ├── navigation/          # 导航组件
│   ├── network/             # 网络通用配置
│   └── di/                  # 依赖注入模块
├── features/                 # 功能模块
│   ├── home/
│   ├── profile/
│   ├── settings/
│   └── ai/                  # AI 相关功能
├── shared/                   # 共享模块
│   ├── data/                # 共享数据层
│   └── utils/               # 共享工具
└── app/                     # 应用入口
```

### 1.2 包名结构

按功能划分包，而非按层划分：

```
com.company.app.feature.home
├── presentation/
│   ├── HomeScreen.kt
│   ├── HomeViewModel.kt
│   ├── HomeViewState.kt
│   └── HomeIntent.kt
├── domain/
│   ├── HomeModel.kt
│   ├── HomeRepository.kt
│   └── HomeUseCase.kt
└── data/
    ├── HomeRepositoryImpl.kt
    └── HomeApiService.kt
```

## 2. 命名规范

### 2.1 文件命名

| 类型 | 规则 | 示例 |
|------|------|------|
| Activity | `XxxActivity.kt` | `MainActivity.kt` |
| Fragment | `XxxFragment.kt` | `HomeFragment.kt` |
| ViewModel | `XxxViewModel.kt` | `HomeViewModel.kt` |
| Composable Screen | `XxxScreen.kt` | `HomeScreen.kt` |
| Composable Component | `XxxComponent.kt` | `UserAvatar.kt` |
| State | `XxxViewState.kt` | `HomeViewState.kt` |
| Intent | `XxxIntent.kt` | `HomeIntent.kt` |
| UseCase | `XxxUseCase.kt` | `GetUserUseCase.kt` |
| Repository | `XxxRepository.kt` | `UserRepository.kt` |
| API Service | `XxxApiService.kt` | `UserApiService.kt` |

### 2.2 变量命名

- 常规变量: `camelCase`
- 常量: `UPPER_SNAKE_CASE`
- Compose State: `xxxState` / `xxxStateFlow`
- ViewModel 中的 Intent 处理: `handleXxxIntent()`

## 3. 代码格式

### 3.1 缩进和长度

- 使用 4 空格缩进
- 最大行长度: 120 字符
- 函数最大行数: 50 行
- 类最大行数: 300 行

### 3.2 导入顺序

```kotlin
// 1. Android 框架
import android.os.Bundle

// 2. Kotlin 标准库
import kotlinx.coroutines.flow.collectLatest

// 3. Jetpack
import androidx.lifecycle.ViewModel

// 4. 第三方库
import dagger.hilt.android.lifecycle.HiltViewModel

// 5. 项目内部
import com.company.app.core.common.formatDate
```

### 3.3 注解使用

- `@Stable`: 用于 Compose State 数据类
- `@HiltViewModel`: 用于 ViewModel 类
- `@Inject`: 用于构造函数
- `@Composable`: 用于 Composable 函数
- `@Suppress`: 谨慎使用，仅在必要时添加

## 4. 资源管理

### 4.1 字符串资源

```xml
<!-- 格式: feature_description -->
<string name="home_welcome_message">Welcome to Home</string>
<string name="home_loading">Loading...</string>
<string name="home_error_network">Network error. Please try again.</string>
```

### 4.2 主题颜色

```xml
<!-- 遵循语义化命名 -->
<color name="primary">#FF6200EE</color>
<color name="on_primary">#FFFFFFFF</color>
<color name="surface">#FF121212</color>
<color name="error">#FFB00020</color>
```

## 5. 测试规范

### 5.1 单元测试

- 测试类命名: `XxxRepositoryTest`, `XxxUseCaseTest`
- 测试方法命名: `testGivenXxxWhenXxxThenXxx`
- 使用 `kotlinx.coroutines.test` 进行协程测试

### 5.2 UI 测试

- 使用 Compose Testing
- 测试类命名: `XxxScreenTest`
- 使用 `composeTestRule` 进行测试
