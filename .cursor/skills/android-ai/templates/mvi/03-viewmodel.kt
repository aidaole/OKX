@HiltViewModel
class {Name}ViewModel @Inject constructor(
    private val getItemsUseCase: Get{ItemType}ItemsUseCase,
    private val deleteItemUseCase: Delete{ItemType}UseCase
) : ViewModel() {

    private val _state = MutableStateFlow({Name}ViewState())
    val state: StateFlow<{Name}ViewState> = _state.asStateFlow()

    // Side Effect
    private val _effect = MutableSharedFlow<{Name}Effect>()
    val effect: SharedFlow<{Name}Effect> = _effect.asSharedFlow()

    fun dispatch(intent: {Name}Intent) {
        when (intent) {
            is {Name}Intent.LoadItems -> loadItems()
            is {Name}Intent.RefreshItems -> refreshItems()
            is {Name}Intent.SelectItem -> selectItem(intent.item)
            is {Name}Intent.DeleteItem -> deleteItem(intent.itemId)
            is {Name}Intent.NavigateToDetail -> navigateToDetail(intent.itemId)
        }
    }

    private fun loadItems() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val items = getItemsUseCase()
                _state.update { it.copy(items = items, isLoading = false) }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(error = e.message ?: "Unknown error", isLoading = false) 
                }
            }
        }
    }

    private fun refreshItems() {
        loadItems()
    }

    private fun selectItem(item: {ItemType}) {
        _state.update { it.copy(selectedItem = item) }
    }

    private fun deleteItem(itemId: String) {
        viewModelScope.launch {
            try {
                deleteItemUseCase(itemId)
                loadItems()
                _effect.emit({Name}Effect.ShowMessage("Item deleted"))
            } catch (e: Exception) {
                _effect.emit({Name}Effect.ShowError(e.message ?: "Delete failed"))
            }
        }
    }

    private fun navigateToDetail(itemId: String) {
        viewModelScope.launch {
            _effect.emit({Name}Effect.NavigateToDetail(itemId))
        }
    }
}

// Side Effects
sealed class {Name}Effect {
    data class ShowMessage(val message: String) : {Name}Effect()
    data class ShowError(val message: String) : {Name}Effect()
    data class NavigateToDetail(val itemId: String) : {Name}Effect()
}
