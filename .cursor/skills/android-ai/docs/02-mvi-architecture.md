# MVI 架构指南

## 1. MVI 概述

MVI (Model-View-Intent) 是一种单向数据流架构模式，确保 UI 状态的可预测性和可测试性。

```
┌─────────────────────────────────────────────────────────┐
│                        UI Layer                          │
│  ┌─────────────┐    ┌─────────────┐    ┌───────────┐    │
│  │    View    │───▶│   Intent   │───▶│   Model   │    │
│  │  (Compose) │◀───│   (Action) │◀───│(ViewModel)│    │
│  └─────────────┘    └─────────────┘    └───────────┘    │
│        │                                       │         │
│        │ State                                 │         │
│        ▼                                       ▼         │
│  ┌─────────────────────────────────────────────────┐   │
│  │                   StateFlow                      │   │
│  └─────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
```

## 2. 核心组件

### 2.1 ViewState (状态)

ViewState 是 UI 的唯一真相来源，必须是不可变的数据类。

```kotlin
@Stable
data class HomeViewState(
    val isLoading: Boolean = false,
    val items: List<Item> = emptyList(),
    val error: String? = null,
    val selectedFilter: Filter = Filter.All
) {
    // 派生状态使用 val，不存储可变状态
    val isEmpty: Boolean get() = !isLoading && items.isEmpty()
    val hasError: Boolean get() = error != null
}
```

### 2.2 Intent (意图)

Intent 代表用户想要执行的操作，使用 sealed class 定义。

```kotlin
sealed class HomeIntent {
    object LoadItems : HomeIntent()
    object RefreshItems : HomeIntent()
    data class SelectFilter(val filter: Filter) : HomeIntent()
    data class DeleteItem(val itemId: String) : HomeIntent()
    data class NavigateToDetail(val itemId: String) : HomeIntent()
}
```

### 2.3 ViewModel (处理逻辑)

ViewModel 处理 Intent 并更新 State。

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getItemsUseCase: GetItemsUseCase,
    private val deleteItemUseCase: DeleteItemUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeViewState())
    val state: StateFlow<HomeViewState> = _state.asStateFlow()

    fun dispatch(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadItems -> loadItems()
            is HomeIntent.RefreshItems -> refreshItems()
            is HomeIntent.SelectFilter -> selectFilter(intent.filter)
            is HomeIntent.DeleteItem -> deleteItem(intent.itemId)
            is HomeIntent.NavigateToDetail -> { /* 导航事件 */ }
        }
    }

    private fun loadItems() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val items = getItemsUseCase(_state.value.selectedFilter)
                _state.update { it.copy(items = items, isLoading = false) }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = e.message ?: "Unknown error", isLoading = false) 
                }
            }
        }
    }

    private fun selectFilter(filter: Filter) {
        _state.update { it.copy(selectedFilter = filter) }
        loadItems()
    }

    private fun deleteItem(itemId: String) {
        viewModelScope.launch {
            try {
                deleteItemUseCase(itemId)
                loadItems() // 重新加载
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }
}
```

### 2.4 View (Compose UI)

UI 层负责渲染状态和发送 Intent。

```kotlin
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToDetail: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.dispatch(HomeIntent.LoadItems)
    }

    HomeScreenContent(
        state = state,
        onIntent = viewModel::dispatch,
        onNavigateToDetail = onNavigateToDetail
    )
}

@Composable
private fun HomeScreenContent(
    state: HomeViewState,
    onIntent: (HomeIntent) -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home") },
                actions = {
                    FilterDropdown(
                        selected = state.selectedFilter,
                        onFilterSelected = { filter ->
                            onIntent(HomeIntent.SelectFilter(filter))
                        }
                    )
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                state.isLoading -> CircularProgressIndicator()
                state.hasError -> ErrorContent(
                    message = state.error!!,
                    onRetry = { onIntent(HomeIntent.LoadItems) }
                )
                state.isEmpty -> EmptyContent()
                else -> ItemsList(
                    items = state.items,
                    onItemClick = onNavigateToDetail,
                    onDeleteItem = { id -> 
                        onIntent(HomeIntent.DeleteItem(id)) 
                    }
                )
            }
        }
    }
}
```

## 3. 进阶模式

### 3.1 Side Effect (副作用)

用于处理一次性事件，如导航、Toast 等。

```kotlin
// 扩展 ViewModel
abstract class MviViewModel<State, Intent, Effect> : ViewModel() {
    private val _effect = MutableSharedFlow<Effect>()
    val effect: SharedFlow<Effect> = _effect.asSharedFlow()
    
    protected suspend fun emitEffect(effect: Effect) {
        _effect.emit(effect)
    }
}

// 在 Compose 中收集
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.ShowToast -> showToast(effect.message)
                is HomeEffect.NavigateToDetail -> navigateToDetail(effect.id)
            }
        }
    }
}
```

### 3.2 Loading 状态包装

```kotlin
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

// 使用
data class HomeViewState(
    val itemsState: UiState<List<Item>> = UiState.Loading
)

// Compose 中
when (val state = itemsState) {
    is UiState.Loading -> LoadingIndicator()
    is UiState.Success -> ItemsList(state.data)
    is UiState.Error -> ErrorMessage(state.message)
}
```

## 4. 最佳实践

1. **单一状态来源**: 所有 UI 状态都存储在 ViewState 中
2. **不可变状态**: 使用 data class 和 copy()
3. **单向数据流**: Intent → ViewModel → State → UI
4. **处理Loading和Error**: 在 State 中显式处理
5. **派生状态**: 使用 getter 而非额外变量
6. **测试友好**: ViewModel 可以单独测试
7. **避免直接修改 State**: 使用 update{} 函数

## 5. 目录结构

```
feature/home/
├── presentation/
│   ├── HomeScreen.kt
│   ├── HomeViewModel.kt
│   ├── HomeViewState.kt
│   └── HomeIntent.kt
├── domain/
│   ├── HomeRepository.kt
│   ├── GetHomeItemsUseCase.kt
│   └── HomeItem.kt
└── data/
    ├── HomeRepositoryImpl.kt
    └── HomeApiService.kt
```
