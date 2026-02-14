@Stable
data class {Name}ViewState(
    val isLoading: Boolean = false,
    val items: List<{ItemType}> = emptyList(),
    val error: String? = null,
    val selectedItem: {ItemType}? = null
) {
    val isEmpty: Boolean get() = !isLoading && items.isEmpty()
    val hasError: Boolean get() = error != null
}
