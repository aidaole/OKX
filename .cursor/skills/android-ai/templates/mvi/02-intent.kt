sealed class {Name}Intent {
    object LoadItems : {Name}Intent()
    object RefreshItems : {Name}Intent()
    data class SelectItem(val item: {ItemType}) : {Name}Intent()
    data class DeleteItem(val itemId: String) : {Name}Intent()
    data class NavigateToDetail(val itemId: String) : {Name}Intent()
}
