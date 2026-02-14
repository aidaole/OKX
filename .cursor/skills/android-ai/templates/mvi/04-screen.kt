@Composable
fun {Name}Screen(
    viewModel: {Name}ViewModel = hiltViewModel(),
    onNavigateToDetail: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // 收集 Side Effects
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is {Name}Effect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
                is {Name}Effect.ShowError -> {
                    snackbarHostState.showSnackbar(
                        message = effect.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is {Name}Effect.NavigateToDetail -> {
                    onNavigateToDetail(effect.itemId)
                }
            }
        }
    }

    // 初始加载
    LaunchedEffect(Unit) {
        viewModel.dispatch({Name}Intent.LoadItems)
    }

    {Name}ScreenContent(
        state = state,
        onIntent = viewModel::dispatch,
        snackbarHostState = snackbarHostState
    )
}

@Composable
private fun {Name}ScreenContent(
    state: {Name}ViewState,
    onIntent: ({Name}Intent) -> Unit,
    snackbarHostState: SnackbarHostState
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("{Screen Title}") },
                actions = {
                    IconButton(onClick = { onIntent({Name}Intent.RefreshItems) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.hasError -> {
                    ErrorContent(
                        message = state.error!!,
                        onRetry = { onIntent({Name}Intent.LoadItems) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.isEmpty -> {
                    EmptyContent(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    {Name}List(
                        items = state.items,
                        onItemClick = { item -> 
                            onIntent({Name}Intent.NavigateToDetail(item.id)) 
                        },
                        onDeleteClick = { itemId -> 
                            onIntent({Name}Intent.DeleteItem(itemId)) 
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun {Name}List(
    items: List<{ItemType}>,
    onItemClick: ({ItemType}) -> Unit,
    onDeleteClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = items,
            key = { it.id }
        ) { item ->
            {Name}Item(
                item = item,
                onClick = { onItemClick(item) },
                onDeleteClick = { onDeleteClick(item.id) }
            )
        }
    }
}

@Composable
private fun {Name}Item(
    item: {ItemType},
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Error,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun EmptyContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Inbox,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "No items found",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
